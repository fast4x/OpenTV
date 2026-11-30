package it.fast4x.opentv.desktop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Barra "In riproduzione" delle schermate diverse dal player (Home, guida,
 * impostazioni): conferma che il canale scelto continua a suonare in
 * background e offre le azioni essenziali senza tornare al player pieno.
 *
 * Vive nell'angolo in basso a destra, sopra il contenuto della schermata.
 * "Espandi" riapre il player sullo STESSO canale riusando la sessione (nessuna
 * riapertura dello stream), la X ferma la riproduzione, play/pausa agisce sul
 * flusso in corso. In errore compare "Riprova", così la sessione può
 * riconnettersi anche mentre si sfoglia la lista.
 */
@Composable
fun DesktopNowPlayingBar(
    session: DesktopPlaybackSession,
    navigator: DesktopNavigator,
    modifier: Modifier = Modifier,
) {
    val state = session.currentState() ?: return
    val channel by state.currentChannel.collectAsState()
    val status by state.playback.collectAsState()
    val isPlaying = status is PlayerStatus.Playing
    val isError = status is PlayerStatus.Error

    val subtitle = when {
        status is PlayerStatus.Error -> (status as PlayerStatus.Error).message
        status is PlayerStatus.Buffering -> "Connessione al canale…"
        status is PlayerStatus.Reconnecting -> "Riconnessione in corso…"
        isPlaying -> "In riproduzione"
        else -> "In pausa"
    }

    Surface(
        modifier = modifier,
        color = AppSurface,
        contentColor = AppTextPrimary,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 10.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Column(modifier = Modifier.width(220.dp)) {
                Text(
                    text = channel?.name.orEmpty().ifEmpty { "OpenTV" },
                    style = MaterialTheme.typography.titleSmall,
                    color = AppTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isError) AppError else AppTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isError) {
                IconButton(onClick = state::retry) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Riprova",
                        tint = AppPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                IconButton(onClick = state::togglePlayPause) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pausa" else "Riproduci",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            IconButton(
                onClick = {
                    val id = session.channelId ?: return@IconButton
                    navigator.openPlayer(id)
                },
            ) {
                Icon(
                    imageVector = Icons.Filled.OpenInFull,
                    contentDescription = "Apri il player",
                    tint = AppPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = session::stop) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Ferma la riproduzione",
                    tint = AppTextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(2.dp))
        }
    }
}
