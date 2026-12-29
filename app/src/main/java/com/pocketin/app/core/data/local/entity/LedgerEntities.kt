package com.pocketin.app.core.data.local.entity

import androidx.room.*
import com.pocketin.app.core.domain.model.*

@Entity(tableName = "Account", indices = [Index(value = ["nameKey"], unique = true)])
data class AccountEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val kind: AccountKind,
    val name: String, val nameKey: String, val opening: Long, val reference: Long,
    val zone: String, val offsetSeconds: Int)

@Entity(tableName = "Category", indices = [Index(value = ["direction", "nameKey"], unique = true)])
data class CategoryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val direction: Direction,
    val name: String, val nameKey: String, val icon: String)

@Entity(tableName = "Entry", foreignKeys = [
    ForeignKey(entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.RESTRICT),
    ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.RESTRICT)
], indices = [Index("accountId"), Index("categoryId"), Index("localDate"), Index("epochMinute")])
data class EntryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val accountId: Long,
    val categoryId: Long, val direction: Direction, val amount: Long, val note: String?,
    val inclusion: Inclusion, @Embedded val time: EventTime, val accountName: String,
    val categoryName: String, val categoryIcon: String)

@Entity(tableName = "Operation")
data class OperationEntity(@PrimaryKey val uuid: String, val kind: String, val resultId: Long)
