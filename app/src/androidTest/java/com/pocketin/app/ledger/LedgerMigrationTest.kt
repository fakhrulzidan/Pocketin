package com.pocketin.app.ledger

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.preferences.DataStorePreferencesRepository
import com.pocketin.app.core.data.repository.RoomLedgerRepository
import com.pocketin.app.core.domain.ledger.TransactionEngine
import com.pocketin.app.core.domain.model.*
import java.time.Clock
import java.time.YearMonth
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LedgerMigrationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val file = "migration-${UUID.randomUUID()}.db"
    private val action = UUID.fromString("b18ba7a4-57d2-4bcf-b65d-2d3581e1170c")
    private val engine = TransactionEngine(Clock.systemUTC())

    @After fun removeFixture() {
        context.deleteDatabase(file)
    }

    @Test fun upgradePreservesR1AndAdoptsExistingExpenseCategory() = runBlocking {
        val preferences = DataStorePreferencesRepository(context)
        val original = preferences.state.first()
        try {
            preferences.setTheme(Theme.DARK)
            preferences.setHidden(true)
            createV1(withAdminCategory = true)
            withLedger { db ->
                val repo = RoomLedgerRepository(db, engine)
                val snapshot = repo.snapshot()
                assertEquals(
                    listOf(
                        Account(5, AccountKind.BANK, "BCA utama", "bca utama", 100_000, 29_977_920,
                            "Asia/Jakarta", 25_200),
                        Account(9, AccountKind.CASH, "Tunai", "tunai", 5_000, 29_977_920,
                            "Asia/Jakarta", 25_200),
                    ),
                    snapshot.accounts,
                )
                assertEquals(
                    listOf(
                        Entry(21, 5, 11, Direction.EXPENSE, 2_500, "uji", Inclusion.AFTER_REFERENCE,
                            EventTime("2026-12-01", 600, "Asia/Jakarta", 25_200, 29_978_100),
                            "BCA lama", "Biaya lama", "tag"),
                        Entry(20, 5, 11, Direction.EXPENSE, 1_000, null, Inclusion.INCLUDED,
                            EventTime("2026-11-30", 400, "Asia/Jakarta", 25_200, 29_977_900),
                            "BCA lama", "biaya administrasi", "heart"),
                    ),
                    snapshot.entries,
                )
                assertEquals(mapOf(5L to 97_500L, 9L to 5_000L), snapshot.projection.balances)
                assertEquals(102_500L, snapshot.projection.total)
                assertEquals(CashFlow(0, 2_500), snapshot.projection.months.getValue(YearMonth.of(2026, 12)))
                assertEquals(CashFlow(0, 1_000), snapshot.projection.months.getValue(YearMonth.of(2026, 11)))
                assertEquals(Operation(action.toString(), "createEntry", 21L), repo.result(action))
                assertEquals(Category(11, Direction.EXPENSE, "biaya administrasi", "biaya administrasi",
                    "heart", isSystem = true), snapshot.categories.single { it.isSystem })
                assertFalse(snapshot.categories.single { it.direction == Direction.INCOME }.isSystem)
                db.openHelper.writableDatabase.query("PRAGMA foreign_key_check").use { assertFalse(it.moveToFirst()) }
                assertEquals(UserPreferences(Theme.DARK, true), preferences.state.first())
            }
        } finally {
            preferences.setTheme(original.theme)
            preferences.setHidden(original.hidden)
        }
    }

    @Test fun seedsMissingExpenseCategoryOnlyOnceAcrossReopens() = runBlocking {
        createV1(withAdminCategory = false)
        repeat(2) {
            withLedger { db ->
                val categories = RoomLedgerRepository(db, engine).snapshot().categories
                val system = categories.single { it.isSystem }
                assertEquals("Biaya Administrasi", system.name)
                assertEquals(Direction.EXPENSE, system.direction)
                assertEquals(listOf(12L), categories.filter { !it.isSystem }.map { it.id })
            }
        }
    }

    @Test fun rollsBackSchemaAndDataWhenUpgradeFails() {
        createV1(withAdminCategory = true)
        val path = context.getDatabasePath(file).path
        SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READWRITE).use {
            it.execSQL("CREATE VIEW Adjustment AS SELECT id FROM Account")
        }
        withLedger { db ->
            assertThrows(SQLiteException::class.java) { db.openHelper.writableDatabase }
        }
        SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
            assertEquals(1, db.version)
            db.rawQuery("SELECT * FROM Account WHERE id = 5", null).use {
                assertTrue(it.moveToFirst())
                assertEquals(-1, it.getColumnIndex("parentId"))
                assertEquals(100_000L, it.getLong(it.getColumnIndexOrThrow("opening")))
            }
            db.rawQuery("SELECT * FROM Category WHERE id = 11", null).use {
                assertTrue(it.moveToFirst())
                assertEquals(-1, it.getColumnIndex("isSystem"))
                assertEquals("heart", it.getString(it.getColumnIndexOrThrow("icon")))
            }
            db.rawQuery("SELECT amount FROM Entry WHERE id = 21", null).use {
                assertTrue(it.moveToFirst())
                assertEquals(2_500L, it.getLong(0))
            }
            db.execSQL("DROP VIEW Adjustment")
        }
        withLedger { db ->
            assertEquals(2, db.openHelper.writableDatabase.version)
        }
    }

    private inline fun withLedger(block: (LedgerDatabase) -> Unit) {
        val db = LedgerDatabase.open(context, file)
        try {
            block(db)
        } finally {
            db.close()
        }
    }

    private fun createV1(withAdminCategory: Boolean) {
        val schema = instrumentation.context.assets.open("${LedgerDatabase::class.java.name}/1.json")
            .bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
        context.openOrCreateDatabase(file, 0, null).use { db ->
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                fun sql(statement: String) = statement.replace("\${TABLE_NAME}", entity.getString("tableName"))
                db.execSQL(sql(entity.getString("createSql")))
                val indices = entity.getJSONArray("indices")
                for (j in 0 until indices.length()) {
                    db.execSQL(sql(indices.getJSONObject(j).getString("createSql")))
                }
            }
            val queries = schema.getJSONArray("setupQueries")
            for (i in 0 until queries.length()) db.execSQL(queries.getString(i))
            db.version = 1
            db.execSQL("INSERT INTO Account VALUES (5,'BANK','BCA utama','bca utama',100000,29977920,'Asia/Jakarta',25200)")
            db.execSQL("INSERT INTO Account VALUES (9,'CASH','Tunai','tunai',5000,29977920,'Asia/Jakarta',25200)")
            db.execSQL("INSERT INTO Category VALUES (12,'INCOME','Biaya Administrasi','biaya administrasi','gift')")
            if (!withAdminCategory) return
            db.execSQL("INSERT INTO Category VALUES (11,'EXPENSE','biaya administrasi','biaya administrasi','heart')")
            db.execSQL("""
                INSERT INTO Entry (id,accountId,categoryId,direction,amount,note,inclusion,accountName,categoryName,
                    categoryIcon,localDate,localMinute,zone,offsetSeconds,epochMinute) VALUES
                    (21,5,11,'EXPENSE',2500,'uji','AFTER_REFERENCE','BCA lama','Biaya lama',
                        'tag','2026-12-01',600,'Asia/Jakarta',25200,29978100),
                    (20,5,11,'EXPENSE',1000,NULL,'INCLUDED','BCA lama','biaya administrasi',
                        'heart','2026-11-30',400,'Asia/Jakarta',25200,29977900)
            """.trimIndent())
            db.execSQL("INSERT INTO Operation VALUES (?,'createEntry',21)", arrayOf(action.toString()))
        }
    }
}
