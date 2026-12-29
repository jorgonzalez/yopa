package com.jorgonzalez.yopa

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** Advanced mode: switch off the items that should never appear in a game. */
@Composable
fun ItemPickerScreen(settings: Settings, onBack: () -> Unit) {
    val lang = settings.language
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 64.dp)) {
            Text("← " + stringResource(R.string.back_to_options), style = MaterialTheme.typography.labelLarge)
        }
        Text(stringResource(R.string.choose_items), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.items_hint),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
        )
        Catalog.categories.filter { it.id != Catalog.MIX }.forEach { category ->
            Spacer(Modifier.height(32.dp))
            SectionTitle(Catalog.categoryName(category, lang))
            SwitchRow(
                label = stringResource(R.string.settings_show_section),
                checked = category.id !in settings.hiddenTopics,
                onChange = { on -> settings.updateTopicHidden(category.id, hidden = !on) },
            )
            Spacer(Modifier.height(8.dp))
            Catalog.itemsIn(category.id).forEach { item ->
                SwitchRow(
                    label = Catalog.itemName(item, lang),
                    checked = item.id !in settings.hiddenItems,
                    onChange = { on -> settings.updateItemHidden(item.id, hidden = !on) },
                )
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
