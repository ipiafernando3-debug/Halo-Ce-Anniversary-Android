package com.halo.cea.auth

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val RETURN_URL = "https://halo-cea-android.local/steam/callback"

private fun buildSteamOpenIdUrl(): String =
    "https://steamcommunity.com/openid/login" +
        "?openid.ns=http://specs.openid.net/auth/2.0" +
        "&openid.mode=checkid_setup" +
        "&openid.return_to=$RETURN_URL" +
        "&openid.realm=https://halo-cea-android.local" +
        "&openid.identity=http://specs.openid.net/auth/2.0/identifier_select" +
        "&openid.claimed_id=http://specs.openid.net/auth/2.0/identifier_select"

private fun extractSteamId64(url: String): String? =
    Regex("""openid\.claimed_id=https?%3A%2F%2Fsteamcommunity\.com%2Fopenid%2Fid%2F(\d+)""")
        .find(url)?.groupValues?.get(1)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SteamLoginScreen(
    onSteamIdCaptured: (String) -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060B12))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1420))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "INICIAR SESIÓN EN STEAM",
                color = Color(0xFF38BDF8),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "CERRAR",
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.clickable { onCancel() }
            )
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val url = request?.url?.toString() ?: return false
                            if (url.startsWith(RETURN_URL)) {
                                extractSteamId64(url)?.let(onSteamIdCaptured)
                                return true
                            }
                            return false
                        }
                    }
                    loadUrl(buildSteamOpenIdUrl())
                }
            }
        )
    }
}
