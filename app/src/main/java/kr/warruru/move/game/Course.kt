package kr.warruru.move.game

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos

/** 코스와 화면이 함께 사용하는 미터 단위의 높이 함수. */
data class Hill(val center: Double, val radius: Double, val height: Double) {
    fun at(x: Double): Double {
        val u = (x - center) / radius
        return if (abs(u) >= 1.0) 0.0 else height * (1.0 + cos(PI * u)) / 2.0
    }
}

enum class Course(
    val title: String, val level: String, val length: Double, val limit: Int,
    val par: Int, val hills: List<Hill>
) {
    ALLEY("햇살 골목", "쉬움", 270.0, 42, 32, listOf(
        Hill(23.0, 12.0, 1.7), Hill(48.0, 10.5, 2.55),
        Hill(71.0, 11.0, -1.3), Hill(96.0, 10.0, 2.55),
        Hill(123.0, 11.5, -1.9), Hill(149.0, 10.0, 2.8),
        Hill(175.0, 11.0, 2.4), Hill(201.0, 10.0, -2.2),
        Hill(225.0, 10.5, 2.7), Hill(249.0, 10.0, 2.6)
    )),
    SUNSET("노을 언덕", "보통", 246.0, 40, 32, listOf(
        Hill(22.0, 11.0, 2.1), Hill(43.0, 9.0, 2.9),
        Hill(64.0, 9.0, -2.4), Hill(83.0, 9.0, 3.2),
        Hill(108.0, 12.0, 2.4), Hill(130.0, 9.0, 3.1), Hill(148.0, 8.0, -1.7),
        Hill(169.0, 9.5, 3.1), Hill(189.0, 8.5, -2.4),
        Hill(208.0, 9.0, 3.3), Hill(228.0, 8.0, 2.7)
    )),
    NIGHT("달빛 고갯길", "도전", 222.0, 39, 32, listOf(
        Hill(18.0, 9.0, 2.3), Hill(35.0, 8.0, 3.1),
        Hill(52.0, 8.5, -2.6), Hill(72.0, 10.5, 3.8),
        Hill(93.0, 9.0, 3.5), Hill(111.0, 8.0, -2.4),
        Hill(127.0, 8.0, 3.2), Hill(146.0, 9.5, 3.4),
        Hill(166.0, 8.0, -2.7), Hill(187.0, 9.0, 3.6), Hill(205.0, 8.0, -2.8)
    ));

    fun height(x: Double): Double {
        var total = 0.0
        for (h in hills) total += h.at(x)
        return total
    }

    /** 화면 좌표에서 오르막은 음의 회전각이다. */
    fun pitch(x: Double): Double =
        atan((height(x - HALF_AXLE) - height(x + HALF_AXLE)) / (2 * HALF_AXLE))

    companion object { const val HALF_AXLE = 2.1 }
}
