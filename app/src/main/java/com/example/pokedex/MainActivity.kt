package com.example.pokedex

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.pokedex.data.PokemonMapHabitatRepository
import com.example.pokedex.fold.ActiveCoverBackend
import com.example.pokedex.fold.CoverActionResolution
import com.example.pokedex.fold.FoldableDisplayController
import com.example.pokedex.ui.CoverScreenContent
import com.example.pokedex.ui.PokedexScreen
import com.example.pokedex.viewmodel.PokedexViewModel

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {

    private val darkColors = darkColorScheme(
        surface = Color(0xFF222222),
        onSurface = Color.White,
        surfaceContainer = Color(0xFF222222),
        surfaceContainerHigh = Color(0xFF2C2C2C),
        surfaceContainerHighest = Color(0xFF333333)
    )

    private lateinit var sharedViewModel: PokedexViewModel
    private lateinit var foldableController: FoldableDisplayController

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // The Pokedex is always rendered; the scanner shows its own camera prompt if denied.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        PokemonMapHabitatRepository.init(applicationContext)

        sharedViewModel = ViewModelProvider(this)[PokedexViewModel::class.java]
        foldableController = FoldableDisplayController(
            activity = this,
            coverContentProvider = {
                MaterialTheme(colorScheme = darkColors) {
                    CoverScreenContent(viewModel = sharedViewModel, isExternalCoverSurface = true)
                }
            },
            onStateUpdated = { isFoldable, posture, dualStatus, rearStatus, hasPres, backend, angle, msg ->
                sharedViewModel.updateFoldableHardwareState(
                    isFoldableDevice = isFoldable,
                    posture = posture,
                    dualScreenStatus = dualStatus,
                    rearDisplayStatus = rearStatus,
                    hasPresentationCandidate = hasPres,
                    activeBackend = backend,
                    hingeAngleDeg = angle,
                    statusMessage = msg
                )
            },
            onProbeReportUpdated = { report ->
                sharedViewModel.updateDisplayProbeReport(report)
            },
            onCoverStartFallback = {
                runOnUiThread {
                    if (sharedViewModel.foldModeEnabled.value) {
                        sharedViewModel.setInnerSplitEnabled(true)
                    }
                }
            }
        )
        sharedViewModel.onCoverSessionTimedOut = {
            runOnUiThread {
                foldableController.closeCoverSession("Cover session timed out after 5 minutes.")
            }
        }
        foldableController.initialize()

        renderPokedexContent()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun renderPokedexContent() {
        setContent {
            MaterialTheme(colorScheme = darkColors) {
                PokedexScreen(
                    viewModel = sharedViewModel,
                    onQuickToggleCoverMode = {
                        val isCurrentlyActive = sharedViewModel.foldModeEnabled.value ||
                            sharedViewModel.activeCoverBackend.value != ActiveCoverBackend.NONE
                        if (isCurrentlyActive) {
                            foldableController.closeCoverSession("Cover session closed.")
                            sharedViewModel.setFoldModeEnabled(false)
                        } else {
                            sharedViewModel.setFoldModeEnabled(true)
                            sharedViewModel.setCoverDualScreenOptIn(true)
                            val resolution = foldableController.startCoverSession(optInEnabled = true)
                            if (resolution == CoverActionResolution.FALLBACK_INNER_SPLIT) {
                                sharedViewModel.setInnerSplitEnabled(true)
                            } else {
                                sharedViewModel.startCoverTimeoutMonitor {
                                    runOnUiThread {
                                        foldableController.closeCoverSession("Cover session timed out after 5 minutes.")
                                    }
                                }
                            }
                        }
                    },
                    onToggleCoverSession = {
                        if (sharedViewModel.activeCoverBackend.value != ActiveCoverBackend.NONE) {
                            foldableController.closeCoverSession("Cover session closed.")
                        } else {
                            val resolution = foldableController.startCoverSession(
                                optInEnabled = sharedViewModel.coverDualScreenOptIn.value
                            )
                            if (resolution == CoverActionResolution.FALLBACK_INNER_SPLIT) {
                                sharedViewModel.setInnerSplitEnabled(true)
                            } else {
                                sharedViewModel.startCoverTimeoutMonitor {
                                    runOnUiThread {
                                        foldableController.closeCoverSession("Cover session timed out after 5 minutes.")
                                    }
                                }
                            }
                        }
                    },
                    onCloseCoverSession = {
                        foldableController.closeCoverSession("Cover session closed.")
                    },
                    onStartRearDisplayTransfer = {
                        foldableController.startRearDisplayTransfer()
                    },
                    onRunDisplayProbe = {
                        foldableController.runDisplayProbe()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::foldableController.isInitialized) {
            foldableController.onResume()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::foldableController.isInitialized) {
            foldableController.onPause()
        }
    }

    override fun onStop() {
        super.onStop()
        if (::foldableController.isInitialized) {
            foldableController.onStop()
        }
    }

    override fun onDestroy() {
        if (::sharedViewModel.isInitialized) {
            sharedViewModel.onCoverSessionTimedOut = null
        }
        if (::foldableController.isInitialized) {
            foldableController.onDestroy()
        }
        super.onDestroy()
    }
}
