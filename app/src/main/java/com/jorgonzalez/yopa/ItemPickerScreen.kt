package com.jorgonzalez.yopa

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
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
            key(category.id) {
                var open by rememberSaveable { mutableStateOf(false) }
                val items = Catalog.itemsIn(category.id)
                TopicHeader(
                    name = Catalog.categoryName(category, lang),
                    count = "${settings.visibleItems(category.id).size} / ${items.size}",
                    open = open,
                    onToggle = { open = !open },
                )
                if (open) {
                    SwitchRow(
                        label = stringResource(R.string.settings_show_section),
                        checked = category.id !in settings.hiddenTopics,
                        onChange = { on -> settings.updateTopicHidden(category.id, hidden = !on) },
                    )
                    Spacer(Modifier.height(8.dp))
                    items.forEach { item ->
                        SwitchRow(
                            label = Catalog.itemName(item, lang),
                            checked = item.id !in settings.hiddenItems,
                            onChange = { on -> settings.updateItemHidden(item.id, hidden = !on) },
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
                HorizontalDivider()
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

/** The name of a topic and how many of its items are in the games. Tapping it opens or closes its list. */
@Composable
private fun TopicHeader(name: String, count: String, open: Boolean, onToggle: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics {
                // Lets a screen reader say whether the list is open.
                if (open) collapse { onToggle(); true } else expand { onToggle(); true }
            }
            .heightIn(min = 72.dp)
            .padding(vertical = 8.dp),
    ) {
        Text(name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        Text(count, style = MaterialTheme.typography.bodyLarge)
        Icon(
            if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )
    }
}
