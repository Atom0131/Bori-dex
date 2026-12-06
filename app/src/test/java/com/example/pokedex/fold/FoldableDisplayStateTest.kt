package com.example.pokedex.fold

import com.example.pokedex.ui.computeDexProgressFraction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldableDisplayStateTest {

    @Test
    fun `classifyFoldPosture detects compact cover, flat, tabletop, and book postures`() {
        assertEquals(
            FoldPosture.COMPACT_CLOSED,
            FoldableDecisionHelper.classifyFoldPosture(
                windowWidthDp = 412,
                isHalfOpened = false,
                isHorizontalHinge = false
            )
        )
        assertEquals(
            FoldPosture.FLAT_EXPANDED,
            FoldableDecisionHelper.classifyFoldPosture(
                windowWidthDp = 720,
                isHalfOpened = false,
                isHorizontalHinge = false
            )
        )
        assertEquals(
            FoldPosture.HALF_OPENED_HORIZONTAL,
            FoldableDecisionHelper.classifyFoldPosture(
                windowWidthDp = 720,
                isHalfOpened = true,
                isHorizontalHinge = true
            )
        )
        assertEquals(
            FoldPosture.HALF_OPENED_VERTICAL,
            FoldableDecisionHelper.classifyFoldPosture(
                windowWidthDp = 720,
                isHalfOpened = true,
                isHorizontalHinge = false
            )
        )
    }

    @Test
    fun `resolveCoverActionMode honors optIn default OFF and unsupported fallback`() {
        assertEquals(
            CoverActionResolution.FALLBACK_INNER_SPLIT,
            FoldableDecisionHelper.resolveCoverActionMode(
                optInEnabled = false,
                dualScreenStatus = DualScreenSupportState.AVAILABLE,
                hasRearOrPresentationCandidate = true
            )
        )
        assertEquals(
            CoverActionResolution.USE_WINDOW_AREA,
            FoldableDecisionHelper.resolveCoverActionMode(
                optInEnabled = true,
                dualScreenStatus = DualScreenSupportState.AVAILABLE,
                hasRearOrPresentationCandidate = true
            )
        )
        assertEquals(
            CoverActionResolution.USE_PRESENTATION,
            FoldableDecisionHelper.resolveCoverActionMode(
                optInEnabled = true,
                dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
                hasRearOrPresentationCandidate = true
            )
        )
        assertEquals(
            CoverActionResolution.FALLBACK_INNER_SPLIT,
            FoldableDecisionHelper.resolveCoverActionMode(
                optInEnabled = true,
                dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
                hasRearOrPresentationCandidate = false
            )
        )
    }

    @Test
    fun `canEnableCoverWhileOpenToggle is disabled when both WindowArea and Presentation are unavailable`() {
        assertFalse(
            FoldableDecisionHelper.canEnableCoverWhileOpenToggle(
                dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
                hasRearOrPresentationCandidate = false
            )
        )
        assertFalse(
            FoldableDecisionHelper.canEnableCoverWhileOpenToggle(
                dualScreenStatus = DualScreenSupportState.UNAVAILABLE,
                hasRearOrPresentationCandidate = false
            )
        )
        assertTrue(
            FoldableDecisionHelper.canEnableCoverWhileOpenToggle(
                dualScreenStatus = DualScreenSupportState.AVAILABLE,
                hasRearOrPresentationCandidate = false
            )
        )
        assertTrue(
            FoldableDecisionHelper.canEnableCoverWhileOpenToggle(
                dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
                hasRearOrPresentationCandidate = true
            )
        )
    }

    @Test
    fun `isSessionTimedOut enforces 5 minute cover timeout`() {
        val t0 = 1_000_000L
        assertFalse(FoldableDecisionHelper.isSessionTimedOut(0L, t0 + 500_000L))
        assertFalse(FoldableDecisionHelper.isSessionTimedOut(t0, t0 + 299_999L))
        assertTrue(FoldableDecisionHelper.isSessionTimedOut(t0, t0 + 300_000L))
    }

    @Test
    fun `formatDisplayProbeReport includes device, capability statuses, and display lists`() {
        val snapshot = DisplayProbeSnapshot(
            timestamp = "2026-11-14 16:40:00",
            deviceManufacturer = "samsung",
            deviceModel = "SM-F971U",
            androidRelease = "17",
            sdkInt = 37,
            windowWidthDp = 768,
            windowHeightDp = 920,
            foldPosture = FoldPosture.FLAT_EXPANDED,
            hingeAngleDeg = 180f,
            hasHingeSensor = true,
            dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
            rearDisplayStatus = DualScreenSupportState.AVAILABLE,
            defaultDisplays = listOf(
                DisplayEntrySnapshot(0, "Built-in Screen", 2, 0x1, false, 1848, 2448)
            ),
            presentationDisplays = emptyList(),
            rearCategoryDisplays = emptyList(),
            allIncludingDisabledDisplays = listOf(
                DisplayEntrySnapshot(0, "Built-in Screen", 2, 0x1, false, 1848, 2448),
                DisplayEntrySnapshot(1, "Cover Screen", 1, 0x0, false, 1248, 1972)
            ),
            probeNotes = listOf("Dual-screen unsupported")
        )
        val report = FoldableDecisionHelper.formatDisplayProbeReport(snapshot)
        assertTrue(report.contains("SM-F971U"))
        assertTrue(report.contains("WindowArea DUAL_SCREEN (PRESENT_ON_AREA): UNSUPPORTED"))
        assertTrue(report.contains("WindowArea REAR_DISPLAY (TRANSFER_TO_AREA): AVAILABLE"))
        assertTrue(report.contains("Cover Screen"))
        assertTrue(report.contains("Dual-screen unsupported"))
    }

    @Test
    fun `formatPostureBadgeLabel formats live hinge angle for book spread and fallback labels`() {
        assertEquals(
            "BOOK SPREAD • 90°",
            FoldableDecisionHelper.formatPostureBadgeLabel(
                posture = FoldPosture.HALF_OPENED_VERTICAL,
                hingeAngleDeg = 90.4f
            )
        )
        assertEquals(
            "HALF-OPEN (TABLETOP)",
            FoldableDecisionHelper.formatPostureBadgeLabel(
                posture = FoldPosture.HALF_OPENED_HORIZONTAL,
                hingeAngleDeg = 114.6f
            )
        )
        assertEquals(
            "HALF-OPEN (BOOK)",
            FoldableDecisionHelper.formatPostureBadgeLabel(
                posture = FoldPosture.HALF_OPENED_VERTICAL,
                hingeAngleDeg = null
            )
        )
        assertEquals(
            "FLAT / UNFOLDED",
            FoldableDecisionHelper.formatPostureBadgeLabel(
                posture = FoldPosture.FLAT_EXPANDED,
                hingeAngleDeg = 180f
            )
        )
    }

    @Test
    fun `computeDexProgressFraction clamps valid and edge ids across 1025 total`() {
        assertEquals(1f / 1025f, computeDexProgressFraction(1), 0.0001f)
        assertEquals(1f, computeDexProgressFraction(1025), 0.0001f)
        assertEquals(0f, computeDexProgressFraction(0), 0.0001f)
        assertEquals(1f, computeDexProgressFraction(1500), 0.0001f)
        assertEquals(0f, computeDexProgressFraction(25, totalCount = 0), 0.0001f)
    }

    @Test
    fun `isFoldableDevice detects non-foldables vs foldables cleanly`() {
        // Non-foldable slab phone or standard wide tablet: 1 internal display, no hinge, no WindowArea
        assertFalse(
            FoldableDecisionHelper.isFoldableDevice(
                hasFoldingFeature = false,
                hasHingeSensor = false,
                dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
                rearDisplayStatus = DualScreenSupportState.UNSUPPORTED,
                internalDisplayCount = 1
            )
        )
        // Foldable with hinge sensor even when folded/closed without active FoldingFeature
        assertTrue(
            FoldableDecisionHelper.isFoldableDevice(
                hasFoldingFeature = false,
                hasHingeSensor = true,
                dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
                rearDisplayStatus = DualScreenSupportState.UNSUPPORTED,
                internalDisplayCount = 1
            )
        )
        // Foldable exposing FoldingFeature when unfolded
        assertTrue(
            FoldableDecisionHelper.isFoldableDevice(
                hasFoldingFeature = true,
                hasHingeSensor = false,
                dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
                rearDisplayStatus = DualScreenSupportState.UNSUPPORTED,
                internalDisplayCount = 1
            )
        )
        // Foldable exposing dual-screen/rear WindowArea or multiple internal displays
        assertTrue(
            FoldableDecisionHelper.isFoldableDevice(
                hasFoldingFeature = false,
                hasHingeSensor = false,
                dualScreenStatus = DualScreenSupportState.AVAILABLE,
                rearDisplayStatus = DualScreenSupportState.UNSUPPORTED,
                internalDisplayCount = 1
            )
        )
        assertTrue(
            FoldableDecisionHelper.isFoldableDevice(
                hasFoldingFeature = false,
                hasHingeSensor = false,
                dualScreenStatus = DualScreenSupportState.UNSUPPORTED,
                rearDisplayStatus = DualScreenSupportState.UNSUPPORTED,
                internalDisplayCount = 2
            )
        )
    }

    @Test
    fun `cover quick toggle visibility and active state gate to unfolded foldables`() {
        assertFalse(FoldableDecisionHelper.isCoverQuickToggleVisible(isFoldableDevice = false, isCompact = false))
        assertFalse(FoldableDecisionHelper.isCoverQuickToggleVisible(isFoldableDevice = true, isCompact = true))
        assertTrue(FoldableDecisionHelper.isCoverQuickToggleVisible(isFoldableDevice = true, isCompact = false))

        assertFalse(
            FoldableDecisionHelper.isCoverQuickToggleActive(
                isFoldableDevice = true,
                foldModeEnabled = false,
                activeBackend = ActiveCoverBackend.NONE
            )
        )
        assertTrue(
            FoldableDecisionHelper.isCoverQuickToggleActive(
                isFoldableDevice = true,
                foldModeEnabled = true,
                activeBackend = ActiveCoverBackend.NONE
            )
        )
        assertTrue(
            FoldableDecisionHelper.isCoverQuickToggleActive(
                isFoldableDevice = true,
                foldModeEnabled = false,
                activeBackend = ActiveCoverBackend.WINDOW_AREA
            )
        )
    }
}
