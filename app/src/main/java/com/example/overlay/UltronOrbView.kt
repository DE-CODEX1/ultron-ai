package com.example.overlay

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom glass-core animated ULTRON AI orb view supporting all 6 UltronOrbState modes,
 * atmospheric radial glow, rotating sweep-gradient ring, harmonic voice waveforms,
 * specular glass rim, and centered neon branding.
 */
class UltronOrbView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var ultronState: UltronOrbState = UltronOrbState.IDLE
        set(value) {
            field = value
            invalidate()
        }

    var onOrbTap: (() -> Unit)? = null

    private var progress: Float = 0f
    private var downX: Float = 0f
    private var downY: Float = 0f

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3.5f)
    }
    private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
    }
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val specularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
    }

    private val wavePath = Path()
    private val ringRect = RectF()
    private val specRect = RectF()
    private val sweepMatrix = Matrix()

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 3000L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!animator.isStarted) {
            animator.start()
        }
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (onOrbTap == null) return super.onTouchEvent(event)
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                return true
            }
            MotionEvent.ACTION_UP -> {
                val dx = event.x - downX
                val dy = event.y - downY
                if (dx * dx + dy * dy < dp(12f) * dp(12f)) {
                    performClick()
                    onOrbTap?.invoke()
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val minDim = min(width, height).toFloat()
        if (minDim <= 0f) return
        val radius = minDim / 3f
        val accentColor = ultronState.colorHex.toInt()

        // 1. Soft Atmospheric Outer Glow
        val pulseScale = when (ultronState) {
            UltronOrbState.IDLE -> 1.0f + (sin(progress * 2.0 * PI).toFloat() * 0.08f)
            UltronOrbState.THINKING -> 1.0f + (sin(progress * 6.0 * PI).toFloat() * 0.12f)
            else -> 1.05f
        }
        val glowRadius = (radius * 1.8f * pulseScale).coerceAtLeast(1f)
        glowPaint.shader = RadialGradient(
            cx,
            cy,
            glowRadius,
            intArrayOf(
                adjustAlpha(accentColor, 0.45f),
                adjustAlpha(Color.parseColor("#0052D4"), 0.15f),
                Color.TRANSPARENT
            ),
            floatArrayOf(0.2f, 0.6f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, glowRadius, glowPaint)

        // 2. Rotating Gradient Outer Ring
        ringRect.set(cx - radius, cy - radius, cx + radius, cy + radius)
        val sweepGradient = SweepGradient(
            cx,
            cy,
            intArrayOf(
                accentColor,
                Color.parseColor("#00E5FF"),
                Color.parseColor("#0052D4"),
                accentColor
            ),
            null
        )
        sweepMatrix.setRotate(progress * 360f, cx, cy)
        sweepGradient.setLocalMatrix(sweepMatrix)
        ringPaint.shader = sweepGradient
        canvas.drawArc(ringRect, 0f, 360f, false, ringPaint)

        // 3. Dynamic Audio Waveforms (LISTENING / SPEAKING)
        if (ultronState == UltronOrbState.LISTENING || ultronState == UltronOrbState.SPEAKING) {
            wavePaint.color = adjustAlpha(accentColor, 0.78f)
            wavePath.reset()
            val wavePoints = 60
            val baseWaveRadius = radius + dp(6f)
            for (i in 0..wavePoints) {
                val theta = (i.toDouble() / wavePoints) * 2.0 * PI
                val amp = if (ultronState == UltronOrbState.SPEAKING) {
                    sin(theta * 8.0 + progress * 4.0 * PI) * dp(5f)
                } else {
                    sin(theta * 12.0 + progress * 2.0 * PI) * dp(3f)
                }
                val r = (baseWaveRadius + amp).toFloat()
                val x = cx + (r * cos(theta)).toFloat()
                val y = cy + (r * sin(theta)).toFloat()
                if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
            }
            wavePath.close()
            canvas.drawPath(wavePath, wavePaint)
        }

        // 4. Deep Charcoal Glass-like Core
        val coreRadius = (radius - dp(1.5f)).coerceAtLeast(1f)
        corePaint.shader = RadialGradient(
            cx - radius * 0.35f,
            cy - radius * 0.35f,
            coreRadius * 1.4f,
            intArrayOf(
                Color.parseColor("#232526"),
                Color.parseColor("#0F1011"),
                Color.parseColor("#050505")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, coreRadius, corePaint)

        // 5. Specular Glass Highlight Edge
        val specRadius = (radius - dp(2f)).coerceAtLeast(1f)
        specRect.set(cx - specRadius, cy - specRadius, cx + specRadius, cy + specRadius)
        specularPaint.shader = LinearGradient(
            cx - radius,
            cy - radius,
            cx + radius,
            cy + radius,
            intArrayOf(
                adjustAlpha(Color.WHITE, 0.5f),
                adjustAlpha(Color.WHITE, 0.05f),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawArc(specRect, 0f, 360f, false, specularPaint)

        // 6. Minimal Internal ULTRON AI Typography Branding
        textPaint.textSize = minDim * 0.075f
        textPaint.letterSpacing = 0.14f
        textPaint.color = adjustAlpha(Color.WHITE, 0.9f)
        textPaint.setShadowLayer(dp(8f), 0f, 0f, accentColor)
        val textY = cy - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText("ULTRON AI", cx, textY, textPaint)
    }

    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (Color.alpha(color) * factor).toInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
