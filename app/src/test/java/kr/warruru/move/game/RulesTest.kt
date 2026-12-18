package kr.warruru.move.game

import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    @Test fun lastTickArrivalWinsAndLateArrivalCannotChangeTheResult() {
        val c = Course.ALLEY
        val r = Ride(c, ticks = c.limit * Delivery.HZ - 1, meters = c.length - .01, speed = 4.0)
        val finish = Delivery.step(r, true)
        assertEquals(Outcome.ARRIVED, finish.outcome)
        assertEquals(6000, finish.score)
        assertSame(finish, Delivery.step(finish, false))
        val early = Delivery.step(r.copy(meters = c.length - .2), true)
        assertEquals(Outcome.TIMEOUT, early.outcome)
        assertSame(early, Delivery.step(early, true))
    }

    @Test fun droppingBelowThreeOverridesArrival() {
        val r = Ride(Course.ALLEY, meters = Course.ALLEY.length - .01, speed = 5.0, cargo = 3,
            overload = Delivery.GRACE_TICKS - 1, tension = 1.4)
        val end = Delivery.step(r, true)
        assertEquals(Outcome.SPILLED, end.outcome)
        assertEquals(2, end.cargo)
        assertEquals(0, end.score)
        assertEquals(0, end.stars)
    }

    @Test fun overloadMustBeContinuousAndCannotChargeDuringDropProtection() {
        val r = Ride(Course.SUNSET, ticks = 200, tension = 1.4, overload = 34)
        val first = Delivery.step(r, false)
        assertEquals(6, first.cargo)
        assertEquals(35, first.overload)
        val reset = Delivery.step(first.copy(tension = .5), false)
        assertEquals(0, reset.overload)
        val dropped = Delivery.step(first, false)
        assertEquals(5, dropped.cargo)
        val hot = dropped.copy(ticks = dropped.dropTick + Delivery.HZ - 1, tension = 1.45)
        assertEquals(0, Delivery.step(hot, true).overload)
        assertEquals(1, Delivery.step(hot.copy(ticks = hot.ticks + 1), true).overload)
    }

    @Test fun starTargetsAreReachableOnEveryCourse() {
        for (c in Course.entries) {
            var r = Ride(c)
            val cap = when (c) {
                Course.ALLEY -> 10.5
                Course.SUNSET -> 8.8
                Course.NIGHT -> 8.2
            }
            var gas = true
            while (r.outcome == Outcome.DRIVING) {
                if (r.speed >= cap) gas = false
                if (r.speed <= cap - 1.75) gas = true
                r = Delivery.step(r, gas)
            }
            assertEquals(c.name, Outcome.ARRIVED, r.outcome)
            assertTrue(c.name, r.seconds in 28.0..32.0)
            assertEquals(c.name, 3, r.stars)
            assertEquals(2, r.copy(cargo = 5).stars)
            assertEquals(2, r.copy(ticks = c.par * Delivery.HZ + 1).stars)
            assertEquals(1, r.copy(cargo = 3).stars)
        }
    }
}
