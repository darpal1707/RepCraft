package com.repcraft.app.data

import android.content.Context
import app.talktofit.exerciseplayer.ExerciseSex
import com.repcraft.app.model.StageBackdropMode
import com.repcraft.app.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UserPrefsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val stageBackdrop: StageBackdropMode = StageBackdropMode.MATERIAL_YOU,
    val defaultSex: ExerciseSex = ExerciseSex.MALE,
    val favorites: Set<String> = emptySet(),
    val recents: List<String> = emptyList(),
)

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("repcraft_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<UserPrefsState> = _state.asStateFlow()

    private fun load(): UserPrefsState {
        val theme = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
        val backdrop = prefs.getString(KEY_BACKDROP, StageBackdropMode.MATERIAL_YOU.name)
            ?.let { runCatching { StageBackdropMode.valueOf(it) }.getOrNull() } ?: StageBackdropMode.MATERIAL_YOU
        val sex = prefs.getString(KEY_SEX, ExerciseSex.MALE.name)
            ?.let { runCatching { ExerciseSex.valueOf(it) }.getOrNull() } ?: ExerciseSex.MALE
        val favorites = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet().orEmpty()
        val recents = prefs.getString(KEY_RECENTS, "")
            .orEmpty()
            .split(",")
            .filter { it.isNotBlank() }

        return UserPrefsState(
            themeMode = theme,
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true),
            stageBackdrop = backdrop,
            defaultSex = sex,
            favorites = favorites,
            recents = recents,
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _state.update { it.copy(themeMode = mode) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        _state.update { it.copy(useDynamicColor = enabled) }
    }

    fun setStageBackdrop(mode: StageBackdropMode) {
        prefs.edit().putString(KEY_BACKDROP, mode.name).apply()
        _state.update { it.copy(stageBackdrop = mode) }
    }

    fun setDefaultSex(sex: ExerciseSex) {
        prefs.edit().putString(KEY_SEX, sex.name).apply()
        _state.update { it.copy(defaultSex = sex) }
    }

    fun toggleFavorite(exerciseId: String) {
        val updated = _state.value.favorites.toMutableSet().apply {
            if (!add(exerciseId)) remove(exerciseId)
        }.toSet()
        prefs.edit().putStringSet(KEY_FAVORITES, updated).apply()
        _state.update { it.copy(favorites = updated) }
    }

    fun recordRecent(exerciseId: String) {
        val updated = (listOf(exerciseId) + _state.value.recents.filterNot { it == exerciseId }).take(16)
        prefs.edit().putString(KEY_RECENTS, updated.joinToString(",")).apply()
        _state.update { it.copy(recents = updated) }
    }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_BACKDROP = "stage_backdrop"
        const val KEY_SEX = "default_sex"
        const val KEY_FAVORITES = "favorites"
        const val KEY_RECENTS = "recents"
    }
}
