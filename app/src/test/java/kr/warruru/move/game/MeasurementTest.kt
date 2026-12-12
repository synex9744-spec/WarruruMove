package kr.warruru.move.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/** 결과를 미리 강제하지 않고, 실험 브랜치와 main의 동일한 입력을 기록한다. */
class MeasurementTest {
    @Test fun fourSecondsOfFrames() {
        for (fps in listOf(30, 60, 90, 120)) {
            val clock = TickClock()
            var ride = Ride(Course.SUNSET)
            for (frame in 0..4 * fps) {
                val nanos = 1_000_000_000L * frame / fps
                repeat(clock.advance(nanos)) { ride = Delivery.step(ride, true) }
            }
            println("FRAME fps=$fps intervals=${4 * fps} ticks=${ride.ticks} " +
                "mm=${(ride.meters * 1000).toInt()} cargo=${ride.cargo}")
            assertTrue(ride.ticks > 0)
        }
    }

    @Test fun sameRoadDifferentGrace() {
        for (route in Course.entries) {
            for (cap in listOf(7.2, 8.2, 9.5, 11.5, 15.0)) {
                var r = Ride(route)
                var gas = true
                var first = -1
                var peak = 0.0
                while (r.outcome == Outcome.DRIVING && r.ticks < route.limit * Delivery.HZ) {
                    if (r.speed >= cap) gas = false
                    if (r.speed <= cap - 1.75) gas = true
                    r = Delivery.step(r, gas)
                    peak = maxOf(peak, r.tension)
                    if (r.cargo < 6 && first == -1) first = (r.meters * 1000).toInt()
                }
                println(String.format(Locale.US,
                    "GRACE n=%d route=%s cap=%.1f ticks=%d firstMm=%d cargo=%d %s peak=%.3f",
                    Delivery.GRACE_TICKS, route.name, cap, r.ticks, first, r.cargo, r.outcome, peak))
                assertTrue(r.outcome != Outcome.DRIVING)
            }
        }
    }

    @Test fun liftingOffDoesNotResetTension() {
        var r = Ride(Course.SUNSET)
        while (r.ticks < 4 * Delivery.HZ && r.tension < 1.0) r = Delivery.step(r, true)
        val before = r
        r = Delivery.step(r, false)
        println(String.format(Locale.US,
            "RELEASE tick=%d tension=%.4f->%.4f over=%d->%d",
            before.ticks, before.tension, r.tension, before.overload, r.overload))
        assertEquals(before.ticks + 1, r.ticks)
        assertTrue(r.tension > 0.0)
    }
}
