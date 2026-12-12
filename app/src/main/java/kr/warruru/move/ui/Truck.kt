package kr.warruru.move.ui

import kotlin.math.sin

private const val OUTLINE = 0x492C3D
private const val CREAM = 0xFFF4CB

private fun Ink.sofa() {
    for (x in listOf(-33f, 27f)) block(x, 12f, 7f, 8f, 0x69333A, 1f)
    block(-40f, -23f, 80f, 38f, 0x702D40, 7f)
    for (x in listOf(-19f, 19f)) {
        block(x - 18f, -21.5f, 36f, 28f, 0xDC504E, 7f)
        block(x - 18f, -21.5f, 36f, 21f, 0xFF806B, 7f)
        for (i in -1..1 step 2) dot(x + i * 6, -12f, 1.6f, 0xB54546)
    }
    block(-40f, -3f, 80f, 18f, 0x812E43, 5f)
    block(-37f, -3f, 74f, 15f, 0xC1464C, 5f)
    block(-37f, -5f, 74f, 10f, 0xFFA281, 4f)
    for (x in listOf(-39f, 39f)) {
        block(x - 7f, -11f, 14f, 26f, 0x742F45, 6f)
        block(x - 5.5f, -10f, 11f, 23f, 0xF4715E, 5f)
    }
}

private fun Ink.carton(fragile: Boolean) {
    block(-20f, -18f, 40f, 36f, 0x754431, 2f)
    block(-18.5f, -16.5f, 37f, 33f, 0xE8A052, 1.5f)
    block(-18.5f, -16.5f, 37f, 6f, 0xFFC072)
    block(-5f, -16.5f, 10f, 12f, 0xFADA8C)
    line(-18f, -10f, 18f, -10f, 0xB0693A, 1f)
    if (fragile) {
        block(-10f, -1f, 20f, 12f, 0xD44A3E, 1.6f)
        letters("주의", 0f, 8.3f, 8f, 0xFFFFFF)
    } else {
        for (i in -1..1 step 2) {
            val x = i * 6f
            line(x, 0f, x, 9f, 0x89432C, 1.9f)
            polygon(0x89432C, x, -3f, x - 4f, 2f, x + 4f, 2f)
        }
        line(-11f, 11f, 11f, 11f, 0x89432C, 1.6f)
    }
}

private fun Ink.plant() {
    line(0f, 0f, 1f, -33f, 0x1B604E, 2f)
    for (i in -1..1 step 2) {
        group(7f * i, -20f + 3 * i, angle = i * 48f) { oval(0f, 0f, 5f, 11f, 0x107364) }
        group(8f * i, -29f + 2 * i, angle = i * 41f) { oval(0f, 0f, 4f, 10f, 0x3AA667) }
    }
    oval(0f, -36f, 5f, 11f, 0x92C94E)
    polygon(0x662B34, -13f, -13f, 13f, -13f, 9f, 6f, -9f, 6f)
    polygon(0xBF503A, -11f, -12f, 11f, -12f, 7f, 4.5f, -7f, 4.5f)
    block(-14f, -15f, 28f, 6f, 0xF97840, 1.4f)
}

private fun Ink.fridge() {
    block(-57f, -62f, 34f, 64f, 0x483947, 3f)
    block(-55f, -60f, 30f, 60f, 0xF5F4DF, 2f)
    block(-54f, -59f, 6f, 58f, 0xADC4C9)
    line(-54f, -39f, -26f, -39f, 0x756677, 1.5f)
    line(-45f, -36f, -45f, -24f, 0x517180, 2.3f)
    dot(-34f, -48f, 3.6f, 0x52AAB5)
}

private fun Ink.wheel(turn: Float) {
    dot(0f, 0f, 17f, 0x28243B)
    dot(0f, 0f, 13.8f, 0x363141)
    dot(0f, 0f, 10f, 0xD6E5E1)
    dot(0f, 0f, 7.6f, 0x8EA3AE)
    dot(0f, 0f, 4.4f, 0x484D68)
    group(angle = turn) {
        repeat(6) {
            canvas.rotate(60f)
            dot(0f, -8.4f, 1.2f, 0x55546B)
            line(0f, -11f, 0f, -14f, 0x1F2331, 2f)
        }
    }
}

private fun Ink.cat(worried: Boolean) {
    polygon(0xDD8148, -9f, -1f, -8f, -10f, 0f, -6f, 8f, -10f, 9f, -1f)
    polygon(CREAM, -8f, 0f, -7f, -8f, 0f, -4f, 7f, -8f, 8f, 0f)
    oval(0f, 0f, 9f, 7.3f, CREAM)
    for (x in listOf(-2f, 5f)) {
        if (worried) line(x - 1.1f, -1.8f, x + 1f, 0f, OUTLINE, 1.6f)
        else oval(x, -.8f, 1.1f, 1.6f, OUTLINE)
    }
    dot(1.8f, 1f, 1f, 0xD16A52)
    if (worried) dot(1.8f, 4f, 1.8f, OUTLINE)
    else curve(OUTLINE, .8f, 0f, 3f, 1f, 4f, 3f, 4f, 4f, 3f)
    dot(-5f, 2f, 1.3f, 0xF0B697)
}

private fun Ink.cab(worried: Boolean) {
    polygon(OUTLINE, 39f, -54f, 77f, -54f, 99f, -25f, 99f, -1f, 38f, -1f)
    polygon(0xFFB936, 42f, -51f, 76f, -51f, 96f, -24f, 96f, -2f, 42f, -2f)
    polygon(0x305377, 47f, -48f, 73f, -48f, 90f, -25f, 47f, -25f)
    polygon(0x8DD9DF, 49f, -46f, 72f, -46f, 86f, -27f, 49f, -27f)
    polygon(0xD3F0EE, 58f, -46f, 64f, -46f, 78f, -27f, 72f, -27f)
    group(61f, -34f) { cat(worried) }
    block(47f, -22f, 10f, 3f, 0x764531, 1f)
    block(91f, -18f, 7f, 10f, CREAM, 1.5f)
    line(40f, -52f, 76f, -52f, 0xBC6230, 2.3f)
    block(50f, -59f, 17f, 5f, 0xEF6650, 2f)
    block(-101f, -8f, 204f, 14f, 0x35243A, 3f)
    block(-101f, -13f, 141f, 9f, 0xEE873E, 1.5f)
    block(-101f, -13f, 141f, 3f, 0xFFC668)
    block(-100f, -5f, 10f, 6f, 0xFA6042, 1f)
    block(88f, -7f, 17f, 8f, 0xF8E9C9, 2f)
    repeat(6) { line(-87f + 17 * it, -1f, -82f + 17 * it, -1f, 0xFFCC57, 1.3f) }
}

/** 번호가 큰 물건부터 떨어지므로 아래에 있는 짐만 공중에 남는 경우가 없다. */
private fun Ink.item(i: Int, wobble: Float) {
    when (i) {
        1 -> fridge()
        2 -> group(-1f, -17f) { carton(false) }
        3 -> group(38f, -17f, .95f) { carton(true) }
        4 -> group(19f, -53f, .98f) { sofa() }
        5 -> group(-9f, -97f, 1.19f, wobble * .14f) { carton(true) }
        6 -> group(26f, -83f, 1.13f, wobble * .48f) { plant() }
    }
}

internal fun Ink.truck(cargo: Int, lean: Float, spin: Float, tension: Float, fall: Float, time: Float) {
    val worried = tension > .72f || fall < .65f
    cab(worried)
    group(-67f, 6f) { wheel(spin) }
    group(67f, 6f) { wheel(spin) }
    group(-33f, -15f, angle = lean) {
        for (i in 1..cargo) item(i, lean)
        val peak = when (cargo) { 6 -> -157f; 5 -> -151f; 4 -> -99f; else -> -72f }
        val color = if (worried) 0xFF764D else 0xFFDB79
        val wave = if (worried) sin(time * 41) * 4 else 0f
        for ((stroke, width) in listOf(0x6A392F to 3.8f, color to 1.9f)) {
            curve(stroke, width, -57f, 1f, -33f + wave, peak, 21f + wave, peak - 6, 59f, -2f)
        }
        if (worried) for (i in 0..2) {
            val m = -98f + i * 11
            line(-55f, m, -66f + wave, m - 4f, 0xFFF1A9, 3.4f)
        }
        if (cargo < 6 && fall in 0f..1f) {
            group(-fall * 222f, (fall * 480f - 238f) * fall, angle = -fall * 289f) {
                item(cargo + 1, 0f)
            }
        }
    }
}
