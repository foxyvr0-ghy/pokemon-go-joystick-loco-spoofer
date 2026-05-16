package com.example.locationspoofer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

class JoystickView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY }
    private val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.CYAN }

    private var knobX = 0f
    private var knobY = 0f

    fun currentVector(): Pair<Double, Double> {
        val r = min(width, height) * 0.35f
        if (r <= 0f) return 0.0 to 0.0
        return (knobX / r).toDouble() to (-knobY / r).toDouble()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val baseR = min(width, height) * 0.35f
        val knobR = min(width, height) * 0.12f

        canvas.drawCircle(cx, cy, baseR, basePaint)
        canvas.drawCircle(cx + knobX, cy + knobY, knobR, knobPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val cx = width / 2f
        val cy = height / 2f
        val baseR = min(width, height) * 0.35f

        when (event.action) {
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                knobX = 0f
                knobY = 0f
            }
            else -> {
                val dx = event.x - cx
                val dy = event.y - cy
                val dist = hypot(dx, dy)
                if (dist <= baseR) {
                    knobX = dx
                    knobY = dy
                } else {
                    val angle = atan2(dy, dx)
                    knobX = cos(angle) * baseR
                    knobY = sin(angle) * baseR
                }
            }
        }
        invalidate()
        return true
    }
}
