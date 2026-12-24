package com.halo.cea

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.halo.cea.auth.SteamLoginScreen
import com.halo.cea.controls.TouchControlsOverlay
import com.halo.cea.downloader.SteamDepotDownloader
import com.halo.cea.model.ControlAction
import com.halo.cea.model.GraphicsMode
import com.halo.cea.model.QualityPreset
import com.halo.cea.model.TouchButtonConfig
import com.halo.cea.ui.HaloLauncherMenu
import com.halo.cea.ui.SteamDownloadDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AppScreen { LAUNCHER_MENU, STEAM_LOGIN, IN_GAME, HUD_EDITOR }

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableTrueFullscreen()

        setContent {
            val scope = rememberCoroutineScope()

            var currentScreen by remember { mutableStateOf(AppScreen.LAUNCHER_MENU) }
            var graphicsMode by remember { mutableStateOf(GraphicsMode.CLASSIC) }
            var qualityPreset by remember { mutableStateOf(QualityPreset.MEDIUM) }
            var buttons by remember { mutableStateOf(defaultButtons()) }

            // Estado real de Steam y descarga
            var steamIdInput by remember { mutableStateOf("") }
            var isSteamLinked by remember { mutableStateOf(false) }
            var isGameDownloaded by remember { mutableStateOf(false) }
            var isDownloading by remember { mutableStateOf(false) }
            var showDownloadDialog by remember { mutableStateOf(false) }
            var downloadProgress by remember { mutableFloatStateOf(0f) }
            var downloadStatus by remember { mutableStateOf("") }
            var downloadSizeLabel by remember { mutableStateOf("0.00 / 9.20 GB") }

            // Mensaje solo-texto en la esquina (se oculta a los 10 segundos)
            var cornerMessage by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(cornerMessage) {
                if (cornerMessage != null) {
                    delay(10_000L)
                    cornerMessage = null
                }
            }

            when (currentScreen) {
                AppScreen.LAUNCHER_MENU -> {
                    HaloLauncherMenu(
                        isSteamLinked = isSteamLinked,
                        steamIdInput = steamIdInput,
                        isGameDownloaded = isGameDownloaded,
                        isDownloading = isDownloading,
                        downloadProgress = downloadProgress,
                        downloadStatus = downloadStatus,
                        downloadSizeLabel = downloadSizeLabel,
                        graphicsMode = graphicsMode,
                        qualityPreset = qualityPreset,
                        onSteamIdChange = { steamIdInput = it },
                        onSteamSignIn = {
                            currentScreen = AppScreen.STEAM_LOGIN
                        },
                        onDownloadGame = {
                            showDownloadDialog = true
                        },
                        onGraphicsModeChange = { graphicsMode = it },
                        onQualityPresetChange = { qualityPreset = it },
                        onOpenHudEditor = { currentScreen = AppScreen.HUD_EDITOR },
                        onPlay = {
                            currentScreen = AppScreen.IN_GAME
                            cornerMessage = "Gráficos: ${graphicsMode.name}"
                        }
                    )

                    if (showDownloadDialog) {
                        SteamDownloadDialog(
                            onDismiss = { showDownloadDialog = false },
                            onConfirm = { user, pass, _ ->
                                showDownloadDialog = false
                                isDownloading = true
                                downloadStatus = "Iniciando descarga..."
                                scope.launch {
                                    val ok = SteamDepotDownloader.downloadHaloCEAnniversary(
                                        context = this@MainActivity,
                                        username = user,
                                        password = pass,
                                        onProgress = { progress, status ->
                                            downloadProgress = progress
                                            downloadStatus = status
                                            downloadSizeLabel = String.format("%.2f / 9.20 GB", 9.20f * progress)
                                        },
                                        onError = { error ->
                                            isDownloading = false
                                            downloadStatus = error
                                            cornerMessage = error
                                        }
                                    )
                                    isDownloading = false
                                    if (ok) {
                                        isGameDownloaded = true
                                        downloadProgress = 1f
                                        downloadSizeLabel = "9.20 / 9.20 GB"
                                        downloadStatus = "Descarga completada"
                                        cornerMessage = "Halo CE Anniversary descargado"
                                    }
                                }
                            }
                        )
                    }
                }

                AppScreen.STEAM_LOGIN -> {
                    SteamLoginScreen(
                        onSteamIdCaptured = { capturedId ->
                            steamIdInput = capturedId
                            isSteamLinked = true
                            currentScreen = AppScreen.LAUNCHER_MENU
                            cornerMessage = "Steam vinculado: $capturedId"
                        },
                        onCancel = {
                            currentScreen = AppScreen.LAUNCHER_MENU
                        }
                    )
                }

                AppScreen.IN_GAME, AppScreen.HUD_EDITOR -> {
                    val isEditMode = currentScreen == AppScreen.HUD_EDITOR

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black) // Aquí irá la SurfaceView / Vulkan del juego
                    ) {
                        // Mensaje solo texto en la esquina superior derecha (10 s)
                        cornerMessage?.let { msg ->
                            Text(
                                text = msg,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 12.dp, end = 20.dp)
                            )
                        }

                        // Solo visible en modo Configuración -> Editar HUD
                        if (isEditMode) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 12.dp)
                                    .background(Color(0xAA0A1420), RoundedCornerShape(4.dp))
                                    .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(4.dp))
                                    .clickable { currentScreen = AppScreen.LAUNCHER_MENU }
                                    .padding(horizontal = 18.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "GUARDAR HUD Y VOLVER",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Botón discreto para abrir teclado (ej. login Microsoft en MCC)
                        if (!isEditMode) {
                            Text(
                                text = "⌨",
                                color = Color.White.copy(alpha = 0.45f),
                                fontSize = 18.sp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 14.dp, bottom = 10.dp)
                                    .clickable { toggleSoftKeyboard() }
                            )
                        }

                        TouchControlsOverlay(
                            buttons = buttons,
                            isEditMode = isEditMode,
                            cameraSensitivity = 1.2f,
                            onButtonDrag = { action, dx, dy ->
                                buttons = buttons.map {
                                    if (it.action == action) it.copy(x = it.x + dx, y = it.y + dy) else it
                                }
                            },
                            onButtonPress = { action ->
                                if (action == ControlAction.TOGGLE_GRAPHICS) {
                                    graphicsMode = if (graphicsMode == GraphicsMode.CLASSIC)
                                        GraphicsMode.ANNIVERSARY else GraphicsMode.CLASSIC
                                    cornerMessage = "Gráficos: ${graphicsMode.name}"
                                }
                                // TODO: Enviar evento táctil al runtime de Halo 1 / MCC
                            },
                            onCameraDelta = { dx, dy ->
                                // TODO: Rotar cámara nativa (mouse look)
                            },
                            onMoveJoystick = { x, y ->
                                // TODO: Enviar eje WASD al runtime
                            }
                        )
                    }
                }
            }
        }
    }

    private fun toggleSoftKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
    }

    private fun enableTrueFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun defaultButtons(): List<TouchButtonConfig> = listOf(
        TouchButtonConfig(ControlAction.FIRE, 1450f, 520f, 70f),
        TouchButtonConfig(ControlAction.JUMP, 1650f, 650f, 58f),
        TouchButtonConfig(ControlAction.RELOAD, 1520f, 380f, 52f),
        TouchButtonConfig(ControlAction.SWITCH_WEAPON, 1680f, 430f, 52f),
        TouchButtonConfig(ControlAction.PICKUP, 1320f, 680f, 52f),
        TouchButtonConfig(ControlAction.GRENADE, 1320f, 460f, 52f),
        TouchButtonConfig(ControlAction.MELEE, 1580f, 760f, 56f),
        TouchButtonConfig(ControlAction.TOGGLE_GRAPHICS, 120f, 80f, 48f)
    )
}
