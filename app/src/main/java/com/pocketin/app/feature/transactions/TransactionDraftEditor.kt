package com.pocketin.app.feature.transactions

import com.pocketin.app.core.domain.ledger.TransactionEngine
import com.pocketin.app.core.domain.model.*
import java.time.*

internal class TransactionDraftEditor(private val engine: TransactionEngine) {
    fun open(data: LedgerSnapshot, row: Entry?): TransactionDraft {
        val zone = row?.time?.zone?.let(ZoneId::of) ?: ZoneId.systemDefault()
        val time = row?.time?.let {
            LocalDate.parse(it.localDate).atStartOfDay().plusMinutes(it.localMinute.toLong())
        }
            ?: LocalDateTime.now(zone).withSecond(0).withNano(0)
        return TransactionDraft(
            row?.id,
            row?.accountId ?: data.accounts.singleOrNull()?.id,
            row?.categoryId,
            row?.direction ?: Direction.EXPENSE,
            row?.amount?.toString().orEmpty(),
            row?.note.orEmpty(),
            time,
            zone,
            row?.inclusion
        )
    }

    fun requiresInclusion(snapshot: LedgerSnapshot?, draft: TransactionDraft): Boolean {
        val reference =
            snapshot?.accounts?.find { it.id == draft.account }?.reference ?: return false
        return runCatching { event(snapshot, draft).epochMinute <= reference }.getOrDefault(false)
    }

    private fun event(snapshot: LedgerSnapshot?, d: TransactionDraft): EventTime {
        val offset =
            snapshot?.entries?.find { it.id == d.id }?.time?.offsetSeconds?.let(ZoneOffset::ofTotalSeconds)
        return engine.time(d.local, d.zone, offset)
    }

    fun changeTime(
        snapshot: LedgerSnapshot?,
        d: TransactionDraft,
        local: LocalDateTime
    ): TransactionDraft {
        val next = d.copy(local = local)
        val ref = snapshot?.accounts?.find { it.id == d.account }?.reference
        val retained = if (ref != null && d.account != null) runCatching {
            engine.retainedChoice(
                d.account,
                d.account,
                event(snapshot, d).epochMinute,
                event(snapshot, next).epochMinute,
                ref,
                d.inclusion
            )
        }.getOrNull() else null
        return next.copy(inclusion = retained)
    }

}
