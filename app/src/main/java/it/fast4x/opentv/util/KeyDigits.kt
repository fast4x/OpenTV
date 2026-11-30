package it.fast4x.opentv.util

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.key

/**
 * Cifra (0-9) corrispondente al tasto del telecomando/tastiera, se presente.
 *
 * Copre ENTRAMBE le fonti dei tasti numerici: la riga superiore della
 * tastiera (KEYCODE_0..9 → [Key.Zero]..[Key.Nine]) e il tastierino numerico
 * ([Key.NumPad0]..[Key.NumPad9], su Android `KEYCODE_NUMPAD_0..9`). Su alcuni
 * telecomandi/TV box le cifre arrivano solo da una delle due famiglie: senza
 * entrambi i rami lo zapping numerico funzionerebbe "a metà".
 */
fun KeyEvent.digitOrNull(): Char? = when (key) {
    Key.Zero, Key.NumPad0 -> '0'
    Key.One, Key.NumPad1 -> '1'
    Key.Two, Key.NumPad2 -> '2'
    Key.Three, Key.NumPad3 -> '3'
    Key.Four, Key.NumPad4 -> '4'
    Key.Five, Key.NumPad5 -> '5'
    Key.Six, Key.NumPad6 -> '6'
    Key.Seven, Key.NumPad7 -> '7'
    Key.Eight, Key.NumPad8 -> '8'
    Key.Nine, Key.NumPad9 -> '9'
    else -> null
}
