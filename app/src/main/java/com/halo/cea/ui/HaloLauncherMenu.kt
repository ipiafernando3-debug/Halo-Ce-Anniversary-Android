package com.halo.cea.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.halo.cea.model.GraphicsMode
import com.halo.cea.model.QualityPreset

private val HaloBgTop = Color(0xFF060B12)
private val HaloBgBottom = Color(0xFF0D1B2A)
private val HaloPanel = Color(0xCC0A1420)
private val HaloCyan = Color(0xFF38BDF8)
private val HaloCyanDim = Color(0x5538BDF8)
private val HaloText = Color(0xFFE6F1FA)
private val HaloSubtext = Color(0xFF8AA4BC)

@Composable
fun HaloLauncherMenu(
    isSteamLinked: Boolean,
    steamIdInput: String,
    isGameDownloaded: Boolean,
    isDownloading: Boolean,
    downloadProgress: Float,
    downloadStatus: String,
    downloadSizeLabel: String,
    graphicsMode: GraphicsMode,
    qualityPreset: QualityPreset,
    onSteamIdChange: (String) -> Unit,
    onSteamSignIn: () -> Unit,
    onDownloadGame: () -> Unit,
    onGraphicsModeChange: (GraphicsMode) -> Unit,
    onQualityPresetChange: (QualityPreset) -> Unit,
    onOpenHudEditor: () -> Unit,
    onPlay: () -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(HaloBgTop, HaloBgBottom)))
            .padding(horizontal = 32.dp, vertical = 20.dp)
    ) {
        // Encabezado estilo Halo remasterizado
        Column(modifier = Modifier.align(Alignment.TopStart)) {
            Text(
                text = "HALO: COMBAT EVOLVED",
                color = HaloCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.sp
            )
            Text(
                text = "ANNIVERSARY",
                color = HaloText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
        }

        // Navegación principal (Inicio / Configuración)
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HaloTabButton("INICIO", !showSettings) { showSettings = false }
            HaloTabButton("CONFIGURACIÓN", showSettings) { showSettings = true }
        }

        if (!showSettings) {
            // Panel principal: Steam + Descarga + Jugar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(top = 36.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Tarjeta 1: Cuenta de Steam
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(HaloPanel, RoundedCornerShape(6.dp))
                        .border(1.dp, HaloCyanDim, RoundedCornerShape(6.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "VERIFICACIÓN DE STEAM",
                        color = HaloCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        if (isSteamLinked) "Cuenta vinculada y verificada"
                        else "Inicia sesión para comprobar Halo CE Anniversary",
                        color = HaloSubtext,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = steamIdInput,
                        onValueChange = onSteamIdChange,
                        singleLine = true,
                        label = { Text("SteamID64", color = HaloSubtext, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HaloCyan,
                            unfocusedBorderColor = HaloCyanDim,
                            focusedTextColor = HaloText,
                            unfocusedTextColor = HaloText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    HaloActionButton(
                        text = if (isSteamLinked) "STEAM VINCULADO" else "INICIAR SESIÓN EN STEAM",
                        highlighted = !isSteamLinked,
                        onClick = onSteamSignIn
                    )
                }

                // Tarjeta 2: Descarga de Halo CE Anniversary + Jugar
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(HaloPanel, RoundedCornerShape(6.dp))
                        .border(1.dp, HaloCyanDim, RoundedCornerShape(6.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "ARCHIVOS DEL JUEGO (HALO 1)",
                        color = HaloCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        if (isGameDownloaded) "Halo CE Anniversary listo para iniciar."
                        else "Solo se descargará Halo CE Anniversary (aprox. 9.20 GB).",
                        color = HaloSubtext,
                        fontSize = 12.sp
                    )

                    // Barra de descarga + peso + estado visible siempre al iniciar o fallar
                    if (isDownloading || downloadStatus.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = { downloadProgress.coerceIn(0f, 1f) },
                                color = HaloCyan,
                                trackColor = Color(0xFF1A2B3C),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = downloadStatus,
                                    color = HaloText,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = downloadSizeLabel,
                                    color = HaloCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (!isGameDownloaded) {
                        HaloActionButton(
                            text = if (isDownloading) "DESCARGANDO..." else "DESCARGAR HALO CE",
                            highlighted = isSteamLinked && !isDownloading,
                            onClick = { if (!isDownloading) onDownloadGame() }
                        )
                    }
                    HaloActionButton(
                        text = "JUGAR",
                        highlighted = isGameDownloaded,
                        onClick = onPlay
                    )
                }
            }
        } else {
            // Panel de Configuración (Gráficos + Editar Botones HUD)
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .align(Alignment.Center)
                    .padding(top = 32.dp)
                    .background(HaloPanel, RoundedCornerShape(6.dp))
                    .border(1.dp, HaloCyanDim, RoundedCornerShape(6.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "CONFIGURACIÓN",
                    color = HaloCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HaloTabButton("GRÁFICOS CLÁSICOS", graphicsMode == GraphicsMode.CLASSIC) {
                        onGraphicsModeChange(GraphicsMode.CLASSIC)
                    }
                    HaloTabButton("GRÁFICOS ANNIVERSARY", graphicsMode == GraphicsMode.ANNIVERSARY) {
                        onGraphicsModeChange(GraphicsMode.ANNIVERSARY)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QualityPreset.entries.forEach { preset ->
                        HaloTabButton(preset.name, qualityPreset == preset) {
                            onQualityPresetChange(preset)
                        }
                    }
                }
                HaloActionButton(
                    text = "EDITAR BOTONES TÁCTILES (HUD)",
                    highlighted = true,
                    onClick = onOpenHudEditor
                )
            }
        }
    }
}

@Composable
private fun HaloTabButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(if (selected) HaloCyanDim else Color.Transparent, RoundedCornerShape(4.dp))
            .border(1.dp, if (selected) HaloCyan else HaloCyanDim, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = if (selected) HaloText else HaloSubtext,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun HaloActionButton(text: String, highlighted: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (highlighted) HaloCyan.copy(alpha = 0.22f) else Color(0xFF101E2E),
                RoundedCornerShape(4.dp)
            )
            .border(1.dp, if (highlighted) HaloCyan else HaloCyanDim, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = text,
            color = HaloText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
    }
}
