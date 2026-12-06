package com.my.purplevision.feature_media_rpc

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

private data class PurpleTrack(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val app: String = "",
    val cover: Bitmap? = null,
    val duration: Long = 0,
    val position: Long = 0,
    val playing: Boolean = false
)

private fun readPurpleTrack(context: Context): PurpleTrack {
    return try {
        val listeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()

        val component = listeners.split(":")
            .mapNotNull {
                ComponentName.unflattenFromString(it)
            }
            .firstOrNull {
                it.packageName == context.packageName
            } ?: return PurpleTrack()

        val manager = context.getSystemService(
            Context.MEDIA_SESSION_SERVICE
        ) as MediaSessionManager

        val sessions = manager.getActiveSessions(component)

        val valid = sessions.filter {
            !it.metadata?.getString(
                MediaMetadata.METADATA_KEY_TITLE
            ).isNullOrBlank()
        }

        val controller = valid.firstOrNull {
            it.playbackState?.state ==
                PlaybackState.STATE_PLAYING
        } ?: valid.firstOrNull()
          ?: return PurpleTrack()

        val metadata = controller.metadata
            ?: return PurpleTrack()

        val playback = controller.playbackState

        val playing = playback?.state ==
            PlaybackState.STATE_PLAYING

        val duration = metadata.getLong(
            MediaMetadata.METADATA_KEY_DURATION
        ).coerceAtLeast(0L)

        var position = playback?.position ?: 0L

        if (playing && playback != null &&
            playback.lastPositionUpdateTime > 0L
        ) {
            position += (
                (SystemClock.elapsedRealtime() -
                    playback.lastPositionUpdateTime)
                * playback.playbackSpeed
            ).toLong()
        }

        position = position.coerceAtLeast(0L)

        if (duration > 0L) {
            position = position.coerceAtMost(duration)
        }

        val appName = try {
            val pm = context.packageManager
            pm.getApplicationLabel(
                pm.getApplicationInfo(
                    controller.packageName, 0
                )
            ).toString()
        } catch (e: Exception) {
            controller.packageName
        }

        PurpleTrack(
            title = metadata.getString(
                MediaMetadata.METADATA_KEY_TITLE
            ).orEmpty(),
            artist = metadata.getString(
                MediaMetadata.METADATA_KEY_ARTIST
            ) ?: metadata.getString(
                MediaMetadata.METADATA_KEY_ALBUM_ARTIST
            ).orEmpty(),
            album = metadata.getString(
                MediaMetadata.METADATA_KEY_ALBUM
            ).orEmpty(),
            app = appName,
            cover = metadata.getBitmap(
                MediaMetadata.METADATA_KEY_ALBUM_ART
            ) ?: metadata.getBitmap(
                MediaMetadata.METADATA_KEY_ART
            ) ?: metadata.getBitmap(
                MediaMetadata.METADATA_KEY_DISPLAY_ICON
            ),
            duration = duration,
            position = position,
            playing = playing
        )
    } catch (e: Exception) {
        PurpleTrack()
    }
}

private fun purpleTime(ms: Long): String {
    val seconds = ms.coerceAtLeast(0L) / 1000
    return String.format(
        Locale.US,
        "%02d:%02d",
        seconds / 60,
        seconds % 60
    )
}

@Composable
internal fun PurpleMusicPreview(
    hasNotificationAccess: Boolean
) {
    val context = LocalContext.current
    val purple = Color(0xFFC59AFF)
    val secondary = Color(0xFFB4A7C5)

    var track by remember {
        mutableStateOf(PurpleTrack())
    }

    LaunchedEffect(hasNotificationAccess) {
        if (!hasNotificationAccess) {
            track = PurpleTrack()
            return@LaunchedEffect
        }

        while (true) {
            track = readPurpleTrack(context)
            delay(1000)
        }
    }

    val detected = track.title.isNotBlank()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF21172F)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Audiotrack,
                    contentDescription = null,
                    tint = purple,
                    modifier = Modifier.size(34.dp)
                )

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        "PURPLE MUSIC",
                        color = purple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text(
                        "Sua música, sua presença.",
                        color = secondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF392B49))
            )

            Spacer(Modifier.height(18.dp))

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF392650)),
                    contentAlignment = Alignment.Center
                ) {
                    val cover = track.cover

                    if (cover != null) {
                        Image(
                            bitmap = cover.asImageBitmap(),
                            contentDescription = "Capa",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector =
                                Icons.Default.Audiotrack,
                            contentDescription = null,
                            tint = purple,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (detected) track.title
                        else "Nenhuma música detectada",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        when {
                            !hasNotificationAccess ->
                                "Permissão necessária"
                            !detected ->
                                "Aguardando reprodução..."
                            else -> track.artist.ifBlank {
                                track.app
                            }
                        },
                        color = secondary,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (track.album.isNotBlank()) {
                        Text(
                            track.album,
                            color = secondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            val progress = if (track.duration > 0L) {
                (track.position.toFloat() /
                    track.duration.toFloat())
                    .coerceIn(0f, 1f)
            } else 0f

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF49365F))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(purple)
                )
            }

            if (detected) {
                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    Text(
                        purpleTime(track.position),
                        color = secondary,
                        fontSize = 11.sp
                    )

                    Text(
                        if (track.duration > 0L)
                            purpleTime(track.duration)
                        else "--:--",
                        color = secondary,
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    (if (track.playing)
                        "● Em reprodução"
                    else "● Fora de reprodução") +
                        "  •  " + track.app,
                    color = if (track.playing)
                        Color(0xFF81D9AD)
                    else purple,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                "Prévia local da mídia",
                color = secondary,
                fontSize = 10.sp
            )
        }
    }
}
