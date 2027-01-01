package com.pocketin.app.presentation

import com.pocketin.app.core.domain.ledger.TransactionEngine

import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.EntryInput
import com.pocketin.app.core.domain.model.EventTime
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.repository.LedgerRepository

import com.pocketin.app.core.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import com.pocketin.app.core.domain.repository.LedgerConstraintException
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.*
import java.util.UUID

class FinanceViewModel(
    private val repo: LedgerRepository,
    val engine: TransactionEngine,
    val preferences: Flow<UserPreferences>,
) : ViewModel() {
    private val current = MutableStateFlow<LedgerSnapshot?>(null)
    val snapshot = current.asStateFlow()
    val session = UUID.randomUUID()
    var homeMonth by mutableStateOf(YearMonth.now())
    var historyMonth by mutableStateOf(YearMonth.now())
    var panel by mutableStateOf<Panel?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var uncertain by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    var message by mutableStateOf<String?>(null)
    var savedEntry by mutableStateOf<Long?>(null)
    private var initial: Panel? = null
    private var action = UUID.randomUUID()
    val dirty get() = panel != initial
    init { refresh() }

    fun refresh() = viewModelScope.launch {
        try { current.value = repo.snapshot(); error = null }
        catch (e: Exception) { if (e is CancellationException) throw e; error = "Data belum dapat dibuka" }
    }

    fun open(next: Panel?) {
        if (busy || uncertain) return
        panel = next
        initial = next
        error = null
        message = null
        savedEntry = null
        action = UUID.randomUUID()
    }

    fun change(next: Panel) {
        if (busy || uncertain) return
        panel = next
        action = UUID.randomUUID()
        error = null
    }

    fun editor(row: Entry? = null) {
        val data = current.value ?: return
        if (data.accounts.isEmpty()) { open(Panel.AccountForm(true)); return }
        val zone = row?.time?.zone?.let(ZoneId::of) ?: ZoneId.systemDefault()
        val time = row?.time?.let { LocalDate.parse(it.localDate).atStartOfDay().plusMinutes(it.localMinute.toLong()) }
            ?: LocalDateTime.now(zone).withSecond(0).withNano(0)
        open(Panel.Editor(row?.id, row?.accountId ?: data.accounts.singleOrNull()?.id, row?.categoryId,
            row?.direction ?: Direction.EXPENSE, row?.amount?.toString().orEmpty(), row?.note.orEmpty(),
            time, zone, row?.inclusion))
    }

    fun requiresInclusion(draft: Panel.Editor): Boolean {
        val reference = current.value?.accounts?.find { it.id == draft.account }?.reference ?: return false
        return runCatching { event(draft).epochMinute <= reference }.getOrDefault(false)
    }

    private fun event(d: Panel.Editor): EventTime {
        val offset = current.value?.entries?.find { it.id == d.id }?.time?.offsetSeconds?.let(ZoneOffset::ofTotalSeconds)
        return engine.time(d.local, d.zone, offset)
    }

    fun changeTime(d: Panel.Editor, local: LocalDateTime) {
        val next = d.copy(local = local)
        val ref = current.value?.accounts?.find { it.id == d.account }?.reference
        val retained = if (ref != null && d.account != null) runCatching {
            engine.retainedChoice(d.account, d.account, event(d).epochMinute, event(next).epochMinute, ref, d.inclusion)
        }.getOrNull() else null
        change(next.copy(inclusion = retained))
    }

    fun close() {
        val id = (panel as? Panel.Editor)?.id
        open(id?.let(Panel::Detail))
    }

    fun save() {
        val draft = panel ?: return
        if (uncertain) { checkResult(draft); return }
        val token = action
        mutate {
            when (draft) {
                is Panel.AccountForm -> {
                    val kind = requireNotNull(draft.kind) { "Pilih jenis rekening" }
                    require(draft.name.isNotBlank()) { "Isi nama rekening" }
                    repo.createAccount(token, kind, draft.name, draft.opening, ZoneId.systemDefault())
                }
                is Panel.Editor -> {
                    val input = EntryInput(requireNotNull(draft.account) { "Pilih rekening" },
                        requireNotNull(draft.category) { "Pilih kategori" }, draft.direction, draft.amount,
                        draft.note, draft.local, draft.zone, draft.inclusion)
                    repo.saveEntry(token, draft.id, input)
                }
                is Panel.Detail -> repo.deleteEntry(token, draft.id)
                else -> error("Aksi tidak tersedia")
            }
        }
    }

    private fun mutate(write: suspend () -> Long) {
        if (busy || uncertain) return
        busy = true
        val draft = panel
        viewModelScope.launch {
            try {
                val id = write()
                uncertain = true
                finish(draft, id)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                error = when (e) {
                    is LedgerConstraintException -> "Nama rekening sudah digunakan"
                    is IllegalArgumentException -> e.message?.takeUnless { it.startsWith("Failed requirement") } ?: "Periksa isian"
                    is ArithmeticException -> "Hasil saldo atau arus kas melampaui batas"
                    else -> { uncertain = true; "Periksa status simpan sebelum mencoba lagi." }
                }
            } finally { busy = false }
        }
    }

    private fun checkResult(draft: Panel) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                val result = repo.result(action)
                if (result != null) finish(draft, result.resultId)
                else { uncertain = false; error = "Perubahan belum tersimpan. Coba lagi." }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                error = "Status belum diketahui. Periksa kembali."
            } finally { busy = false }
        }
    }

    private suspend fun finish(draft: Panel?, id: Long) {
        current.value = repo.snapshot()
        uncertain = false
        busy = false
        open(null)
        if (draft is Panel.AccountForm && draft.resumeEntry) editor()
        else if (draft is Panel.Editor) {
            message = "Transaksi tersimpan · " + draft.local.toLocalDate()
            savedEntry = id
        } else message = if (draft is Panel.Detail) "Transaksi dihapus" else "Rekening tersimpan"
    }
}
