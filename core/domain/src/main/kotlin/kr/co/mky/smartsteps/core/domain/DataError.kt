package kr.co.mky.smartsteps.core.domain

sealed interface DataError : Error {

    enum class Local : DataError {
        DISK_FULL,
        UNKNOWN,
    }
}
