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

package com.movtery.zalithlauncher.game.versioninfo.models

import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersion
import junit.framework.TestCase.assertEquals
import org.junit.Test

class RustEditionVersionTest {
    @Test
    fun rustEditionVersionsUseTheirOwnType() {
        assertEquals(MinecraftVersion.Type.RustEdition, checkVersionType("26.3", "release"))
        assertEquals(MinecraftVersion.Type.RustEdition, checkVersionType("26.4", "release"))
    }

    @Test
    fun otherReleaseVersionsRemainReleases() {
        assertEquals(MinecraftVersion.Type.Release, checkVersionType("26.2", "release"))
    }

    @Test
    fun manifestRustEditionsKeepTheirVersionIdAndType() {
        val versions = listOf(
            VersionManifest.Version(
                id = "26.3",
                type = "release",
                url = "",
                time = "",
                releaseTime = ""
            )
        ).mapVersion()

        assertEquals("26.3", versions.single().version.id)
        assertEquals(MinecraftVersion.Type.RustEdition, versions.single().type)
    }
}
