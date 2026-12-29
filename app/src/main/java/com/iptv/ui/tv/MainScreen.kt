package com.iptv.ui.tv

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.iptv.data.portal.PortalApiClient
import com.iptv.data.repository.PortalRepository
import com.iptv.data.repository.PortalRepositoryImpl
import com.iptv.data.store.PersistentStore
import com.iptv.domain.model.Channel
import com.iptv.domain.model.Program
import com.iptv.domain.model.VOD
import com.iptv.ui.theme.IPTVColors
import com.iptv.ui.theme.IPTVTheme

@Composable
fun MainScreen(
    repository: PortalRepository = PortalRepositoryImpl(
        PortalApiClient(PersistentStore),
        PersistentStore
    ),
    persistentStore: PersistentStore = PersistentStore
) {
    val viewModel: IPTVViewModel = remember {
        IPTVViewModel(repository)
    }

    val uiState by viewModel.uiState.collectAsState()

    var drawerOpen by remember { mutableStateOf(false) }
    val drawerOffset = if (drawerOpen) 0f else -280f

    LaunchedEffect(Unit) {
        if (persistentStore.hasCredentials() && !uiState.isConnected && !uiState.isConnecting) {
            viewModel.connect(
                persistentStore.getPortalUrl() ?: "",
                persistentStore.getMacAddress() ?: ""
            )
        }
    }

    IPTVTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            // Back button: close detail screen when open
            BackHandler(enabled = uiState.showDetail) {
                viewModel.closeDetail()
            }

            // ---------------- Side navigation drawer ----------------
            SideNavDrawer(
                isOpen = drawerOpen,
                drawerOffset = drawerOffset,
                onHome = { drawerOpen = false },
                onLiveTv = { drawerOpen = false },
                onVod = { drawerOpen = false },
                onCatchUp = { drawerOpen = false },
                onCategories = { drawerOpen = false },
                onSettings = { drawerOpen = false },
                onClose = { drawerOpen = false },
                onToggleMenu = { drawerOpen = !drawerOpen }
            )

            // ---------------- Main content ----------------
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = { drawerOpen = false })
            ) {
                if (uiState.showLogin) {
                    LoginScreen(
                        onConnect = { portalUrl, macAddress ->
                            persistentStore.savePortalUrl(portalUrl)
                            persistentStore.saveMacAddress(macAddress)
                            viewModel.connect(portalUrl, macAddress)
                        },
                        onConnectFailure = { error ->
                            viewModel.showError(error)
                        }
                    )
                } else if (uiState.showDetail && uiState.selectedChannel != null) {
                    DetailScreen(
                        channel = uiState.selectedChannel!!,
                        programs = uiState.programs,
                        onClose = { viewModel.closeDetail() }
                    )
                } else {
                    MainContent(
                        channels = uiState.channels,
                        vodList = uiState.vodList,
                        programs = uiState.programs,
                        categories = uiState.categories,
                        error = uiState.error,
                        onConnect = { portalUrl, macAddress ->
                            persistentStore.savePortalUrl(portalUrl)
                            persistentStore.saveMacAddress(macAddress)
                            viewModel.connect(portalUrl, macAddress)
                        },
                        onChannelClick = { channel ->
                            viewModel.loadPrograms(channel.id)
                            viewModel.selectChannel(channel)
                        },
                        onVodClick = { vod ->
                        },
                        isConnecting = uiState.isConnecting,
                        isConnected = uiState.isConnected,
                        onOpenDrawer = { drawerOpen = true },
                        onToggleMenu = { drawerOpen = !drawerOpen }
                    )
                }
            }
        }
    }
}

@Composable
fun SideNavDrawer(
    isOpen: Boolean,
    drawerOffset: Float,
    onHome: () -> Unit,
    onLiveTv: () -> Unit,
    onVod: () -> Unit,
    onCatchUp: () -> Unit,
    onCategories: () -> Unit,
    onSettings: () -> Unit,
    onClose: () -> Unit,
    onToggleMenu: () -> Unit
) {
    IPTVTheme {
        Box(
            modifier = Modifier
                .width(280.dp)
                .offset(x = drawerOffset.dp)
                .background(Color(IPTVColors.SurfaceElevated))
                .fillMaxHeight(),
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 32.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                // App branding at top
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, bottom = 40.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(IPTVColors.Primary), shape = RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "IPTV",
                            color = Color(IPTVColors.OnPrimary),
                            style = androidx.compose.material.MaterialTheme.typography.h4,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    Text(
                        text = "IPTV App",
                        color = Color(IPTVColors.OnBackground),
                        style = androidx.compose.material.MaterialTheme.typography.h2,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                NavItem("Home", onClick = onHome, isSelected = true)
                NavItem("Live TV", onClick = onLiveTv, isSelected = false)
                NavItem("VOD", onClick = onVod, isSelected = false)
                NavItem("Catch-up", onClick = onCatchUp, isSelected = false)
                NavItem("Categories", onClick = onCategories, isSelected = false)
                NavItem("Settings", onClick = onSettings, isSelected = false)

                Spacer(modifier = Modifier.weight(1f))

                // User/profile section at bottom
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "My Account",
                        color = Color(IPTVColors.TextSecondary),
                        style = androidx.compose.material.MaterialTheme.typography.caption,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(IPTVColors.Surface), shape = CircleShape)
                        ) {
                            Text(
                                text = "U",
                                color = Color(IPTVColors.OnBackground),
                                style = androidx.compose.material.MaterialTheme.typography.body1,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        Text(
                            text = "Viewer",
                            color = Color(IPTVColors.OnBackground),
                            style = androidx.compose.material.MaterialTheme.typography.body1,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                    Text(
                        text = "v1.0.0",
                        color = Color(IPTVColors.TextSecondary),
                        style = androidx.compose.material.MaterialTheme.typography.caption,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    onClick: () -> Unit,
    isSelected: Boolean
) {
    val focusRequester = remember { FocusRequester() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .focusRequester(focusRequester)
            .focusable()
            .graphicsLayer {
                scaleX = if (isSelected) 1.02f else 1f
                scaleY = if (isSelected) 1.02f else 1f
            }
            .border(
                if (isSelected) 2.dp else 0.dp,
                Color(IPTVColors.Glow),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isSelected) Color(IPTVColors.Primary)
                    else Color(IPTVColors.Surface)
                ),
            elevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = Color(IPTVColors.OnPrimary),
                    style = androidx.compose.material.MaterialTheme.typography.body1
                )
            }
        }
    }
}

@Composable
fun MainContent(
    channels: List<Channel>,
    vodList: List<VOD>,
    programs: List<Program>,
    categories: List<String>,
    error: String?,
    onConnect: (String, String) -> Unit,
    onChannelClick: (Channel) -> Unit,
    onVodClick: (VOD) -> Unit,
    isConnecting: Boolean,
    isConnected: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleMenu: () -> Unit
) {
    var portalUrl by remember { mutableStateOf("") }
    var macAddress by remember { mutableStateOf("") }

    IPTVTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "IPTV",
                            color = Color(IPTVColors.OnBackground),
                            style = androidx.compose.material.MaterialTheme.typography.h2
                        )
                        val menuFocus = remember { FocusRequester() }
                        TextButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier
                                .dpadNavigation(menuFocus, onSelect = onOpenDrawer)
                        ) {
                            Text(text = "Menu", color = Color(IPTVColors.Primary))
                        }
                    }
                }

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
                }

                if (vodList.isNotEmpty()) {
                    item {
                        VodRow(
                            title = "VOD",
                            vodList = vodList.take(10),
                            onVodClick = onVodClick
                        )
                    }
                }

                if (programs.isNotEmpty()) {
                    item {
                        CatchUpRow(
                            title = "Catch-up",
                            programs = programs.take(10),
                            onProgramClick = { program ->
                            }
                        )
                    }
                }

                if (categories.isNotEmpty()) {
                    item {
                        ContentRow(
                            title = "Categories",
                            channels = categories.map { channel ->
                                Channel(
                                    id = channel,
                                    name = channel,
                                    number = 0,
                                    logoUrl = null,
                                    category = channel
                                )
                            },
                            onChannelClick = { }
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
    val retryFocus = remember { FocusRequester() }
    val dismissFocus = remember { FocusRequester() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        backgroundColor = Color(IPTVColors.SurfaceElevated),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Connection Error",
                color = Color(IPTVColors.OnBackground),
                style = androidx.compose.material.MaterialTheme.typography.subtitle1,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = error,
                color = Color(IPTVColors.TextSecondary),
                style = androidx.compose.material.MaterialTheme.typography.body1,
                modifier = Modifier.padding(bottom = 20.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onConnect(portalUrl, macAddress) },
                    enabled = portalUrl.isNotBlank() && macAddress.isNotBlank() && !isConnecting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .dpadNavigation(retryFocus, onSelect = { onConnect(portalUrl, macAddress) })
                ) {
                    Text(text = if (isConnecting) "Connecting…" else "Retry", color = Color(IPTVColors.OnPrimary))
                }
                TextButton(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .dpadNavigation(dismissFocus)
                ) {
                    Text(text = "Dismiss", color = Color(IPTVColors.Accent))
                }
            }
        }
    }
}

@Composable
fun DetailScreen(
    channel: Channel,
    programs: List<Program>,
    onClose: () -> Unit
) {
    val closeFocus = remember { FocusRequester() }

    IPTVTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(IPTVColors.Background).copy(alpha = 0.8f))
                    .clickable(onClick = { onClose() })
            )

            Card(
                modifier = Modifier
                    .width(700.dp)
                    .padding(32.dp)
                    .background(Color(IPTVColors.SurfaceElevated)),
                elevation = 24.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    // Poster + channel info row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .background(Color(IPTVColors.Surface))
                                .padding(8.dp)
                        ) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(
                                    id = android.R.drawable.ic_menu_gallery
                                ),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = channel.name,
                                color = Color(IPTVColors.OnBackground),
                                style = androidx.compose.material.MaterialTheme.typography.h2,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = "Channel ${channel.number}  •  ${channel.category}",
                                color = Color(IPTVColors.TextSecondary),
                                style = androidx.compose.material.MaterialTheme.typography.body1
                            )
                            channel.logoUrl?.let { logoUrl ->
                                Text(
                                    text = "Logo: $logoUrl",
                                    color = Color(IPTVColors.TextSecondary),
                                    style = androidx.compose.material.MaterialTheme.typography.caption
                                )
                            }
                        }
                    }

                    Text(
                        text = "Upcoming Programs",
                        color = Color(IPTVColors.OnBackground),
                        style = androidx.compose.material.MaterialTheme.typography.subtitle1,
                        modifier = Modifier.padding(top = 32.dp, bottom = 12.dp)
                            .align(Alignment.Start)
                    )

                    if (programs.isNotEmpty()) {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                        ) {
                            items(programs.take(8)) { program ->
                                ProgramCard(program, onClick = {})
                            }
                        }
                    } else {
                        Text(
                            text = "No program data available",
                            color = Color(IPTVColors.TextSecondary),
                            style = androidx.compose.material.MaterialTheme.typography.body1,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }

                    Button(
                        onClick = { onClose() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp)
                            .dpadNavigation(closeFocus, onSelect = { onClose() })
                    ) {
                        Text(text = "Close", color = Color(IPTVColors.OnPrimary))
                    }
                }
            }

            // Auto-focus Close button when detail screen appears
            LaunchedEffect(Unit) {
                closeFocus.requestFocus()
            }
        }
    }
}
