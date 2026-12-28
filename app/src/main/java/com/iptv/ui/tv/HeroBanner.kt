package com.iptv.ui.tv

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.iptv.domain.model.Channel
import com.iptv.domain.model.Program
import com.iptv.domain.model.VOD
import com.iptv.ui.theme.IPTVColors
import com.iptv.ui.theme.IPTVTheme

@Composable
fun HeroBanner(featuredChannel: Channel?) {
    IPTVTheme {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(Color(IPTVColors.Surface)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = featuredChannel?.name ?: "Featured Channel",
                    color = Color(IPTVColors.OnBackground),
                    style = androidx.compose.material.MaterialTheme.typography.h4,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Now playing",
                    color = Color(IPTVColors.TextSecondary),
                    style = androidx.compose.material.MaterialTheme.typography.body1
                )
            }

            if (featuredChannel != null) {
                ChannelCard(featuredChannel, isHero = true)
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
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            color = Color(IPTVColors.OnBackground),
            style = androidx.compose.material.MaterialTheme.typography.subtitle1,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            color = Color(IPTVColors.OnBackground),
            style = androidx.compose.material.MaterialTheme.typography.subtitle1,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            color = Color(IPTVColors.OnBackground),
            style = androidx.compose.material.MaterialTheme.typography.subtitle1,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
    val width = if (isHero) 220.dp else 160.dp
    val focusRequester = remember { FocusRequester() }

    Card(
        modifier = Modifier
            .width(width)
            .focusRequester(focusRequester)
            .focusable()
            .clickable(onClick = { onClick?.invoke() }),
        backgroundColor = Color(IPTVColors.SurfaceElevated),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery),
                contentDescription = null,
                modifier = Modifier
                    .width(if (isHero) 160.dp else 120.dp)
                    .height(if (isHero) 120.dp else 90.dp)
                    .padding(bottom = 8.dp)
            )
            Text(
                text = channel.name,
                color = Color(IPTVColors.OnBackground),
                style = androidx.compose.material.MaterialTheme.typography.body1,
                maxLines = 2,
                modifier = Modifier.width(width - 16.dp)
            )
            Text(
                text = "${channel.number}",
                color = Color(IPTVColors.TextSecondary),
                style = androidx.compose.material.MaterialTheme.typography.caption
            )
        }
    }
}

@Composable
fun VodCard(
    vod: VOD,
    onClick: (() -> Unit)? = null
) {
    val width = 160.dp
    val focusRequester = remember { FocusRequester() }

    Card(
        modifier = Modifier
            .width(width)
            .focusRequester(focusRequester)
            .focusable()
            .clickable(onClick = { onClick?.invoke() }),
        backgroundColor = Color(IPTVColors.SurfaceElevated),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery),
                contentDescription = null,
                modifier = Modifier
                    .width(120.dp)
                    .height(90.dp)
                    .padding(bottom = 8.dp)
            )
            Text(
                text = vod.title,
                color = Color(IPTVColors.OnBackground),
                style = androidx.compose.material.MaterialTheme.typography.body1,
                maxLines = 2,
                modifier = Modifier.width(width - 16.dp)
            )
            val mins = vod.durationMs / 60_000
            Text(
                text = "${mins} min",
                color = Color(IPTVColors.TextSecondary),
                style = androidx.compose.material.MaterialTheme.typography.caption
            )
        }
    }
}

@Composable
fun ProgramCard(
    program: Program,
    onClick: (() -> Unit)? = null
) {
    val width = 160.dp
    val focusRequester = remember { FocusRequester() }

    Card(
        modifier = Modifier
            .width(width)
            .focusRequester(focusRequester)
            .focusable()
            .clickable(onClick = { onClick?.invoke() }),
        backgroundColor = Color(IPTVColors.SurfaceElevated),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery),
                contentDescription = null,
                modifier = Modifier
                    .width(120.dp)
                    .height(90.dp)
                    .padding(bottom = 8.dp)
            )
            Text(
                text = program.title,
                color = Color(IPTVColors.OnBackground),
                style = androidx.compose.material.MaterialTheme.typography.body1,
                maxLines = 2,
                modifier = Modifier.width(width - 16.dp)
            )
            Text(
                text = program.description ?: "",
                color = Color(IPTVColors.TextSecondary),
                style = androidx.compose.material.MaterialTheme.typography.caption,
                maxLines = 1
            )
        }
    }
}
