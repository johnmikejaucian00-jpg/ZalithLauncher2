/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.main.control_editor.edit_widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.inputmap.keycodes.ControlEventKeyName
import com.movtery.layer_controller.data.ButtonShape
import com.movtery.layer_controller.data.ButtonSize
import com.movtery.layer_controller.data.MIN_SIZE_DP
import com.movtery.layer_controller.data.SIZE_PERCENTAGE_EDITOR
import com.movtery.layer_controller.data.VisibilityType
import com.movtery.layer_controller.event.ClickEvent
import com.movtery.layer_controller.observable.DefaultObservableButtonStyle
import com.movtery.layer_controller.observable.ObservableButtonStyle
import com.movtery.layer_controller.observable.ObservableClickEventsProvider
import com.movtery.layer_controller.observable.ObservableNormalData
import com.movtery.layer_controller.observable.ObservableStyleConfig
import com.movtery.layer_controller.observable.clickEventsProvider
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.control.Keyboard
import com.movtery.zalithlauncher.ui.screens.main.control_editor.InfoLayoutColorItem
import com.movtery.zalithlauncher.ui.screens.main.control_editor.InfoLayoutItem
import com.movtery.zalithlauncher.ui.screens.main.control_editor.InfoLayoutListItem
import com.movtery.zalithlauncher.ui.screens.main.control_editor.InfoLayoutSliderItem
import com.movtery.zalithlauncher.ui.screens.main.control_editor.InfoLayoutSwitchItem
import com.movtery.zalithlauncher.ui.screens.main.control_editor.InfoLayoutTextItem
import com.movtery.zalithlauncher.ui.screens.main.control_editor.getVisibilityText
import kotlin.math.roundToInt

private const val KEY_MAPPING_SLOT_COUNT = 4

@Composable
fun LegacyButtonEditor(
    modifier: Modifier = Modifier,
    data: ObservableNormalData,
    style: ObservableButtonStyle?,
    prepareStyle: () -> ObservableButtonStyle,
    switchControlLayers: (ObservableNormalData, ClickEvent.Type) -> Unit,
    sendText: (ObservableClickEventsProvider) -> Unit
) {
    val containerSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val screenWidth = with(density) { containerSize.width.toDp().value }
    val screenHeight = with(density) { containerSize.height.toDp().value }
    var editedStyle by remember(data, style) { mutableStateOf<ObservableButtonStyle?>(null) }
    val displayStyle = editedStyle ?: style ?: DefaultObservableButtonStyle

    fun styleForEditing(): ObservableButtonStyle {
        val current = editedStyle
        if (current != null) return current
        return prepareStyle().also { editedStyle = it }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OwnOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = data.text.default,
                onValueChange = { data.text.default = it },
                label = { Text(stringResource(R.string.control_editor_edit_button_name)) },
                singleLine = true,
                shape = MaterialTheme.shapes.large
            )
        }

        item {
            InfoLayoutListItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_visibility),
                items = VisibilityType.entries,
                selectedItem = data.visibilityType,
                onItemSelected = { data.visibilityType = it },
                getItemText = { it.getVisibilityText() }
            )
        }

        item {
            InfoLayoutSliderItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_position_x),
                value = data.position.x / 100f,
                onValueChange = { value ->
                    data.position = data.position.copy(x = (value * 100).roundToInt())
                },
                valueRange = 0f..100f,
                decimalFormat = "#0.00",
                suffix = "%"
            )
        }

        item {
            InfoLayoutSliderItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_position_y),
                value = data.position.y / 100f,
                onValueChange = { value ->
                    data.position = data.position.copy(y = (value * 100).roundToInt())
                },
                valueRange = 0f..100f,
                decimalFormat = "#0.00",
                suffix = "%"
            )
        }

        item {
            InfoLayoutListItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_size_type),
                items = ButtonSize.Type.entries,
                selectedItem = data.buttonSize.type,
                onItemSelected = { data.buttonSize = data.buttonSize.copy(type = it) },
                getItemText = { type ->
                    val text = when (type) {
                        ButtonSize.Type.Dp -> R.string.control_editor_edit_size_type_dp
                        ButtonSize.Type.Percentage -> R.string.control_editor_edit_size_type_percentage
                        ButtonSize.Type.WrapContent -> R.string.control_editor_edit_size_type_wrap_content
                    }
                    stringResource(text)
                }
            )
        }

        when (data.buttonSize.type) {
            ButtonSize.Type.Dp -> {
                item {
                    InfoLayoutSliderItem(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.control_editor_edit_size_width),
                        value = data.buttonSize.widthDp,
                        onValueChange = {
                            data.buttonSize = data.buttonSize.copy(widthDp = it)
                        },
                        valueRange = MIN_SIZE_DP..screenWidth,
                        suffix = "Dp"
                    )
                }
                item {
                    InfoLayoutSliderItem(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.control_editor_edit_size_height),
                        value = data.buttonSize.heightDp,
                        onValueChange = {
                            data.buttonSize = data.buttonSize.copy(heightDp = it)
                        },
                        valueRange = MIN_SIZE_DP..screenHeight,
                        suffix = "Dp"
                    )
                }
            }

            ButtonSize.Type.Percentage -> {
                item {
                    InfoLayoutSliderItem(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.control_editor_edit_size_width),
                        value = data.buttonSize.widthPercentage / 100f,
                        onValueChange = {
                            data.buttonSize = data.buttonSize.copy(widthPercentage = (it * 100).roundToInt())
                        },
                        valueRange = SIZE_PERCENTAGE_EDITOR,
                        decimalFormat = "#0.00",
                        suffix = "%"
                    )
                }
                item {
                    InfoLayoutListItem(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.control_editor_edit_size_width_reference),
                        items = ButtonSize.Reference.entries,
                        selectedItem = data.buttonSize.widthReference,
                        onItemSelected = {
                            data.buttonSize = data.buttonSize.copy(widthReference = it)
                        },
                        getItemText = { reference ->
                            stringResource(
                                when (reference) {
                                    ButtonSize.Reference.ScreenWidth -> R.string.control_editor_edit_size_reference_screen_width
                                    ButtonSize.Reference.ScreenHeight -> R.string.control_editor_edit_size_reference_screen_height
                                }
                            )
                        }
                    )
                }
                item {
                    InfoLayoutSliderItem(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.control_editor_edit_size_height),
                        value = data.buttonSize.heightPercentage / 100f,
                        onValueChange = {
                            data.buttonSize = data.buttonSize.copy(heightPercentage = (it * 100).roundToInt())
                        },
                        valueRange = SIZE_PERCENTAGE_EDITOR,
                        decimalFormat = "#0.00",
                        suffix = "%"
                    )
                }
                item {
                    InfoLayoutListItem(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.control_editor_edit_size_height_reference),
                        items = ButtonSize.Reference.entries,
                        selectedItem = data.buttonSize.heightReference,
                        onItemSelected = {
                            data.buttonSize = data.buttonSize.copy(heightReference = it)
                        },
                        getItemText = { reference ->
                            stringResource(
                                when (reference) {
                                    ButtonSize.Reference.ScreenWidth -> R.string.control_editor_edit_size_reference_screen_width
                                    ButtonSize.Reference.ScreenHeight -> R.string.control_editor_edit_size_reference_screen_height
                                }
                            )
                        }
                    )
                }
            }

            ButtonSize.Type.WrapContent -> Unit
        }

        item {
            InfoLayoutSwitchItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_event_toggleable),
                value = data.isToggleable,
                onValueChange = { data.isToggleable = it }
            )
        }
        item {
            InfoLayoutSwitchItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_event_penetrable),
                value = data.isPenetrable,
                onValueChange = { data.isPenetrable = it }
            )
        }
        item {
            InfoLayoutSwitchItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_event_swipple),
                value = data.isSwipple,
                onValueChange = { data.isSwipple = it }
            )
        }

        item {
            KeyMappings(
                data = data
            )
        }

        item {
            Text(
                text = stringResource(R.string.control_editor_edit_category_style),
                style = MaterialTheme.typography.titleSmall
            )
        }

        item {
            ButtonAppearance(
                style = displayStyle,
                prepareStyle = ::styleForEditing
            )
        }

        item {
            Text(
                text = stringResource(R.string.control_editor_edit_event_launcher),
                style = MaterialTheme.typography.titleSmall
            )
        }
        item {
            LauncherEventsContent(
                provider = clickEventsProvider(data),
                onSendText = { sendText(clickEventsProvider(data)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            InfoLayoutTextItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_switch_layers),
                onClick = { switchControlLayers(data, ClickEvent.Type.SwitchLayer) }
            )
        }
        item {
            InfoLayoutTextItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_show_layers),
                onClick = { switchControlLayers(data, ClickEvent.Type.ShowLayer) }
            )
        }
        item {
            InfoLayoutTextItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_edit_hide_layers),
                onClick = { switchControlLayers(data, ClickEvent.Type.HideLayer) }
            )
        }
        item { Spacer(Modifier.height(4.dp)) }
    }
}

@Composable
private fun KeyMappings(
    data: ObservableNormalData
) {
    var showKeyboard by remember { mutableStateOf(false) }
    var selectedSlot by remember { mutableStateOf(0) }
    val keyEvents = data.clickEvents.filter { it.type == ClickEvent.Type.Key }
    val keySlots = List(KEY_MAPPING_SLOT_COUNT) { index ->
        keyEvents.getOrNull(index)?.key.orEmpty()
    }

    fun clearSlot(slot: Int) {
        data.clickEvents = updateKeyMappingSlot(data.clickEvents, slot, null)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.control_editor_edit_event_key),
            style = MaterialTheme.typography.titleSmall
        )

        KeyMappingRow(
            firstKey = keySlots[0],
            secondKey = keySlots[1],
            onSelectSlot = { slot ->
                selectedSlot = slot
                showKeyboard = true
            },
            onClearSlot = ::clearSlot
        )

        KeyMappingRow(
            firstKey = keySlots[2],
            secondKey = keySlots[3],
            onSelectSlot = { slot ->
                selectedSlot = slot
                showKeyboard = true
            },
            onClearSlot = ::clearSlot,
            slotOffset = 2
        )
    }

    if (showKeyboard) {
        Keyboard(
            onDismissRequest = { showKeyboard = false },
            isTapMode = true,
            onTap = { key ->
                data.clickEvents = updateKeyMappingSlot(data.clickEvents, selectedSlot, key)
                showKeyboard = false
            }
        )
    }
}

@Composable
private fun KeyMappingRow(
    firstKey: String,
    secondKey: String,
    onSelectSlot: (Int) -> Unit,
    onClearSlot: (Int) -> Unit,
    slotOffset: Int = 0
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        KeyMappingSlot(
            modifier = Modifier.weight(1f),
            key = firstKey,
            onClick = { onSelectSlot(slotOffset) },
            onClear = { onClearSlot(slotOffset) }
        )
        Text(
            text = "+",
            style = MaterialTheme.typography.titleMedium
        )
        KeyMappingSlot(
            modifier = Modifier.weight(1f),
            key = secondKey,
            onClick = { onSelectSlot(slotOffset + 1) },
            onClear = { onClearSlot(slotOffset + 1) }
        )
    }
}

@Composable
private fun KeyMappingSlot(
    modifier: Modifier,
    key: String,
    onClick: () -> Unit,
    onClear: () -> Unit
) {
    val keyName = key.takeIf { it.isNotBlank() }?.let {
        ControlEventKeyName.getNameByKey(it) ?: it
    } ?: stringResource(R.string.generic_unspecified)

    InfoLayoutItem(
        modifier = modifier,
        onClick = onClick,
        selected = key.isNotBlank()
    ) {
        MarqueeText(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp),
            text = keyName,
            style = MaterialTheme.typography.bodyMedium
        )
        if (key.isNotBlank()) {
            IconButton(onClick = onClear) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete_outlined),
                    contentDescription = stringResource(R.string.generic_delete)
                )
            }
        }
    }
}

/**
 * Keeps four ordered key slots in clickEvents; blank key events represent empty slots and are ignored by key dispatch.
 */
internal fun updateKeyMappingSlot(
    clickEvents: List<ClickEvent>,
    slot: Int,
    key: String?
): List<ClickEvent> {
    require(slot in 0 until KEY_MAPPING_SLOT_COUNT) { "Invalid key mapping slot: $slot" }

    val keyEvents = clickEvents.filter { it.type == ClickEvent.Type.Key }
    val slots = MutableList(KEY_MAPPING_SLOT_COUNT) { index ->
        keyEvents.getOrNull(index)?.key.orEmpty()
    }
    slots[slot] = key.orEmpty()

    val extraKeyEvents = keyEvents.drop(KEY_MAPPING_SLOT_COUNT)
    val lastConfiguredSlot = slots.indexOfLast { it.isNotBlank() }
    val retainedSlotCount = if (extraKeyEvents.isNotEmpty()) {
        KEY_MAPPING_SLOT_COUNT
    } else {
        lastConfiguredSlot + 1
    }
    val replacementKeyEvents = slots
        .take(retainedSlotCount)
        .map { ClickEvent(type = ClickEvent.Type.Key, key = it) } + extraKeyEvents

    val updatedEvents = ArrayList<ClickEvent>(clickEvents.size)
    var keyEventIndex = 0
    for (event in clickEvents) {
        if (event.type == ClickEvent.Type.Key) {
            replacementKeyEvents.getOrNull(keyEventIndex)?.let(updatedEvents::add)
            keyEventIndex++
        } else {
            updatedEvents.add(event)
        }
    }
    updatedEvents.addAll(replacementKeyEvents.drop(keyEventIndex))
    return updatedEvents
}

@Composable
private fun ButtonAppearance(
    style: ObservableButtonStyle,
    prepareStyle: () -> ObservableButtonStyle
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoLayoutSliderItem(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.control_editor_edit_style_config_alpha),
            value = style.lightStyle.alpha,
            onValueChange = { value ->
                prepareStyle().forEachConfig {
                    it.alpha = value
                    it.pressedAlpha = value
                }
            },
            valueRange = 0f..1f,
            decimalFormat = "#0.00"
        )

        InfoLayoutColorItem(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.control_editor_edit_style_config_background_color),
            color = style.lightStyle.backgroundColor,
            onColorChanged = { color ->
                prepareStyle().forEachConfig {
                    it.backgroundColor = color
                    it.pressedBackgroundColor = color
                }
            }
        )

        InfoLayoutColorItem(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.control_editor_edit_style_config_content_color),
            color = style.lightStyle.contentColor,
            onColorChanged = { color ->
                prepareStyle().forEachConfig {
                    it.contentColor = color
                    it.pressedContentColor = color
                }
            }
        )

        InfoLayoutColorItem(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.control_editor_edit_style_config_border_color),
            color = style.lightStyle.borderColor,
            onColorChanged = { color ->
                prepareStyle().forEachConfig {
                    it.borderColor = color
                    it.pressedBorderColor = color
                }
            }
        )

        InfoLayoutSliderItem(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.control_editor_edit_style_config_border_width),
            value = style.lightStyle.borderWidth.toFloat(),
            onValueChange = { value ->
                val width = value.roundToInt()
                prepareStyle().forEachConfig {
                    it.borderWidth = width
                    it.pressedBorderWidth = width
                }
            },
            valueRange = 0f..50f,
            suffix = "Dp"
        )

        InfoLayoutSliderItem(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.control_editor_edit_style_config_widget_radius),
            value = style.lightStyle.borderRadius.topStart,
            onValueChange = { value ->
                val shape = ButtonShape(value)
                prepareStyle().forEachConfig {
                    it.borderRadius = shape
                    it.pressedBorderRadius = shape
                }
            },
            valueRange = 0f..100f,
            suffix = "Dp"
        )
    }
}

private inline fun ObservableButtonStyle.forEachConfig(
    update: (ObservableStyleConfig) -> Unit
) {
    update(lightStyle)
    update(darkStyle)
}
