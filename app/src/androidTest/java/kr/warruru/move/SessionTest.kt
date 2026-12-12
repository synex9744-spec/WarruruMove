package kr.warruru.move

import android.content.Intent
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kr.warruru.move.game.Ride
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionTest {
    private val device = InstrumentationRegistry.getInstrumentation()

    private fun ActivityScenario<MainActivity>.game(check: (MovingGame) -> Unit) {
        onActivity { check(ViewModelProvider(it)[MovingGame::class.java]) }
    }

    // 주행 중에는 화면이 쉬는 시점까지 기다리면 이미 결승선에 도착할 수 있다.
    private fun awaitMain(label: String, condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + 5000
        var done = false
        do {
            SystemClock.sleep(40)
            device.runOnMainSync { done = condition() }
        } while (!done && SystemClock.uptimeMillis() < deadline)
        assertTrue(label, done)
    }

    @Test fun backgroundFreezesTheExactRideAndResumeRejectsOldLoop() {
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            lateinit var activity: MainActivity
            lateinit var game: MovingGame
            screen.onActivity { activity = it; game = ViewModelProvider(it)[MovingGame::class.java] }
            device.runOnMainSync { game.prepare(); game.pedal(true) }
            awaitMain("first frames") { game.ride.ticks >= 18 }
            // 새 화면이 전면에 오면 기존 Activity가 onPause를 실제로 거친다.
            val monitor = device.addMonitor(MainActivity::class.java.name, null, false)
            device.runOnMainSync { activity.startActivity(Intent(activity, MainActivity::class.java)) }
            val cover = checkNotNull(device.waitForMonitorWithTimeout(monitor, 5000))
            try {
                awaitMain("background") { game.page == Page.PAUSE }
                lateinit var parked: Ride
                var firstId = 0
                device.runOnMainSync {
                    assertFalse(game.pressed)
                    parked = game.ride
                    firstId = game.serial
                }
                SystemClock.sleep(360)
                device.runOnMainSync { cover.finish() }
                awaitMain("foreground") { activity.lifecycle.currentState == Lifecycle.State.RESUMED }
                device.runOnMainSync {
                    assertEquals(Page.PAUSE, game.page)
                    assertEquals(parked, game.ride)
                    game.resume()
                    assertEquals(firstId + 1, game.serial)
                    game.advance(firstId, 12)
                    assertEquals(parked, game.ride)
                }
                awaitMain("new frames") { game.ride.ticks >= parked.ticks + 8 }
                device.runOnMainSync {
                    game.back()
                    assertEquals(Page.PAUSE, game.page)
                    assertFalse(game.pressed)
                }
            } finally {
                device.runOnMainSync { if (!cover.isFinishing) cover.finish() }
            }
        }
    }

    @Test fun recreationKeepsRideButDoesNotRestartCountdown() {
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            lateinit var game: MovingGame
            screen.game { game = it }
            device.runOnMainSync { game.prepare(); game.pedal(true) }
            awaitMain("first frames") { game.ride.ticks >= 12 }
            lateinit var before: Ride
            device.runOnMainSync { game.pause("test"); before = game.ride }
            screen.recreate()
            screen.game {
                assertEquals(before, it.ride)
                assertEquals(Page.PAUSE, it.page)
                assertFalse(it.pressed)
                it.prepare()
                assertEquals(0, it.ride.ticks)
                assertEquals(6, it.ride.cargo)
                it.back()
                it.back()
                assertEquals(Page.READY, it.page)
                assertEquals(0, it.ride.ticks)
            }
        }
    }

    @Test fun accessibilityPulseStopsButARealHoldCanTakeOver() {
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            screen.game {
                it.prepare()
                it.tapPedal()
                it.advance(it.serial, 60)
                assertFalse(it.pressed)
                it.tapPedal()
                it.advance(it.serial, 12)
                it.pedal(true)
                it.advance(it.serial, 60)
                assertTrue(it.pressed)
                it.pedal(false)
                assertFalse(it.pressed)
                it.pause("test")
                assertEquals(Page.PAUSE, it.page)
            }
        }
    }
}
