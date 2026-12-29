package com.pocketin.app.core.domain.model

enum class Theme { SYSTEM, LIGHT, DARK }
data class UserPreferences(val theme: Theme, val hidden: Boolean)
