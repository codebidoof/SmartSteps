package kr.co.mky.smartsteps.core.database

import android.database.SQLException
import android.database.sqlite.SQLiteFullException
import kr.co.mky.smartsteps.core.domain.DataError
import kr.co.mky.smartsteps.core.domain.Result

/**
 * 끝이 있는 데이터베이스 작업의 예외를 [Result]로 바꾼다.
 *
 * 데이터베이스 예외만 잡는다. 취소와 코드 결함은 숨기지 않고 그대로 던진다.
 */
suspend inline fun <T> safeDatabaseCall(
    block: () -> T,
): Result<T, DataError.Local> = try {
    Result.Success(block())
} catch (_: SQLiteFullException) {
    Result.Error(DataError.Local.DISK_FULL)
} catch (_: SQLException) {
    Result.Error(DataError.Local.UNKNOWN)
}
