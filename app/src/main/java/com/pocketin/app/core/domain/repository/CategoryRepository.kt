package com.pocketin.app.core.domain.repository

import java.time.ZoneId
import java.util.UUID

import com.pocketin.app.core.domain.model.*

interface CategoryRepository {
    suspend fun saveCategory(action: UUID, id: Long?, direction: Direction, rawName: String, icon: String): Long
    suspend fun deleteCategory(action: UUID, id: Long): Long
}
