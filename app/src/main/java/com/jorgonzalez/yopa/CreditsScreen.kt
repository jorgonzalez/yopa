package com.jorgonzalez.yopa

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** Who made each picture, and under which licence. The text comes from assets/credits.txt. */
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val lines = remember {
        context.assets.open("credits.txt").bufferedReader().use { it.readLines() }
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
    ) {
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 64.dp)) {
            Text("← " + stringResource(R.string.back_to_options), style = MaterialTheme.typography.labelLarge)
        }
        Text(stringResource(R.string.credits), style = MaterialTheme.typography.headlineMedium)
        lines.forEach { line ->
            when {
                line.startsWith("## ") -> Text(
                    line.removePrefix("## "),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 24.dp, bottom = 4.dp),
                )
                line.startsWith("- ") -> Text(
                    line.removePrefix("- "),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                )
                line.isBlank() -> Text("")
                else -> Text(line, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
        Text("", modifier = Modifier.padding(bottom = 32.dp))
    }
}
