package kr.co.mky.smartsteps.core.presentation

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/** ViewModel이 `Context` 없이 정하고 화면에서 문자열로 바꾸는 문구 */
sealed interface UiText {

    data class DynamicString(val value: String) : UiText

    /** 내용이 같으면 같은 값으로 비교되도록 인자를 배열이 아닌 [List]로 받는다. */
    data class StringResource(
        @param:StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.DynamicString -> value
    is UiText.StringResource -> stringResource(id, *args.toTypedArray())
}

/** 스낵바를 띄우는 이벤트 처리처럼 컴포지션 밖에서 쓴다. */
fun UiText.asString(context: Context): String = when (this) {
    is UiText.DynamicString -> value
    is UiText.StringResource -> context.getString(id, *args.toTypedArray())
}
