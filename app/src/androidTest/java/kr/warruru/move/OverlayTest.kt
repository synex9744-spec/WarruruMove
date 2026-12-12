package kr.warruru.move

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OverlayTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    // 시맨틱 클릭은 터치 전달 문제를 건너뛸 수 있어 실제 손가락 입력 경로를 쓴다.
    private fun touch(tag: String) {
        ui.onNodeWithTag(tag).assertIsDisplayed().performTouchInput { click() }
        ui.waitForIdle()
    }

    @Test fun helpCanBeDismissedByTouch() {
        touch("HELP")
        ui.onNodeWithTag("start").assertDoesNotExist()
        touch("closeHelp")
        ui.onNodeWithTag("closeHelp").assertDoesNotExist()
        ui.onNodeWithTag("start").assertIsDisplayed()
    }

    @Test fun pauseCanReturnToTheReadyScreen() {
        touch("start")
        touch("PAUSE")
        ui.onNodeWithTag("pedal").assertDoesNotExist()
        touch("resume")
        ui.onNodeWithTag("resume").assertDoesNotExist()
        ui.onNodeWithTag("pedal").assertIsDisplayed()
    }
}
