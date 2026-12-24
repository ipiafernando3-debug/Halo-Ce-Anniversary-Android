package com.halo.cea.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

private val DlgBg = Color(0xF008111B)
private val DlgCyan = Color(0xFF38BDF8)
private val DlgCyanDim = Color(0x5538BDF8)
private val DlgText = Color(0xFFE6F1FA)
private val DlgSubtext = Color(0xFF8AA4BC)

@Composable
fun SteamDownloadDialog(
    onConfirm: (username: String, password: String, steamGuardCode: String) -> Unit,
    onDismiss: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var steamGuard by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DlgBg, RoundedCornerShape(6.dp))
                .border(1.dp, DlgCyan, RoundedCornerShape(6.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "DESCARGAR HALO CE (STEAM)",
                color = DlgCyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Ingresa tus datos de Steam para descargar solo Halo CE Anniversary.",
                color = DlgSubtext,
                fontSize = 11.sp
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                singleLine = true,
                label = { Text("Usuario de Steam", color = DlgSubtext, fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DlgCyan,
                    unfocusedBorderColor = DlgCyanDim,
                    focusedTextColor = DlgText,
                    unfocusedTextColor = DlgText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                label = { Text("Contraseña", color = DlgSubtext, fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DlgCyan,
                    unfocusedBorderColor = DlgCyanDim,
                    focusedTextColor = DlgText,
                    unfocusedTextColor = DlgText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = steamGuard,
                onValueChange = { steamGuard = it },
                singleLine = true,
                label = { Text("Código Steam Guard (opcional)", color = DlgSubtext, fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DlgCyan,
                    unfocusedBorderColor = DlgCyanDim,
                    focusedTextColor = DlgText,
                    unfocusedTextColor = DlgText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, DlgCyanDim, RoundedCornerShape(4.dp))
                        .clickable { onDismiss() }
                        .padding(vertical = 10.dp)
                ) {
                    Text("CANCELAR", color = DlgSubtext, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .background(DlgCyan.copy(alpha = 0.25f), RoundedCornerShape(4.dp))
                        .border(1.dp, DlgCyan, RoundedCornerShape(4.dp))
                        .clickable {
                            if (username.isNotBlank() && password.isNotBlank()) {
                                onConfirm(username.trim(), password, steamGuard.trim())
                            }
                        }
                        .padding(vertical = 10.dp)
                ) {
                    Text("DESCARGAR", color = DlgText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
