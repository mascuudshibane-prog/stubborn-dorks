package com.example.ui.components

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.StreamType
import com.example.data.findActivity
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariWhite
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun ZafariVideoPlayer(
    streamUrl: String,
    streamType: StreamType,
    isLiveStream: Boolean,
    title: String,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showControls by remember { mutableStateOf(true) }
    var retryCounter by remember { mutableStateOf(0) }

    val exoPlayer = remember(streamUrl, streamType, retryCounter) {
        ExoPlayer.Builder(context).build().apply {
            val mediaItemBuilder = MediaItem.Builder().setUri(streamUrl)
            when {
                streamType == StreamType.HLS || streamUrl.contains(".m3u8", ignoreCase = true) ->
                    mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
                streamType == StreamType.MP4 || streamUrl.contains(".mp4", ignoreCase = true) ->
                    mediaItemBuilder.setMimeType(MimeTypes.VIDEO_MP4)
            }
            setMediaItem(mediaItemBuilder.build())
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    errorMessage = null
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                errorMessage = "Unable to connect to stream. Check your connection and retry."
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(isFullscreen, activity) {
        applyFullscreenChrome(activity, isFullscreen)
    }

    DisposableEffect(activity) {
        onDispose {
            applyFullscreenChrome(activity, false)
        }
    }

    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying && errorMessage == null) {
            delay(4_000L)
            showControls = false
        }
    }

    Box(
        modifier = modifier
            .then(
                if (isFullscreen) Modifier.fillMaxSize()
                else Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(18.dp))
            )
            .background(ZafariBlack)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { showControls = !showControls }
            .testTag("zafari_video_player")
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) view.player = exoPlayer
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isBuffering && errorMessage == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ZafariBlack.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ZafariRedBright, strokeWidth = 3.dp)
                    Spacer(Modifier.height(8.dp))
                    Text("Connecting broadcast...", style = MaterialTheme.typography.labelMedium, color = ZafariWhite)
                }
            }
        }

        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ZafariBlack.copy(alpha = 0.9f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(36.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZafariWhite,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            errorMessage = null
                            isBuffering = true
                            retryCounter++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("retry_stream_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Retry playback", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("RETRY STREAM", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showControls && errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ZafariBlack.copy(alpha = 0.72f),
                                ZafariBlack.copy(alpha = 0.15f),
                                ZafariBlack.copy(alpha = 0.78f)
                            )
                        )
                    )
            ) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isLiveStream) LiveBadge()
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = ZafariWhite,
                            maxLines = 1
                        )
                    }
                    ZafariLogoLockup(compact = true)
                }

                // Center Play/Pause
                IconButton(
                    onClick = {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(ZafariRed.copy(alpha = 0.9f))
                        .testTag("player_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play or pause stream",
                        tint = ZafariWhite,
                        modifier = Modifier.size(34.dp)
                    )
                }

                // Bottom controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                exoPlayer.volume = if (isMuted) 0f else 1f
                            },
                            modifier = Modifier.testTag("player_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                contentDescription = "Toggle audio mute",
                                tint = ZafariWhite
                            )
                        }
                        Text(
                            text = if (isLiveStream) "ZAFARI HD • LIVE" else "ZAFARI HD",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZafariMuted
                        )
                    }
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("player_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            contentDescription = "Toggle fullscreen",
                            tint = ZafariWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StreamUnavailablePlayerCard(
    message: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .testTag("stream_unavailable_card"),
        shape = RoundedCornerShape(18.dp),
        color = ZafariCharcoal,
        border = BorderStroke(1.dp, ZafariRedBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(ZafariRed.copy(alpha = 0.2f), ZafariBlack)
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ZafariRedBright, strokeWidth = 3.dp)
                    Spacer(Modifier.height(10.dp))
                    Text("Checking authorized broadcast...", style = MaterialTheme.typography.bodyMedium, color = ZafariMuted)
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LiveTv,
                        contentDescription = null,
                        tint = ZafariRedBright,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = message.ifBlank { "Live stream will be available soon." },
                        style = MaterialTheme.typography.titleMedium,
                        color = ZafariWhite,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Only authorized ZAFARI TV streams are played here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZafariMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun applyFullscreenChrome(activity: Activity?, fullscreen: Boolean) {
    activity ?: return
    val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
    if (fullscreen) {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    } else {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        controller.show(WindowInsetsCompat.Type.systemBars())
    }
}
