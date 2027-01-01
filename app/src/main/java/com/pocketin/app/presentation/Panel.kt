package com.pocketin.app.presentation

import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Inclusion

import com.pocketin.app.ledger.*
import java.time.LocalDateTime
import java.time.ZoneId

sealed interface Panel {
    data class AccountForm(
        val resumeEntry: Boolean, val kind: AccountKind? = null,
        val name: String = "", val opening: String = ""
    ) : Panel

    data class Editor(
        val id: Long?, val account: Long?, val category: Long?, val direction: Direction,
        val amount: String, val note: String, val local: LocalDateTime, val zone: ZoneId,
        val inclusion: Inclusion?
    ) : Panel

    data class Detail(val id: Long) : Panel
    data class AccountDetail(val id: Long) : Panel
}
