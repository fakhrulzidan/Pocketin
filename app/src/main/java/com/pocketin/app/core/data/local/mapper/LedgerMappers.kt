package com.pocketin.app.core.data.local.mapper

import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.data.local.entity.*

internal fun AccountEntity.toDomain() = Account(id, kind, name, nameKey, opening, reference,
    zone, offsetSeconds, parentId, status, startMode, target, lastReconciledAt)
internal fun Account.toEntity() = AccountEntity(id, kind, name, nameKey, opening, reference,
    zone, offsetSeconds, parentId, status, startMode, target, lastReconciledAt)

internal fun CategoryEntity.toDomain() = Category(id, direction, name, nameKey, icon, isSystem)
internal fun Category.toEntity() = CategoryEntity(id, direction, name, nameKey, icon, isSystem)

internal fun EntryEntity.toDomain() = Entry(id, accountId, categoryId, direction, amount, note,
    inclusion, time, accountName, categoryName, categoryIcon, adminFee)
internal fun Entry.toEntity() = EntryEntity(id, accountId, categoryId, direction, amount, note,
    inclusion, time, accountName, categoryName, categoryIcon, adminFee)

internal fun OperationEntity.toDomain() = Operation(uuid, kind, resultId)
internal fun Operation.toEntity() = OperationEntity(uuid, kind, resultId)
