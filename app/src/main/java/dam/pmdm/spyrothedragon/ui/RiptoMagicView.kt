package dam.pmdm.spyrothedragon.ui

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class RiptoMagicView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
    }

    private var glowProgress = 0f

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1000
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.REVERSE
        addUpdateListener {
            glowProgress = it.animatedValue as Float
            invalidate()
        }
    }

    fun showMagic() {
        visibility = VISIBLE
        if (!animator.isStarted) {
            animator.start()
        } else {
            animator.resume()
        }
        invalidate()
    }

    fun hideMagic() {
        if (animator.isStarted) {
            animator.cancel()
        }
        visibility = GONE
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        if (animator.isStarted) {
            animator.cancel()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (visibility != VISIBLE) return

        // Ajusta estas coordenadas si quieres afinar más el punto del diamante.
        val gemX = width * 0.22f
        val gemY = height * 0.40f

        val glowColor = ArgbEvaluator().evaluate(
            glowProgress,
            Color.CYAN,
            Color.MAGENTA
        ) as Int

        glowPaint.color = glowColor
        glowPaint.alpha = (70 + glowProgress * 120).toInt()
        glowPaint.style = Paint.Style.FILL

        corePaint.color = Color.WHITE
        corePaint.alpha = (180 + glowProgress * 75).toInt()
        corePaint.style = Paint.Style.FILL

        wavePaint.color = glowColor
        wavePaint.alpha = (130 - glowProgress * 60).toInt()

        sparkPaint.color = Color.WHITE
        sparkPaint.alpha = (120 + glowProgress * 100).toInt()

        val baseRadius = 8f + glowProgress * 8f

        canvas.drawCircle(gemX, gemY, baseRadius * 2.5f, glowPaint)
        canvas.drawCircle(gemX, gemY, baseRadius * 1.5f, glowPaint)
        canvas.drawCircle(gemX, gemY, baseRadius * 0.6f, corePaint)

        for (i in 1..3) {
            canvas.drawCircle(
                gemX,
                gemY,
                baseRadius * (1.1f + i * 0.7f + glowProgress),
                wavePaint
            )
        }

        val sparkSize = 10f + glowProgress * 10f
        canvas.drawLine(gemX - sparkSize, gemY, gemX + sparkSize, gemY, sparkPaint)
        canvas.drawLine(gemX, gemY - sparkSize, gemX, gemY + sparkSize, sparkPaint)
        canvas.drawLine(
            gemX - sparkSize * 0.7f,
            gemY - sparkSize * 0.7f,
            gemX + sparkSize * 0.7f,
            gemY + sparkSize * 0.7f,
            sparkPaint
        )
        canvas.drawLine(
            gemX - sparkSize * 0.7f,
            gemY + sparkSize * 0.7f,
            gemX + sparkSize * 0.7f,
            gemY - sparkSize * 0.7f,
            sparkPaint
        )
    }
}
