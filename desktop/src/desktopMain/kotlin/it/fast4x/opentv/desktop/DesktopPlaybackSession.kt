package it.fast4x.opentv.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope

/**
 * Sessione di riproduzione a livello APP (non della singola schermata Player).
 *
 * PERCHE' ESISTE: prima il [DesktopPlayerState] (e quindi libVLC) veniva
 * creato e rilasciato dentro la composizione di DesktopPlayerScreen. Uscendo
 * dal player per tornare alla lista o alla guida il canale si fermava: per
 * riprenderlo bisognava riaprire il canale da zero.
 *
 * Ora la sessione vive quanto l'applicazione: uscendo dal player il flusso
 * continua a suonare in background (la superficie video viene solo staccata
 * dalla composizione, non rilasciata), la barra "In riproduzione" nelle altre
 * schermate permette di rientrare nel player senza riaprire il canale, e solo
 * la scelta di un ALTRO canale (o lo stop esplicito) rilascia la sessione.
 *
 * La sessione contiene al massimo un player: [stateFor] riusa lo stato
 * corrente se il canale è lo stesso, altrimenti rilascia il precedente e ne
 * crea uno nuovo. Il video AWT di vlcj non viene spostato tra finestre: viene
 * semplicemente riagganciato al nuovo SwingPanel quando si riapre il player
 * (stesso componente, nuovo contenitore nella stessa finestra).
 */
class DesktopPlaybackSession(
    private val deps: DesktopDependencies,
    private val scope: CoroutineScope,
) {

    private var state: DesktopPlayerState? = null

    /** Canale attualmente in riproduzione (null = nessuna sessione attiva). */
    var channelId by mutableStateOf<String?>(null)
        private set

    /** True finché esiste una sessione (anche se il player pieno è chiuso). */
    var active by mutableStateOf(false)
        private set

    /**
     * Stato del player per [id]: riusa quello corrente se è lo stesso canale,
     * altrimenti chiude il precedente e ne crea uno nuovo. Da chiamare in
     * composizione (il primo avvio del flusso è idempotente per il player
     * già attivo).
     */
    fun stateFor(id: String): DesktopPlayerState {
        val current = state
        if (current != null && channelId == id) return current
        current?.dispose()
        return DesktopPlayerState(deps, scope, id).also {
            state = it
            channelId = id
            active = true
        }
    }

    /** Stato corrente (per la barra "In riproduzione" e i controlli globali). */
    fun currentState(): DesktopPlayerState? = state

    /** Ferma la riproduzione e libera libVLC (stop esplicito o chiusura app). */
    fun stop() {
        state?.dispose()
        state = null
        channelId = null
        active = false
    }
}
