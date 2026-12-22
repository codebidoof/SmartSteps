package kr.co.mky.smartsteps.core.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import org.junit.Rule
import org.junit.Test

class ObserveAsEventsTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val viewModel = SaveViewModel()
    private val received = mutableListOf<String>()

    @Test
    fun eventsWhileVisible_areDeliveredOnceInOrder() {
        observeEvents()

        save("첫째")
        save("둘째")
        composeTestRule.waitForIdle()

        assertThat(received).containsExactly("첫째", "둘째")
    }

    @Test
    fun eventInBackground_isDeliveredOnceAfterReturning() {
        observeEvents()

        composeTestRule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        save("백그라운드")
        assertThat(received).isEmpty()

        composeTestRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        composeTestRule.waitForIdle()
        assertThat(received).containsExactly("백그라운드")

        composeTestRule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        composeTestRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        composeTestRule.waitForIdle()
        assertThat(received).containsExactly("백그라운드")
    }

    private fun observeEvents() {
        composeTestRule.setContent {
            ObserveAsEvents(viewModel.events) { received += it }
        }
        composeTestRule.waitForIdle()
    }

    /** 메인 스레드에서 보내고, 전달될 이벤트라면 전달이 끝날 때까지 기다린다. */
    private fun save(label: String) {
        composeTestRule.runOnUiThread { viewModel.onAction(label) }
    }

    private class SaveViewModel : BaseViewModel<Unit, String, String>(Unit) {
        override fun onAction(action: String) = sendEvent(action)
    }
}
