package kr.co.mky.smartsteps.core.database

import android.database.SQLException
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteFullException
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kr.co.mky.smartsteps.core.domain.DataError
import kr.co.mky.smartsteps.core.domain.Result
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SafeDatabaseCallTest {

    @Test
    fun `성공하면 값을 담은 성공 결과를 돌려준다`() = runTest {
        assertThat(safeDatabaseCall { 4_712 }).isEqualTo(Result.Success(4_712))
    }

    @Test
    fun `기록이 없어 null이어도 성공이다`() = runTest {
        assertThat(safeDatabaseCall<Int?> { null }).isEqualTo(Result.Success(null))
    }

    @Test
    fun `중단했다가 이어진 작업의 값도 돌려준다`() = runTest {
        val steps = CompletableDeferred<Int>()
        launch { steps.complete(4_712) }

        assertThat(safeDatabaseCall { steps.await() }).isEqualTo(Result.Success(4_712))
    }

    @Test
    fun `저장 공간이 부족하면 DISK_FULL을 돌려준다`() = runTest {
        val result = safeDatabaseCall { throw SQLiteFullException() }

        assertThat(result).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
    }

    @Test
    fun `그 밖의 데이터베이스 오류는 UNKNOWN을 돌려준다`() = runTest {
        assertThat(safeDatabaseCall { throw SQLException() })
            .isEqualTo(Result.Error(DataError.Local.UNKNOWN))
        assertThat(safeDatabaseCall { throw SQLiteConstraintException() })
            .isEqualTo(Result.Error(DataError.Local.UNKNOWN))
    }

    @Test
    fun `취소되면 결과를 만들지 않고 취소로 끝난다`() = runTest {
        val results = mutableListOf<Result<Unit, DataError.Local>>()
        val job = launch {
            results += safeDatabaseCall<Unit> { awaitCancellation() }
        }
        runCurrent()

        job.cancel()
        job.join()

        assertThat(job.isCancelled).isTrue()
        assertThat(results).isEmpty()
    }

    @Test
    fun `데이터베이스와 관계없는 예외는 그대로 던진다`() = runTest {
        val defect = IllegalStateException("코드 결함")

        assertFailure { safeDatabaseCall { throw defect } }
            .isInstanceOf<IllegalStateException>()
            .isSameInstanceAs(defect)
    }
}
