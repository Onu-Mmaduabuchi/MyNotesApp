package com.example.mynotes.data.datastore

import com.example.mynotes.domain.model.LayoutStyle
import com.example.mynotes.domain.model.UserPrefSetting
import kotlinx.coroutines.flow.Flow

interface UserPreferenceRepository {

    val settingPreference: Flow<UserPrefSetting>

    suspend fun setLayoutType(layoutStyle: LayoutStyle)
}