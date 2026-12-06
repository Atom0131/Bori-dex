package com.example.pokedex.fold

import android.app.Presentation
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.window.area.WindowAreaCapability
import androidx.window.area.WindowAreaController
import androidx.window.area.WindowAreaInfo
import androidx.window.area.WindowAreaPresentationSessionCallback
import androidx.window.area.WindowAreaSession
import androidx.window.area.WindowAreaSessionPresenter
import androidx.window.core.ExperimentalWindowApi
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowMetricsCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor
import kotlin.math.abs

enum class FoldPosture(val label: String) {
    COMPACT_CLOSED("Compact / Cover"),
    FLAT_EXPANDED("Flat / Unfolded"),
    HALF_OPENED_HORIZONTAL("Half-Open (Tabletop)"),
    HALF_OPENED_VERTICAL("Half-Open (Book)")
}

enum class DualScreenSupportState(val label: String) {
    UNSUPPORTED("UNSUPPORTED"),
    UNAVAILABLE("UNAVAILABLE"),
    AVAILABLE("AVAILABLE"),
    ACTIVE("ACTIVE")
}

enum class CoverActionResolution {
    USE_WINDOW_AREA,
    USE_PRESENTATION,
    FALLBACK_INNER_SPLIT
}

enum class ActiveCoverBackend {
    NONE,
    WINDOW_AREA,
    PRESENTATION
}

data class DisplayEntrySnapshot(
    val displayId: Int,
    val name: String,
    val state: Int,
    val flags: Int,
    val isPresentation: Boolean,
    val widthPx: Int,
    val heightPx: Int
)

data class DisplayProbeSnapshot(
    val timestamp: String,
    val deviceManufacturer: String,
    val deviceModel: String,
    val androidRelease: String,
    val sdkInt: Int,
    val windowWidthDp: Int,
    val windowHeightDp: Int,
    val foldPosture: FoldPosture,
    val hingeAngleDeg: Float?,
    val hasHingeSensor: Boolean,
    val dualScreenStatus: DualScreenSupportState,
    val rearDisplayStatus: DualScreenSupportState,
    val defaultDisplays: List<DisplayEntrySnapshot>,
    val presentationDisplays: List<DisplayEntrySnapshot>,
    val rearCategoryDisplays: List<DisplayEntrySnapshot>,
    val allIncludingDisabledDisplays: List<DisplayEntrySnapshot>,
    val probeNotes: List<String> = emptyList()
)

object FoldableDecisionHelper {
    const val COVER_SESSION_TIMEOUT_MS = 5 * 60 * 1000L
    const val COVER_START_TIMEOUT_MS = 4_000L
    const val DISPLAY_CATEGORY_REAR_NAME = "android.hardware.display.category.REAR"
    const val DISPLAY_CATEGORY_ALL_INCLUDING_DISABLED_NAME = "android.hardware.display.category.ALL_INCLUDING_DISABLED"

    fun formatPostureBadgeLabel(posture: FoldPosture, hingeAngleDeg: Float?): String {
        return if (posture == FoldPosture.HALF_OPENED_VERTICAL && hingeAngleDeg != null) {
            "BOOK SPREAD • ${hingeAngleDeg.toInt()}°"
        } else {
            posture.label.uppercase()
        }
    }

    fun classifyFoldPosture(
        windowWidthDp: Int,
        isHalfOpened: Boolean,
        isHorizontalHinge: Boolean
    ): FoldPosture {
        if (windowWidthDp < 600 && !isHalfOpened) {
            return FoldPosture.COMPACT_CLOSED
        }
        return if (isHalfOpened) {
            if (isHorizontalHinge) FoldPosture.HALF_OPENED_HORIZONTAL else FoldPosture.HALF_OPENED_VERTICAL
        } else {
            FoldPosture.FLAT_EXPANDED
        }
    }

    fun resolveCoverActionMode(
        optInEnabled: Boolean,
        dualScreenStatus: DualScreenSupportState,
        hasRearOrPresentationCandidate: Boolean
    ): CoverActionResolution {
        if (!optInEnabled) return CoverActionResolution.FALLBACK_INNER_SPLIT
        if (dualScreenStatus == DualScreenSupportState.AVAILABLE ||
            dualScreenStatus == DualScreenSupportState.ACTIVE
        ) {
            return CoverActionResolution.USE_WINDOW_AREA
        }
        if (hasRearOrPresentationCandidate) {
            return CoverActionResolution.USE_PRESENTATION
        }
        return CoverActionResolution.FALLBACK_INNER_SPLIT
    }

    fun isSessionTimedOut(
        lastInteractionMs: Long,
        nowMs: Long,
        timeoutMs: Long = COVER_SESSION_TIMEOUT_MS
    ): Boolean {
        if (lastInteractionMs <= 0L) return false
        return (nowMs - lastInteractionMs) >= timeoutMs
    }

    fun canEnableCoverWhileOpenToggle(
        dualScreenStatus: DualScreenSupportState,
        hasRearOrPresentationCandidate: Boolean
    ): Boolean {
        return dualScreenStatus == DualScreenSupportState.AVAILABLE ||
            dualScreenStatus == DualScreenSupportState.ACTIVE ||
            hasRearOrPresentationCandidate
    }

    /** Returns true only when hardware exposes foldable hinge/feature, rear WindowArea, or multiple internal displays. */
    fun isFoldableDevice(
        hasFoldingFeature: Boolean,
        hasHingeSensor: Boolean,
        dualScreenStatus: DualScreenSupportState,
        rearDisplayStatus: DualScreenSupportState,
        internalDisplayCount: Int
    ): Boolean {
        return hasFoldingFeature ||
            hasHingeSensor ||
            dualScreenStatus != DualScreenSupportState.UNSUPPORTED ||
            rearDisplayStatus != DualScreenSupportState.UNSUPPORTED ||
            internalDisplayCount > 1
    }

    /** Header quick toggle appears only when unfolded on a foldable device. */
    fun isCoverQuickToggleVisible(
        isFoldableDevice: Boolean,
        isCompact: Boolean
    ): Boolean = isFoldableDevice && !isCompact

    /** Header quick toggle highlights when Fold & Book Cover mode or an outer session is live. */
    fun isCoverQuickToggleActive(
        isFoldableDevice: Boolean,
        foldModeEnabled: Boolean,
        activeBackend: ActiveCoverBackend
    ): Boolean = isFoldableDevice && (foldModeEnabled || activeBackend != ActiveCoverBackend.NONE)

    fun formatDisplayProbeReport(snapshot: DisplayProbeSnapshot): String {
        val sb = StringBuilder()
        sb.appendLine("=== BORI-DEX FOLD & DISPLAY PROBE ===")
        sb.appendLine("Time: ${snapshot.timestamp}")
        sb.appendLine("Device: ${snapshot.deviceManufacturer} ${snapshot.deviceModel} (Android ${snapshot.androidRelease}, API ${snapshot.sdkInt})")
        sb.appendLine("Window: ${snapshot.windowWidthDp}x${snapshot.windowHeightDp} dp | Posture: ${snapshot.foldPosture.label}")
        sb.appendLine(
            "Hinge Sensor: " + if (snapshot.hasHingeSensor) {
                "Present (${snapshot.hingeAngleDeg?.let { "${it.toInt()}°" } ?: "pending"})"
            } else {
                "Not exposed"
            }
        )
        sb.appendLine("WindowArea DUAL_SCREEN (PRESENT_ON_AREA): ${snapshot.dualScreenStatus.label}")
        sb.appendLine("WindowArea REAR_DISPLAY (TRANSFER_TO_AREA): ${snapshot.rearDisplayStatus.label}")
        sb.appendLine("Displays [DEFAULT] (${snapshot.defaultDisplays.size}):")
        snapshot.defaultDisplays.forEach { d ->
            sb.appendLine("  - id=${d.displayId} name='${d.name}' state=${d.state} ${d.widthPx}x${d.heightPx} flags=0x${d.flags.toString(16)} pres=${d.isPresentation}")
        }
        sb.appendLine("Displays [PRESENTATION] (${snapshot.presentationDisplays.size}):")
        snapshot.presentationDisplays.forEach { d ->
            sb.appendLine("  - id=${d.displayId} name='${d.name}' state=${d.state} ${d.widthPx}x${d.heightPx}")
        }
        sb.appendLine("Displays [REAR] (${snapshot.rearCategoryDisplays.size}):")
        snapshot.rearCategoryDisplays.forEach { d ->
            sb.appendLine("  - id=${d.displayId} name='${d.name}' state=${d.state} ${d.widthPx}x${d.heightPx}")
        }
        sb.appendLine("Displays [ALL_INCLUDING_DISABLED] (${snapshot.allIncludingDisabledDisplays.size}):")
        snapshot.allIncludingDisabledDisplays.forEach { d ->
            sb.appendLine("  - id=${d.displayId} name='${d.name}' state=${d.state} ${d.widthPx}x${d.heightPx} pres=${d.isPresentation}")
        }
        if (snapshot.probeNotes.isNotEmpty()) {
            sb.appendLine("Notes:")
            snapshot.probeNotes.forEach { sb.appendLine("  * $it") }
        }
        return sb.toString().trimEnd()
    }
}

private class CoverPresentationLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    fun start() {
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun destroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}

private class BoriCoverPresentation(
    outerContext: Context,
    display: Display,
    private val contentProvider: @Composable () -> Unit
) : Presentation(outerContext, display) {
    private var lifecycleOwner: CoverPresentationLifecycleOwner? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val owner = CoverPresentationLifecycleOwner()
        owner.start()
        lifecycleOwner = owner

        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                contentProvider()
            }
        }
        setContentView(composeView)
    }

    override fun dismiss() {
        lifecycleOwner?.destroy()
        lifecycleOwner = null
        super.dismiss()
    }
}

@OptIn(ExperimentalWindowApi::class)
class FoldableDisplayController(
    private val activity: ComponentActivity,
    private val coverContentProvider: @Composable () -> Unit,
    private val onStateUpdated: (
        isFoldableDevice: Boolean,
        posture: FoldPosture,
        dualScreenStatus: DualScreenSupportState,
        rearDisplayStatus: DualScreenSupportState,
        hasPresentationCandidate: Boolean,
        activeBackend: ActiveCoverBackend,
        hingeAngleDeg: Float?,
        statusMessage: String?
    ) -> Unit,
    private val onProbeReportUpdated: (String) -> Unit,
    private val onCoverStartFallback: ((String) -> Unit)? = null
) : WindowAreaPresentationSessionCallback {

    companion object {
        private const val TAG = "BoriDexDisplays"
    }

    private val displayExecutor: Executor = ContextCompat.getMainExecutor(activity)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val displayManager = activity.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val sensorManager = activity.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val hingeSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE)

    private var windowAreaController: WindowAreaController? = null
    private var rearAreaInfo: WindowAreaInfo? = null
    private var activeWindowAreaSession: WindowAreaSession? = null
    private var windowAreaLifecycleOwner: CoverPresentationLifecycleOwner? = null
    private var activePresentation: BoriCoverPresentation? = null
    private var pendingStartFallbackRunnable: Runnable? = null

    private var currentPosture: FoldPosture = FoldPosture.COMPACT_CLOSED
    private var currentDualScreenStatus: DualScreenSupportState = DualScreenSupportState.UNSUPPORTED
    private var currentRearStatus: DualScreenSupportState = DualScreenSupportState.UNSUPPORTED
    private var currentHasFoldingFeature: Boolean = false
    private var currentInternalDisplayCount: Int = 1
    private var currentHasPresentationCandidate: Boolean = false
    private var currentBackend: ActiveCoverBackend = ActiveCoverBackend.NONE
    private var currentHingeAngle: Float? = null
    private var lastHingeEmitMs: Long = 0L
    private var lastHingeEmittedDeg: Float = -100f
    private var lastStatusMessage: String? = null
    private var hasLoggedInitialAreaProbe: Boolean = false

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {
            refreshPresentationCandidateState()
        }

        override fun onDisplayRemoved(displayId: Int) {
            if (activePresentation?.display?.displayId == displayId) {
                closeCoverSession("Secondary display removed")
            }
            refreshPresentationCandidateState()
        }

        override fun onDisplayChanged(displayId: Int) {
            refreshPresentationCandidateState()
        }
    }

    private val hingeListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val angle = event.values.firstOrNull() ?: return
            val now = System.currentTimeMillis()
            if (now - lastHingeEmitMs < 120L && abs(angle - lastHingeEmittedDeg) < 4f) return
            lastHingeEmitMs = now
            lastHingeEmittedDeg = angle
            currentHingeAngle = angle
            emitState()
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    fun initialize() {
        val initialBounds = WindowMetricsCalculator.getOrCreate()
            .computeCurrentWindowMetrics(activity)
            .bounds
        val initialDensity = activity.resources.displayMetrics.density.coerceAtLeast(1f)
        currentPosture = FoldableDecisionHelper.classifyFoldPosture(
            windowWidthDp = (initialBounds.width() / initialDensity).toInt(),
            isHalfOpened = false,
            isHorizontalHinge = false
        )
        displayManager.registerDisplayListener(displayListener, null)
        refreshPresentationCandidateState()

        val windowInfoTracker = WindowInfoTracker.getOrCreate(activity)
        activity.lifecycleScope.launch(Dispatchers.Main) {
            activity.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                windowInfoTracker.windowLayoutInfo(activity).collect { layoutInfo ->
                    val foldingFeature = layoutInfo.displayFeatures
                        .filterIsInstance<FoldingFeature>()
                        .firstOrNull()

                    val bounds = WindowMetricsCalculator.getOrCreate()
                        .computeCurrentWindowMetrics(activity)
                        .bounds
                    val density = activity.resources.displayMetrics.density.coerceAtLeast(1f)
                    val widthDp = (bounds.width() / density).toInt()

                    val isHalfOpened = foldingFeature?.state == FoldingFeature.State.HALF_OPENED
                    val isHorizontal = foldingFeature?.orientation == FoldingFeature.Orientation.HORIZONTAL
                    if (foldingFeature != null) {
                        currentHasFoldingFeature = true
                    }
                    val nextPosture = FoldableDecisionHelper.classifyFoldPosture(
                        windowWidthDp = widthDp,
                        isHalfOpened = isHalfOpened,
                        isHorizontalHinge = isHorizontal
                    )

                    val wasExpanded = currentPosture != FoldPosture.COMPACT_CLOSED
                    currentPosture = nextPosture
                    if (wasExpanded && nextPosture == FoldPosture.COMPACT_CLOSED && currentBackend != ActiveCoverBackend.NONE) {
                        closeCoverSession("Device folded")
                    } else {
                        emitState()
                    }
                }
            }
        }

        try {
            val controller = WindowAreaController.getOrCreate()
            windowAreaController = controller
            activity.lifecycleScope.launch(Dispatchers.Main) {
                activity.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    controller.windowAreaInfos
                        .map { infos ->
                            infos.firstOrNull { it.type == WindowAreaInfo.Type.TYPE_REAR_FACING }
                        }
                        .distinctUntilChanged()
                        .collect { info ->
                            rearAreaInfo = info
                            currentDualScreenStatus = mapCapabilityStatus(
                                info?.getCapability(WindowAreaCapability.Operation.OPERATION_PRESENT_ON_AREA)?.status
                            )
                            currentRearStatus = mapCapabilityStatus(
                                info?.getCapability(WindowAreaCapability.Operation.OPERATION_TRANSFER_ACTIVITY_TO_AREA)?.status
                            )
                            emitState()
                            if (!hasLoggedInitialAreaProbe) {
                                hasLoggedInitialAreaProbe = true
                                runDisplayProbe()
                            }
                        }
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "WindowAreaController unavailable on this device: ${t.message}")
            currentDualScreenStatus = DualScreenSupportState.UNSUPPORTED
            currentRearStatus = DualScreenSupportState.UNSUPPORTED
            emitState()
        }

        runDisplayProbe()
    }

    fun onResume() {
        hingeSensor?.let { sensor ->
            sensorManager?.registerListener(hingeListener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        refreshPresentationCandidateState()
    }

    fun onPause() {
        sensorManager?.unregisterListener(hingeListener)
    }

    fun onStop() {
        if (currentBackend != ActiveCoverBackend.NONE) {
            closeCoverSession("App backgrounded")
        }
    }

    fun onDestroy() {
        displayManager.unregisterDisplayListener(displayListener)
        sensorManager?.unregisterListener(hingeListener)
        closeCoverSession(null)
    }

    fun startCoverSession(optInEnabled: Boolean): CoverActionResolution {
        val resolution = FoldableDecisionHelper.resolveCoverActionMode(
            optInEnabled = optInEnabled,
            dualScreenStatus = currentDualScreenStatus,
            hasRearOrPresentationCandidate = currentHasPresentationCandidate
        )

        return when (resolution) {
            CoverActionResolution.USE_WINDOW_AREA -> {
                val controller = windowAreaController
                val token = rearAreaInfo?.token
                if (controller != null && token != null) {
                    try {
                        cancelPendingStartFallback()
                        controller.presentContentOnWindowArea(
                            token = token,
                            activity = activity,
                            executor = displayExecutor,
                            windowAreaPresentationSessionCallback = this
                        )
                        val fallbackRunnable = Runnable {
                            if (currentBackend == ActiveCoverBackend.NONE && activeWindowAreaSession == null) {
                                val fallbackMsg = "Cover display did not wake on this OS build — using Front + Entry split."
                                Log.w(TAG, fallbackMsg)
                                lastStatusMessage = fallbackMsg
                                emitState()
                                onCoverStartFallback?.invoke(fallbackMsg)
                            }
                        }
                        pendingStartFallbackRunnable = fallbackRunnable
                        mainHandler.postDelayed(fallbackRunnable, FoldableDecisionHelper.COVER_START_TIMEOUT_MS)
                        lastStatusMessage = "Starting dual-screen cover session..."
                        emitState()
                        CoverActionResolution.USE_WINDOW_AREA
                    } catch (t: Throwable) {
                        cancelPendingStartFallback()
                        Log.e(TAG, "presentContentOnWindowArea failed: ${t.message}", t)
                        lastStatusMessage = "Dual-screen failed (${t.javaClass.simpleName}) — switched to Front + Entry inner split."
                        emitState()
                        CoverActionResolution.FALLBACK_INNER_SPLIT
                    }
                } else {
                    lastStatusMessage = "Dual-screen token unavailable — switched to Front + Entry inner split."
                    emitState()
                    CoverActionResolution.FALLBACK_INNER_SPLIT
                }
            }

            CoverActionResolution.USE_PRESENTATION -> {
                val targetDisplay = findSecondaryPresentationDisplay()
                if (targetDisplay != null) {
                    try {
                        activePresentation?.dismiss()
                        val presentation = BoriCoverPresentation(activity, targetDisplay, coverContentProvider)
                        presentation.show()
                        activePresentation = presentation
                        currentBackend = ActiveCoverBackend.PRESENTATION
                        lastStatusMessage = "Showing on secondary display (${targetDisplay.name})."
                        emitState()
                        CoverActionResolution.USE_PRESENTATION
                    } catch (t: Throwable) {
                        Log.e(TAG, "Presentation.show() failed on display ${targetDisplay.displayId}: ${t.message}", t)
                        activePresentation = null
                        currentBackend = ActiveCoverBackend.NONE
                        lastStatusMessage = "Presentation blocked (${t.javaClass.simpleName}) — switched to Front + Entry inner split."
                        emitState()
                        CoverActionResolution.FALLBACK_INNER_SPLIT
                    }
                } else {
                    lastStatusMessage = "No secondary presentation display active — switched to Front + Entry inner split."
                    emitState()
                    CoverActionResolution.FALLBACK_INNER_SPLIT
                }
            }

            CoverActionResolution.FALLBACK_INNER_SPLIT -> {
                lastStatusMessage = if (!optInEnabled) {
                    "Cover-while-open opt-in is OFF — showing Front + Entry on this screen."
                } else {
                    "Dual-screen cover mode is unsupported while unfolded — showing Front + Entry on this screen."
                }
                emitState()
                CoverActionResolution.FALLBACK_INNER_SPLIT
            }
        }
    }

    fun startRearDisplayTransfer(): Boolean {
        val controller = windowAreaController ?: return false
        val token = rearAreaInfo?.token ?: return false
        if (currentRearStatus != DualScreenSupportState.AVAILABLE) {
            lastStatusMessage = "Rear display transfer unavailable (${currentRearStatus.label})."
            emitState()
            return false
        }
        return try {
            controller.transferActivityToWindowArea(
                token = token,
                activity = activity,
                executor = displayExecutor,
                windowAreaSessionCallback = object : androidx.window.area.WindowAreaSessionCallback {
                    override fun onSessionStarted(session: WindowAreaSession) {
                        lastStatusMessage = "Rear display mode active (inner screen off)."
                        emitState()
                    }

                    override fun onSessionEnded(t: Throwable?) {
                        lastStatusMessage = if (t != null) "Rear display ended: ${t.message}" else "Returned from rear display."
                        emitState()
                    }
                }
            )
            true
        } catch (t: Throwable) {
            Log.e(TAG, "transferActivityToWindowArea failed: ${t.message}", t)
            lastStatusMessage = "Rear display transfer failed: ${t.javaClass.simpleName}"
            emitState()
            false
        }
    }

    private fun cancelPendingStartFallback() {
        pendingStartFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingStartFallbackRunnable = null
    }

    fun closeCoverSession(reason: String? = null) {
        cancelPendingStartFallback()
        try {
            activeWindowAreaSession?.close()
        } catch (t: Throwable) {
            Log.w(TAG, "Error closing WindowAreaSession: ${t.message}")
        }
        activeWindowAreaSession = null
        windowAreaLifecycleOwner?.destroy()
        windowAreaLifecycleOwner = null

        try {
            activePresentation?.dismiss()
        } catch (t: Throwable) {
            Log.w(TAG, "Error dismissing Presentation: ${t.message}")
        }
        activePresentation = null

        currentBackend = ActiveCoverBackend.NONE
        if (reason != null) {
            lastStatusMessage = reason
        }
        emitState()
    }

    override fun onSessionStarted(session: WindowAreaSessionPresenter) {
        cancelPendingStartFallback()
        activeWindowAreaSession = session
        currentBackend = ActiveCoverBackend.WINDOW_AREA
        lastStatusMessage = "Showing on the cover screen — for the person facing you."
        try {
            windowAreaLifecycleOwner?.destroy()
            val owner = CoverPresentationLifecycleOwner().also { it.start() }
            windowAreaLifecycleOwner = owner
            session.setContentView(
                ComposeView(session.context).apply {
                    keepScreenOn = true
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                    setViewTreeLifecycleOwner(owner)
                    setViewTreeViewModelStoreOwner(owner)
                    setViewTreeSavedStateRegistryOwner(owner)
                    setContent {
                        coverContentProvider()
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Failed setting WindowAreaSessionPresenter content: ${t.message}", t)
            closeCoverSession("Cover compose error: ${t.javaClass.simpleName}")
            return
        }
        emitState()
    }

    override fun onSessionEnded(t: Throwable?) {
        cancelPendingStartFallback()
        if (t != null) {
            Log.e(TAG, "Dual-screen session ended with error: ${t.message}", t)
            lastStatusMessage = "Cover session ended: ${t.message}"
        } else {
            lastStatusMessage = "Cover session closed."
        }
        windowAreaLifecycleOwner?.destroy()
        windowAreaLifecycleOwner = null
        activeWindowAreaSession = null
        currentBackend = ActiveCoverBackend.NONE
        emitState()
    }

    override fun onContainerVisibilityChanged(isVisible: Boolean) {
        Log.d(TAG, "onContainerVisibilityChanged. isVisible=$isVisible")
    }

    fun runDisplayProbe(): String {
        val notes = mutableListOf<String>()
        val defaultDisplays = safeListDisplays(null, notes, "DEFAULT")
        val presDisplays = safeListDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION, notes, "PRESENTATION")
        val rearDisplays = safeListDisplays(FoldableDecisionHelper.DISPLAY_CATEGORY_REAR_NAME, notes, "REAR")
        val allDisplays = safeListDisplays(FoldableDecisionHelper.DISPLAY_CATEGORY_ALL_INCLUDING_DISABLED_NAME, notes, "ALL_INCLUDING_DISABLED")

        val bounds = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(activity).bounds
        val density = activity.resources.displayMetrics.density.coerceAtLeast(1f)
        val snapshot = DisplayProbeSnapshot(
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()),
            deviceManufacturer = Build.MANUFACTURER,
            deviceModel = Build.MODEL,
            androidRelease = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            windowWidthDp = (bounds.width() / density).toInt(),
            windowHeightDp = (bounds.height() / density).toInt(),
            foldPosture = currentPosture,
            hingeAngleDeg = currentHingeAngle,
            hasHingeSensor = hingeSensor != null,
            dualScreenStatus = currentDualScreenStatus,
            rearDisplayStatus = currentRearStatus,
            defaultDisplays = defaultDisplays,
            presentationDisplays = presDisplays,
            rearCategoryDisplays = rearDisplays,
            allIncludingDisabledDisplays = allDisplays,
            probeNotes = notes
        )

        val formatted = FoldableDecisionHelper.formatDisplayProbeReport(snapshot)
        Log.d(TAG, formatted)
        onProbeReportUpdated(formatted)
        return formatted
    }

    private fun refreshPresentationCandidateState() {
        currentInternalDisplayCount = try {
            displayManager.getDisplays(FoldableDecisionHelper.DISPLAY_CATEGORY_ALL_INCLUDING_DISABLED_NAME)
                .count { d ->
                    (d.flags and Display.FLAG_PRESENTATION) == 0 && (
                        d.displayId == Display.DEFAULT_DISPLAY ||
                            d.name.contains("Built-in", ignoreCase = true) ||
                            d.name.contains("Cover", ignoreCase = true) ||
                            d.name.contains("Outer", ignoreCase = true) ||
                            d.name.contains("Sub", ignoreCase = true)
                        )
                }
                .coerceAtLeast(1)
        } catch (_: Throwable) {
            1
        }
        currentHasPresentationCandidate = findSecondaryPresentationDisplay() != null
        emitState()
    }

    private fun findSecondaryPresentationDisplay(): Display? {
        val presentationDisplays = try {
            displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).toList()
        } catch (_: Throwable) {
            emptyList()
        }
        val rearDisplays = try {
            displayManager.getDisplays(FoldableDecisionHelper.DISPLAY_CATEGORY_REAR_NAME).toList()
        } catch (_: Throwable) {
            emptyList()
        }
        val activePresentationFlagged = try {
            displayManager.displays.filter { (it.flags and Display.FLAG_PRESENTATION) != 0 }
        } catch (_: Throwable) {
            emptyList()
        }
        return (rearDisplays + presentationDisplays + activePresentationFlagged)
            .firstOrNull { it.displayId != Display.DEFAULT_DISPLAY && it.state != Display.STATE_OFF }
    }

    private fun safeListDisplays(
        category: String?,
        notes: MutableList<String>,
        label: String
    ): List<DisplayEntrySnapshot> {
        return try {
            val displays = if (category == null) {
                displayManager.displays
            } else {
                displayManager.getDisplays(category)
            }
            displays.map { d ->
                val p = android.graphics.Point()
                @Suppress("DEPRECATION")
                d.getRealSize(p)
                DisplayEntrySnapshot(
                    displayId = d.displayId,
                    name = d.name,
                    state = d.state,
                    flags = d.flags,
                    isPresentation = (d.flags and Display.FLAG_PRESENTATION) != 0,
                    widthPx = p.x,
                    heightPx = p.y
                )
            }
        } catch (t: Throwable) {
            notes.add("$label query failed: ${t.javaClass.simpleName}: ${t.message}")
            emptyList()
        }
    }

    private fun mapCapabilityStatus(status: WindowAreaCapability.Status?): DualScreenSupportState {
        return when (status) {
            WindowAreaCapability.Status.WINDOW_AREA_STATUS_AVAILABLE -> DualScreenSupportState.AVAILABLE
            WindowAreaCapability.Status.WINDOW_AREA_STATUS_ACTIVE -> DualScreenSupportState.ACTIVE
            WindowAreaCapability.Status.WINDOW_AREA_STATUS_UNAVAILABLE -> DualScreenSupportState.UNAVAILABLE
            else -> DualScreenSupportState.UNSUPPORTED
        }
    }

    private fun emitState() {
        val isFoldable = FoldableDecisionHelper.isFoldableDevice(
            hasFoldingFeature = currentHasFoldingFeature,
            hasHingeSensor = hingeSensor != null,
            dualScreenStatus = currentDualScreenStatus,
            rearDisplayStatus = currentRearStatus,
            internalDisplayCount = currentInternalDisplayCount
        )
        onStateUpdated(
            isFoldable,
            currentPosture,
            currentDualScreenStatus,
            currentRearStatus,
            currentHasPresentationCandidate,
            currentBackend,
            currentHingeAngle,
            lastStatusMessage
        )
    }
}
