package com.pocketin.app.core.ui.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.repository.LedgerReader
import com.pocketin.app.core.domain.repository.OperationLookup
import java.io.Serializable
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FormSubmitState<D>(
    val draft: D? = null,
    val dirty: Boolean = false,
    val busy: Boolean = false,
    val uncertain: Boolean = false,
    val error: UiText? = null,
)

private const val MAX_SAVED_TEXT_LENGTH = 4_096

private data class FormSession<D : Serializable>(
    val initial: D,
    val draft: D,
    val action: UUID = UUID.randomUUID(),
    val requiresCheck: Boolean = false,
) : Serializable

abstract class FormSubmitViewModel<D : Serializable>(
    private val handle: SavedStateHandle,
    private val reader: LedgerReader,
    private val lookup: OperationLookup,
    scope: CoroutineScope? = null,
) : ViewModel() {
    private val workScope = scope ?: viewModelScope
    private var session = handle.get<FormSession<D>>("form")
    private val state = MutableStateFlow(FormSubmitState<D>())
    val uiState = state.asStateFlow()

    init { publish() }

    private fun publish(busy: Boolean = false, error: UiText? = null, uncertain: Boolean = session?.requiresCheck == true) {
        val form = session
        state.value = FormSubmitState(form?.draft, form != null && form.draft != form.initial, busy, uncertain, error)
    }

    private fun persist(form: FormSession<D>?) {
        session = form
        if (form == null) handle.remove<FormSession<D>>("form") else handle["form"] = form
    }

    // This limits the saved-state payload. Business validation still runs on submit.
    protected fun fitsSavedText(vararg fields: String): Boolean =
        fields.all { it.length <= MAX_SAVED_TEXT_LENGTH }

    protected open fun fitsSavedState(draft: D): Boolean = true

    private fun rejectOversizedDraft(draft: D): Boolean {
        if (fitsSavedState(draft)) return false
        publish(error = UiText.Resource(R.string.error_draft_too_long))
        return true
    }

    fun open(draft: D) {
        if (state.value.busy || state.value.uncertain) return
        if (rejectOversizedDraft(draft)) return
        persist(FormSession(draft, draft))
        publish()
    }

    fun change(draft: D) {
        val form = session ?: return
        if (state.value.busy || state.value.uncertain) return
        if (rejectOversizedDraft(draft)) return
        persist(form.copy(draft = draft, action = UUID.randomUUID()))
        publish()
    }

    fun close() {
        if (state.value.busy || state.value.uncertain) return
        persist(null)
        publish()
    }

    fun save(onSuccess: (D, Long, LedgerSnapshot) -> Unit) {
        val form = session ?: return
        if (state.value.busy) return
        val checking = state.value.uncertain
        // If the process stops during a write, the restored draft must look up
        // the same UUID before it can submit again.
        persist(form.copy(requiresCheck = true))
        publish(busy = true, uncertain = checking)
        workScope.launch {
            val outcome = try {
                val id = if (checking) lookup.result(form.action)?.resultId else write(form.action, form.draft)
                if (id == null) {
                    persist(form.copy(requiresCheck = false))
                    publish(error = UiText.Resource(R.string.error_save_failed))
                    return@launch
                }
                publish(busy = true)
                id to reader.snapshot()
            } catch (error: Exception) {
                if (error is CancellationException) {
                    publish()
                    throw error
                }
                val known = if (checking || state.value.uncertain) null else failureMessage(error)
                if (known != null) persist(form.copy(requiresCheck = false))
                publish(error = known ?: UiText.Resource(
                    if (checking) R.string.error_save_unknown else R.string.error_check_save
                ))
                return@launch
            }
            persist(null)
            publish()
            onSuccess(form.draft, outcome.first, outcome.second)
        }
    }

    protected open fun failureMessage(error: Exception): UiText? = submitError(error)

    protected abstract suspend fun write(action: UUID, draft: D): Long
}
