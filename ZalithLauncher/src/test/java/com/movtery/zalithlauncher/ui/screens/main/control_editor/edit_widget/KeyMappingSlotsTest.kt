package com.movtery.zalithlauncher.ui.screens.main.control_editor.edit_widget

import com.movtery.inputmap.keycodes.ControlEventKeycode.GLFW_KEY_A
import com.movtery.inputmap.keycodes.ControlEventKeycode.GLFW_KEY_LEFT_CONTROL
import com.movtery.inputmap.keycodes.ControlEventKeycode.GLFW_KEY_LEFT_SHIFT
import com.movtery.inputmap.keycodes.ControlEventKeycode.GLFW_KEY_W
import com.movtery.layer_controller.event.ClickEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class KeyMappingSlotsTest {
    @Test
    fun keepsFourKeySlotsInLegacyRowOrder() {
        var events = emptyList<ClickEvent>()
        events = updateKeyMappingSlot(events, 0, GLFW_KEY_LEFT_CONTROL)
        events = updateKeyMappingSlot(events, 1, GLFW_KEY_A)
        events = updateKeyMappingSlot(events, 2, GLFW_KEY_LEFT_SHIFT)
        events = updateKeyMappingSlot(events, 3, GLFW_KEY_W)

        assertEquals(
            listOf(
                GLFW_KEY_LEFT_CONTROL,
                GLFW_KEY_A,
                GLFW_KEY_LEFT_SHIFT,
                GLFW_KEY_W
            ),
            events.map { it.key }
        )
    }

    @Test
    fun clearingOneKeyPreservesTheOtherSlotInItsRow() {
        val events = listOf(
            ClickEvent(ClickEvent.Type.Key, GLFW_KEY_LEFT_CONTROL),
            ClickEvent(ClickEvent.Type.Key, GLFW_KEY_A)
        )

        val updated = updateKeyMappingSlot(events, 0, null)

        assertEquals(listOf("", GLFW_KEY_A), updated.map { it.key })
    }

    @Test
    fun clearingTrailingKeysRemovesUnusedSlots() {
        val events = listOf(
            ClickEvent(ClickEvent.Type.Key, GLFW_KEY_LEFT_CONTROL),
            ClickEvent(ClickEvent.Type.Key, GLFW_KEY_A),
            ClickEvent(ClickEvent.Type.Key, GLFW_KEY_LEFT_SHIFT)
        )

        val updated = updateKeyMappingSlot(
            updateKeyMappingSlot(events, 2, null),
            1,
            null
        )

        assertEquals(listOf(GLFW_KEY_LEFT_CONTROL), updated.map { it.key })
    }
}
