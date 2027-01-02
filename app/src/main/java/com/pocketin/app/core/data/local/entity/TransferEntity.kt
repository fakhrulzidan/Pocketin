package com.pocketin.app.core.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pocketin.app.core.domain.model.EventTime
import com.pocketin.app.core.domain.model.Inclusion

@Entity(
    tableName = "Transfer",
    foreignKeys = [
        ForeignKey(entity = AccountEntity::class, parentColumns = ["id"],
            childColumns = ["sourceId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = AccountEntity::class, parentColumns = ["id"],
            childColumns = ["destinationId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("sourceId"), Index("destinationId")],
)
data class TransferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId: Long,
    val destinationId: Long,
    val principal: Long,
    val fee: Long,
    val feeMode: TransferFeeMode,
    val sourceInclusion: Inclusion,
    val destinationInclusion: Inclusion,
    @Embedded val time: EventTime,
    val note: String?,
    val sourceName: String,
    val destinationName: String,
)

enum class TransferFeeMode { ADDED, DEDUCTED }
