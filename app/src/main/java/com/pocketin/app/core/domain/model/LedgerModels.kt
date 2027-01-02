package com.pocketin.app.core.domain.model

enum class AccountKind { BANK, WALLET, CASH }
enum class AccountStatus { ACTIVE, ARCHIVED }
enum class AccountStartMode { FRESH_START, HISTORICAL }
enum class Direction { INCOME, EXPENSE }
enum class Inclusion { INCLUDED, NOT_INCLUDED, AFTER_REFERENCE }

data class Account(val id: Long = 0, val kind: AccountKind,
    val name: String, val nameKey: String, val opening: Long, val reference: Long,
    val zone: String, val offsetSeconds: Int,
    val parentId: Long? = null, val status: AccountStatus = AccountStatus.ACTIVE,
    val startMode: AccountStartMode = AccountStartMode.FRESH_START,
    val target: Long? = null, val lastReconciledAt: Long? = null,
)

data class Category(val id: Long = 0, val direction: Direction,
    val name: String, val nameKey: String, val icon: String, val isSystem: Boolean = false)

data class EventTime(val localDate: String, val localMinute: Int, val zone: String,
    val offsetSeconds: Int, val epochMinute: Long)

data class Entry(val id: Long = 0, val accountId: Long,
    val categoryId: Long, val direction: Direction, val amount: Long, val note: String?,
    val inclusion: Inclusion, val time: EventTime, val accountName: String,
    val categoryName: String, val categoryIcon: String, val adminFee: Long = 0)

data class Operation(val uuid: String, val kind: String, val resultId: Long)
