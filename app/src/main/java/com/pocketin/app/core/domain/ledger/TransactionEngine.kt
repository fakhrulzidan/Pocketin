package com.pocketin.app.core.domain.ledger

import com.pocketin.app.core.domain.model.*
import java.time.*

// Coordinates the ledger rules for callers that need more than one of them.
class TransactionEngine(clock: Clock) {
    private val eventTime = EventTimeResolver(clock)

    fun now(zone: ZoneId) = eventTime.now(zone)
    fun time(local: LocalDateTime, zone: ZoneId, previous: ZoneOffset? = null) =
        eventTime.time(local, zone, previous)
    fun inclusion(event: EventTime, reference: Long, choice: Inclusion?) =
        eventTime.inclusion(event, reference, choice)
    fun retainedChoice(oldAccount: Long, newAccount: Long, oldMinute: Long, newMinute: Long,
        reference: Long, choice: Inclusion?) =
        eventTime.retainedChoice(oldAccount, newAccount, oldMinute, newMinute, reference, choice)
    fun amount(raw: String, opening: Boolean = false) = InputValidator.amount(raw, opening)
    fun label(raw: String, limit: Int, required: Boolean) = InputValidator.label(raw, limit, required)
    fun project(accounts: List<Account>, entries: List<Entry>) = BalanceProjector.project(accounts, entries)
}
