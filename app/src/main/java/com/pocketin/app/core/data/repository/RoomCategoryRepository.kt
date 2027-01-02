package com.pocketin.app.core.data.repository

import com.pocketin.app.core.domain.ledger.TransactionEngine

import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.domain.repository.*
import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.local.mapper.*
import com.pocketin.app.core.domain.ledger.nameKey
import java.time.*
import java.util.UUID

import com.pocketin.app.core.domain.repository.CategoryRepository

internal class RoomCategoryRepository(db: LedgerDatabase, private val engine: TransactionEngine,
    private val commit: IdempotentCommit) : CategoryRepository {
    private val dao = db.ledger()

    override suspend fun saveCategory(action: UUID, id: Long?, direction: Direction, rawName: String, icon: String) =
        commit.run(action, if (id == null) "createCategory" else "editCategory") {
            val name = engine.label(rawName, 60, true)
            require(icon.isNotBlank())
            if (id == null) {
                dao.add(Category(0, direction, name, nameKey(name), icon).toEntity())
            } else {
                val old = dao.categories().single { it.id == id }
                require(old.direction == direction)
                require(!old.isSystem || name == old.name)
                dao.update(old.copy(name = name, nameKey = nameKey(name), icon = icon))
                id
            }
        }

    override suspend fun deleteCategory(action: UUID, id: Long) = commit.run(action, "deleteCategory") {
        val category = dao.categories().single { it.id == id }
        require(!category.isSystem)
        if (dao.categoryInUse(id)) throw CategoryInUseException()
        dao.delete(category)
        id
    }

}
