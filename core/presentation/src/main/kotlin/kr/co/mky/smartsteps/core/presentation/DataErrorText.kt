package kr.co.mky.smartsteps.core.presentation

import kr.co.mky.smartsteps.core.domain.DataError

/** `else`를 쓰지 않는다. 오류 종류가 늘면 문구가 빠진 이곳에서 컴파일이 실패해야 한다. */
fun DataError.Local.toUiText(): UiText = when (this) {
    DataError.Local.DISK_FULL -> UiText.StringResource(R.string.error_disk_full)
    DataError.Local.UNKNOWN -> UiText.StringResource(R.string.error_unknown)
}
