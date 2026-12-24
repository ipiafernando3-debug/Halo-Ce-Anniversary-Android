package com.halo.cea.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.halo.cea.model.ControlAction
import com.halo.cea.model.TouchButtonConfig
import kotlin.math.roundToInt

@Composable
fun TouchControlsOverlay(
    buttons: List<TouchButtonConfig>,
    isEditMode: Boolean,
    cameraSensitivity: Float,
    onButtonMove: (ControlAction, Float, Float) -> Unit,
    onButtonPress: (ControlAction) -> Unit,
    onCameraDelta: (dx: Float, dy: Float) -> Unit,
    onMoveJoystick: (x: Float, y: Float) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Zona derecha: Cámara deslizando el dedo
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.6f)
                .align(Alignment.CenterEnd)
                .pointerInput(isEditMode, cameraSensitivity) {
                    if (!isEditMode) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onCameraDelta(
                                dragAmount.x * cameraSensitivity,
                                dragAmount.y * cameraSensitivity
                            )
                        }
                    }
                }
        )

        // Joystick virtual izquierdo (movimiento)
        VirtualJoystick(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 36.dp, bottom = 36.dp),
            onMove = onMoveJoystick
        )

        // Botones táctiles editables
        buttons.forEach { btn ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset { IntOffset(btn.x.roundToInt(), btn.y.roundToInt()) }
                    .size(btn.sizeDp.dp)
                    .background(
                        color = if (isEditMode) Color(0xAA1E88E5) else Color(0x66000000),
                        shape = CircleShape
                    )
                    .border(
                        width = if (isEditMode) 2.dp else 1.dp,
                        color = if (isEditMode) Color.Cyan else Color.White.copy(alpha = 0.6f),
                        shape = CircleShape
                    )
                    .pointerInput(isEditMode, btn.action) {
                        if (isEditMode) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                onButtonMove(btn.action, btn.x + drag.x, btn.y + drag.y)
                            }
                        } else {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    if (event.changes.any { it.pressed }) {
                                        onButtonPress(btn.action)
                                    }
                                }
                            }
                        }
                    }
            ) {
                Text(
                    text = btn.action.label,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (x: Float, y: Float) -> Unit
) {
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    val maxRadius = 80f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(120.dp)
            .background(Color(0x44000000), CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    }
                ) { change, drag ->
                    change.consume()
                    knobX = (knobX + drag.x).coerceIn(-maxRadius, maxRadius)
                    knobY = (knobY + drag.y).coerceIn(-maxRadius, maxRadius)
                    onMove(knobX / maxRadius, knobY / maxRadius)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(48.dp)
                .background(Color.White.copy(alpha = 0.6f), CircleShape)
        )
    }
}
