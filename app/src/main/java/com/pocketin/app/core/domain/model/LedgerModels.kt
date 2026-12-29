package com.pocketin.app.core.domain.model

enum class AccountKind { BANK, WALLET, CASH }
enum class Direction { INCOME, EXPENSE }
enum class Inclusion { INCLUDED, NOT_INCLUDED, AFTER_REFERENCE }

data class Account(val id: Long = 0, val kind: AccountKind,
    val name: String, val nameKey: String, val opening: Long, val reference: Long,
    val zone: String, val offsetSeconds: Int)

data class Category(val id: Long = 0, val direction: Direction,
    val name: String, val nameKey: String, val icon: String)

data class EventTime(val localDate: String, val localMinute: Int, val zone: String,
    val offsetSeconds: Int, val epochMinute: Long)

data class Entry(val id: Long = 0, val accountId: Long,
    val categoryId: Long, val direction: Direction, val amount: Long, val note: String?,
    val inclusion: Inclusion, val time: EventTime, val accountName: String,
    val categoryName: String, val categoryIcon: String)

data class Operation(val uuid: String, val kind: String, val resultId: Long)
