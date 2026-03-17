package com.example.mynotes.domain.use_case.components

import com.example.mynotes.data.datastore.UserPreferenceRepository
import com.example.mynotes.domain.model.LayoutStyle
import javax.inject.Inject

class SetLayoutUseCase @Inject constructor(
    private val userPref: UserPreferenceRepository
) {
    /*
    * The initial layout of the notes item cards will be List layout
    * From the setting screen, the switch will be to set the layout to grid view
    * so when the user turns the switch ON (the enable parameter of SetLayoutUseCase
    * method will set the layout to List-Layout if the value is true, and to Grid-Layout
    * if the value is false).
    * */

    suspend operator fun invoke(layout: LayoutStyle){

        userPref.setLayoutType(layoutStyle = layout)
    }
}