package com.example.happywool.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.happywool.model.SavedArtwork
import com.example.happywool.model.UserSettings
import com.example.happywool.model.YarnColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.happyWoolDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "happy_wool_prefs"
)

data class PersistedProgress(
    val coins: Int = 0,
    val yarnBits: Int = 0,
    val highestUnlockedLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val tutorialCompleted: Boolean = false,
    val settings: UserSettings = UserSettings(),
    val savedArtworks: Map<Int, SavedArtwork> = emptyMap(),
    val lastDailyCompletedEpochDay: Long = -1L,
    val dailyStreak: Int = 0
)

class GamePreferences(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val YARN_BITS = intPreferencesKey("yarn_bits")
        val HIGHEST_UNLOCKED = intPreferencesKey("highest_unlocked_level")
        val COMPLETED_LEVELS = stringSetPreferencesKey("completed_levels")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SPOOL_CLICK_SOUND_ENABLED = booleanPreferencesKey("spool_click_sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SAVED_ARTWORKS = stringPreferencesKey("saved_artworks_v1")
        val LAST_DAILY_EPOCH_DAY = androidx.datastore.preferences.core.longPreferencesKey("last_daily_epoch_day")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
    }

    val progressFlow: Flow<PersistedProgress> = context.happyWoolDataStore.data.map { prefs ->
        PersistedProgress(
            coins = (prefs[Keys.COINS] ?: 0).coerceAtLeast(0),
            yarnBits = (prefs[Keys.YARN_BITS] ?: 0).coerceAtLeast(0),
            highestUnlockedLevel = (prefs[Keys.HIGHEST_UNLOCKED] ?: 1).coerceIn(1, 100),
            completedLevels = prefs[Keys.COMPLETED_LEVELS]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet(),
            tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
            settings = UserSettings(
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                spoolClickSoundEnabled = prefs[Keys.SPOOL_CLICK_SOUND_ENABLED] ?: true,
                musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
            ),
            savedArtworks = decodeArtworks(prefs[Keys.SAVED_ARTWORKS].orEmpty()),
            lastDailyCompletedEpochDay = prefs[Keys.LAST_DAILY_EPOCH_DAY] ?: -1L,
            dailyStreak = (prefs[Keys.DAILY_STREAK] ?: 0).coerceAtLeast(0)
        )
    }

    suspend fun loadSnapshot(): PersistedProgress = progressFlow.first()

    suspend fun saveGameProgress(
        coins: Int,
        yarnBits: Int,
        highestUnlockedLevel: Int,
        completedLevels: Set<Int>,
        savedArtworks: Map<Int, SavedArtwork>
    ) {
        context.happyWoolDataStore.edit { prefs ->
            prefs[Keys.COINS] = coins.coerceAtLeast(0)
            prefs[Keys.YARN_BITS] = yarnBits.coerceAtLeast(0)
            prefs[Keys.HIGHEST_UNLOCKED] = highestUnlockedLevel.coerceIn(1, 100)
            prefs[Keys.COMPLETED_LEVELS] = completedLevels.map { it.toString() }.toSet()
            prefs[Keys.SAVED_ARTWORKS] = encodeArtworks(savedArtworks)
        }
    }

    suspend fun setTutorialCompleted(completed: Boolean) {
        context.happyWoolDataStore.edit { prefs ->
            prefs[Keys.TUTORIAL_COMPLETED] = completed
        }
    }

    suspend fun saveSettings(settings: UserSettings) {
        context.happyWoolDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = settings.soundEnabled
            prefs[Keys.SPOOL_CLICK_SOUND_ENABLED] = settings.spoolClickSoundEnabled
            prefs[Keys.MUSIC_ENABLED] = settings.musicEnabled
            prefs[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
        }
    }

    suspend fun saveDailyCompletion(
        coins: Int,
        yarnBits: Int,
        completedEpochDay: Long,
        streak: Int
    ) {
        context.happyWoolDataStore.edit { prefs ->
            prefs[Keys.COINS] = coins.coerceAtLeast(0)
            prefs[Keys.YARN_BITS] = yarnBits.coerceAtLeast(0)
            prefs[Keys.LAST_DAILY_EPOCH_DAY] = completedEpochDay
            prefs[Keys.DAILY_STREAK] = streak.coerceAtLeast(0)
        }
    }

    private fun encodeArtworks(artworks: Map<Int, SavedArtwork>): String {
        return artworks.values.joinToString(";") { art ->
            val colors = art.regionColors.entries
                .sortedBy { it.key }
                .joinToString(",") { "${it.key}:${it.value.name}" }
            "${art.levelId}|${art.completionTime}|${art.yarnBitsEarned}|${art.coinsEarned}|$colors"
        }
    }

    private fun decodeArtworks(raw: String): Map<Int, SavedArtwork> {
        if (raw.isBlank()) return emptyMap()
        val map = mutableMapOf<Int, SavedArtwork>()
        raw.split(";").forEach { entry ->
            val parts = entry.split("|")
            if (parts.size < 5) return@forEach
            val levelId = parts[0].toIntOrNull() ?: return@forEach
            val ts = parts[1].toLongOrNull() ?: 0L
            val bits = parts[2].toIntOrNull() ?: 0
            val coins = parts[3].toIntOrNull() ?: 0
            val colorMap = mutableMapOf<Int, YarnColor>()
            if (parts[4].isNotBlank()) {
                parts[4].split(",").forEach { pair ->
                    val kv = pair.split(":")
                    if (kv.size == 2) {
                        val rId = kv[0].toIntOrNull()
                        val col = YarnColor.fromName(kv[1])
                        if (rId != null && col != null) {
                            colorMap[rId] = col
                        }
                    }
                }
            }
            map[levelId] = SavedArtwork(
                levelId = levelId,
                regionColors = colorMap,
                completionTime = ts,
                yarnBitsEarned = bits,
                coinsEarned = coins
            )
        }
        return map
    }
}
