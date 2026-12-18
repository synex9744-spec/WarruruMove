package kr.warruru.move.game

import org.junit.Assert.*
import org.junit.Test
import java.util.Locale

class DeliveryTest {
    @Test fun remainingDistanceDoesNotSayZeroBeforeArrival() {
        assertEquals(234, Ride(Course.SUNSET, meters = 12.544).remainingMeters)
        assertEquals(1, Ride(Course.ALLEY, meters = Course.ALLEY.length - 0.01).remainingMeters)
        assertEquals(0, Ride(Course.ALLEY, meters = Course.ALLEY.length).remainingMeters)
    }

    private fun drive(c: Course, cap: Double): Ride {
        var r = Ride(c)
        var gas = true
        var peak = 0.0
        val losses = mutableListOf<Int>()
        while (r.outcome == Outcome.DRIVING) {
            if (r.speed >= cap) gas = false
            if (r.speed <= cap - 1.75) gas = true
            val prev = r
            r = Delivery.step(r, gas)
            peak = maxOf(peak, r.tension)
            if (prev.cargo != r.cargo) losses += r.meters.toInt()
            assertTrue(r.meters >= prev.meters)
            assertTrue(r.speed in 0.0..14.0 && r.tension in 0.0..1.5)
            assertTrue(r.ticks <= c.limit * Delivery.HZ)
        }
        println(String.format(Locale.US,
            "RUN %s cap=%.1f time=%.2f position=%.2f result=%s cargo=%d stars=%d peak=%.3f spills=%s",
            c.name, cap, r.seconds, r.meters, r.outcome, r.cargo, r.stars, peak, losses))
        return r
    }

    @Test fun eachRoadCanBeFinishedIntact() {
        for (c in Course.entries) {
            val rides = listOf(6.4, 7.2, 8.2, 8.5, 8.8, 9.0, 9.5, 10.0, 10.5, 11.5, 12.5, 13.5, 15.0).map { drive(c, it) }
            assertTrue(c.name, rides.any { it.outcome == Outcome.ARRIVED && it.cargo == 6 })
        }
    }

    @Test fun holdingPedalLosesFourItemsOnEveryRoad() {
        for (course in Course.entries) {
            val end = drive(course, 15.0)
            assertEquals(Outcome.SPILLED, end.outcome)
            assertEquals(2, end.cargo)
            assertTrue(end.meters < course.length)
        }
    }

    @Test fun speedPenaltyIncreasesOnLevelGround() {
        val tensions = listOf(10.0, 11.0, 12.0, 14.0).map { speed ->
            Delivery.step(Ride(Course.ALLEY, speed = speed), false).tension
        }
        assertTrue(tensions.zipWithNext().all { (a, b) -> a < b })
    }

    @Test fun noAccelerationLeadsToTimeoutAndTerminalStateIsFrozen() {
        val c = Course.ALLEY
        var r = Ride(c)
        repeat(c.limit * Delivery.HZ) { r = Delivery.step(r, false) }
        assertEquals(Outcome.TIMEOUT, r.outcome)
        assertEquals(0.0, r.meters, 0.0)
        assertSame(r, Delivery.step(r, true))
    }

    @Test fun aSecondHasTheSameTicksAcrossRefreshRates() {
        for (fps in listOf(30, 60, 90, 120, 144)) {
            val clock = TickClock()
            val ticks = (0..fps).sumOf { clock.advance(1_000_000_000L * it / fps) }
            assertEquals(Delivery.HZ, ticks)
        }
    }

    @Test fun theClockLimitsOneBadFrameAndStartsFresh() {
        val clock = TickClock()
        assertEquals(0, clock.advance(30L))
        assertEquals(12, clock.advance(8_000_000_030L))
        assertEquals(0, TickClock().advance(90_000_000_010L))
    }
}
