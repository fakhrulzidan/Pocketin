package com.pocketin.app.core.domain.ledger

import com.pocketin.app.core.domain.model.*
import java.time.*

class EventTimeResolver(private val clock: Clock) {
    fun now(zone: ZoneId): EventTime {
        val current = clock.instant().atZone(zone)
        return time(current.toLocalDateTime(), zone, current.offset)
    }

    fun time(local: LocalDateTime, zone: ZoneId, previous: ZoneOffset? = null): EventTime {
        val minute = local.withSecond(0).withNano(0)
        val offsets = zone.rules.getValidOffsets(minute)
        if (offsets.isEmpty()) throw InputValidationException(InputValidationReason.INVALID_TIME)
        val offset = previous?.takeIf { it in offsets } ?: offsets.first()
        return EventTime(minute.toLocalDate().toString(), minute.hour * 60 + minute.minute,
            zone.id, offset.totalSeconds, Math.floorDiv(minute.toEpochSecond(offset), 60L))
    }

    fun inclusion(event: EventTime, reference: Long, choice: Inclusion?): Inclusion {
        if (event.epochMinute > Math.floorDiv(clock.instant().epochSecond, 60L)) {
            throw InputValidationException(InputValidationReason.FUTURE_TIME)
        }
        if (event.epochMinute > reference) return Inclusion.AFTER_REFERENCE
        return choice?.takeUnless { it == Inclusion.AFTER_REFERENCE }
            ?: throw InputValidationException(InputValidationReason.INCLUSION_REQUIRED)
    }

    fun retainedChoice(oldAccount: Long, newAccount: Long, oldMinute: Long, newMinute: Long,
        reference: Long, choice: Inclusion?): Inclusion? = choice?.takeIf {
        oldAccount == newAccount && oldMinute <= reference && newMinute <= reference
    }
}
