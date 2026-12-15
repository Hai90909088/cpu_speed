package cpu.cua.anhba

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.max

class SliderRowView(
    context: Context,
    private val labelText: String,
    private val formatter: (Int?) -> String = { FreqMath.formatKHz(it) }
) : LinearLayout(context) {

    private val density = resources.displayMetrics.density
    private val mainHandler = Handler(Looper.getMainLooper())

    private val labelView: TextView
    private val valueView: TextView
    private val pillContainer: LinearLayout
    private val minusButton: StepIconButton
    private val plusButton: StepIconButton
    private val trackView: SliderTrackView

    private var currentPercent: Float = 0f
    private var currentFrequency: Int? = null
    private var minFreq: Int? = null
    private var maxFreq: Int? = null
    private var availableFrequencies: List<Int> = emptyList()
    private var isSliderDisabled: Boolean = true

    var onPercentChanged: ((Float) -> Unit)? = null

    private var holdDirection: Int = 0
    private val holdStartRunnable = Runnable {
        if (holdDirection != 0) {
            mainHandler.post(holdRepeatRunnable)
        }
    }
    private val holdRepeatRunnable = object : Runnable {
        override fun run() {
            if (holdDirection != 0 && !isSliderDisabled) {
                nudge(holdDirection)
                mainHandler.postDelayed(this, 75L)
            }
        }
    }

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        val headerRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), 0, dp(4), dp(8))
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }

        labelView = TextView(context).apply {
            text = labelText
            setTextColor(Color.parseColor("#F5F5F5"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        }

        valueView = TextView(context).apply {
            text = formatter(null)
            setTextColor(Color.parseColor("#F5F5F5"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.SANS_SERIF
            fontFeatureSettings = "tnum"
            gravity = Gravity.END
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        }

        headerRow.addView(labelView)
        headerRow.addView(valueView)
        addView(headerRow)

        val pillBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpf(16f)
            setColor(Color.parseColor("#0C1015"))
            setStroke(dp(1), Color.parseColor("#323C47"))
        }

        pillContainer = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillBg
            val p = dp(8)
            setPadding(p, p, p, p)
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }

        val btnSize = dp(44)
        minusButton = StepIconButton(context, isPlus = false).apply {
            layoutParams = LayoutParams(btnSize, btnSize)
            contentDescription = "Decrease $labelText"
            onHoldStart = { startHold(-1) }
            onHoldStop = { stopHold() }
        }

        trackView = SliderTrackView(context).apply {
            layoutParams = LayoutParams(0, dp(44), 1f).apply {
                leftMargin = dp(10)
                rightMargin = dp(10)
            }
            onTrackPercentChanged = { nextPct ->
                currentPercent = nextPct
                updateButtonVisualState()
                onPercentChanged?.invoke(nextPct)
            }
        }

        plusButton = StepIconButton(context, isPlus = true).apply {
            layoutParams = LayoutParams(btnSize, btnSize)
            contentDescription = "Increase $labelText"
            onHoldStart = { startHold(1) }
            onHoldStop = { stopHold() }
        }

        pillContainer.addView(minusButton)
        pillContainer.addView(trackView)
        pillContainer.addView(plusButton)
        addView(pillContainer)

        updateDisabledState()
    }

    fun bind(
        percentage: Float,
        frequency: Int?,
        minFreq: Int?,
        maxFreq: Int?,
        availableFrequencies: List<Int>,
        disabled: Boolean
    ) {
        val clamped = percentage.coerceIn(0f, 1f)
        this.currentPercent = clamped
        this.currentFrequency = frequency
        this.minFreq = minFreq
        this.maxFreq = maxFreq
        this.availableFrequencies = availableFrequencies
        this.isSliderDisabled = disabled

        valueView.text = formatter(frequency)
        trackView.setRatio(clamped)
        trackView.isTrackEnabled = !disabled
        updateDisabledState()
        updateButtonVisualState()
    }

    fun updatePreview(percentage: Float, frequency: Int?) {
        val clamped = percentage.coerceIn(0f, 1f)
        currentPercent = clamped
        currentFrequency = frequency
        valueView.text = formatter(frequency)
        trackView.setRatio(clamped)
        updateButtonVisualState()
    }

    override fun onDetachedFromWindow() {
        stopHold()
        super.onDetachedFromWindow()
    }

    private fun updateDisabledState() {
        pillContainer.alpha = if (isSliderDisabled) 0.45f else 1f
        minusButton.isEnabled = !isSliderDisabled
        plusButton.isEnabled = !isSliderDisabled
    }

    private fun updateButtonVisualState() {
        val canMinus = !isSliderDisabled && currentPercent > 0f
        val canPlus = !isSliderDisabled && currentPercent < 1f
        minusButton.setStepEnabled(canMinus)
        plusButton.setStepEnabled(canPlus)
    }

    private fun getStepAmount(): Float {
        val mn = minFreq
        val mx = maxFreq
        if (mn != null && mx != null && mx > mn) {
            return (50_000f / (mx - mn).toFloat()).coerceIn(0.01f, 0.1f)
        }
        return 0.025f
    }

    private fun nudge(direction: Int) {
        if (isSliderDisabled) return
        val mn = minFreq
        val mx = maxFreq
        val freq = currentFrequency
        val avail = availableFrequencies
        if (avail.size >= 2 && mn != null && mx != null && mx > mn && freq != null) {
            var idx = avail.indexOfFirst { it >= freq }
            if (idx == -1) idx = avail.size - 1
            val nextIdx = (idx + direction).coerceIn(0, avail.size - 1)
            val nextFreq = avail[nextIdx]
            val nextPct = ((nextFreq - mn).toFloat() / (mx - mn).toFloat()).coerceIn(0f, 1f)
            currentPercent = nextPct
            trackView.setRatio(nextPct)
            updateButtonVisualState()
            onPercentChanged?.invoke(nextPct)
            return
        }
        val step = getStepAmount()
        val next = (currentPercent + direction * step).coerceIn(0f, 1f)
        currentPercent = next
        trackView.setRatio(next)
        updateButtonVisualState()
        onPercentChanged?.invoke(next)
    }

    private fun startHold(direction: Int) {
        if (isSliderDisabled) return
        stopHold()
        holdDirection = direction
        nudge(direction)
        mainHandler.postDelayed(holdStartRunnable, 320L)
    }

    private fun stopHold() {
        holdDirection = 0
        mainHandler.removeCallbacks(holdStartRunnable)
        mainHandler.removeCallbacks(holdRepeatRunnable)
    }

    private fun dp(value: Int): Int = (value * density).toInt()
    private fun dpf(value: Float): Float = value * density

    private class StepIconButton(
        context: Context,
        private val isPlus: Boolean
    ) : View(context) {

        private val density = resources.displayMetrics.density
        private var stepEnabled: Boolean = false
        private var isPressedState: Boolean = false

        var onHoldStart: (() -> Unit)? = null
        var onHoldStop: (() -> Unit)? = null

        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#0A0E13")
        }
        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f * density
            color = Color.parseColor("#3A4552")
        }
        private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = 2.2f * density
            color = Color.WHITE
        }

        fun setStepEnabled(enabled: Boolean) {
            stepEnabled = enabled
            alpha = if (enabled) 1f else 0.40f
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val strokeHalf = borderPaint.strokeWidth / 2f
            val radius = max(0f, minOf(cx, cy) - strokeHalf)

            bgPaint.color = Color.parseColor(if (isPressedState && stepEnabled) "#171E26" else "#0A0E13")
            canvas.drawCircle(cx, cy, radius, bgPaint)
            canvas.drawCircle(cx, cy, radius, borderPaint)

            val arm = 5.5f * density
            canvas.drawLine(cx - arm, cy, cx + arm, cy, iconPaint)
            if (isPlus) {
                canvas.drawLine(cx, cy - arm, cx, cy + arm, iconPaint)
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (!isEnabled) return false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    isPressedState = true
                    invalidate()
                    onHoldStart?.invoke()
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    val inside = event.x >= 0f && event.x <= width && event.y >= 0f && event.y <= height
                    if (!inside && isPressedState) {
                        isPressedState = false
                        invalidate()
                        onHoldStop?.invoke()
                    }
                    return true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    parent?.requestDisallowInterceptTouchEvent(false)
                    isPressedState = false
                    invalidate()
                    onHoldStop?.invoke()
                    return true
                }
            }
            return super.onTouchEvent(event)
        }
    }

    private class SliderTrackView(context: Context) : View(context) {

        private val density = resources.displayMetrics.density
        private val thumbWidth = 34f * density
        private val trackCorner = 12f * density
        private val thumbCorner = 10f * density
        private val strokeWidthPx = 1f * density

        private var ratio: Float = 0f
        var isTrackEnabled: Boolean = false
        var onTrackPercentChanged: ((Float) -> Unit)? = null

        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#141A22")
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#165670")
        }
        private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#29B6F6")
        }
        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx
            color = Color.parseColor("#3C4856")
        }

        private val trackRect = RectF()
        private val fillRect = RectF()
        private val thumbRect = RectF()
        private val clipPath = Path()

        fun setRatio(nextRatio: Float) {
            val clamped = nextRatio.coerceIn(0f, 1f)
            if (ratio != clamped) {
                ratio = clamped
                invalidate()
            }
        }

        private fun computeRatio(touchX: Float): Float {
            val usable = max(1f, width.toFloat() - thumbWidth)
            return ((touchX - thumbWidth / 2f) / usable).coerceIn(0f, 1f)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0f || h <= 0f) return

            val halfStroke = strokeWidthPx / 2f
            trackRect.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke)

            clipPath.reset()
            clipPath.addRoundRect(trackRect, trackCorner, trackCorner, Path.Direction.CW)

            val saveCount = canvas.save()
            canvas.clipPath(clipPath)

            canvas.drawRect(trackRect, bgPaint)

            val usable = max(0f, w - thumbWidth)
            val thumbX = ratio * usable
            val fillRight = (thumbX + thumbWidth * 0.7f).coerceIn(0f, w)
            if (fillRight > 0f) {
                fillRect.set(0f, 0f, fillRight, h)
                canvas.drawRect(fillRect, fillPaint)
            }

            thumbRect.set(thumbX, 0f, thumbX + thumbWidth, h)
            canvas.drawRoundRect(thumbRect, thumbCorner, thumbCorner, thumbPaint)

            canvas.restoreToCount(saveCount)

            canvas.drawRoundRect(trackRect, trackCorner, trackCorner, borderPaint)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (!isTrackEnabled) return false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    val next = computeRatio(event.x)
                    ratio = next
                    invalidate()
                    onTrackPercentChanged?.invoke(next)
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    val next = computeRatio(event.x)
                    if (next != ratio) {
                        ratio = next
                        invalidate()
                        onTrackPercentChanged?.invoke(next)
                    }
                    return true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    parent?.requestDisallowInterceptTouchEvent(false)
                    val next = computeRatio(event.x)
                    if (next != ratio) {
                        ratio = next
                        invalidate()
                        onTrackPercentChanged?.invoke(next)
                    }
                    return true
                }
            }
            return super.onTouchEvent(event)
        }
    }
}
