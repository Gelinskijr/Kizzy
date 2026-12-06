package com.my.purplevision.feature_settings.language

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.my.purplevision.resources.R
import com.my.purplevision.preference.*
import com.my.purplevision.preference.Prefs.LANGUAGE
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.ui.components.preference.PreferenceSingleChoiceItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Language(
    onBackPressed: () -> Unit,
    updateLocaleLanguage: (String) -> Unit
) {
    var locale by remember { mutableStateOf(getLanguageNumber()) }

    fun changeLanguage(index: Int) {
        locale = index
        Prefs[LANGUAGE] = locale
        updateLocaleLanguage(getLanguageConfig())
    }
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.language),
                        style = MaterialTheme.typography.headlineLarge,
                    )
                },
                navigationIcon = {
                    BackButton {
                        onBackPressed()
                    }
                }
            )
        }
    ) {
        LazyColumn(modifier = Modifier.padding(it)) {
        
            for (language in languages) {
                item {
                    PreferenceSingleChoiceItem(
                        text = getLanguageDesc(language.key),
                        selected = locale == language.key
                    ) {
                        changeLanguage(language.key)
                    }
                }
            }
        }
    }
}

