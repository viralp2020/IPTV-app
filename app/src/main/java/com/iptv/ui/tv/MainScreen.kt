package com.iptv.ui.tv

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.iptv.data.portal.PortalApiClient
import com.iptv.data.repository.PortalRepository
import com.iptv.data.repository.PortalRepositoryImpl
import com.iptv.data.store.PersistentStore
import com.iptv.domain.model.Channel
import com.iptv.ui.theme.IPTVColors
import com.iptv.ui.theme.IPTVTheme
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MainScreen(
    repository: PortalRepository = PortalRepositoryImpl(
        PortalApiClient(PersistentStore),
        PersistentStore
    ),
    persistentStore: PersistentStore = PersistentStore
) {
    val viewModel: IPTVViewModel = viewModel()

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (persistentStore.hasCredentials() && !uiState.isConnected && !uiState.isConnecting) {
            viewModel.connect(
                persistentStore.getPortalUrl() ?: "",
                persistentStore.getMacAddress() ?: ""
            )
        }
    }

    IPTVTheme {
        if (uiState.showLogin) {
            LoginScreen(
                onConnectSuccess = { viewModel.markConnected() },
                onConnectFailure = { error ->
                    viewModel.showError(error)
                }
            )
        } else if (uiState.showDetail && uiState.selectedChannel != null) {
            DetailScreen(
                channel = uiState.selectedChannel!!,
                onClose = { viewModel.closeDetail() }
            )
        } else {
            MainContent(
                channels = uiState.channels,
                error = uiState.error,
                onConnect = { portalUrl, macAddress ->
                    viewModel.connect(portalUrl, macAddress)
                },
                onChannelClick = { channel ->
                    viewModel.selectChannel(channel)
                },
                isConnecting = uiState.isConnecting,
                isConnected = uiState.isConnected
            )
        }
    }
}

@Composable
fun MainContent(
    channels: List<Channel>,
    error: String?,
    onConnect: (String, String) -> Unit,
    onChannelClick: (Channel) -> Unit,
    isConnecting: Boolean,
    isConnected: Boolean
) {
    var portalUrl by remember { mutableStateOf("") }
    var macAddress by remember { mutableStateOf("") }

    IPTVTheme {
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
            ) {
                item {
                    HeroBanner(
                        featuredChannel = channels.firstOrNull()
                    )
                }

                if (channels.isNotEmpty()) {
                    item {
                        ContentRow(
                            title = "Live TV",
                            channels = channels.take(10),
                            onChannelClick = onChannelClick
                        )
                    }
                    item {
                        ContentRow(
                            title = "Categories",
                            channels = channels.takeLast(10),
                            onChannelClick = onChannelClick
                        )
                    }
                }

                if (!isConnected && error != null) {
                    item {
                        ConnectionPrompt(
                            error = error,
                            portalUrl = portalUrl,
                            onPortalUrlChange = { portalUrl = it },
                            macAddress = macAddress,
                            onMacAddressChange = { macAddress = it },
                            onConnect = onConnect,
                            isConnecting = isConnecting
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConnectionPrompt(
    error: String,
    portalUrl: String,
    onPortalUrlChange: (String) -> Unit,
    macAddress: String,
    onMacAddressChange: (String) -> Unit,
    onConnect: (String, String) -> Unit,
    isConnecting: Boolean
) {
    androidx.compose.material.AlertDialog(
        onDismissRequest = {},
        title = { Text(text = "Connection Error", color = Color(IPTVColors.OnBackground)) },
        text = { Text(text = error, color = Color(IPTVColors.TextSecondary)) },
        confirmButton = {
            Button(
                onClick = { onConnect(portalUrl, macAddress) },
                enabled = portalUrl.isNotBlank() && macAddress.isNotBlank() && !isConnecting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (isConnecting) "Connecting…" else "Retry", color = Color(IPTVColors.OnPrimary))
            }
        },
        dismissButton = {
            androidx.compose.material.TextButton(onClick = {}) {
                Text(text = "Dismiss", color = Color(IPTVColors.Accent))
            }
        }
    )
}

@Composable
fun DetailScreen(
    channel: Channel,
    onClose: () -> Unit
) {
    IPTVTheme {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material.Card(
                modifier = Modifier
                    .width(400.dp)
                    .padding(24.dp),
                backgroundColor = Color(IPTVColors.Surface),
                elevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = channel.name,
                        color = Color(IPTVColors.OnBackground),
                        style = androidx.compose.material.MaterialTheme.typography.h4
                    )
                    Text(
                        text = "Channel ${channel.number}  •  ${channel.category}",
                        color = Color(IPTVColors.TextSecondary),
                        style = androidx.compose.material.MaterialTheme.typography.body1,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Button(
                        onClick = { onClose() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Close", color = Color(IPTVColors.OnPrimary))
                    }
                }
            }
        }
    }
}
