package com.pocketin.app.core.data.local

import androidx.room.*
import com.pocketin.app.core.data.local.entity.*

@Dao
internal interface LedgerDao {
    @Query("SELECT * FROM Account ORDER BY id") suspend fun accounts(): List<AccountEntity>
    @Query("SELECT * FROM Category ORDER BY id") suspend fun categories(): List<CategoryEntity>
    @Query("SELECT * FROM Entry ORDER BY epochMinute DESC, id DESC") suspend fun entries(): List<EntryEntity>
    @Query("SELECT * FROM Entry WHERE id = :id") suspend fun entry(id: Long): EntryEntity?
    @Query("SELECT * FROM Operation WHERE uuid = :uuid") suspend fun result(uuid: String): OperationEntity?
    @Query("SELECT EXISTS(SELECT 1 FROM Entry WHERE categoryId = :id)")
    suspend fun categoryInUse(id: Long): Boolean
    @Insert suspend fun add(value: AccountEntity): Long
    @Insert suspend fun add(value: CategoryEntity): Long
    @Insert suspend fun add(value: EntryEntity): Long
    @Insert suspend fun record(value: OperationEntity)
    @Update suspend fun update(value: AccountEntity)
    @Update suspend fun update(value: CategoryEntity)
    @Update suspend fun update(value: EntryEntity)
    @Delete suspend fun delete(value: CategoryEntity)
    @Delete suspend fun delete(value: EntryEntity)
}
