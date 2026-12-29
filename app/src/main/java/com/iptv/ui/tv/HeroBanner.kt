package com.iptv.ui.tv

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradient
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.iptv.domain.model.Channel
import com.iptv.domain.model.Program
import com.iptv.domain.model.VOD
import com.iptv.ui.theme.IPTVColors
import com.iptv.ui.theme.IPTVTheme

@Composable
fun HeroBanner(featuredChannel: Channel?) {
    IPTVTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(Color(IPTVColors.SurfaceElevated)),
            contentAlignment = Alignment.BottomStart
        ) {
            // Ambient glow / ambient light effect behind the banner
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(IPTVColors.HeroGradientEnd),
                                    Color(IPTVColors.HeroGradientStart)
                                )
                            ),
                            size = size
                        )
                    }
            )

            // Poster placeholder area
            Box(
                modifier = Modifier
                    .width(260.dp)
                    .height(200.dp)
                    .background(Color(IPTVColors.Surface))
                    .padding(24.dp)
                    .align(Alignment.Center)
            ) {
                Image(
                    painter = androidx.compose.ui.res.painterResource(
                        id = android.R.drawable.ic_menu_gallery
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
                // Channel number badge overlay
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(IPTVColors.Primary), shape = CircleShape)
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    Text(
                        text = featuredChannel?.number?.toString() ?: "?",
                        color = Color(IPTVColors.OnPrimary),
                        style = androidx.compose.material.MaterialTheme.typography.caption,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = featuredChannel?.name ?: "Featured Channel",
                    color = Color(IPTVColors.OnBackground),
                    style = androidx.compose.material.MaterialTheme.typography.h2,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "Now watching",
                    color = Color(IPTVColors.TextSecondary),
                    style = androidx.compose.material.MaterialTheme.typography.body2
                )
            }

            // Watch Now CTA button
            if (featuredChannel != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(IPTVColors.Primary),
                                    Color(IPTVColors.PrimaryVariant)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { /* triggered by card click */ },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Watch Now",
                        color = Color(IPTVColors.OnPrimary),
                        style = androidx.compose.material.MaterialTheme.typography.button
                    )
                }
            }
        }
    }
}

/**
 * Section header: title on the left, optional "See all" text button on the right.
 */
@Composable
fun SectionHeader(
    title: String,
    onSeeAll: () -> Unit = {}
) {
    IPTVTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color(IPTVColors.OnBackground),
                style = androidx.compose.material.MaterialTheme.typography.h4
            )
            val seeAllFocus = remember { FocusRequester() }
            TextButton(
                onClick = onSeeAll,
                modifier = Modifier
                    .dpadNavigation(seeAllFocus, onSelect = onSeeAll)
            ) {
                Text(
                    text = "See all",
                    color = Color(IPTVColors.Accent),
                    style = androidx.compose.material.MaterialTheme.typography.body1
                )
            }
        }
    }
}

@Composable
fun ContentRow(
    title: String,
    channels: List<Channel>,
    onChannelClick: (Channel) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        SectionHeader(
            title = title,
            onSeeAll = { /* no-op: placeholder for future details page */ }
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            items(channels) { channel ->
                ChannelCard(channel, onClick = { onChannelClick(channel) })
            }
        }
    }
}

@Composable
fun VodRow(
    title: String,
    vodList: List<VOD>,
    onVodClick: (VOD) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        SectionHeader(
            title = title,
            onSeeAll = { /* no-op */ }
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            items(vodList) { vod ->
                VodCard(vod, onClick = { onVodClick(vod) })
            }
        }
    }
}

@Composable
fun CatchUpRow(
    title: String,
    programs: List<Program>,
    onProgramClick: (Program) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        SectionHeader(
            title = title,
            onSeeAll = { /* no-op */ }
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            items(programs) { program ->
                ProgramCard(program, onClick = { onProgramClick(program) })
            }
        }
    }
}

@Composable
fun ChannelCard(
    channel: Channel,
    isHero: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val width = if (isHero) 260.dp else 180.dp
    val posterWidth = if (isHero) 200.dp else 140.dp
    val posterHeight = if (isHero) 150.dp else 105.dp
    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .width(width)
            .focusRequester(focusRequester)
            .focusable()
            .graphicsLayer {
                scaleX = if (isHero) 1.05f else 1f
                scaleY = if (isHero) 1.05f else 1f
            }
            .border(
                if (isHero) 2.dp else 0.dp,
                Color(IPTVColors.Glow),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = { onClick?.invoke() }),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isHero) 320.dp else 240.dp)
                .background(Color(IPTVColors.SurfaceElevated)),
            elevation = 0.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(posterWidth)
                        .height(posterHeight)
                        .background(Color(IPTVColors.Surface))
                        .padding(12.dp)
                ) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(
                            id = android.R.drawable.ic_menu_gallery
                        ),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Channel number badge overlay
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(IPTVColors.Primary), shape = CircleShape)
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = channel.number.toString(),
                            color = Color(IPTVColors.OnPrimary),
                            style = androidx.compose.material.MaterialTheme.typography.caption,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                Text(
                    text = channel.name,
                    color = Color(IPTVColors.OnBackground),
                    style = androidx.compose.material.MaterialTheme.typography.subtitle1,
                    maxLines = 2,
                    modifier = Modifier
                        .width(width - 24.dp)
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp)
                )
                Text(
                    text = "Channel ${channel.number}",
                    color = Color(IPTVColors.TextSecondary),
                    style = androidx.compose.material.MaterialTheme.typography.caption,
                    modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
fun VodCard(
    vod: VOD,
    onClick: (() -> Unit)? = null
) {
    val width = 180.dp
    val posterWidth = 140.dp
    val posterHeight = 105.dp
    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .width(width)
            .focusRequester(focusRequester)
            .focusable()
            .border(
                2.dp,
                Color(IPTVColors.Glow),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = { onClick?.invoke() }),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(Color(IPTVColors.SurfaceElevated)),
            elevation = 0.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(posterWidth)
                        .height(posterHeight)
                        .background(Color(IPTVColors.Surface))
                        .padding(12.dp)
                ) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(
                            id = android.R.drawable.ic_menu_gallery
                        ),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = vod.title,
                    color = Color(IPTVColors.OnBackground),
                    style = androidx.compose.material.MaterialTheme.typography.subtitle1,
                    maxLines = 2,
                    modifier = Modifier
                        .width(width - 24.dp)
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp)
                )
                val mins = vod.durationMs / 60_000
                Text(
                    text = "${mins} min",
                    color = Color(IPTVColors.TextSecondary),
                    style = androidx.compose.material.MaterialTheme.typography.caption,
                    modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
fun ProgramCard(
    program: Program,
    onClick: (() -> Unit)? = null
) {
    val width = 180.dp
    val posterWidth = 140.dp
    val posterHeight = 105.dp
    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .width(width)
            .focusRequester(focusRequester)
            .focusable()
            .border(
                2.dp,
                Color(IPTVColors.Glow),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = { onClick?.invoke() }),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(Color(IPTVColors.SurfaceElevated)),
            elevation = 0.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(posterWidth)
                        .height(posterHeight)
                        .background(Color(IPTVColors.Surface))
                        .padding(12.dp)
                ) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(
                            id = android.R.drawable.ic_menu_gallery
                        ),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = program.title,
                    color = Color(IPTVColors.OnBackground),
                    style = androidx.compose.material.MaterialTheme.typography.subtitle1,
                    maxLines = 2,
                    modifier = Modifier
                        .width(width - 24.dp)
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp)
                )
                Text(
                    text = program.description ?: "",
                    color = Color(IPTVColors.TextSecondary),
                    style = androidx.compose.material.MaterialTheme.typography.caption,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
                )
            }
        }
    }
}
