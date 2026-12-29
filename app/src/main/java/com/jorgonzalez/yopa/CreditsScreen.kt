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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp

/** Turns every web address in a line into a tappable link. */
private fun linked(line: String): AnnotatedString {
    val url = Regex("https?://[^\\s)]+")
    return buildAnnotatedString {
        var last = 0
        url.findAll(line).forEach { m ->
            append(line.substring(last, m.range.first))
            val style = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
            withLink(LinkAnnotation.Url(m.value, style)) { append(m.value) }
            last = m.range.last + 1
        }
        append(line.substring(last))
    }
}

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
                    linked(line.removePrefix("- ")),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                )
                line.isBlank() -> Text("")
                else -> Text(
                    linked(line),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(top = 16.dp, bottom = 32.dp)) {
            Text("← " + stringResource(R.string.back_to_options), style = MaterialTheme.typography.labelLarge)
        }
    }
}
