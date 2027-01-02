package com.pocketin.app.core.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pocketin.app.core.domain.model.EventTime

@Entity(
    tableName = "Adjustment",
    foreignKeys = [ForeignKey(
        entity = AccountEntity::class, parentColumns = ["id"],
        childColumns = ["accountId"], onDelete = ForeignKey.RESTRICT,
    )],
    indices = [Index("accountId")],
)
data class AdjustmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val amount: Long,
    @Embedded val time: EventTime,
    val note: String?,
    val accountName: String,
)
