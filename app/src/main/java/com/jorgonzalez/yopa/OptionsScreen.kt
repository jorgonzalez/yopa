package com.jorgonzalez.yopa

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun OptionsScreen(
    settings: Settings,
    onBack: () -> Unit,
    onLanguageChanged: () -> Unit,
) {
    val lang = settings.language
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 64.dp)) {
            Text("← " + stringResource(R.string.back_to_main), style = MaterialTheme.typography.labelLarge)
        }
        Text(stringResource(R.string.options), style = MaterialTheme.typography.headlineMedium)

        SectionTitle(stringResource(R.string.settings_language))
        Catalog.LANGUAGES.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { code ->
                    OptionBox(
                        text = Catalog.LANGUAGE_NAMES.getValue(code),
                        selected = settings.language == code,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (settings.language != code) {
                                settings.updateLanguage(code)
                                onLanguageChanged()
                            }
                        },
                    )
                }
            }
        }

        SectionTitle(stringResource(R.string.settings_count))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Settings.ITEM_COUNTS.forEach { count ->
                OptionBox(
                    text = count.toString(),
                    selected = settings.itemsPerGame == count,
                    modifier = Modifier.weight(1f),
                    onClick = { settings.updateItemsPerGame(count) },
                )
            }
        }

        SectionTitle(stringResource(R.string.settings_answer))
        OptionBox(
            text = stringResource(R.string.answer_typing),
            selected = !settings.answerByChoice,
            onClick = { settings.updateAnswerByChoice(false) },
        )
        OptionBox(
            text = stringResource(R.string.answer_choices),
            selected = settings.answerByChoice,
            onClick = { settings.updateAnswerByChoice(true) },
        )

        SectionTitle("")
        SwitchRow(stringResource(R.string.settings_dark), settings.darkMode, settings::updateDarkMode)
        SwitchRow(stringResource(R.string.settings_sound), settings.sound, settings::updateSound)
        SwitchRow(stringResource(R.string.settings_haptics), settings.haptics, settings::updateHaptics)

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    if (text.isEmpty()) return
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = null)
    }
}
