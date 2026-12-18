package kr.warruru.move.game

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

enum class Outcome { DRIVING, ARRIVED, SPILLED, TIMEOUT }

data class Ride(
    val course: Course,
    val ticks: Int = 0,
    val meters: Double = 0.0,
    val speed: Double = 0.0,
    val pitch: Double = 0.0,
    val lean: Double = 0.0,
    val leanRate: Double = 0.0,
    val tension: Double = 0.0,
    val overload: Int = 0,
    val cargo: Int = 6,
    val dropTick: Int = -1000,
    val outcome: Outcome = Outcome.DRIVING
) {
    val seconds get() = ticks.toDouble() / Delivery.HZ
    val timeLeft get() = max(0.0, course.limit - seconds)
    val remaining get() = max(0.0, course.length - meters)
    val remainingMeters get() = ceil(remaining).toInt()
    val dropAge get() = (ticks - dropTick).toDouble() / Delivery.HZ
    val kmh get() = (speed * 3.6).roundToInt()
    val stars get() = when {
        outcome != Outcome.ARRIVED -> 0
        cargo == 6 && seconds <= course.par -> 3
        cargo >= 5 -> 2
        else -> 1
    }
    val score get() = if (outcome != Outcome.ARRIVED) 0 else
        cargo * 1000 + (timeLeft * 10).roundToInt()
}

/**
 * 외부 시간이나 안드로이드 객체에 의존하지 않는 한 스텝.
 * 밧줄은 하나의 감쇠 스프링으로 근사한다. 짐은 위에서부터 분리된다.
 */
object Delivery {
    const val HZ = 120
    const val GRACE_TICKS = 36
    const val MIN_CARGO = 3
    private const val DT = 1.0 / HZ

    fun step(r: Ride, pressed: Boolean): Ride {
        if (r.outcome != Outcome.DRIVING) return r
        val tick = r.ticks + 1
        val drive = if (pressed) 5.4 else -5.0
        val force = drive - 0.16 * r.speed + 5.8 * sin(r.pitch)
        val speed = (r.speed + force * DT).coerceIn(0.0, 14.0)
        val acceleration = (speed - r.speed) / DT
        val x = min(r.course.length, r.meters + (r.speed + speed) * DT / 2.0)
        val pitch = r.course.pitch(x)
        val pitchRate = (pitch - r.pitch) / DT

        val target = -acceleration * 0.014 + pitch * 0.40 - pitchRate * 0.11
        val spring = (target - r.lean) * 61.0 - r.leanRate * 8.0
        val leanRate = r.leanRate + spring * DT
        val lean = (r.lean + leanRate * DT).coerceIn(-0.60, 0.60)

        val shock = abs(pitchRate) * speed
        val stress = abs(lean) * 1.70 + abs(leanRate) * 0.088 + shock * 0.056
        // 36 km/h를 넘으면 고속 주행의 추가 하중이 초과 속도의 제곱에 비례한다.
        val excess = max(0.0, speed - 10.0)
        val load = (0.76 + 0.04 * r.cargo) * stress + 0.032 * excess * excess
        val tension = (r.tension + (load - r.tension) * 12.0 * DT).coerceIn(0.0, 1.5)
        val over = if (tension >= 1.0 && tick - r.dropTick > HZ) r.overload + 1 else 0
        val fell = over >= GRACE_TICKS
        val cargo = r.cargo - if (fell) 1 else 0
        val outcome = when {
            cargo < MIN_CARGO -> Outcome.SPILLED
            x >= r.course.length -> Outcome.ARRIVED
            tick >= r.course.limit * HZ -> Outcome.TIMEOUT
            else -> Outcome.DRIVING
        }
        return Ride(r.course, tick, x, speed, pitch,
            if (fell) lean * 0.62 else lean, if (fell) -leanRate * 0.22 else leanRate,
            if (fell) 0.35 else tension, if (fell) 0 else over,
            cargo, if (fell) tick else r.dropTick, outcome)
    }
}

/** 나노초에 Hz를 곱해 1초를 정확히 120개로 나눈다. 잔여분은 다음 프레임으로 넘긴다. */
class TickClock {
    private var previous: Long? = null
    private var scaledNanos = 0L

    fun advance(nowNanos: Long): Int {
        val prior = previous
        previous = nowNanos
        if (prior == null) return 0
        scaledNanos += (nowNanos - prior).coerceIn(0, 100_000_000L) * Delivery.HZ
        val steps = scaledNanos / 1_000_000_000L
        scaledNanos %= 1_000_000_000L
        return steps.toInt()
    }
}
