package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/** 이 요소를 누른 것이 뒤의 빈 곳을 누른 것으로 처리되지 않게 한다. */
internal fun Modifier.consumeTaps(): Modifier = pointerInput(Unit) { detectTapGestures {} }
