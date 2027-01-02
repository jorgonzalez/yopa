package com.jorgonzalez.yopa

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider

/** Edit the player's own topics and items, and the pictures of each item. */
@Composable
fun OwnContentScreen(onBack: () -> Unit) {
    var topicId by remember { mutableStateOf<String?>(null) }
    var itemId by remember { mutableStateOf<String?>(null) }
    val topic = CustomContent.topics.firstOrNull { it.id == topicId }
    val item = CustomContent.items.firstOrNull { it.id == itemId && it.topic == topicId }

    // One level up at a time; from the topic list, back leaves the screen.
    val up: () -> Unit = {
        when {
            item != null -> itemId = null
            topic != null -> topicId = null
            else -> onBack()
        }
    }
    BackHandler(onBack = up)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TextButton(onClick = up, modifier = Modifier.heightIn(min = 64.dp)) {
            Text("← " + stringResource(R.string.own_back), style = MaterialTheme.typography.labelLarge)
        }
        when {
            topic != null && item != null -> ItemEditor(topic, item, onDone = { itemId = null })
            topic != null -> TopicView(topic, onOpenItem = { itemId = it }, onDeleted = { topicId = null })
            else -> TopicList(onOpen = { topicId = it })
        }
    }
}

/** A topic needs at least this many items to be played: the game offers four choices. */
private const val MIN_ITEMS_PER_TOPIC = 4

/** A short message at the bottom of the screen, so the player sees that a save happened. */
private fun toast(context: Context, text: Int) {
    Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
}

@Composable
private fun TopicList(onOpen: (String) -> Unit) {
    val context = LocalContext.current
    var adding by remember { mutableStateOf(false) }
    Text(
        text = stringResource(R.string.own_title),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
    )
    CustomContent.topics.forEach { topic ->
        OptionBox(
            text = topic.emoji + "  " + topic.name,
            selected = false,
            onClick = { onOpen(topic.id) },
        )
    }
    BigButton(text = stringResource(R.string.own_add_topic), onClick = { adding = true })
    if (adding) {
        TopicDialog(
            title = stringResource(R.string.own_add_topic),
            emoji = "",
            name = "",
            onConfirm = { emoji, name ->
                CustomContent.addTopic(emoji, name)
                toast(context, R.string.own_saved)
                adding = false
            },
            onDismiss = { adding = false },
        )
    }
}

@Composable
private fun TopicView(topic: OwnTopic, onOpenItem: (String) -> Unit, onDeleted: () -> Unit) {
    val context = LocalContext.current
    var editing by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val own = CustomContent.items.filter { it.topic == topic.id }

    Text(
        text = topic.emoji + "  " + topic.name,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
    )
    if (own.isEmpty()) {
        Text(stringResource(R.string.own_empty), style = MaterialTheme.typography.bodyLarge)
    }
    if (own.size < MIN_ITEMS_PER_TOPIC) {
        Text(
            text = stringResource(R.string.own_min_items, MIN_ITEMS_PER_TOPIC, own.size),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    own.forEach { item ->
        OptionBox(text = item.name, selected = false, onClick = { onOpenItem(item.id) })
    }
    BigButton(text = stringResource(R.string.own_add_item), onClick = { adding = true })
    OutlinedButton(onClick = { editing = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
        Text(stringResource(R.string.own_edit_topic), style = MaterialTheme.typography.labelLarge)
    }
    OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
        Text(stringResource(R.string.own_delete_topic), style = MaterialTheme.typography.labelLarge)
    }

    if (editing) {
        TopicDialog(
            title = stringResource(R.string.own_edit_topic),
            emoji = topic.emoji,
            name = topic.name,
            onConfirm = { emoji, name ->
                CustomContent.renameTopic(topic.id, emoji, name)
                toast(context, R.string.own_saved)
                editing = false
            },
            onDismiss = { editing = false },
        )
    }
    if (adding) {
        NameDialog(
            title = stringResource(R.string.own_add_item),
            onConfirm = { name ->
                onOpenItem(CustomContent.addItem(topic.id, name).id)
                toast(context, R.string.own_saved)
                adding = false
            },
            onDismiss = { adding = false },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            onConfirm = {
                CustomContent.deleteTopic(topic.id)
                confirmDelete = false
                onDeleted()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun ItemEditor(topic: OwnTopic, item: OwnItem, onDone: () -> Unit) {
    val context = LocalContext.current
    var name by remember(item.id) { mutableStateOf(item.name) }
    var otherNames by remember(item.id) { mutableStateOf(item.synonyms.joinToString(", ")) }
    var photoVersion by remember(item.id) { mutableIntStateOf(0) }
    var confirmDelete by remember(item.id) { mutableStateOf(false) }
    var deletePhoto by remember(item.id) { mutableStateOf<Int?>(null) }
    val photos = remember(item.id, photoVersion) { CustomContent.photoPaths(item.topic, item.id) }
    fun swap(a: Int, b: Int) {
        CustomContent.swapPhotos(item.topic, item.id, a, b)
        photoVersion++
    }
    val cameraFile = remember { CustomContent.cameraFile() }
    val cameraUri = remember {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cameraFile)
    }

    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        // Whether or not a photo was taken, the temporary camera file is removed.
        if (taken) {
            CustomContent.addPhoto(item.topic, item.id) { cameraFile.inputStream() }
            photoVersion++
        }
        cameraFile.delete()
    }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            CustomContent.addPhoto(item.topic, item.id) { context.contentResolver.openInputStream(uri) }
            photoVersion++
        }
    }

    Text(
        text = topic.emoji + "  " + topic.name,
        style = MaterialTheme.typography.titleMedium,
    )
    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(stringResource(R.string.own_name)) },
    )
    OutlinedTextField(
        value = otherNames,
        onValueChange = { otherNames = it },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.own_other_names)) },
    )
    BigButton(
        text = stringResource(R.string.own_save),
        onClick = {
            if (name.isBlank()) {
                toast(context, R.string.own_name_needed)
            } else {
                CustomContent.renameItem(item.id, name, otherNames.split(","))
                toast(context, R.string.own_saved)
                onDone()
            }
        },
    )

    Text(
        text = stringResource(R.string.own_photos),
        style = MaterialTheme.typography.titleMedium,
    )
    if (photos.size > 1) Text(stringResource(R.string.own_photos_hint), style = MaterialTheme.typography.bodyLarge)
    photos.forEachIndexed { index, path ->
        // Moving a picture changes what a path holds, so every change loads the pictures again.
        key(photoVersion, path) {
            PhotoRow(
                path = path,
                number = index + 1,
                onUp = if (index > 0) ({ swap(index, index - 1) }) else null,
                onDown = if (index < photos.size - 1) ({ swap(index, index + 1) }) else null,
                onDelete = { deletePhoto = index },
            )
        }
    }
    deletePhoto?.let { index ->
        ConfirmDialog(
            picture = photos.getOrNull(index),
            onConfirm = {
                CustomContent.removePhoto(item.topic, item.id, index)
                deletePhoto = null
                photoVersion++
            },
            onDismiss = { deletePhoto = null },
        )
    }
    if (photos.size < CustomContent.PHOTO_SLOTS) {
        OutlinedButton(onClick = { takePhoto.launch(cameraUri) }, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
            Text(stringResource(R.string.own_take_photo), style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(
            onClick = {
                pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        ) {
            Text(stringResource(R.string.own_from_gallery), style = MaterialTheme.typography.labelLarge)
        }
    }

    OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
        Text(stringResource(R.string.own_delete_item), style = MaterialTheme.typography.labelLarge)
    }
    if (confirmDelete) {
        ConfirmDialog(
            onConfirm = {
                CustomContent.deleteItem(item.id)
                confirmDelete = false
                onDone()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

/** One picture of an own item, with large buttons beside it to move it up or down or delete it. Null: not possible here. */
@Composable
private fun PhotoRow(path: String, number: Int, onUp: (() -> Unit)?, onDown: (() -> Unit)?, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(number.toString(), style = MaterialTheme.typography.titleLarge)
        PhotoThumb(path, 96.dp)
        Spacer(Modifier.weight(1f))
        PhotoButton(Icons.Filled.KeyboardArrowUp, stringResource(R.string.own_photo_up, number), onUp)
        PhotoButton(Icons.Filled.KeyboardArrowDown, stringResource(R.string.own_photo_down, number), onDown)
        PhotoButton(Icons.Filled.Delete, stringResource(R.string.own_photo_delete, number), onDelete)
    }
}

@Composable
private fun PhotoButton(icon: ImageVector, label: String, onClick: (() -> Unit)?) {
    IconButton(onClick = { onClick?.invoke() }, enabled = onClick != null, modifier = Modifier.size(64.dp)) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun PhotoThumb(path: String, size: Dp) {
    Box(modifier = Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(Color.White)) {
        rememberAsset(path).value?.let {
            Image(bitmap = it, contentDescription = null, modifier = Modifier.fillMaxSize().padding(6.dp))
        }
    }
}

@Composable
private fun TopicDialog(title: String, emoji: String, name: String, onConfirm: (String, String) -> Unit, onDismiss: () -> Unit) {
    var emojiText by remember { mutableStateOf(emoji) }
    var nameText by remember { mutableStateOf(name) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = emojiText,
                    onValueChange = { emojiText = it.take(2) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.own_emoji)) },
                )
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.own_name)) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (nameText.isNotBlank()) onConfirm(emojiText, nameText) }),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(emojiText, nameText) },
                enabled = nameText.isNotBlank(),
                modifier = Modifier.heightIn(min = 56.dp),
            ) { Text(stringResource(R.string.own_save), style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.own_cancel), style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

@Composable
private fun NameDialog(title: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var nameText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it },
                singleLine = true,
                label = { Text(stringResource(R.string.own_name)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (nameText.isNotBlank()) onConfirm(nameText) }),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(nameText) },
                enabled = nameText.isNotBlank(),
                modifier = Modifier.heightIn(min = 56.dp),
            ) { Text(stringResource(R.string.own_save), style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.own_cancel), style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

@Composable
private fun ConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit, picture: String? = null) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = picture?.let { { PhotoThumb(it, 160.dp) } },
        text = { Text(stringResource(R.string.own_delete_confirm), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.own_delete), style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.own_cancel), style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}
