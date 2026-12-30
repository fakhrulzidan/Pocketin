package com.pocketin.app

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketin.app.core.domain.model.Theme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class SettingsThemeTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun hidingNominalPersistsAndMasksHomeTotalAfterRecreation() {
        val preferences = (ui.activity.application as PocketinApplication).preferences
        val original = runBlocking { preferences.state.first().hidden }
        try {
            runBlocking { preferences.setHidden(false) }
            ui.waitUntil(5000) {
                ui.onAllNodesWithContentDescription("Sembunyikan nominal").fetchSemanticsNodes().isNotEmpty()
            }
            ui.onNodeWithContentDescription("Sembunyikan nominal").performClick()
            ui.waitUntil(5000) { runBlocking { preferences.state.first().hidden } }
            ui.activityRule.scenario.recreate()
            ui.waitUntil(5000) {
                ui.onAllNodesWithContentDescription("Tampilkan nominal").fetchSemanticsNodes().isNotEmpty()
            }
            ui.onNodeWithTag("total").assertTextEquals("••••")
        } finally {
            runBlocking { preferences.setHidden(original) }
        }
    }

    @Test fun lightPreferenceSurvivesRecreation() {
        val preferences = (ui.activity.application as PocketinApplication).preferences
        val original = runBlocking { preferences.state.first().theme }
        try {
            runBlocking { preferences.setTheme(Theme.SYSTEM) }
            ui.waitUntil(5000) { ui.onAllNodesWithContentDescription("Pengaturan").fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithContentDescription("Pengaturan").performClick()
            ui.onNodeWithText("Terang").performClick()
            ui.waitUntil(5000) { runBlocking { preferences.state.first().theme == Theme.LIGHT } }
            ui.activityRule.scenario.recreate()
            ui.waitUntil(5000) { ui.onAllNodesWithText("Terang").fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Terang").assertIsSelected()
            ui.onNodeWithText("Sesuai sistem").performClick()
            ui.waitUntil(5000) { runBlocking { preferences.state.first().theme == Theme.SYSTEM } }
        } finally {
            runBlocking { preferences.setTheme(original) }
        }
    }
}
