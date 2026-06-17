package com.openlauncher.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.openlauncher.app.model.NowPlayingState

@Composable
fun HomeMediaControls(
    nowPlaying: NowPlayingState?,
    accent: Color,
    textColor: Color,
    dimColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onTapNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasMedia = nowPlaying != null

    Row(
        modifier = modifier
            .height(244.dp)
            .clickable(enabled = hasMedia, onClick = onTapNowPlaying)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArtTile(
            nowPlaying = nowPlaying,
            dimColor = dimColor,
            modifier = Modifier.size(212.dp)
        )

        Spacer(Modifier.width(28.dp))

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = nowPlaying?.title?.takeIf { it.isNotBlank() } ?: "NO MEDIA",
                color = textColor,
                fontSize = 30.sp,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = nowPlaying?.artist?.takeIf { it.isNotBlank() } ?: "CONNECT A PLAYER",
                color = dimColor,
                fontSize = 15.sp,
                letterSpacing = 1.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sideButtonSize = 54.dp
                val sideIconSize = 31.dp

                IconButton(onClick = onPrev, enabled = hasMedia, modifier = Modifier.size(sideButtonSize)) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        "Previous",
                        tint = if (hasMedia) textColor else dimColor.copy(alpha = 0.35f),
                        modifier = Modifier.size(sideIconSize)
                    )
                }
                IconButton(onClick = onPlayPause, enabled = hasMedia, modifier = Modifier.size(70.dp)) {
                    Icon(
                        imageVector = if (nowPlaying?.isPlaying == true) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (nowPlaying?.isPlaying == true) "Pause" else "Play",
                        tint = if (hasMedia) accent else dimColor.copy(alpha = 0.35f),
                        modifier = Modifier.size(48.dp)
                    )
                }
                IconButton(onClick = onNext, enabled = hasMedia, modifier = Modifier.size(sideButtonSize)) {
                    Icon(
                        Icons.Default.SkipNext,
                        "Next",
                        tint = if (hasMedia) textColor else dimColor.copy(alpha = 0.35f),
                        modifier = Modifier.size(sideIconSize)
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumArtTile(
    nowPlaying: NowPlayingState?,
    dimColor: Color,
    modifier: Modifier = Modifier
) {
    val albumArt = nowPlaying?.albumArt
    val artModel = nowPlaying?.artUri ?: albumArt

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(dimColor.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        if (artModel != null) {
            AsyncImage(
                model = artModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                error = albumArt?.let { BitmapPainter(it.asImageBitmap()) },
                modifier = Modifier.matchParentSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = dimColor,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}
