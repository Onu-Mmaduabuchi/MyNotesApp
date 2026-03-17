package com.example.mynotes.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mynotes.data.datastore.UserPreferenceRepository
import com.example.mynotes.domain.model.LayoutStyle
import com.example.mynotes.domain.model.UserPrefSetting
import com.example.mynotes.utils.CARD_LAYOUT
import com.example.mynotes.utils.GRID_LAYOUT
import com.example.mynotes.utils.LIST_LAYOUT
import com.example.mynotes.utils.USER_SETTINGS_PREFERENCES
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Property extension to add DataStore as a property of Android Context
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(USER_SETTINGS_PREFERENCES)

object PreferenceKeys {
    val LAYOUT = stringPreferencesKey("layout_type")
}

class UserPreferenceRepositoryImpl(context: Context) : UserPreferenceRepository {

    private val dataStore = context.dataStore

    override val settingPreference: Flow<UserPrefSetting>
        get() = dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { pref ->
                UserPrefSetting(
                    layoutStyle = when (pref[PreferenceKeys.LAYOUT]) {
                        LIST_LAYOUT -> LayoutStyle.LIST
                        CARD_LAYOUT -> LayoutStyle.CARD
                        GRID_LAYOUT -> LayoutStyle.GRID
                        else -> {
                            LayoutStyle.LIST
                        }
                    }
                )
            }

    override suspend fun setLayoutType(layoutStyle: LayoutStyle) {
        dataStore.edit { pref ->
            pref[PreferenceKeys.LAYOUT] = when (layoutStyle) {
                LayoutStyle.LIST -> LIST_LAYOUT
                LayoutStyle.CARD -> CARD_LAYOUT
                LayoutStyle.GRID -> GRID_LAYOUT
            }
        }
    }
}
