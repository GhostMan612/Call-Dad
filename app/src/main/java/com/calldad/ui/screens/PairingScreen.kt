// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
// ui/screens/PairingScreen.kt
// Location: app/src/main/java/com/calldad/ui/screens/PairingScreen.kt
package com.calldad.ui.screens

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calldad.ui.components.GiantButton
import com.calldad.ui.theme.CallGreen
import com.calldad.ui.theme.CallGreenDark
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
fun PairingScreen(
    onPaired: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PairingViewModel = pairingViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val resetTrigger by viewModel.resetTrigger.collectAsStateWithLifecycle()
    val hasPeer by viewModel.hasPeer.collectAsStateWithLifecycle()

    // Two-tap confirm for forgetting the pairing: a single giant button is
    // too easy to hit by accident on a screen a child watches over a
    // grown-up's shoulder. The screen itself sits behind ParentGate.
    var confirmUnpair by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect {
            onPaired()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CallGreenDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (val s = state) {
                is PairingUiState.CheckingModule -> {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "Getting the scanner ready…",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "This may take a moment on first use.",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }

                is PairingUiState.Loading -> {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "Getting ready…",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }

                is PairingUiState.Ready -> {
                    Text(
                        text = "Show this to the other device",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Image(
                        bitmap = s.qrBitmap.asImageBitmap(),
                        contentDescription = "Pairing QR code",
                        modifier = Modifier
                            .size(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(8.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Now scan the other device's code",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    QrScannerView(
                        onQrDecoded = viewModel::onQrScanned,
                        resetTrigger = resetTrigger,
                        modifier = Modifier
                            .size(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    // M-05: the unpair path. Offered only when a peer is
                    // actually stored; forgetting ends any live room, clears
                    // the peer store, and restarts pairing with a fresh QR.
                    if (hasPeer) {
                        Spacer(Modifier.height(24.dp))
                        GiantButton(
                            label = if (confirmUnpair) {
                                "Tap again to forget this pairing"
                            } else {
                                "Forget this pairing"
                            },
                            icon = Icons.Filled.Delete,
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = Color.White,
                            minHeight = 96.dp,
                            onClick = {
                                if (confirmUnpair) {
                                    confirmUnpair = false
                                    viewModel.forgetPairing()
                                } else {
                                    confirmUnpair = true
                                }
                            }
                        )
                        if (confirmUnpair) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "This forgets the paired phone. " +
                                    "You will need to pair again from the start.",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is PairingUiState.Waiting -> {
                    Text(
                        text = "Got it! Now let the other phone scan this code",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Image(
                        bitmap = s.qrBitmap.asImageBitmap(),
                        contentDescription = "Pairing QR code",
                        modifier = Modifier
                            .size(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(8.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(color = Color.White)
                }

                is PairingUiState.Error -> {
                    Text(
                        text = s.message,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    GiantButton(
                        label = "Try Again",
                        icon = Icons.Filled.Refresh,
                        onClick = viewModel::retryScanner,
                        containerColor = CallGreen
                    )
                }

                is PairingUiState.Paired -> {
                    Text(
                        text = "Paired!",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Returning home…",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Image(
                        bitmap = s.qrBitmap.asImageBitmap(),
                        contentDescription = "Pairing QR code",
                        modifier = Modifier
                            .size(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(8.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Keep this visible for the other device",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }

                else -> Unit
            }
        }
    }
}

/**
 * Entry-scoped accessor: every visit to pairing starts a fresh session
 * (new nonce, new QR). A bare viewModel() call cannot construct an
 * AndroidViewModel (no zero-arg constructor) and crashes at composition.
 */
@Composable
fun pairingViewModel(): PairingViewModel {
    val application = LocalContext.current.applicationContext as Application
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PairingViewModel(application) as T
            }
        }
    )
}

@Composable
private fun QrScannerView(
    onQrDecoded: (String) -> Unit,
    resetTrigger: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasPermission) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text(
                "Camera permission is needed to scan.",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(
                androidx.camera.view.CameraController.IMAGE_ANALYSIS
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            // Release the camera hardware when the composable leaves
            // the composition. The state transition to Paired or Error
            // removes QrScannerView from the tree while the
            // NavBackStackEntry lifecycle remains active, so the
            // controller would otherwise keep the camera LED on.
            //
            // NOTE: the method is unbind(), NOT unbindAll().
            // unbindAll() is @hide and @RestrictTo(LIBRARY_GROUP) on
            // the CameraX class. It is not callable from application
            // code.
            cameraController.unbind()
        }
    }

    var decoded by remember { mutableStateOf(false) }

    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
    }

    LaunchedEffect(resetTrigger, scanner) {
        decoded = false
        cameraController.clearImageAnalysisAnalyzer()
        cameraController.setImageAnalysisAnalyzer(
            ContextCompat.getMainExecutor(context),
            MlKitAnalyzer(
                listOf(scanner),
                ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED,
                ContextCompat.getMainExecutor(context)
            ) { result ->
                if (decoded) return@MlKitAnalyzer
                val barcodes = result?.getValue(scanner)
                val raw = barcodes?.firstOrNull()?.rawValue
                if (!raw.isNullOrBlank()) {
                    decoded = true
                    onQrDecoded(raw)
                }
            }
        )
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).also { preview ->
                preview.controller = cameraController
                cameraController.bindToLifecycle(lifecycleOwner)
            }
        }
    )
}
