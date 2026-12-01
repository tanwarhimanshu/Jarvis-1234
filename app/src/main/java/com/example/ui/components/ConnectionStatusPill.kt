package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.ConnectionState
import com.example.ui.theme.JarvisCarbon
import com.example.ui.theme.JarvisCrimsonBorder
import com.example.ui.theme.JarvisStatusConnected
import com.example.ui.theme.JarvisStatusConnecting
import com.example.ui.theme.JarvisStatusFailed
import com.example.ui.theme.JarvisSteelBorder

@Composable
fun ConnectionStatusPill(
    connectionState: ConnectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showLatency: Boolean = false
) {
    val label = when (connectionState) {
        is ConnectionState.Connected -> {
            if (showLatency) {
                stringResource(R.string.connection_verified_latency, connectionState.latencyMs)
            } else {
                stringResource(R.string.connection_connected)
            }
        }
        ConnectionState.Connecting -> stringResource(R.string.connection_connecting)
        is ConnectionState.ConnectionFailed -> stringResource(R.string.connection_failed)
    }

    val dotColor = when (connectionState) {
        is ConnectionState.Connected -> JarvisStatusConnected
        ConnectionState.Connecting -> JarvisStatusConnecting
        is ConnectionState.ConnectionFailed -> JarvisStatusFailed
    }

    val borderColor = when (connectionState) {
        is ConnectionState.ConnectionFailed -> JarvisCrimsonBorder
        else -> JarvisSteelBorder
    }

    val cd = "${stringResource(R.string.cd_connection_status)}: $label"

    Box(
        modifier = modifier.minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onClick)
                .testTag("connection_status_pill")
                .semantics { contentDescription = cd },
            shape = RoundedCornerShape(50),
            color = JarvisCarbon,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (connectionState is ConnectionState.Connecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(10.dp),
                        strokeWidth = 1.6.dp,
                        color = dotColor
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
