package com.openlauncher.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    Column(
        modifier = modifier.clickable(enabled = nowPlaying != null, onClick = onTapNowPlaying),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = dimColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = nowPlaying?.title?.takeIf { it.isNotBlank() } ?: "NO MEDIA",
            color = textColor,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = nowPlaying?.artist?.takeIf { it.isNotBlank() } ?: "CONNECT A PLAYER",
            color = dimColor,
            fontSize = 9.sp,
            letterSpacing = 1.4.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrev, enabled = nowPlaying != null, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.SkipPrevious, "Previous", tint = if (nowPlaying != null) textColor else dimColor.copy(alpha = 0.35f))
            }
            IconButton(onClick = onPlayPause, enabled = nowPlaying != null, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = if (nowPlaying?.isPlaying == true) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (nowPlaying?.isPlaying == true) "Pause" else "Play",
                    tint = if (nowPlaying != null) accent else dimColor.copy(alpha = 0.35f),
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(onClick = onNext, enabled = nowPlaying != null, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.SkipNext, "Next", tint = if (nowPlaying != null) textColor else dimColor.copy(alpha = 0.35f))
            }
        }
    }
}
