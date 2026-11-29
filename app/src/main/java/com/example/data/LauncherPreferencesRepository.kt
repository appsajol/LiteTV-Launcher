package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.LauncherPreferences
import com.example.model.RecentLaunchEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "litetv_launcher_prefs"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val PINNED_PACKAGES = stringPreferencesKey("pinned_packages_csv")
        val RECENT_ENTRIES = stringPreferencesKey("recent_entries_csv")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val SHOW_SYSTEM_APPS = booleanPreferencesKey("show_system_apps")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val SHOW_AMBIENT_ART = booleanPreferencesKey("show_ambient_art")
        val COMPACT_GRID = booleanPreferencesKey("compact_grid")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data.map { prefs ->
        val pinned = prefs[Keys.PINNED_PACKAGES]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

        val recent = prefs[Keys.RECENT_ENTRIES]
            ?.split(",")
            ?.mapNotNull { token ->
                val parts = token.split(":")
                if (parts.size == 2) {
                    val pkg = parts[0].trim()
                    val ts = parts[1].toLongOrNull()
                    if (pkg.isNotEmpty() && ts != null) RecentLaunchEntry(pkg, ts) else null
                } else {
                    null
                }
            }
            ?.sortedByDescending { it.launchedAtMillis }
            ?: emptyList()

        LauncherPreferences(
            pinnedPackages = pinned,
            recentEntries = recent,
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            showSystemApps = prefs[Keys.SHOW_SYSTEM_APPS] ?: true,
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
            showAmbientArt = prefs[Keys.SHOW_AMBIENT_ART] ?: true,
            compactGrid = prefs[Keys.COMPACT_GRID] ?: false
        )
    }

    suspend fun togglePin(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toMutableList()
                ?: mutableListOf()

            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(0, packageName)
            }
            prefs[Keys.PINNED_PACKAGES] = current.distinct().joinToString(",")
        }
    }

    suspend fun recordAppLaunch(packageName: String, timestampMillis: Long = System.currentTimeMillis()) {
        context.launcherDataStore.edit { prefs ->
            val existing = prefs[Keys.RECENT_ENTRIES]
                ?.split(",")
                ?.mapNotNull { token ->
                    val parts = token.split(":")
                    if (parts.size == 2) {
                        val pkg = parts[0].trim()
                        val ts = parts[1].toLongOrNull()
                        if (pkg.isNotEmpty() && ts != null) RecentLaunchEntry(pkg, ts) else null
                    } else null
                }
                ?.filterNot { it.packageName == packageName }
                ?.toMutableList()
                ?: mutableListOf()

            existing.add(0, RecentLaunchEntry(packageName, timestampMillis))
            val trimmed = existing.take(MAX_RECENT_HISTORY)
            prefs[Keys.RECENT_ENTRIES] = trimmed.joinToString(",") { "${it.packageName}:${it.launchedAtMillis}" }
        }
    }

    suspend fun clearRecentHistory() {
        context.launcherDataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_ENTRIES)
        }
    }

    suspend fun toggleHidden(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()).toMutableSet()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun setShowSystemApps(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_SYSTEM_APPS] = enabled
        }
    }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.USE_24_HOUR_CLOCK] = enabled
        }
    }

    suspend fun setShowAmbientArt(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_AMBIENT_ART] = enabled
        }
    }

    suspend fun setCompactGrid(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.COMPACT_GRID] = enabled
        }
    }

    companion object {
        private const val MAX_RECENT_HISTORY = 12
    }
}
