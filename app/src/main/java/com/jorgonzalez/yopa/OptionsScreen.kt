package com.jorgonzalez.yopa

import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.pm.PackageInfoCompat
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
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
    onChooseItems: () -> Unit,
    onEditOwn: () -> Unit,
    onCredits: () -> Unit,
    onStats: () -> Unit,
    onReplayTour: () -> Unit,
) {
    val lang = settings.language
    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Back and Credits share the top row, with the same height and text style.
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 64.dp)) {
                    Text("← " + stringResource(R.string.back_to_main), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onCredits, modifier = Modifier.heightIn(min = 64.dp)) {
                    Text(stringResource(R.string.credits), style = MaterialTheme.typography.labelLarge)
                }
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
                selected = settings.answerMode == AnswerMode.TYPE,
                onClick = { settings.updateAnswerMode(AnswerMode.TYPE) },
            )
            OptionBox(
                text = stringResource(R.string.answer_choices),
                selected = settings.answerMode == AnswerMode.NAMES,
                onClick = { settings.updateAnswerMode(AnswerMode.NAMES) },
            )
            OptionBox(
                text = stringResource(R.string.answer_pictures),
                selected = settings.answerMode == AnswerMode.PICTURES,
                onClick = { settings.updateAnswerMode(AnswerMode.PICTURES) },
            )

            SectionTitle("")
            SwitchRow(stringResource(R.string.settings_dark), settings.darkMode, settings::updateDarkMode)
            SwitchRow(stringResource(R.string.settings_sound), settings.sound, settings::updateSound)
            SwitchRow(stringResource(R.string.settings_advanced), settings.advancedMode, settings::updateAdvancedMode)
            SwitchRow(stringResource(R.string.settings_auto_next), settings.autoNext, settings::updateAutoNext)
            SwitchRow(stringResource(R.string.settings_hint_button), settings.hintButton, settings::updateHintButton)
            SwitchRow(stringResource(R.string.settings_keep_screen), settings.keepScreenOn, settings::updateKeepScreenOn)
            SwitchRow(stringResource(R.string.settings_speak), settings.speakNames, settings::updateSpeakNames)
            SwitchRow(stringResource(R.string.settings_show_picked), settings.showPicked, settings::updateShowPicked)
            SwitchRow(stringResource(R.string.settings_repeat_tour), settings.repeatTour, settings::updateRepeatTour)
            if (settings.advancedMode) {
                OutlinedButton(
                    onClick = onChooseItems,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                ) {
                    Text(stringResource(R.string.choose_items), style = MaterialTheme.typography.bodyLarge)
                }
                OutlinedButton(
                    onClick = onEditOwn,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                ) {
                    Text(stringResource(R.string.settings_edit_own), style = MaterialTheme.typography.bodyLarge)
                }
            }

            OutlinedButton(
                onClick = onStats,
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            ) {
                Text(stringResource(R.string.stats_title), style = MaterialTheme.typography.bodyLarge)
            }

            OutlinedButton(
                onClick = onReplayTour,
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            ) {
                Text(stringResource(R.string.tour_replay), style = MaterialTheme.typography.bodyLarge)
            }
        }
        VersionBar()
    }
}

/** Which version this is: app name, version name and build number. Stays on screen below the scrolling options. */
@Composable
private fun VersionBar() {
    val context = LocalContext.current
    val info = remember { context.packageManager.getPackageInfo(context.packageName, 0) }
    val build = remember { PackageInfoCompat.getLongVersionCode(info) }
    HorizontalDivider()
    Text(
        text = stringResource(R.string.options_version, stringResource(R.string.app_name), info.versionName ?: "?", build),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    )
}

@Composable
internal fun SectionTitle(text: String) {
    if (text.isEmpty()) return
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
}

@Composable
internal fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        // Keeps a long label clear of the switch.
        horizontalArrangement = Arrangement.spacedBy(16.dp),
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
