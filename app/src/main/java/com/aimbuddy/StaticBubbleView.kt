package com.aimbuddy

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import kotlin.math.min

/**
 * The floating button: a purple gradient circle with the white KERNØX K, the same mark as the
 * launcher icon and the site favicon. The letter is drawn with round caps and sits in the middle
 * of the circle, so it stays readable at 44 dp without any rim or outline.
 */
class StaticBubbleView(context: Context) : View(context) {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private val mark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.WHITE
    }

    // The K's three strokes, laid out once the view's size is known.
    private val kPath = Path()

    // A tap makes OverlayController call this, and so does an accessibility service pressing the button.
    override fun performClick(): Boolean = super.performClick()

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(cx, cy)
        if (radius <= 0f) return
        fill.shader = RadialGradient(
            cx, cy, radius,
            intArrayOf(BACKGROUND_CENTER, BACKGROUND_MID, BACKGROUND_EDGE),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        mark.strokeWidth = radius * STROKE
        kPath.reset()
        kPath.moveTo(cx - STEM_X * radius, cy - TOP_Y * radius)
        kPath.lineTo(cx - STEM_X * radius, cy + TOP_Y * radius)
        kPath.moveTo(cx - STEM_X * radius, cy + JOINT_Y * radius)
        kPath.lineTo(cx + ARM_TOP_X * radius, cy - TOP_Y * radius)
        kPath.moveTo(cx - LOWER_START_X * radius, cy + LOWER_START_Y * radius)
        kPath.lineTo(cx + ARM_BOTTOM_X * radius, cy + TOP_Y * radius)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(cx, cy)
        if (radius <= 0f) return
        canvas.drawCircle(cx, cy, radius, fill)
        canvas.drawPath(kPath, mark)
    }

    private companion object {
        // Same purple gradient and K proportions as the KERNØX launcher icon and favicon.
        val BACKGROUND_CENTER = Color.parseColor("#9F5CF5")
        val BACKGROUND_MID = Color.parseColor("#6D28D9")
        val BACKGROUND_EDGE = Color.parseColor("#2E1065")
        const val STROKE = 0.115f
        const val STEM_X = 0.14f
        const val TOP_Y = 0.25f
        const val JOINT_Y = 0.02f
        const val LOWER_START_X = 0.10f
        const val LOWER_START_Y = -0.01f
        const val ARM_TOP_X = 0.15f
        const val ARM_BOTTOM_X = 0.17f
    }
}
