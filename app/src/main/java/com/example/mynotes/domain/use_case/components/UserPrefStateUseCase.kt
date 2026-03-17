package com.example.mynotes.domain.use_case.components

import com.example.mynotes.data.datastore.UserPreferenceRepository
import com.example.mynotes.domain.model.UserPrefSetting
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserPrefStateUseCase @Inject constructor(
    private val userPref: UserPreferenceRepository
) {
    operator fun invoke(): Flow<UserPrefSetting> = userPref.settingPreference
}