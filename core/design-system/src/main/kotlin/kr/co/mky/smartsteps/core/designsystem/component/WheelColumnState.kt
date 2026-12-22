package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

/** 알린 값이 화면 상태를 거쳐 돌아오기를 기다리는 시간 */
private const val ECHO_SETTLE_MILLIS = 300L

/** 휠의 스크롤 위치와 바깥의 선택값을 서로 맞춘다. */
internal class WheelColumnState(initialColumn: SmartStepsWheelColumn) {
    var column by mutableStateOf(initialColumn)

    val listState = LazyListState(firstVisibleItemIndex = initialColumn.selectedIndex)

    /** 위 여백 덕분에 맨 위 자리의 값이 가운데에 보인다. 반 칸 넘게 지나가면 다음 값이 가운데다. */
    val centeredIndex: Int by derivedStateOf {
        val rowHeight = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0
        val passedHalf = rowHeight > 0 && listState.firstVisibleItemScrollOffset * 2 > rowHeight
        (listState.firstVisibleItemIndex + if (passedHalf) 1 else 0).coerceIn(column.values.indices)
    }

    /** 알렸지만 아직 바깥의 선택값으로 돌아오지 않은 위치. 늦게 돌아온 값을 바깥에서 바꾼 것으로 착각하지 않게 한다. */
    private val unconfirmed = ArrayDeque<Int>()

    private val latestIndex: Int get() = unconfirmed.lastOrNull() ?: column.selectedIndex

    /** 바깥에서 선택값을 바꿨으면 그 값으로 옮긴다. 사용자가 움직이는 중이면 사용자의 움직임을 따른다. */
    suspend fun onSelectedIndexReceived(index: Int) {
        val echo = unconfirmed.indexOf(index)
        if (echo >= 0) {
            repeat(echo + 1) { unconfirmed.removeFirst() }
            // 더 나중에 알린 값이 뒤따라오면 이 대기는 취소된다.
            delay(ECHO_SETTLE_MILLIS)
        } else {
            unconfirmed.clear()
        }
        if (index != centeredIndex && !listState.isScrollInProgress) {
            listState.scrollToItem(index)
        }
    }

    /**
     * 가운데 값이 바뀌는 즉시 알린다. 멈춘 뒤에 알리면 움직이는 중에 확인을 눌렀을 때 화면과 다른 값이 저장된다.
     *
     * 값 목록이 짧아져 위치가 밀린 것은 사용자가 고른 것이 아니므로 스크롤 중일 때만 알린다.
     */
    suspend fun reportCenteredValues() {
        snapshotFlow { centeredIndex }.collect { index ->
            if (listState.isScrollInProgress && index in column.selectableIndices) report(index)
        }
    }

    /** 고를 수 없는 값에서 멈추면 가장 가까운 고를 수 있는 값으로 돌아간다. */
    suspend fun returnToSelectableValue() = coroutineScope {
        snapshotFlow { listState.isScrollInProgress }.collect { scrolling ->
            val target = nearestSelectable(centeredIndex, column.selectableIndices)
            // 돌아가는 중에 다시 밀면 이 스크롤만 취소되고 관찰은 계속되도록 따로 띄운다.
            if (!scrolling && target != centeredIndex) launch { listState.animateScrollToItem(target) }
        }
    }

    suspend fun onValueTapped(index: Int) {
        if (index in column.selectableIndices) listState.animateScrollToItem(index)
    }

    /** 키보드와 스크린 리더의 한 칸 이동. 빠르게 반복해도 밀리지 않도록 애니메이션 없이 옮긴다. */
    suspend fun moveBy(step: Int) {
        val target = nearestSelectable(latestIndex + step, column.selectableIndices)
        report(target)
        listState.scrollToItem(target)
    }

    private fun report(index: Int) {
        if (index == latestIndex) return
        unconfirmed.addLast(index)
        column.onSelectedIndexChange(index)
    }
}

internal fun nearestSelectable(index: Int, selectable: IntRange): Int = index.coerceIn(selectable)

/** 스크린 리더가 보낸 목표까지 움직일 칸 수. 한 칸보다 작게 움직이라는 요청도 한 칸으로 본다. */
internal fun stepsToward(target: Float, current: Int): Int {
    val distance = target - current
    return if (abs(distance) < 1f) sign(distance).toInt() else distance.roundToInt()
}

/** 안쪽 스크롤이 쓰고 남은 세로 움직임을 바깥으로 넘기지 않는다. */
internal object ConsumeRemainingScroll : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        available.copy(x = 0f)

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = available.copy(x = 0f)
}
