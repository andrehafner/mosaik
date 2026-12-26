package org.ergoplatform.mosaik

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.ergoplatform.mosaik.model.ui.input.DropDownList
import org.ergoplatform.mosaik.model.ui.text.LabelStyle

@Composable
fun MosaikDropDownList(treeElement: TreeElement, modifier: Modifier) {
    val element = treeElement.element as DropDownList

    when {
        element.style == DropDownList.Style.SEGMENTED -> MosaikSegmentedList(treeElement, modifier)
        element.opensChooser() -> MosaikChooserList(treeElement, modifier)
        else -> MosaikDropDownMenuList(treeElement, modifier)
    }
}

/**
 * All entries next to each other, the selected one highlighted
 */
@Composable
private fun MosaikSegmentedList(treeElement: TreeElement, modifier: Modifier) {
    val element = treeElement.element as DropDownList
    var selected by remember(treeElement) { mutableStateOf(treeElement.currentValue as? String) }
    val shape = RoundedCornerShape(MosaikStyleConfig.buttonShapeRadius)
    val outlineColor =
        if (element.isEnabled) MosaikStyleConfig.primaryLabelColor else MosaikStyleConfig.secondaryLabelColor

    Row(
        modifier.padding(vertical = 4.dp).height(IntrinsicSize.Min).clip(shape)
            .border(1.dp, outlineColor, shape)
    ) {
        element.entries.entries.forEachIndexed { index, (key, title) ->
            val isSelected = key == selected
            if (index > 0)
                Box(Modifier.width(1.dp).fillMaxHeight().background(outlineColor))
            Box(
                Modifier.weight(1f).fillMaxHeight()
                    .background(if (isSelected) outlineColor else Color.Transparent)
                    .clickable(enabled = element.isEnabled) {
                        if (key != selected) {
                            selected = key
                            treeElement.changeValueFromInput(key)
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = labelStyle(if (isSelected) LabelStyle.BODY2BOLD else LabelStyle.BODY2),
                    color = when {
                        isSelected -> MosaikStyleConfig.primaryButtonTextColor
                        element.isEnabled -> MosaikStyleConfig.defaultLabelColor
                        else -> MosaikStyleConfig.secondaryLabelColor
                    }
                )
            }
        }
    }
}

/**
 * A field showing the selected entry. It opens a list to choose from, which can show an image
 * and a second line of text for the entries and can be filtered.
 */
@Composable
private fun MosaikChooserList(treeElement: TreeElement, modifier: Modifier) {
    val element = treeElement.element as DropDownList
    var expanded by remember { mutableStateOf(false) }
    var selected by remember(treeElement) { mutableStateOf(treeElement.currentValue as? String) }
    val chooserDialog = MosaikComposeConfig.ChooserDialog

    val chooserContent: @Composable (Modifier) -> Unit = { contentModifier ->
        MosaikChooserContent(treeElement, selected, contentModifier) { key ->
            expanded = false
            if (key != selected) {
                selected = key
                treeElement.changeValueFromInput(key)
            }
        }
    }

    Column(modifier.width(IntrinsicSize.Max)) {
        val textColor =
            if (element.isEnabled) MosaikStyleConfig.defaultLabelColor else MosaikStyleConfig.secondaryLabelColor
        val selectedImage = selected?.let { element.entryImages[it] }

        OutlinedTextField(
            value = selected?.let { element.entries[it] } ?: element.placeholder ?: "",
            onValueChange = { },
            modifier = Modifier.fillMaxWidth().clickable(
                interactionSource = remember { MutableInteractionSource() },
                onClick = { if (element.isEnabled) expanded = !expanded },
                indication = null
            ),
            enabled = false,
            maxLines = 1,
            singleLine = true,
            readOnly = true,
            leadingIcon = if (selectedImage != null) {
                { MosaikEntryImage(treeElement, selectedImage, 28.dp) }
            } else null,
            trailingIcon = {
                Icon(
                    if (expanded && chooserDialog == null) Icons.Filled.KeyboardArrowUp
                    else Icons.Filled.KeyboardArrowDown,
                    null
                )
            },
            colors = TextFieldDefaults.outlinedTextFieldColors(
                disabledTextColor = if (selected != null) textColor else MosaikStyleConfig.secondaryLabelColor,
                cursorColor = MosaikStyleConfig.defaultLabelColor,
                disabledTrailingIconColor = MosaikStyleConfig.secondaryLabelColor,
                disabledBorderColor = if (element.border == 0) Color.Transparent else textColor
            )
        )

        if (expanded && chooserDialog == null) {
            // no dialog available: the list opens in place below the field
            Card(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                elevation = 4.dp,
                shape = RoundedCornerShape(MosaikStyleConfig.cardShapeRadius)
            ) {
                chooserContent(Modifier.heightIn(max = 340.dp))
            }
        }
    }

    if (expanded && chooserDialog != null) {
        chooserDialog({ expanded = false }) {
            chooserContent(Modifier.widthIn(min = 280.dp, max = 480.dp).heightIn(max = 520.dp))
        }
    }
}

@Composable
private fun MosaikChooserContent(
    treeElement: TreeElement,
    selected: String?,
    modifier: Modifier,
    onChosen: (String) -> Unit,
) {
    val element = treeElement.element as DropDownList
    var filter by remember { mutableStateOf("") }
    val hasImages = element.entryImages.isNotEmpty()

    val entries = remember(filter) {
        val needle = filter.trim()
        element.entries.entries.filter { (key, title) ->
            needle.isEmpty() || title.contains(needle, ignoreCase = true)
                    || element.entryDetails[key]?.contains(needle, ignoreCase = true) == true
        }.map { Pair(it.key, it.value) }
    }

    Column(modifier) {
        if (element.isSearchable) {
            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it },
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                textStyle = labelStyle(LabelStyle.BODY1),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    textColor = MosaikStyleConfig.defaultLabelColor,
                    cursorColor = MosaikStyleConfig.defaultLabelColor,
                    focusedBorderColor = MosaikStyleConfig.primaryLabelColor,
                    unfocusedBorderColor = MosaikStyleConfig.secondaryLabelColor,
                    leadingIconColor = MosaikStyleConfig.secondaryLabelColor,
                )
            )
        }

        // a plain scrolling column: the lazy list API differs between the Compose versions
        // this library is compiled against and the ones it runs with
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            entries.take(MAX_CHOOSER_ENTRIES).forEach { (key, title) -> key(key) {
                Row(
                    Modifier.fillMaxWidth().clickable { onChosen(key) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasImages) {
                        MosaikEntryImage(treeElement, element.entryImages[key], 36.dp)
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = labelStyle(LabelStyle.BODY1),
                            color = MosaikStyleConfig.defaultLabelColor
                        )
                        element.entryDetails[key]?.let { details ->
                            Text(
                                details,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = labelStyle(LabelStyle.BODY2),
                                color = MosaikStyleConfig.secondaryLabelColor
                            )
                        }
                    }
                    if (key == selected) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Filled.Check, null, tint = MosaikStyleConfig.primaryLabelColor)
                    }
                }
            } }
            if (entries.size > MAX_CHOOSER_ENTRIES) {
                // more entries than are shown at once: the user narrows them down by searching
                Text(
                    "\u2026",
                    Modifier.fillMaxWidth().padding(8.dp),
                    textAlign = TextAlign.Center,
                    style = labelStyle(LabelStyle.BODY1),
                    color = MosaikStyleConfig.secondaryLabelColor
                )
            }
        }
    }
}

/**
 * Entries shown at once in the list to choose from. With more entries, the user finds the
 * others by searching, so long lists should be searchable.
 */
private const val MAX_CHOOSER_ENTRIES = 80

/**
 * The image of a list entry. Takes its space while loading, when the entry has no image and
 * when the image can't be shown, so that entry texts stay aligned.
 */
@Composable
private fun MosaikEntryImage(treeElement: TreeElement, url: String?, size: Dp) {
    val pxSize = with(LocalDensity.current) { size.toPx().toInt() }
    val bitmap by produceState<ImageBitmap?>(null, url, pxSize) {
        value = if (url == null) null else withContext(Dispatchers.IO) {
            try {
                val bytes = treeElement.viewTree.mosaikRuntime.downloadImage(url, this)
                if (bytes.isNotEmpty())
                    MosaikComposeConfig.convertByteArrayToImageBitmap(bytes, pxSize)
                else null
            } catch (t: Throwable) {
                MosaikLogger.logDebug("Could not load entry image $url", t)
                null
            }
        }
    }

    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        bitmap?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
    }
}

/**
 * The plain dropdown menu, as in Mosaik 2
 */
@Composable
private fun MosaikDropDownMenuList(treeElement: TreeElement, modifier: Modifier) {
    val element = treeElement.element as DropDownList

    Column(modifier.width(IntrinsicSize.Max)) {
        // Declaring a boolean value to store
        // the expanded state of the Text Field
        var expanded by remember { mutableStateOf(false) }

        // This value is used to assign to the DropDown the same width
        var textFieldSize by remember { mutableStateOf(Size.Zero) }

        // Up Icon when expanded and down icon when collapsed
        val icon = if (expanded)
            Icons.Filled.KeyboardArrowUp
        else
            Icons.Filled.KeyboardArrowDown

        // Create an Outlined Text Field
        // with icon and not expanded
        OutlinedTextField(
            value = treeElement.currentValueAsString,
            onValueChange = { },
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldSize = coordinates.size.toSize()
                }.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = { if (element.isEnabled) expanded = !expanded },
                    indication = null
                ),
            label = { },
            enabled = false,
            maxLines = 1,
            singleLine = true,
            readOnly = true,
            trailingIcon = { Icon(icon, null) },
            colors = TextFieldDefaults.outlinedTextFieldColors(
                disabledTextColor = if (element.isEnabled) MosaikStyleConfig.defaultLabelColor else MosaikStyleConfig.secondaryLabelColor,
                cursorColor = MosaikStyleConfig.defaultLabelColor,
                disabledTrailingIconColor = MosaikStyleConfig.secondaryLabelColor,
                disabledBorderColor = when {
                    element.border == 0 -> Color.Transparent
                    element.isEnabled -> MosaikStyleConfig.defaultLabelColor
                    else -> MosaikStyleConfig.secondaryLabelColor
                }
            )
        )

        MosaikComposeConfig.DropDownMenu(
            expanded,
            { expanded = false },
            Modifier.width(with(LocalDensity.current) { textFieldSize.width.toDp() }),
        ) {
            element.entries.forEach { (key, value) ->
                MosaikComposeConfig.DropDownItem({
                    //selectedItem = key
                    expanded = false
                    treeElement.changeValueFromInput(key)
                }) {
                    Text(text = value, color = MosaikStyleConfig.defaultLabelColor)
                }
            }
        }
    }
}

