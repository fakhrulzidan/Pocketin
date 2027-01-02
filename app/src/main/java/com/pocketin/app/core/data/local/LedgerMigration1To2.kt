package com.pocketin.app.core.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pocketin.app.core.domain.ledger.nameKey
import com.pocketin.app.core.domain.model.Direction

internal object LedgerMigration1To2 : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Account ADD COLUMN parentId INTEGER REFERENCES Account(id) ON DELETE RESTRICT")
        db.execSQL("ALTER TABLE Account ADD COLUMN status TEXT NOT NULL DEFAULT 'ACTIVE'")
        db.execSQL("ALTER TABLE Account ADD COLUMN startMode TEXT NOT NULL DEFAULT 'FRESH_START'")
        db.execSQL("ALTER TABLE Account ADD COLUMN target INTEGER")
        db.execSQL("ALTER TABLE Account ADD COLUMN lastReconciledAt INTEGER")
        db.execSQL("CREATE UNIQUE INDEX index_Account_parentId_nameKey ON Account(parentId, nameKey)")
        installRootAccountNameConstraints(db)
        db.execSQL("DROP INDEX index_Account_nameKey")

        db.execSQL("ALTER TABLE Category ADD COLUMN isSystem INTEGER NOT NULL DEFAULT 0")
        seedAdminFeeCategory(db)
        db.execSQL("ALTER TABLE Entry ADD COLUMN adminFee INTEGER NOT NULL DEFAULT 0")

        db.execSQL("""
            CREATE TABLE Transfer (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                sourceId INTEGER NOT NULL, destinationId INTEGER NOT NULL,
                principal INTEGER NOT NULL, fee INTEGER NOT NULL, feeMode TEXT NOT NULL,
                sourceInclusion TEXT NOT NULL, destinationInclusion TEXT NOT NULL,
                localDate TEXT NOT NULL, localMinute INTEGER NOT NULL, zone TEXT NOT NULL,
                offsetSeconds INTEGER NOT NULL, epochMinute INTEGER NOT NULL,
                note TEXT, sourceName TEXT NOT NULL, destinationName TEXT NOT NULL,
                FOREIGN KEY(sourceId) REFERENCES Account(id) ON DELETE RESTRICT,
                FOREIGN KEY(destinationId) REFERENCES Account(id) ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX index_Transfer_sourceId ON Transfer(sourceId)")
        db.execSQL("CREATE INDEX index_Transfer_destinationId ON Transfer(destinationId)")

        db.execSQL("""
            CREATE TABLE Adjustment (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                accountId INTEGER NOT NULL, amount INTEGER NOT NULL,
                localDate TEXT NOT NULL, localMinute INTEGER NOT NULL, zone TEXT NOT NULL,
                offsetSeconds INTEGER NOT NULL, epochMinute INTEGER NOT NULL,
                note TEXT, accountName TEXT NOT NULL,
                FOREIGN KEY(accountId) REFERENCES Account(id) ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX index_Adjustment_accountId ON Adjustment(accountId)")
    }
}

internal fun installRootAccountNameConstraints(db: SupportSQLiteDatabase) {
    // SQLite's unique index allows multiple NULL parent IDs.
    db.execSQL("""
        CREATE TRIGGER account_root_name_insert BEFORE INSERT ON Account
        WHEN NEW.parentId IS NULL AND EXISTS (
            SELECT 1 FROM Account WHERE parentId IS NULL AND nameKey = NEW.nameKey
        )
        BEGIN SELECT RAISE(ABORT, 'Duplicate top-level account name'); END
    """.trimIndent())
    db.execSQL("""
        CREATE TRIGGER account_root_name_update BEFORE UPDATE OF parentId, nameKey ON Account
        WHEN NEW.parentId IS NULL AND EXISTS (
            SELECT 1 FROM Account WHERE parentId IS NULL AND nameKey = NEW.nameKey AND id <> OLD.id
        )
        BEGIN SELECT RAISE(ABORT, 'Duplicate top-level account name'); END
    """.trimIndent())
}

internal fun seedAdminFeeCategory(db: SupportSQLiteDatabase) {
    val direction = Direction.EXPENSE.name
    val name = "Biaya Administrasi"
    val key = nameKey(name)
    db.execSQL("UPDATE Category SET isSystem = 1 WHERE direction = ? AND nameKey = ?", arrayOf(direction, key))
    db.execSQL("""
        INSERT INTO Category(direction, name, nameKey, icon, isSystem)
        SELECT ?, ?, ?, ?, 1
        WHERE NOT EXISTS (SELECT 1 FROM Category WHERE direction = ? AND nameKey = ?)
    """.trimIndent(), arrayOf(direction, name, key, "tag", direction, key))
}
