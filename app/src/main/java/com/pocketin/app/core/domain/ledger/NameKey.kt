package com.pocketin.app.core.domain.ledger

import java.text.Normalizer

internal fun nameKey(raw: String): String {
    val normalized = Normalizer.normalize(raw.trim(), Normalizer.Form.NFC)
    return Normalizer.normalize(android.icu.lang.UCharacter.foldCase(normalized, true), Normalizer.Form.NFC)
}
