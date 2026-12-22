package kr.co.mky.smartsteps.core.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kr.co.mky.smartsteps.core.domain.DataError
import org.junit.jupiter.api.Test
import org.w3c.dom.Element

class DataErrorTextTest {

    @Test
    fun `저장 공간 부족은 공간을 비우라는 문구가 된다`() {
        assertThat(DataError.Local.DISK_FULL.toUiText())
            .isEqualTo(UiText.StringResource(R.string.error_disk_full))
        assertThat(koreanText("error_disk_full"))
            .isEqualTo("저장 공간이 부족해요. 공간을 비운 뒤 다시 시도해 주세요.")
    }

    @Test
    fun `알 수 없는 오류는 잠시 후 다시 시도하라는 문구가 된다`() {
        assertThat(DataError.Local.UNKNOWN.toUiText())
            .isEqualTo(UiText.StringResource(R.string.error_unknown))
        assertThat(koreanText("error_unknown"))
            .isEqualTo("문제가 생겼어요. 잠시 후 다시 시도해 주세요.")
    }

    @Test
    fun `인자의 내용이 같으면 같은 문구로 비교된다`() {
        assertThat(UiText.StringResource(id = 1, args = listOf("가", 2)))
            .isEqualTo(UiText.StringResource(id = 1, args = listOf("가", 2)))
    }

    /** JVM에서는 리소스 ID를 문자열로 바꿀 수 없어 리소스 파일에서 읽는다. */
    private fun koreanText(name: String): String {
        val strings = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/values/strings.xml"))
            .getElementsByTagName("string")
        return (0 until strings.length).map { strings.item(it) as Element }
            .single { it.getAttribute("name") == name }
            .textContent
    }
}
