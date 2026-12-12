package kr.warruru.move.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import kr.warruru.move.game.Course
import kr.warruru.move.game.Ride
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private data class Palette(val sky: IntArray, val peaks: IntArray, val houses: IntArray,
    val light: Int, val earth: Int, val rocks: Int)

private val morning = Palette(intArrayOf(0x76C5EF, 0xBEE8EB, 0xFFF2C8, 0xFFD497),
    intArrayOf(0x94CFC0, 0x6BB5A2, 0x34887E), intArrayOf(0x669895, 0x386478),
    0xFFF8D1, 0x99533D, 0x6D3E39)
private val sunset = Palette(intArrayOf(0xFFBD59, 0xFFDE9D, 0xFFF1B4, 0xFEAA80),
    intArrayOf(0xF0AA82, 0xCA8580, 0x9E687E), intArrayOf(0xBB7780, 0x805473),
    0xFFF6CB, 0x994E4C, 0x67384C)
private val midnight = Palette(intArrayOf(0x181D48, 0x374278, 0x8462A4, 0xDD8688),
    intArrayOf(0x6D5986, 0x514B73, 0x33386B), intArrayOf(0x333969, 0x232543),
    0xFFF1B6, 0x482F53, 0x362848)

private fun wrap(value: Float, length: Float) = ((value % length) + length) % length

private fun Ink.backdrop(w: Float, h: Float, meters: Float, p: Palette, home: Boolean) {
    gradient(w, h, p.sky, floatArrayOf(0f, .31f, .62f, 1f))
    if (p == midnight) {
        repeat(75) { i ->
            val x = wrap(i * 293.7f - meters * .36f, w)
            val y = wrap(i * 261.15f, h * .54f)
            dot(x, y, .6f + i % 3 * .21f, 0xFFEFD2, 160)
            if (i % 9 == 0) line(x, y - 2.2f, x, y + 2.2f, 0xFFF7D8, .68f)
        }
    }
    val sunX = w * .81f
    val sunY = h * (if (home) .32f else .42f)
    val radius = min(61f, h * .123f)
    dot(sunX, sunY, radius * 1.19f, p.light, 27)
    dot(sunX, sunY, radius * 1.08f, p.light, 36)
    dot(sunX, sunY, radius, p.light)
    if (p == midnight) {
        dot(sunX - 22f, sunY - 16f, 9f, 0xF0CF96, 127)
        dot(sunX + 8f, sunY - 29f, 5f, 0xF0CF96, 145)
        dot(sunX - 6f, sunY + 23f, 12f, 0xF0CF96, 135)
    } else {
        for (j in 0..5) oval(sunX - 4f + j * 8f, sunY + j * 7f, radius * .91f, 1.2f, p.sky[1], 190)
    }
    repeat((w / 90).toInt() + 2) { i ->
        val x = wrap(i * 131.4f - meters * 1.05f, w + 162f) - 72f
        val y = h * (.28f + wrap(i * .177f, .27f))
        val color = if (p == midnight) 0x8C83BB else 0xFFF9E2
        val alpha = if (p == midnight) 120 else 191
        group(x, y, .56f + (i % 4) * .15f) {
            oval(0f, 0f, 58f, 5f, color, alpha)
            oval(-22f, -6f, 18f, 7f, color, alpha)
            oval(3f, -9f, 24f, 16f, color, alpha)
            oval(28f, -5f, 18f, 9f, color, alpha)
        }
    }
    for (layer in 0..2) {
        shape.rewind()
        shape.moveTo(-1f, h)
        var x = -1f
        while (x < w + 17) {
            val u = x + meters * (1.45f + layer * .96f)
            val y = h * (.55f + layer * .063f) + 26f * sin(.024f * u + layer * 3.2f) +
                10f * cos(.05f * u + layer * .3f)
            shape.lineTo(x, y)
            x += 12f
        }
        shape.lineTo(w + 20, h)
        shape.close()
        canvas.drawPath(shape, style(p.peaks[layer]))
    }
    for (layer in 0..1) {
        val offset = meters * (5 + layer * 2)
        val base = (offset / 36).toInt()
        for (i in -1..(w / 36).toInt() + 1) {
            val j = base + i + 37
            val x = (i * 36 - offset % 36)
            val y = h * (.63f + .095f * layer) + (j * 79 % 51)
            block(x, y, 34f, h - y, p.houses[layer])
            polygon(p.houses[layer], x - 2f, y + 1, x + 14, y - 8 - j % 13, x + 36, y + 1)
            for (row in 0..2) for (k in 0..2) {
                if ((k + row + j) % 4 != 0) block(x + 5 + k * 9, y + 7 + row * 13, 4f, 6f,
                    if (p == midnight) 0xFFD597 else p.light, 1f, if (p == midnight) 206 else 121)
            }
        }
    }
}

private fun Ink.sign(x: Float, y: Float, hill: Boolean) {
    group(x, y) {
        block(-2f, -41f, 4f, 46f, 0x562D44)
        group(0f, -45f, angle = 45f) {
            block(-14f, -14f, 28f, 28f, 0x58354B, 2.5f)
            block(-12f, -12f, 24f, 24f, 0xFFCE4F, 2f)
        }
        val tilt = if (hill) -1f else 1f
        polygon(0x58354B, -9f, -45f - tilt * 6f, 9f, -45f + tilt * 6f, -9f * tilt, -39f)
        line(-6f, -50f - tilt * 3f, 6f, -50f + tilt * 3f, 0x58354B, 1.6f)
    }
}

private fun Ink.street(width: Float, height: Float, r: Ride, home: Boolean) {
    val course = r.course
    val m = r.meters.toFloat()
    val palette = when (course) {
        Course.ALLEY -> morning
        Course.SUNSET -> sunset
        Course.NIGHT -> midnight
    }
    backdrop(width, height, m, palette, home)
    val scale = if (home) min(height / 405f, 1.1f) else min(height / 493f, .81f)
    val carX = if (home) width * .50f else width * .355f
    val baseline = height * (if (home) .81f else .77f)
    val unit = 67f * scale / Course.HALF_AXLE.toFloat()
    val pitch = if (home) -.126f else r.pitch.toFloat()
    val halfWheelbase = Course.HALF_AXLE * cos(pitch)
    val center = (course.height(r.meters - halfWheelbase) + course.height(r.meters + halfWheelbase)) * .5
    fun road(x: Float): Float {
        if (home) return baseline - (x - carX) * .127f + maxOf(0f, x - carX - 77f).let { it * it * .0019f }
        return baseline - (course.height(r.meters + (x - carX) / unit) - center).toFloat() * unit
    }
    if (!home) {
        for (hill in course.hills) {
            val x = carX + ((hill.center - hill.radius - r.meters) * unit).toFloat()
            if (x in -22f..width + 22f) sign(x, road(x), hill.height > 0)
        }
        val end = carX + r.remaining.toFloat() * unit
        if (end < width + 48) {
            block(end - 2, road(end) - 120, 5f, 121f, 0x673348)
            for (i in 0..4) for (j in 0..2) {
                block(end + 2 + 8 * i, road(end) - 117 + 8 * j, 8f, 8f,
                    if ((i + j) % 2 == 0) 0x44213F else 0xFFFFE4)
            }
            dot(end + .5f, road(end) - 121, 4f, 0xFFCB62)
        }
    } else sign(width * .89f, road(width * .89f), false)
    for (i in 0..(width / 40).toInt() + 1) {
        val x = i * 40 - wrap(m * unit, 40f)
        val y = road(x)
        block(x - 2, y - 17, 4f, 19f, 0x59394F)
        block(x - 2, y - 17, 4f, 6f, 0xFFCF70)
    }
    val samples = FloatArray((width / 4f).toInt() + 4) { road(it * 4f - 4f) }
    fun band(dy: Float, color: Int) {
        shape.rewind()
        shape.moveTo(-4f, height + 4)
        for (i in samples.indices) shape.lineTo(4f * i - 4, samples[i] + dy)
        shape.lineTo(width + 4, height + 4)
        shape.close()
        canvas.drawPath(shape, style(color))
    }
    band(-1f, 0xFFCE8C)
    band(2.5f, 0x3B3147)
    band(21f, 0xBC6853)
    band(29f, palette.earth)
    for (i in 0..(width / 26).toInt() + 1) {
        val x = 26f * i - wrap(m * unit, 26f)
        line(x, road(x) + 11, x + 11, road(x + 11) + 11, 0xFFDA90, 2f)
    }
    for (i in 0..68) {
        val x = wrap(87.3f * i - m * unit, width + 32) - 16
        oval(x, road(x) + 37f + (i * 33 % 93), 2.2f + i % 12, 1f + i % 3, palette.rocks, 133)
    }
    if (r.speed > .4 || home) {
        for (i in 0..5) {
            val a = wrap(i * .174f + m * .215f, 1f)
            val x = carX - (78f + 46f * a) * scale
            dot(x, road(x) - 7f - a * (14f + i % 3 * 5), (4f + a * 9) * scale,
                0xFFE0AB, (198f * (1 - a)).toInt())
        }
    }
    val lean = if (home) -6f else (r.lean * 180.0 / PI).toFloat()
    val deg = (pitch * 180.0 / PI).toFloat()
    val shock = (1f - (r.dropAge * 4f).toFloat()).coerceAtLeast(0f)
    group(carX, baseline - 23f * scale * cos(pitch) + 2f * sin(r.ticks * .76f) * shock, scale, deg) {
        truck(r.cargo, lean, m * 107.5f, r.tension.toFloat(), r.dropAge.toFloat(), r.seconds.toFloat())
    }
}

@Composable
internal fun Street(modifier: Modifier, home: Boolean, ride: () -> Ride) {
    Canvas(modifier) {
        val scale = min(size.width / 360f, size.height / 412f)
        if (scale <= 0f) return@Canvas
        val ink = Ink(drawContext.canvas.nativeCanvas)
        ink.group(scale = scale) {
            canvas.clipRect(0f, 0f, size.width / scale, size.height / scale)
            street(size.width / scale, size.height / scale, ride(), home)
        }
    }
}
