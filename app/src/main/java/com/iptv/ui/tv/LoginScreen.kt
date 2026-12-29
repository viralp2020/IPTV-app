package com.iptv.ui.tv

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.iptv.ui.theme.IPTVColors
import com.iptv.ui.theme.IPTVTheme

@Composable
fun LoginScreen(
    onConnect: (portalUrl: String, macAddress: String) -> Unit,
    onConnectFailure: (String) -> Unit
) {
    var portalUrl by remember { mutableStateOf("") }
    var macAddress by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val connectFocus = remember { FocusRequester() }
    val exampleFocus = remember { FocusRequester() }

    IPTVTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(IPTVColors.Background))
        ) {
            // Subtle ambient glow behind the card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(IPTVColors.Primary).copy(alpha = 0.15f),
                                    Color(IPTVColors.Background)
                                )
                            ),
                            size = size
                        )
                    }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
                    .wrapContentSize(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // App logo/branding at top
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(IPTVColors.Primary),
                                    Color(IPTVColors.PrimaryVariant)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "IPTV",
                        color = Color(IPTVColors.OnPrimary),
                        style = androidx.compose.material.MaterialTheme.typography.h2,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                Text(
                    text = "IPTV App",
                    color = Color(IPTVColors.OnBackground),
                    style = androidx.compose.material.MaterialTheme.typography.h4,
                    modifier = Modifier.padding(top = 16.dp, bottom = 32.dp)
                )

                // Glass card form
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(IPTVColors.SurfaceElevated))
                        .border(
                            1.dp,
                            Color(IPTVColors.Divider),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TextField(
                            value = portalUrl,
                            onValueChange = { portalUrl = it },
                            label = { Text(text = "Portal URL") },
                            placeholder = { Text(text = "http://your-portal.com") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp),
                            colors = TextFieldDefaults.textFieldColors(
                                backgroundColor = Color(IPTVColors.Surface),
                                focusedIndicatorColor = Color(IPTVColors.Primary),
                                unfocusedIndicatorColor = Color(IPTVColors.Divider),
                            )
                        )

                        TextField(
                            value = macAddress,
                            onValueChange = { macAddress = it },
                            label = { Text(text = "MAC Address") },
                            placeholder = { Text(text = "00:1A:79:XX:XX:XX") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp),
                            colors = TextFieldDefaults.textFieldColors(
                                backgroundColor = Color(IPTVColors.Surface),
                                focusedIndicatorColor = Color(IPTVColors.Primary),
                                unfocusedIndicatorColor = Color(IPTVColors.Divider),
                            )
                        )

                        error?.let { msg ->
                            Text(
                                text = msg,
                                color = Color(IPTVColors.Primary),
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            if (portalUrl.isNotBlank() && macAddress.isNotBlank()) Color(IPTVColors.Primary) else Color(IPTVColors.Divider),
                                            if (portalUrl.isNotBlank() && macAddress.isNotBlank()) Color(IPTVColors.PrimaryVariant) else Color(IPTVColors.Divider)
                                        )
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .focusRequester(connectFocus)
                                .focusable()
                                .clickable {
                                    if (portalUrl.isNotBlank() && macAddress.isNotBlank()) {
                                        onConnect(portalUrl, macAddress)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Connect",
                                color = Color(IPTVColors.OnPrimary),
                                style = androidx.compose.material.MaterialTheme.typography.button
                            )
                        }

                        TextButton(
                            onClick = {
                                onConnect("http://example.com/portal", "00:1A:79:00:00:00")
                            },
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .focusRequester(exampleFocus)
                                .focusable()
                                .clickable {
                                    onConnect("http://example.com/portal", "00:1A:79:00:00:00")
                                }
                        ) {
                            Text(
                                text = "Use example portal",
                                color = Color(IPTVColors.Accent),
                                style = androidx.compose.material.MaterialTheme.typography.body1
                            )
                        }
                    }
                }
            }
        }
    }
}
