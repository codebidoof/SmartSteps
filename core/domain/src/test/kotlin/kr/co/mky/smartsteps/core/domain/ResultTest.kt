package kr.co.mky.smartsteps.core.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isSameInstanceAs
import org.junit.jupiter.api.Test

class ResultTest {

    private val success: Result<Int, DataError.Local> = Result.Success(6_000)
    private val failure: Result<Int, DataError.Local> = Result.Error(DataError.Local.DISK_FULL)

    @Test
    fun `map은 성공한 값만 바꾼다`() {
        assertThat(success.map { "${it}걸음" }).isEqualTo(Result.Success("6000걸음"))
    }

    @Test
    fun `map은 실패를 그대로 두고 변환을 실행하지 않는다`() {
        val calls = mutableListOf<Int>()

        val result = failure.map { calls += it }

        assertThat(result).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
        assertThat(calls).isEmpty()
    }

    @Test
    fun `성공이면 onSuccess만 한 번 실행하고 자신을 돌려준다`() {
        val calls = mutableListOf<Any>()

        val result = success.onSuccess { calls += it }.onFailure { calls += it }

        assertThat(calls).containsExactly(6_000)
        assertThat(result).isSameInstanceAs(success)
    }

    @Test
    fun `실패면 onFailure만 한 번 실행하고 자신을 돌려준다`() {
        val calls = mutableListOf<Any>()

        val result = failure.onSuccess { calls += it }.onFailure { calls += it }

        assertThat(calls).containsExactly(DataError.Local.DISK_FULL)
        assertThat(result).isSameInstanceAs(failure)
    }

    @Test
    fun `asEmptyResult는 값을 버리고 오류는 유지한다`() {
        assertThat(success.asEmptyResult()).isEqualTo(Result.Success(Unit))
        assertThat(failure.asEmptyResult()).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
    }
}
