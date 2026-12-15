package cpu.cua.anhba

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.math.min

class MainActivity : Activity() {

    private lateinit var rootShell: RootShell
    private lateinit var cpuController: CpuController
    private lateinit var bgExecutor: ExecutorService
    private val mainHandler = Handler(Looper.getMainLooper())

    private lateinit var maxSlider: SliderRowView
    private lateinit var minSlider: SliderRowView
    private lateinit var gpuSlider: SliderRowView
    private lateinit var clusterContainer: LinearLayout
    private lateinit var saveFab: SaveFabView
    private lateinit var toastView: TextView
    private lateinit var menuButton: OverflowIconView

    private var cpuInfo: CpuInfoState? = null
    private var minPct: Float = 0f
    private var maxPct: Float = 1f
    private var gpuPct: Float = 1f

    @Volatile
    private var isApplying = false
    @Volatile
    private var isRefreshing = false
    @Volatile
    private var isScanning = false

    private var menuPopup: PopupWindow? = null
    private var scanDialog: Dialog? = null
    private var scanDialogContentContainer: LinearLayout? = null
    private var scanDialogCoresText: TextView? = null
    private var scanDialogRetryButton: LinearLayout? = null

    private val hideToastRunnable = Runnable {
        if (!isFinishing && !isDestroyed) {
            toastView.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        window?.setWindowAnimations(0)
        overridePendingTransition(0, 0)
        super.onCreate(savedInstanceState)

        rootShell = RootShell()
        cpuController = CpuController(rootShell)
        bgExecutor = Executors.newSingleThreadExecutor()

        buildContentView()
        loadInitialData()
    }

    override fun onResume() {
        super.onResume()
        val cur = cpuInfo
        if (!isRefreshing && (cur == null || cur.maxFrequency == null || !cur.gpu.supported)) {
            isRefreshing = true
            bgExecutor.execute {
                val refreshed = cpuController.getCpuInfo()
                mainHandler.post {
                    isRefreshing = false
                    if (isFinishing || isDestroyed) return@post
                    applyCpuInfoToUi(refreshed)
                }
            }
        }
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, 0)
    }

    override fun onDestroy() {
        mainHandler.removeCallbacksAndMessages(null)
        try {
            menuPopup?.dismiss()
        } catch (_: Exception) {
        }
        menuPopup = null
        try {
            scanDialog?.dismiss()
        } catch (_: Exception) {
        }
        scanDialog = null
        bgExecutor.shutdownNow()
        rootShell.shutdownAsync()
        super.onDestroy()
    }

    private fun buildContentView() {
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#303030"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Top AppBar (#212121, 56dp)
        val appBar = LinearLayout(this).apply {
            orientation = HORIZONTAL_LAYOUT
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#212121"))
            setPadding(dp(20), 0, dp(12), 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                elevation = dpf(4f)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            )
        }

        val titleView = TextView(this).apply {
            text = "CPUSpeed"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            letterSpacing = 0.02f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        menuButton = OverflowIconView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            contentDescription = "Menu"
            setOnClickListener { toggleOverflowMenu() }
        }

        appBar.addView(titleView)
        appBar.addView(menuButton)
        column.addView(appBar)

        // Centered body inside ScrollView (safety for small screens / landscape)
        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val bodyWrapper = FrameLayout(this).apply {
            setPadding(dp(20), dp(16), dp(20), dp(104))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val maxBodyWidth = min(resources.displayMetrics.widthPixels - dp(40), dp(420))
        val centerColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                maxBodyWidth,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }

        maxSlider = SliderRowView(this, "Max").apply {
            onPercentChanged = { nextPct -> onMaxSliderChanged(nextPct) }
        }

        minSlider = SliderRowView(this, "Min").apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(16)
            }
            onPercentChanged = { nextPct -> onMinSliderChanged(nextPct) }
        }

        gpuSlider = SliderRowView(this, "GPU", formatter = { FreqMath.formatGpuMHz(it) }).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(16)
            }
            onPercentChanged = { nextPct -> onGpuSliderChanged(nextPct) }
        }

        clusterContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(18)
            }
        }

        centerColumn.addView(maxSlider)
        centerColumn.addView(minSlider)
        centerColumn.addView(gpuSlider)
        centerColumn.addView(clusterContainer)
        bodyWrapper.addView(centerColumn)
        scrollView.addView(bodyWrapper)
        column.addView(scrollView)
        root.addView(column)

        // Pink Save FAB (64dp, bottomMargin = 48dp)
        saveFab = SaveFabView(this).apply {
            layoutParams = FrameLayout.LayoutParams(dp(64), dp(64)).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(48)
            }
            contentDescription = "Save CPU speed"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                elevation = dpf(8f)
            }
            onActionTap = { handleUpdateSpeed() }
        }
        root.addView(saveFab)

        // Compact floating pill toast (bottomMargin = 128dp)
        val toastBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpf(999f)
            setColor(0xBF000000.toInt())
        }
        toastView = TextView(this).apply {
            visibility = View.GONE
            background = toastBg
            setTextColor(Color.parseColor("#F5F5F5"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(dp(12), dp(5), dp(12), dp(5))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                elevation = dpf(6f)
            }
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(128)
            }
        }
        root.addView(toastView)

        setContentView(root)
        renderUnavailablePlaceholder(8)
    }

    private fun loadInitialData() {
        bgExecutor.execute {
            rootShell.warmupSu()
            val info = cpuController.getCpuInfo()
            mainHandler.post {
                if (isFinishing || isDestroyed) return@post
                applyCpuInfoToUi(info)
            }
        }
    }

    private fun applyCpuInfoToUi(info: CpuInfoState) {
        cpuInfo = info
        minPct = FreqMath.calcCurrentPercent(
            info.minFrequency,
            info.maxFrequency,
            info.currMinFrequency ?: info.minFrequency
        )
        maxPct = FreqMath.calcCurrentPercent(
            info.minFrequency,
            info.maxFrequency,
            info.currMaxFrequency ?: info.maxFrequency
        )
        if (minPct > maxPct) {
            minPct = maxPct
        }
        gpuPct = if (info.gpu.supported) {
            FreqMath.calcCurrentPercent(
                info.gpu.minFrequency,
                info.gpu.maxFrequency,
                info.gpu.currFrequency
            )
        } else {
            1f
        }

        val disabled = info.minFrequency == null || info.maxFrequency == null
        val selectedMin = FreqMath.calcFrequency(info.minFrequency, info.maxFrequency, info.availableFrequencies, minPct)
        val selectedMax = FreqMath.calcFrequency(info.minFrequency, info.maxFrequency, info.availableFrequencies, maxPct)

        maxSlider.bind(
            percentage = maxPct,
            frequency = selectedMax,
            minFreq = info.minFrequency,
            maxFreq = info.maxFrequency,
            availableFrequencies = info.availableFrequencies,
            disabled = disabled
        )
        minSlider.bind(
            percentage = minPct,
            frequency = selectedMin,
            minFreq = info.minFrequency,
            maxFreq = info.maxFrequency,
            availableFrequencies = info.availableFrequencies,
            disabled = disabled
        )

        if (info.gpu.supported) {
            gpuSlider.visibility = View.VISIBLE
            val selectedGpu = FreqMath.calcFrequency(
                info.gpu.minFrequency,
                info.gpu.maxFrequency,
                info.gpu.availableFrequencies,
                gpuPct,
                stepKHz = 10_000
            )
            gpuSlider.bind(
                percentage = gpuPct,
                frequency = selectedGpu,
                minFreq = info.gpu.minFrequency,
                maxFreq = info.gpu.maxFrequency,
                availableFrequencies = info.gpu.availableFrequencies,
                disabled = disabled
            )
        } else {
            gpuSlider.visibility = View.GONE
        }

        saveFab.setFabEnabled(!disabled)
        renderClusterLines(info.clusterLines, info.logicalCores)
    }

    private fun renderUnavailablePlaceholder(cores: Int) {
        saveFab.setFabEnabled(false)
        renderClusterLines(emptyList(), cores)
    }

    private fun renderClusterLines(lines: List<String>, logicalCores: Int) {
        clusterContainer.removeAllViews()
        val displayLines = if (lines.isNotEmpty()) {
            lines
        } else {
            listOf("$logicalCores cores (Unknown frequency)")
        }
        displayLines.forEachIndexed { idx, text ->
            val tv = TextView(this).apply {
                this.text = text
                setTextColor(Color.parseColor("#E5E5E5"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                fontFeatureSettings = "tnum"
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (idx > 0) topMargin = dp(2)
                }
            }
            clusterContainer.addView(tv)
        }
    }

    private fun onMinSliderChanged(nextPct: Float) {
        val info = cpuInfo ?: return
        val clamped = nextPct.coerceIn(0f, 1f)
        minPct = clamped
        val selMin = FreqMath.calcFrequency(info.minFrequency, info.maxFrequency, info.availableFrequencies, minPct)
        minSlider.updatePreview(minPct, selMin)

        if (clamped > maxPct) {
            maxPct = clamped
            val selMax = FreqMath.calcFrequency(info.minFrequency, info.maxFrequency, info.availableFrequencies, maxPct)
            maxSlider.updatePreview(maxPct, selMax)
        }
    }

    private fun onMaxSliderChanged(nextPct: Float) {
        val info = cpuInfo ?: return
        val clamped = nextPct.coerceIn(0f, 1f)
        maxPct = clamped
        val selMax = FreqMath.calcFrequency(info.minFrequency, info.maxFrequency, info.availableFrequencies, maxPct)
        maxSlider.updatePreview(maxPct, selMax)

        if (clamped < minPct) {
            minPct = clamped
            val selMin = FreqMath.calcFrequency(info.minFrequency, info.maxFrequency, info.availableFrequencies, minPct)
            minSlider.updatePreview(minPct, selMin)
        }
    }

    private fun onGpuSliderChanged(nextPct: Float) {
        val info = cpuInfo ?: return
        if (!info.gpu.supported) return
        val clamped = nextPct.coerceIn(0f, 1f)
        gpuPct = clamped
        val selGpu = FreqMath.calcFrequency(
            info.gpu.minFrequency,
            info.gpu.maxFrequency,
            info.gpu.availableFrequencies,
            gpuPct,
            stepKHz = 10_000
        )
        gpuSlider.updatePreview(gpuPct, selGpu)
    }

    private fun handleUpdateSpeed() {
        val info = cpuInfo ?: return
        if (isApplying || info.minFrequency == null || info.maxFrequency == null) return

        val targetMin = FreqMath.calcFrequency(info.minFrequency, info.maxFrequency, info.availableFrequencies, minPct)
            ?: return
        val targetMax = FreqMath.calcFrequency(info.minFrequency, info.maxFrequency, info.availableFrequencies, maxPct)
            ?: return
        val targetGpu = if (info.gpu.supported) {
            FreqMath.calcFrequency(
                info.gpu.minFrequency,
                info.gpu.maxFrequency,
                info.gpu.availableFrequencies,
                gpuPct,
                stepKHz = 10_000
            )
        } else {
            null
        }

        isApplying = true
        bgExecutor.execute {
            val res = cpuController.setSpeedWithGpu(targetMin, targetMax, targetGpu)
            mainHandler.post {
                isApplying = false
                if (isFinishing || isDestroyed) return@post

                val cur = cpuInfo
                if (cur != null) {
                    val updatedGpu = if (res.appliedGpuFreq != null && cur.gpu.supported) {
                        cur.gpu.copy(currFrequency = res.appliedGpuFreq)
                    } else {
                        cur.gpu
                    }
                    val updatedLines = if (res.clusterLines.isNotEmpty()) res.clusterLines else cur.clusterLines
                    val updatedInfo = cur.copy(
                        currMinFrequency = if (res.success) targetMin else cur.currMinFrequency,
                        currMaxFrequency = if (res.success) targetMax else cur.currMaxFrequency,
                        clusterLines = updatedLines,
                        gpu = updatedGpu
                    )
                    cpuInfo = updatedInfo
                    renderClusterLines(updatedInfo.clusterLines, updatedInfo.logicalCores)
                }

                showToast(res.message)
            }
        }
    }

    private fun showToast(text: String) {
        mainHandler.removeCallbacks(hideToastRunnable)
        toastView.text = text
        toastView.visibility = View.VISIBLE
        mainHandler.postDelayed(hideToastRunnable, 1500L)
    }

    private fun toggleOverflowMenu() {
        val existing = menuPopup
        if (existing != null && existing.isShowing) {
            existing.dismiss()
            menuPopup = null
            return
        }

        val popupBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpf(4f)
            setColor(Color.parseColor("#424242"))
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = popupBg
            setPadding(0, dp(4), 0, dp(4))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                elevation = dpf(8f)
            }
        }

        val item = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setOnClickListener {
                menuPopup?.dismiss()
                menuPopup = null
                openScanCoresDialog()
            }
        }

        val icon = CpuChipIconView(this, Color.parseColor("#29B6F6")).apply {
            layoutParams = LinearLayout.LayoutParams(dp(16), dp(16)).apply {
                rightMargin = dp(12)
            }
        }

        val itemText = TextView(this).apply {
            text = "Tự tìm các nhân CPU"
            setTextColor(Color.parseColor("#F5F5F5"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        }

        item.addView(icon)
        item.addView(itemText)
        container.addView(item)

        val popup = PopupWindow(
            container,
            dp(224),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            isOutsideTouchable = true
            animationStyle = 0
        }
        menuPopup = popup
        popup.showAsDropDown(menuButton, -dp(180), dp(4))
    }

    private fun openScanCoresDialog() {
        val dialog = scanDialog ?: createScanDialog().also { scanDialog = it }
        if (!dialog.isShowing) {
            dialog.show()
        }
        runScanCores()
    }

    private fun createScanDialog(): Dialog {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setWindowAnimations(0)
        }
        dialog.setCanceledOnTouchOutside(true)

        val cardBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpf(8f)
            setColor(Color.parseColor("#2B2B2B"))
        }

        val widthPx = min(resources.displayMetrics.widthPixels - dp(32), dp(360))
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg
            setPadding(dp(20), dp(20), dp(20), dp(16))
            layoutParams = ViewGroup.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val headerIcon = CpuChipIconView(this, Color.parseColor("#29B6F6")).apply {
            layoutParams = LinearLayout.LayoutParams(dp(20), dp(20)).apply {
                rightMargin = dp(8)
            }
        }

        val headerTitle = TextView(this).apply {
            text = "Nhân CPU đã tìm thấy"
            setTextColor(Color.parseColor("#F5F5F5"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val coresCountText = TextView(this).apply {
            text = "${cpuInfo?.logicalCores ?: 0} nhân"
            setTextColor(Color.parseColor("#A3A3A3"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        }
        scanDialogCoresText = coresCountText

        header.addView(headerIcon)
        header.addView(headerTitle)
        header.addView(coresCountText)
        root.addView(header)

        // Content container (populated cleanly on scan start / completion)
        val contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(14)
            }
        }
        scanDialogContentContainer = contentContainer
        root.addView(contentContainer)

        // Footer buttons
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(14)
            }
        }

        val retryBtn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setOnClickListener {
                if (!isScanning) runScanCores()
            }
        }
        val retryIcon = RefreshIconView(this, Color.parseColor("#29B6F6")).apply {
            layoutParams = LinearLayout.LayoutParams(dp(14), dp(14)).apply {
                rightMargin = dp(6)
            }
        }
        val retryLabel = TextView(this).apply {
            text = "QUÉT LẠI"
            setTextColor(Color.parseColor("#29B6F6"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        retryBtn.addView(retryIcon)
        retryBtn.addView(retryLabel)
        scanDialogRetryButton = retryBtn

        val closeBtn = TextView(this).apply {
            text = "ĐÓNG"
            setTextColor(Color.parseColor("#E91E63"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setPadding(dp(16), dp(8), dp(8), dp(8))
            setOnClickListener { dialog.dismiss() }
        }

        footer.addView(retryBtn)
        footer.addView(closeBtn)
        root.addView(footer)

        dialog.setContentView(root)
        return dialog
    }

    private fun runScanCores() {
        if (isScanning) return
        isScanning = true
        renderScanDialogLoading()

        bgExecutor.execute {
            val scanned = cpuController.scanCpuCores()
            mainHandler.post {
                isScanning = false
                if (isFinishing || isDestroyed) return@post
                applyCpuInfoToUi(scanned)
                renderScanDialogResult(scanned)
            }
        }
    }

    private fun renderScanDialogLoading() {
        scanDialogRetryButton?.alpha = 0.45f
        val container = scanDialogContentContainer ?: return
        container.removeAllViews()
        val tv = TextView(this).apply {
            text = "Đang quét các cụm nhân CPU..."
            setTextColor(Color.parseColor("#D4D4D4"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, dp(24))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        container.addView(tv)
    }

    private fun renderScanDialogResult(info: CpuInfoState) {
        scanDialogRetryButton?.alpha = 1f
        scanDialogCoresText?.text = "${info.logicalCores} nhân"
        val container = scanDialogContentContainer ?: return
        container.removeAllViews()

        val maxFreq = info.maxFrequency
        if (maxFreq != null) {
            val highlightBg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpf(4f)
                setColor(Color.parseColor("#1F1F1F"))
                setStroke(dp(1), 0x6629B6F6)
            }
            val highlightRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = highlightBg
                setPadding(dp(12), dp(8), dp(12), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(10)
                }
            }
            val leftLabel = TextView(this).apply {
                text = "Xung tối đa chip:"
                setTextColor(Color.parseColor("#D4D4D4"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val ghzStr = String.format(Locale.US, "%.2f", maxFreq / 1_000_000.0)
            val rightVal = TextView(this).apply {
                text = "$maxFreq KHz ($ghzStr GHz)"
                setTextColor(Color.parseColor("#29B6F6"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                fontFeatureSettings = "tnum"
            }
            highlightRow.addView(leftLabel)
            highlightRow.addView(rightVal)
            container.addView(highlightRow)
        }

        val listScroll = ScrollView(this).apply {
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(240)
            )
        }

        val listCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        }

        if (info.policies.isNotEmpty()) {
            info.policies.forEachIndexed { idx, p ->
                val cardBg = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dpf(4f)
                    setColor(Color.parseColor("#1F1F1F"))
                    setStroke(dp(1), 0x99404040.toInt())
                }
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = cardBg
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        if (idx > 0) topMargin = dp(8)
                    }
                }
                val topRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                val nameTv = TextView(this).apply {
                    text = p.name
                    setTextColor(Color.parseColor("#F5F5F5"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                val cpusTv = TextView(this).apply {
                    text = "CPU ${p.cpus.ifEmpty { "?" }}"
                    setTextColor(Color.parseColor("#29B6F6"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                }
                topRow.addView(nameTv)
                topRow.addView(cpusTv)

                val rangeTv = TextView(this).apply {
                    text = "Dải: ${p.minFreq?.toString() ?: "?"} - ${p.maxFreq?.toString() ?: "?"} KHz"
                    setTextColor(Color.parseColor("#A3A3A3"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    fontFeatureSettings = "tnum"
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = dp(4)
                    }
                }

                val currTv = TextView(this).apply {
                    text = "Hiện tại: ${p.currMin?.toString() ?: "?"} - ${p.currMax?.toString() ?: "?"} KHz"
                    setTextColor(Color.parseColor("#D4D4D4"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    fontFeatureSettings = "tnum"
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = dp(2)
                    }
                }

                card.addView(topRow)
                card.addView(rangeTv)
                card.addView(currTv)
                listCol.addView(card)
            }
        } else {
            val fallbackBg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpf(4f)
                setColor(Color.parseColor("#1F1F1F"))
            }
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = fallbackBg
                setPadding(dp(12), dp(12), dp(12), dp(12))
            }
            val totalTv = TextView(this).apply {
                text = "Tổng số nhân: ${info.logicalCores}"
                setTextColor(Color.parseColor("#D4D4D4"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            }
            card.addView(totalTv)
            for (line in info.clusterLines) {
                val lineTv = TextView(this).apply {
                    text = line
                    setTextColor(Color.parseColor("#D4D4D4"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = dp(4)
                    }
                }
                card.addView(lineTv)
            }
            listCol.addView(card)
        }

        if (info.gpu.supported) {
            val gpuBg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpf(4f)
                setColor(Color.parseColor("#1F1F1F"))
                setStroke(dp(1), 0x6629B6F6)
            }
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = gpuBg
                setPadding(dp(12), dp(10), dp(12), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(8)
                }
            }
            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val nameTv = TextView(this).apply {
                text = "GPU"
                setTextColor(Color.parseColor("#F5F5F5"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val gpuNameTv = TextView(this).apply {
                text = info.gpu.name.ifEmpty { "GPU" }
                setTextColor(Color.parseColor("#29B6F6"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }
            topRow.addView(nameTv)
            topRow.addView(gpuNameTv)

            val rangeTv = TextView(this).apply {
                text = "Dải: ${FreqMath.formatGpuMHz(info.gpu.minFrequency)} - ${FreqMath.formatGpuMHz(info.gpu.maxFrequency)}"
                setTextColor(Color.parseColor("#A3A3A3"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                fontFeatureSettings = "tnum"
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(4)
                }
            }

            val currTv = TextView(this).apply {
                text = "Hiện tại: ${FreqMath.formatGpuMHz(info.gpu.currFrequency)}"
                setTextColor(Color.parseColor("#D4D4D4"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                fontFeatureSettings = "tnum"
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(2)
                }
            }

            card.addView(topRow)
            card.addView(rangeTv)
            card.addView(currTv)
            listCol.addView(card)
        }

        listScroll.addView(listCol)
        container.addView(listScroll)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun dpf(value: Float): Float = value * resources.displayMetrics.density

    companion object {
        private const val HORIZONTAL_LAYOUT = LinearLayout.HORIZONTAL
    }

    private class SaveFabView(context: Context) : View(context) {
        private val density = resources.displayMetrics.density
        private var fabEnabled = false
        private var downX = 0f
        private var downY = 0f
        private var tracking = false
        private val slopSq = (28f * density) * (28f * density)

        var onActionTap: (() -> Unit)? = null

        private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#E91E63")
        }
        private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            strokeWidth = 2.2f * density
            color = Color.WHITE
        }
        private val outerPath = Path()
        private val topSlotRect = RectF()
        private val bottomRect = RectF()

        fun setFabEnabled(enabled: Boolean) {
            fabEnabled = enabled
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.45f
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val r = minOf(cx, cy)
            canvas.drawCircle(cx, cy, r, circlePaint)

            // Floppy Save icon (~24dp inside 64dp circle)
            val s = 12f * density
            val l = cx - s
            val t = cy - s
            val rt = cx + s
            val b = cy + s
            val bevel = 4.5f * density

            outerPath.reset()
            outerPath.moveTo(l, t)
            outerPath.lineTo(rt - bevel, t)
            outerPath.lineTo(rt, t + bevel)
            outerPath.lineTo(rt, b)
            outerPath.lineTo(l, b)
            outerPath.close()
            canvas.drawPath(outerPath, iconPaint)

            topSlotRect.set(l + 4.5f * density, t, rt - 6.5f * density, t + 6.5f * density)
            canvas.drawRect(topSlotRect, iconPaint)

            bottomRect.set(l + 4.5f * density, cy + 2f * density, rt - 4.5f * density, b)
            canvas.drawRect(bottomRect, iconPaint)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (!fabEnabled) return false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                    downY = event.y
                    tracking = true
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    if (tracking) {
                        tracking = false
                        val dx = event.x - downX
                        val dy = event.y - downY
                        if (dx * dx + dy * dy <= slopSq) {
                            onActionTap?.invoke()
                        }
                    }
                    return true
                }
                MotionEvent.ACTION_CANCEL -> {
                    tracking = false
                    return true
                }
            }
            return super.onTouchEvent(event)
        }
    }

    private class OverflowIconView(context: Context) : View(context) {
        private val density = resources.displayMetrics.density
        private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.WHITE
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val r = 2f * density
            val gap = 6f * density
            canvas.drawCircle(cx, cy - gap, r, dotPaint)
            canvas.drawCircle(cx, cy, r, dotPaint)
            canvas.drawCircle(cx, cy + gap, r, dotPaint)
        }
    }

    private class CpuChipIconView(context: Context, iconColor: Int) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = iconColor
        }
        private val outer = RectF()
        private val inner = RectF()

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            val unit = minOf(w, h)
            paint.strokeWidth = max(1.5f, unit * 0.1f)

            val pad = unit * 0.22f
            outer.set(pad, pad, unit - pad, unit - pad)
            canvas.drawRoundRect(outer, unit * 0.08f, unit * 0.08f, paint)

            val innerPad = unit * 0.38f
            inner.set(innerPad, innerPad, unit - innerPad, unit - innerPad)
            canvas.drawRect(inner, paint)

            val p1 = unit * 0.38f
            val p2 = unit * 0.62f
            val edge = unit * 0.08f
            // Top & bottom pins
            canvas.drawLine(p1, edge, p1, pad, paint)
            canvas.drawLine(p2, edge, p2, pad, paint)
            canvas.drawLine(p1, unit - pad, p1, unit - edge, paint)
            canvas.drawLine(p2, unit - pad, p2, unit - edge, paint)
            // Left & right pins
            canvas.drawLine(edge, p1, pad, p1, paint)
            canvas.drawLine(edge, p2, pad, p2, paint)
            canvas.drawLine(unit - pad, p1, unit - edge, p1, paint)
            canvas.drawLine(unit - pad, p2, unit - edge, p2, paint)
        }
    }

    private class RefreshIconView(context: Context, iconColor: Int) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = iconColor
        }
        private val arcRect = RectF()

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val unit = minOf(width, height).toFloat()
            paint.strokeWidth = max(1.5f, unit * 0.12f)
            val pad = unit * 0.18f
            arcRect.set(pad, pad, unit - pad, unit - pad)
            canvas.drawArc(arcRect, -45f, 275f, false, paint)
            val ax = unit - pad
            val ay = unit * 0.34f
            canvas.drawLine(ax, ay - unit * 0.14f, ax, ay, paint)
            canvas.drawLine(ax - unit * 0.14f, ay, ax, ay, paint)
        }
    }
}
