package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JarvisCarbon
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCrimsonBorder
import com.example.ui.theme.JarvisNeonRed
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisSteelBorder
import com.example.ui.theme.JarvisTextSecondary
import com.example.ui.theme.JarvisVoidBlack

@Composable
fun IntegrationsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isCompanionPaired by remember { mutableStateOf(false) }
    var livingRoomLightOn by remember { mutableStateOf(false) }
    var smartPlugOn by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JarvisVoidBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Integrations",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Mobile control intents, secure computer companion, and smart home IoT modules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisTextSecondary
                    )
                }
            }

            // 1. Mobile Control
            item {
                IntegrationCard(
                    title = "Mobile Control & Intents",
                    icon = Icons.Outlined.PhoneAndroid
                ) {
                    Text(
                        text = "Execute supported Android intents directly from JARVIS.",
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisTextSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                                try { context.startActivity(intent) } catch (e: Exception) {
                                    Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = JarvisCrimson),
                            modifier = Modifier.testTag("open_browser_btn")
                        ) {
                            Text("Open Browser")
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = context.packageManager.getLaunchIntentForPackage("com.android.settings")
                                if (intent != null) {
                                    context.startActivity(intent)
                                } else {
                                    Toast.makeText(context, "Settings app not found", Toast.LENGTH_SHORT).show()
                                }
                            },
                            border = BorderStroke(1.dp, JarvisCrimson)
                        ) {
                            Text("Open Settings", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            // 2. Computer Companion
            item {
                IntegrationCard(
                    title = "Computer Companion (PC Sync)",
                    icon = Icons.Outlined.Computer
                ) {
                    Text(
                        text = if (isCompanionPaired) "Status: Securely Paired & Connected" else "Status: Disconnected. Pair your PC companion for remote assistance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCompanionPaired) JarvisNeonRed else JarvisTextSecondary
                    )
                    Button(
                        onClick = { isCompanionPaired = !isCompanionPaired },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompanionPaired) JarvisObsidian else JarvisCrimson
                        ),
                        border = if (isCompanionPaired) BorderStroke(1.dp, JarvisCrimson) else null,
                        modifier = Modifier.testTag("pc_pairing_btn")
                    ) {
                        Text(if (isCompanionPaired) "Disconnect PC Companion" else "Pair Computer Companion")
                    }
                }
            }

            // 3. Smart Home & IoT
            item {
                IntegrationCard(
                    title = "Smart Home & IoT Control",
                    icon = Icons.Outlined.Home
                ) {
                    Text(
                        text = "Authorized local smart home devices and IoT automation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisTextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Living Room Smart Light", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Switch(
                            checked = livingRoomLightOn,
                            onCheckedChange = { livingRoomLightOn = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedTrackColor = JarvisCrimson),
                            modifier = Modifier.testTag("smart_light_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Smart Power Plug", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Switch(
                            checked = smartPlugOn,
                            onCheckedChange = { smartPlugOn = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedTrackColor = JarvisCrimson),
                            modifier = Modifier.testTag("smart_plug_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntegrationCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = JarvisCarbon,
        border = BorderStroke(1.dp, JarvisSteelBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = JarvisNeonRed, modifier = Modifier.size(20.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            content()
        }
    }
}
