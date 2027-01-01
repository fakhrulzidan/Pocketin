package com.pocketin.app.core.data.local

import com.pocketin.app.core.domain.model.Category

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.data.local.entity.*

@Database(entities = [AccountEntity::class, CategoryEntity::class, EntryEntity::class, OperationEntity::class], version = 1)
abstract class LedgerDatabase : RoomDatabase() {
    internal abstract fun ledger(): LedgerDao
    companion object {
        internal val defaults = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                val expense = mapOf("Makanan" to "utensils", "Transportasi" to "bus", "Belanja" to "shopping_bag", "Lainnya" to "tag")
                val income = mapOf("Gaji" to "briefcase", "Bonus" to "gift", "Lainnya" to "banknote")
                for ((direction, items) in mapOf(Direction.EXPENSE to expense, Direction.INCOME to income)) {
                    for ((name, icon) in items) {
                        db.execSQL("INSERT INTO Category(direction,name,nameKey,icon) VALUES (?,?,?,?)",
                            arrayOf(direction.name, name, name.lowercase(), icon))
                    }
                }
            }
        }
        fun open(context: Context): LedgerDatabase = Room.databaseBuilder(context.applicationContext,
            LedgerDatabase::class.java, "ledger.db").addCallback(defaults).build()
    }
}
