package com.sandeep.componentanalyzer.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

/**
 * Custom View that draws a semi-circular risk gauge.
 */
class RiskGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var currentScore: Int = 0
    private var maxScore: Int = 100

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 40f
        color = Color.LTGRAY
        strokeCap = Paint.Cap.ROUND
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 40f
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textAlign = Paint.Align.CENTER
        textSize = 60f
        isFakeBoldText = true
    }

    private val arcBounds = RectF()

    /**
     * Updates the score and animates the gauge to the new value.
     */
    fun setScore(score: Int) {
        val targetScore = score.coerceIn(0, maxScore)
        
        // Cancel any ongoing animation
        android.animation.ValueAnimator.ofInt(currentScore, targetScore).apply {
            duration = 1000
            addUpdateListener { animator ->
                currentScore = animator.animatedValue as Int
                updateColorBasedOnScore()
                invalidate()
            }
            start()
        }
    }

    private fun updateColorBasedOnScore() {
        progressPaint.color = when {
            currentScore < 30 -> Color.parseColor("#4CAF50") // Green (Low Risk)
            currentScore < 70 -> Color.parseColor("#FFC107") // Yellow (Medium Risk)
            else -> Color.parseColor("#F44336") // Red (High Risk)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredWidth = 400
        val desiredHeight = 400

        val width = resolveSize(desiredWidth, widthMeasureSpec)
        val height = resolveSize(desiredHeight, heightMeasureSpec)

        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()

        val padding = 50f
        arcBounds.set(padding, padding, width - padding, height - padding)

        // Draw background arc (270 degrees starting from 135)
        canvas.drawArc(arcBounds, 135f, 270f, false, backgroundPaint)

        // Draw progress arc
        val sweepAngle = (currentScore.toFloat() / maxScore) * 270f
        canvas.drawArc(arcBounds, 135f, sweepAngle, false, progressPaint)

        // Draw Score Text
        val textY = height / 2 - (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText("$currentScore", width / 2, textY, textPaint)
        
        val labelPaint = Paint(textPaint).apply {
            textSize = 30f
            isFakeBoldText = false
            color = Color.DKGRAY
        }
        canvas.drawText("Risk Score", width / 2, textY + 50f, labelPaint)
    }
}
