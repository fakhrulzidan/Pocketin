package com.pocketin.app

import com.pocketin.app.core.domain.model.CashFlow
import com.pocketin.app.core.domain.model.Inclusion

import com.pocketin.app.navigation.SheetViewModel
import com.pocketin.app.navigation.Panel
import android.widget.DatePicker
import android.view.View
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.ViewAction
import androidx.test.espresso.UiController
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CoreFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private val repo get() = (ui.activity.application as PocketinApplication).ledger
    private fun data() = runBlocking { repo.snapshot() }
    private fun click(label: String) {
        if (label in setOf("Beranda", "Rekening", "Riwayat")) ui.onNodeWithTag("tab-" + label).performClick()
        else ui.onNode(hasText(label) and hasClickAction()).performClick()
    }
    private fun field(label: String, value: String) {
        ui.onNodeWithTag(label).performScrollTo().performTextReplacement(value)
    }
    private fun pick(label: String, value: String) {
        ui.onNodeWithTag(label).performScrollTo().performClick()
        ui.onNode(hasText(value) and hasClickAction() and hasAnyAncestor(isPopup())).performClick()
    }
    private fun save() { ui.onNodeWithText("Simpan").performScrollTo().performClick() }
    private fun waitFor(text: String) = ui.waitUntil(15000) {
        ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
    private fun verifyTotal(expected: String) {
        ui.waitUntil(15000) { ui.onAllNodes(hasTestTag("total") and hasText(expected)).fetchSemanticsNodes().size == 1 }
    }
    private fun include() {
        if (ui.onAllNodesWithTag("Inklusi").fetchSemanticsNodes().isNotEmpty()) pick("Inklusi", "Belum termasuk")
    }
    private fun createAccount(name: String, opening: String) {
        pick("Jenis rekening", "Uang tunai")
        field("Nama rekening", name)
        field("Saldo awal", opening)
        save()
    }

    // The host can split the same scenario across real process stops using the phase argument.
    @Test fun offlineCoreFlow() {
        waitFor("Beranda")
        val phase = InstrumentationRegistry.getArguments().getString("phase")
        if (phase == "interruptBefore" || phase == "interruptAfter") {
            interruptSave(phase)
            return
        }
        if (phase == "verifyInterrupt") {
            verifyTotal("Rp343.000")
            val snapshot = data()
            assertEquals(2, snapshot.entries.size)
            assertEquals(1, snapshot.entries.count { it.note == "Uji batas commit" })
            assertEquals(CashFlow(50000, 7000), snapshot.projection.months.getValue(java.time.YearMonth.now()))
            return
        }
        if (phase == null || phase == "create") {
            assertTrue("Jalankan pada instalasi uji kosong", data().accounts.isEmpty())
            click("Catat")
            createAccount("Tunai M2", "200000")
            waitFor("Catat transaksi")
            ui.onNodeWithTag("Rekening").assertTextContains("Rekening · Tunai M2")
            field("Nominal", "20000")
            pick("Kategori", "Makanan")
            include()
            field("Catatan (opsional)", "Makan M2")
            save()
            verifyTotal("Rp180.000")
            click("Catat")
            click("Pemasukan")
            field("Nominal", "50000")
            pick("Kategori", "Gaji")
            include()
            save()
            verifyTotal("Rp230.000")
            click("Rekening")
            click("Tambah rekening")
            createAccount("Bank M2", "100000")
            ui.waitUntil(15000) { data().accounts.size == 2 }
            click("Beranda")
            verifyTotal("Rp330.000")
            click("Riwayat")
            waitFor("Makan M2")
            ui.onNodeWithText("Gaji").assertExists()
            click("Beranda")
            click("Catat")
            field("Nominal", "999")
            // Leave an unsubmitted editor at the process boundary.
        }
        if (phase == null) {
            click("Tutup"); click("Buang perubahan")
        }
        if (phase == null || phase == "edit") {
            verifyTotal("Rp330.000")
            assertEquals(2, data().entries.size)
            click("Riwayat"); click("Makan M2"); click("Edit transaksi")
            field("Nominal", "80000")
            pick("Rekening", "Bank M2")
            val earlier = LocalDate.now().withDayOfMonth(1).minusDays(1)
            click(LocalDate.now().toString())
            onView(isAssignableFrom(DatePicker::class.java)).perform(object : ViewAction {
                override fun getConstraints() = isAssignableFrom(DatePicker::class.java)
                override fun getDescription() = "Pilih bulan sebelumnya"
                override fun perform(controller: UiController, view: View) {
                    (view as DatePicker).updateDate(earlier.year, earlier.monthValue - 1, earlier.dayOfMonth)
                    controller.loopMainThreadUntilIdle()
                }
            })
            onView(androidx.test.espresso.matcher.ViewMatchers.withId(android.R.id.button1))
                .perform(androidx.test.espresso.action.ViewActions.click())
            include(); save()
            waitFor("Lihat detail")
            assertEquals(2, data().entries.size)
            click("Beranda")
            verifyTotal("Rp270.000")
            val snapshot = data()
            assertEquals(listOf(250000L, 20000L), snapshot.accounts.map { snapshot.projection.balances.getValue(it.id) })
            assertEquals(CashFlow(0,80000), snapshot.projection.months[java.time.YearMonth.from(earlier)])
            assertEquals(CashFlow(50000,0), snapshot.projection.months[java.time.YearMonth.now()])
        }
        if (phase == null || phase == "delete") {
            verifyTotal("Rp270.000")
            click("Riwayat")
            ui.onNodeWithContentDescription("Bulan sebelumnya").performClick()
            click("Makan M2")
            click("Hapus transaksi"); click("Batal")
            ui.onNodeWithText("Pengeluaran · Rp80.000").assertExists()
            click("Hapus transaksi")
            waitFor(ui.activity.getString(R.string.delete_confirm))
            ui.onNode(hasText(ui.activity.getString(R.string.delete_entry)) and hasClickAction()).performClick()
            waitFor("Transaksi dihapus")
            click("Beranda"); verifyTotal("Rp350.000")
        }
        if (phase == null || phase == "verify") {
            verifyTotal("Rp350.000")
            val snapshot = data()
            assertEquals(listOf(250000L, 100000L), snapshot.accounts.map { snapshot.projection.balances.getValue(it.id) })
            assertEquals(1, snapshot.entries.size)
            assertEquals(mapOf(java.time.YearMonth.now() to CashFlow(50000,0)), snapshot.projection.months)
            click("Riwayat"); waitFor("Gaji")
            ui.onNodeWithContentDescription("Bulan sebelumnya").performClick()
            val previousMonth = java.time.YearMonth.now().minusMonths(1).month.getDisplayName(
                java.time.format.TextStyle.FULL, java.util.Locale.forLanguageTag("id-ID"),
            )
            waitFor(ui.activity.getString(R.string.history_past_empty_title, previousMonth))
            ui.onNodeWithText(ui.activity.getString(R.string.return_current_month)).performScrollTo().performClick()
            waitFor("Gaji")
        }
    }

    // Host-only checkpoint: stop the real process at a known point in a submission.
    private fun interruptSave(phase: String) {
        verifyTotal("Rp350.000")
        val before = phase == "interruptBefore"
        val app = ui.activity.application as PocketinApplication
        val snapshot = data()
        val model = androidx.lifecycle.ViewModelProvider(ui.activity)[SheetViewModel::class.java]
        ui.runOnIdle { model.editor(snapshot) }
        ui.waitUntil(5_000) { model.uiState.value.panel is Panel.Editor }
        ui.runOnIdle {
            val draft = model.uiState.value.panel as Panel.Editor
            model.change(Panel.Editor(draft.draft.copy(account = snapshot.accounts.first().id,
                category = snapshot.categories.single { it.name == "Makanan" }.id,
                amount = "7000", note = "Uji batas commit", inclusion = Inclusion.NOT_INCLUDED)))
        }
        val lock = if (before) android.database.sqlite.SQLiteDatabase.openDatabase(
            app.getDatabasePath("ledger.db").path, null, android.database.sqlite.SQLiteDatabase.OPEN_READWRITE
        ).also { it.beginTransactionNonExclusive() } else null
        val submitted = java.util.concurrent.CountDownLatch(1)
        val release = java.util.concurrent.CountDownLatch(1)
        try {
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                model.save()
                submitted.countDown()
                // Keep the main thread from presenting success until the test terminates it.
                release.await(30, java.util.concurrent.TimeUnit.SECONDS)
            }
            assertTrue(submitted.await(10, java.util.concurrent.TimeUnit.SECONDS))
            if (!before) {
                kotlinx.coroutines.runBlocking {
                    kotlinx.coroutines.withTimeout(15000) {
                        while (app.ledger.snapshot().projection.total != 343000L) kotlinx.coroutines.delay(25)
                    }
                }
            }
            java.io.File(app.filesDir, phase).writeText("submitted=" + phase + " pid=" + android.os.Process.myPid())
            android.os.Process.killProcess(android.os.Process.myPid())
        } finally {
            release.countDown()
            lock?.endTransaction()
            lock?.close()
        }
    }
}
