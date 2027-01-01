package com.pocketin.app.navigation

import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.transactions.TransactionDraft

sealed interface Panel {
    data class AccountForm(val draft: AccountDraft) : Panel
    data class Editor(val draft: TransactionDraft) : Panel
    data class Detail(val id: Long) : Panel
    data class AccountDetail(val id: Long) : Panel
}
