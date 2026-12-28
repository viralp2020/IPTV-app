package com.iptv.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import com.iptv.data.store.PersistentStore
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
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(IPTVColors.Background))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
                    .wrapContentSize(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "IPTV App",
                    color = Color(IPTVColors.OnBackground),
                    style = androidx.compose.material.MaterialTheme.typography.h4,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                TextField(
                    value = portalUrl,
                    onValueChange = { portalUrl = it },
                    label = { Text(text = "Portal URL") },
                    placeholder = { Text(text = "http://your-portal.com") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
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
                        .padding(bottom = 24.dp),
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
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                Button(
                    onClick = {
                        if (portalUrl.isNotBlank() && macAddress.isNotBlank()) {
                            onConnect(portalUrl, macAddress)
                        }
                    },
                    enabled = portalUrl.isNotBlank() && macAddress.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .dpadNavigation(
                            connectFocus,
                            onSelect = {
                                if (portalUrl.isNotBlank() && macAddress.isNotBlank()) {
                                    onConnect(portalUrl, macAddress)
                                }
                            }
                        )
                ) {
                    Text(
                        text = "Connect",
                        color = Color(IPTVColors.OnPrimary)
                    )
                }

                TextButton(
                    onClick = {
                        onConnect("http://example.com/portal", "00:1A:79:00:00:00")
                    },
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .dpadNavigation(
                            exampleFocus,
                            onSelect = {
                                onConnect("http://example.com/portal", "00:1A:79:00:00:00")
                            }
                        )
                ) {
                    Text(
                        text = "Use example portal",
                        color = Color(IPTVColors.Accent)
                    )
                }
            }
        }
    }
}
