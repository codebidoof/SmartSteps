package kr.co.mky.smartsteps.core.presentation

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BaseViewModelTest {

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `관찰을 시작하면 초기 상태를 바로 받는다`() = runTest {
        GoalViewModel().state.test {
            assertThat(awaitItem()).isEqualTo(GoalState())
        }
    }

    @Test
    fun `액션을 처리한 결과가 새 상태로 전달된다`() = runTest {
        val viewModel = GoalViewModel()

        viewModel.state.test {
            awaitItem()
            viewModel.onAction(GoalAction.SelectGoal(8_000))
            assertThat(awaitItem()).isEqualTo(GoalState(goal = 8_000))
        }
    }

    @Test
    fun `다시 관찰하면 마지막 상태를 받는다`() = runTest {
        val viewModel = GoalViewModel()
        viewModel.state.test { cancelAndIgnoreRemainingEvents() }
        viewModel.onAction(GoalAction.SelectGoal(8_000))

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(GoalState(goal = 8_000))
        }
    }

    @Test
    fun `동시에 바꾼 서로 다른 항목이 모두 남는다`() {
        val viewModel = GoalViewModel()

        viewModel.onAction(GoalAction.SelectGoalWhileSaving(8_000))

        assertThat(viewModel.state.value).isEqualTo(GoalState(goal = 8_000, isSaving = true))
    }

    @Test
    fun `이벤트를 보낸 순서대로 한 번씩 받는다`() = runTest {
        val viewModel = GoalViewModel()

        viewModel.events.test {
            viewModel.onAction(GoalAction.Save("첫째"))
            viewModel.onAction(GoalAction.Save("둘째"))
            assertThat(awaitItem()).isEqualTo(GoalEvent.Saved("첫째"))
            assertThat(awaitItem()).isEqualTo(GoalEvent.Saved("둘째"))
            expectNoEvents()
        }
    }

    @Test
    fun `받는 쪽이 없을 때 생긴 이벤트를 보관했다가 순서대로 전달한다`() = runTest {
        val viewModel = GoalViewModel()
        viewModel.onAction(GoalAction.Save("첫째"))
        viewModel.onAction(GoalAction.Save("둘째"))

        viewModel.events.test {
            assertThat(awaitItem()).isEqualTo(GoalEvent.Saved("첫째"))
            assertThat(awaitItem()).isEqualTo(GoalEvent.Saved("둘째"))
            expectNoEvents()
        }
    }

    @Test
    fun `이미 받은 이벤트는 다시 수집해도 받지 않는다`() = runTest {
        val viewModel = GoalViewModel()
        viewModel.onAction(GoalAction.Save("첫째"))
        viewModel.events.test { awaitItem() }

        viewModel.events.test { expectNoEvents() }
    }

    @Test
    fun `이벤트가 없는 화면도 같은 기반을 쓴다`() {
        val viewModel = object : BaseViewModel<Int, Unit, Nothing>(initialState = 0) {
            override fun onAction(action: Unit) = updateState { it + 1 }
        }

        viewModel.onAction(Unit)

        assertThat(viewModel.state.value).isEqualTo(1)
    }
}

private data class GoalState(val goal: Int = 6_000, val isSaving: Boolean = false)

private sealed interface GoalAction {
    data class SelectGoal(val goal: Int) : GoalAction
    data class SelectGoalWhileSaving(val goal: Int) : GoalAction
    data class Save(val label: String) : GoalAction
}

private sealed interface GoalEvent {
    data class Saved(val label: String) : GoalEvent
}

private class GoalViewModel : BaseViewModel<GoalState, GoalAction, GoalEvent>(GoalState()) {

    override fun onAction(action: GoalAction) {
        when (action) {
            is GoalAction.SelectGoal -> updateState { it.copy(goal = action.goal) }
            is GoalAction.SelectGoalWhileSaving -> selectGoalWhileSaving(action.goal)
            is GoalAction.Save -> sendEvent(GoalEvent.Saved(action.label))
        }
    }

    /** 상태를 읽고 쓰는 사이에 다른 변경이 끼어드는 상황을 스레드 없이 재현한다. */
    private fun selectGoalWhileSaving(goal: Int) {
        var interrupted = false
        updateState { current ->
            if (!interrupted) {
                interrupted = true
                updateState { it.copy(isSaving = true) }
            }
            current.copy(goal = goal)
        }
    }
}
