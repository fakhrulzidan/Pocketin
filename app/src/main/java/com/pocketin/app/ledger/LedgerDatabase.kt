package com.pocketin.app.ledger

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase

enum class AccountKind { BANK, WALLET, CASH }
enum class Direction { INCOME, EXPENSE }
enum class Inclusion { INCLUDED, NOT_INCLUDED, AFTER_REFERENCE }

@Entity(indices = [Index(value = ["nameKey"], unique = true)])
data class Account(@PrimaryKey(autoGenerate = true) val id: Long = 0, val kind: AccountKind,
    val name: String, val nameKey: String, val opening: Long, val reference: Long,
    val zone: String, val offsetSeconds: Int)

@Entity(indices = [Index(value = ["direction", "nameKey"], unique = true)])
data class Category(@PrimaryKey(autoGenerate = true) val id: Long = 0, val direction: Direction,
    val name: String, val nameKey: String, val icon: String)

data class EventTime(val localDate: String, val localMinute: Int, val zone: String,
    val offsetSeconds: Int, val epochMinute: Long)

@Entity(foreignKeys = [
    ForeignKey(entity = Account::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.RESTRICT),
    ForeignKey(entity = Category::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.RESTRICT)
], indices = [Index("accountId"), Index("categoryId"), Index("localDate"), Index("epochMinute")])
data class Entry(@PrimaryKey(autoGenerate = true) val id: Long = 0, val accountId: Long,
    val categoryId: Long, val direction: Direction, val amount: Long, val note: String?,
    val inclusion: Inclusion, @Embedded val time: EventTime, val accountName: String,
    val categoryName: String, val categoryIcon: String)

@Entity
data class Operation(@PrimaryKey val uuid: String, val kind: String, val resultId: Long)

@Dao
internal interface LedgerDao {
    @Query("SELECT * FROM Account ORDER BY id") suspend fun accounts(): List<Account>
    @Query("SELECT * FROM Category ORDER BY id") suspend fun categories(): List<Category>
    @Query("SELECT * FROM Entry ORDER BY epochMinute DESC, id DESC") suspend fun entries(): List<Entry>
    @Query("SELECT * FROM Operation WHERE uuid = :uuid") suspend fun result(uuid: String): Operation?
    @Insert suspend fun add(value: Account): Long
    @Insert suspend fun add(value: Category): Long
    @Insert suspend fun add(value: Entry): Long
    @Insert suspend fun record(value: Operation)
    @Update suspend fun update(value: Account)
    @Update suspend fun update(value: Category)
    @Update suspend fun update(value: Entry)
    @Delete suspend fun delete(value: Category)
    @Delete suspend fun delete(value: Entry)
}

@Database(entities = [Account::class, Category::class, Entry::class, Operation::class], version = 1)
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
