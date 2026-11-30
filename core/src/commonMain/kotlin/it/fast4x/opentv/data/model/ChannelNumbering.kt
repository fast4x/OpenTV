package it.fast4x.opentv.data.model

/**
 * Numerazione dei canali "stile TV": il numero di un canale è la sua
 * posizione 1-based nell'ordine della playlist M3U attiva.
 *
 * La numerazione è UNICA per tutta l'app (Home, player, zapping da
 * telecomando/tastiera): le viste filtrate (ricerca, gruppi, preferiti, solo
 * con guida) non rinumerano nulla, così il numero visto su una card è sempre
 * quello che si digita per sintonizzare il canale.
 */

/**
 * Mappa id-canale → numero (1-based) per l'elenco [channels] nell'ordine
 * della playlist. Gli id sono unici (garantito dal parser M3U), quindi la
 * mappa non perde voci.
 */
fun channelNumbers(channels: List<Channel>): Map<String, Int> {
    if (channels.isEmpty()) return emptyMap()
    val numbers = HashMap<String, Int>(channels.size)
    channels.forEachIndexed { index, channel -> numbers[channel.id] = index + 1 }
    return numbers
}

/** Numero (1-based) del canale [channelId] nell'elenco [channels], o null se assente. */
fun channelNumberOf(channels: List<Channel>, channelId: String): Int? {
    val index = channels.indexOfFirst { it.id == channelId }
    return if (index >= 0) index + 1 else null
}

/**
 * Canale corrispondente al [number] digitato (1-based, come lo mostra la UI).
 * Numeri fuori intervallo (0, negativi, oltre la fine della lista) restituiscono
 * null: lo zapping segnala "canale non disponibile" senza cambiare stream.
 */
fun channelByNumber(channels: List<Channel>, number: Int): Channel? {
    if (number !in 1..channels.size) return null
    return channels[number - 1]
}
