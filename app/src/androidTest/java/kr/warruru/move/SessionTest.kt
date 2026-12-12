package kr.warruru.move

import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import kr.warruru.move.game.Ride
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionTest {
    private fun ActivityScenario<MainActivity>.game(check: (MovingGame) -> Unit) {
        onActivity { check(ViewModelProvider(it)[MovingGame::class.java]) }
    }

    private fun ActivityScenario<MainActivity>.awaitTicks(minimum: Int) {
        val deadline = SystemClock.uptimeMillis() + 5000
        var tick = 0
        do {
            SystemClock.sleep(40)
            game { tick = it.ride.ticks }
        } while (tick < minimum && SystemClock.uptimeMillis() < deadline)
        assertTrue("tick=$tick, expected >= $minimum", tick >= minimum)
    }

    @Test fun backgroundFreezesTheExactRideAndResumeRejectsOldLoop() {
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            screen.game { it.prepare(); it.pedal(true) }
            screen.awaitTicks(18)
            screen.moveToState(Lifecycle.State.CREATED)
            lateinit var parked: Ride
            var firstId = 0
            screen.game {
                assertEquals(Page.PAUSE, it.page)
                assertFalse(it.pressed)
                parked = it.ride
                firstId = it.serial
            }
            SystemClock.sleep(360)
            screen.moveToState(Lifecycle.State.RESUMED)
            screen.game {
                assertEquals(Page.PAUSE, it.page)
                assertEquals(parked, it.ride)
                it.resume()
                assertEquals(firstId + 1, it.serial)
                it.advance(firstId, 12)
                assertEquals(parked, it.ride)
            }
            screen.awaitTicks(parked.ticks + 8)
            screen.game {
                it.back()
                assertEquals(Page.PAUSE, it.page)
                assertFalse(it.pressed)
            }
        }
    }

    @Test fun recreationKeepsRideButDoesNotRestartCountdown() {
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            screen.game { it.prepare(); it.pedal(true) }
            screen.awaitTicks(12)
            lateinit var before: Ride
            screen.game { it.pause("test"); before = it.ride }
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
            }
        }
    }
}
