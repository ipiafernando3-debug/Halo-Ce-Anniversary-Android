package com.halo.cea

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.halo.cea.controls.TouchControlsOverlay
import com.halo.cea.model.ControlAction
import com.halo.cea.model.GraphicsMode
import com.halo.cea.model.TouchButtonConfig

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableTrueFullscreen()

        setContent {
            var graphicsMode by remember { mutableStateOf(GraphicsMode.CLASSIC) }
            var isEditMode by remember { mutableStateOf(false) }
            var buttons by remember { mutableStateOf(defaultButtons()) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black) // Aquí irá tu SurfaceView / Vulkan del runtime
            ) {
                // Barra superior mínima para probar cambio de gráficos y edición del HUD
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(onClick = {
                        graphicsMode = if (graphicsMode == GraphicsMode.CLASSIC)
                            GraphicsMode.ANNIVERSARY else GraphicsMode.CLASSIC
                    }) {
                        Text("Gráficos: ${graphicsMode.name}")
                    }
                    Button(onClick = { isEditMode = !isEditMode }) {
                        Text(if (isEditMode) "Guardar HUD" else "Editar HUD")
                    }
                }

                TouchControlsOverlay(
                    buttons = buttons,
                    isEditMode = isEditMode,
                    cameraSensitivity = 1.2f,
                    onButtonMove = { action, newX, newY ->
                        buttons = buttons.map {
                            if (it.action == action) it.copy(x = newX, y = newY) else it
                        }
                    },
                    onButtonPress = { action ->
                        if (action == ControlAction.TOGGLE_GRAPHICS) {
                            graphicsMode = if (graphicsMode == GraphicsMode.CLASSIC)
                                GraphicsMode.ANNIVERSARY else GraphicsMode.CLASSIC
                        }
                        // TODO: Enviar evento nativo al runtime de Halo 1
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
