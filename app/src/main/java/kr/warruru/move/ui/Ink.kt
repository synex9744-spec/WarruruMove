package kr.warruru.move.ui

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface

/** Compose Canvas 안에서 재사용하는 그림 도구. 색은 RRGGBB 정수로 쓴다. */
internal class Ink(val canvas: Canvas) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val shape = Path()

    fun style(color: Int, weight: Float = 0f, opacity: Int = 255): Paint = paint.apply {
        shader = null
        this.color = color or (255 shl 24)
        alpha = opacity
        style = if (weight == 0f) Paint.Style.FILL else Paint.Style.STROKE
        strokeWidth = weight
    }

    inline fun group(x: Float = 0f, y: Float = 0f, scale: Float = 1f, angle: Float = 0f, block: Ink.() -> Unit) {
        val count = canvas.save()
        canvas.translate(x, y)
        if (angle != 0f) canvas.rotate(angle)
        if (scale != 1f) canvas.scale(scale, scale)
        block()
        canvas.restoreToCount(count)
    }

    fun gradient(w: Float, h: Float, colors: IntArray, stops: FloatArray) {
        val brush = style(0)
        brush.shader = LinearGradient(0f, 0f, 0f, h,
            IntArray(colors.size) { colors[it] or (255 shl 24) }, stops, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, brush)
    }

    fun block(x: Float, y: Float, w: Float, h: Float, color: Int, r: Float = 0f, a: Int = 255) {
        canvas.drawRoundRect(x, y, x + w, y + h, r, r, style(color, opacity = a))
    }

    fun oval(x: Float, y: Float, rx: Float, ry: Float, color: Int, a: Int = 255) {
        canvas.drawOval(x - rx, y - ry, x + rx, y + ry, style(color, opacity = a))
    }

    fun dot(x: Float, y: Float, r: Float, color: Int, a: Int = 255) =
        canvas.drawCircle(x, y, r, style(color, opacity = a))

    fun line(x: Float, y: Float, x1: Float, y1: Float, color: Int, weight: Float, a: Int = 255) =
        canvas.drawLine(x, y, x1, y1, style(color, weight, a))

    fun polygon(color: Int, vararg points: Float) {
        shape.rewind()
        shape.moveTo(points[0], points[1])
        for (i in 2 until points.size step 2) shape.lineTo(points[i], points[i + 1])
        shape.close()
        canvas.drawPath(shape, style(color))
    }

    fun curve(color: Int, weight: Float, x: Float, y: Float, a: Float, b: Float, d: Float, e: Float, endX: Float, endY: Float) {
        shape.rewind()
        shape.moveTo(x, y)
        shape.cubicTo(a, b, d, e, endX, endY)
        canvas.drawPath(shape, style(color, weight))
    }

    fun letters(t: String, x: Float, y: Float, size: Float, color: Int, stroke: Float = 0f) {
        val p = style(color, stroke)
        p.textSize = size
        p.typeface = heavy
        p.textAlign = Paint.Align.CENTER
        canvas.drawText(t, x, y, p)
    }

    companion object { private val heavy = Typeface.create("sans-serif-black", Typeface.BOLD) }
}
