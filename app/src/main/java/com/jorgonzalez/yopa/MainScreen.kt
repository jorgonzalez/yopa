package com.jorgonzalez.yopa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainScreen(settings: Settings, onCategory: (String) -> Unit, onOptions: () -> Unit) {
    val lang = settings.language
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.main_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onOptions,
                modifier = Modifier.heightIn(min = 64.dp).tourTarget(TourTarget.OPTIONS),
            ) {
                Text(
                    text = "⚙ " + stringResource(R.string.options),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val topics = Catalog.categories.filter { settings.visibleItems(it.id).isNotEmpty() }
            itemsIndexed(topics, key = { _, it -> it.id }) { index, category ->
                CategoryCard(
                    category = category,
                    lang = lang,
                    onClick = { onCategory(category.id) },
                    // The guide shows the first topic as the example to tap.
                    modifier = if (index == 0) Modifier.tourTarget(TourTarget.TOPIC) else Modifier,
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(category: Category, lang: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val path = remember(category.id) { Pictures.categoryPath(context, category.id) }
    val picture = rememberAsset(path).value
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 160.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (picture != null) {
                Image(
                    bitmap = picture,
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                )
            } else {
                Text(text = category.emoji, fontSize = 56.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = Catalog.categoryName(category, lang),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}
