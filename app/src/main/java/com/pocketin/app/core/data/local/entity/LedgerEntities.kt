package com.pocketin.app.core.data.local.entity

import androidx.room.*
import com.pocketin.app.core.domain.model.*

@Entity(
    tableName = "Account",
    foreignKeys = [ForeignKey(
        entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["parentId"],
        onDelete = ForeignKey.RESTRICT,
    )],
    indices = [Index(value = ["parentId", "nameKey"], unique = true)],
)
data class AccountEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val kind: AccountKind,
    val name: String, val nameKey: String, val opening: Long, val reference: Long,
    val zone: String, val offsetSeconds: Int,
    val parentId: Long? = null,
    @ColumnInfo(defaultValue = "'ACTIVE'") val status: AccountStatus = AccountStatus.ACTIVE,
    @ColumnInfo(defaultValue = "'FRESH_START'") val startMode: AccountStartMode = AccountStartMode.FRESH_START,
    val target: Long? = null,
    val lastReconciledAt: Long? = null,
)

@Entity(tableName = "Category", indices = [Index(value = ["direction", "nameKey"], unique = true)])
data class CategoryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val direction: Direction,
    val name: String, val nameKey: String, val icon: String,
    @ColumnInfo(defaultValue = "0") val isSystem: Boolean = false,
)

@Entity(tableName = "Entry", foreignKeys = [
    ForeignKey(entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.RESTRICT),
    ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.RESTRICT)
], indices = [Index("accountId"), Index("categoryId"), Index("localDate"), Index("epochMinute")])
data class EntryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val accountId: Long,
    val categoryId: Long, val direction: Direction, val amount: Long, val note: String?,
    val inclusion: Inclusion, @Embedded val time: EventTime, val accountName: String,
    val categoryName: String, val categoryIcon: String,
    @ColumnInfo(defaultValue = "0") val adminFee: Long = 0,
)

@Entity(tableName = "Operation")
data class OperationEntity(@PrimaryKey val uuid: String, val kind: String, val resultId: Long)
