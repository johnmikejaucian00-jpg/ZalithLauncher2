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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.cardgrid.state.rememberCardGridState
import com.movtery.guide.GuideSide
import com.movtery.guide.LocalGuideStep
import com.movtery.guide.guideNode
import com.movtery.petlib.PetAnimation
import com.movtery.petlib.PetTapReaction
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.setting.enums.ActionMenuSide
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.TextRailItem
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.liquidGlassSurface
import com.movtery.zalithlauncher.ui.components.PetModelView
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.content.home.HomeGrid
import com.movtery.zalithlauncher.ui.screens.content.home.LocalActionMenuDrag
import com.movtery.zalithlauncher.ui.screens.content.home.actionMenuDragAnchor
import com.movtery.zalithlauncher.ui.screens.content.home.rememberActionMenuDragState
import com.movtery.zalithlauncher.ui.screens.content.home.server.LocalServerCardQuickPlay
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardLauncher
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardVersionSettings
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private const val ContentWeight = 7f
private const val ActionMenuWeight = 3f

/**
 * 操作菜单停泊槽位与屏幕边缘的间距
 */
private val ActionMenuOuterPadding = 12.dp

@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenFiles: () -> Unit,
    onOpenLink: (String) -> Unit,
    startGuideOnce: (GuideKeys.Keys) -> Unit,
) {
    LaunchedEffect(Unit) {
        //发起新手引导
        startGuideOnce(GuideKeys.Main)
    }

    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val expandedSidebar = maxWidth >= 900.dp
            val compactLayout = maxWidth < 620.dp
            val toAccountManageScreen: () -> Unit = {
                backStackViewModel.mainScreen.navigateTo(
                    screenKey = NormalNavKey.AccountManager(FirstLoginMenu.NONE)
                )
            }
            val toVersionManageScreen: () -> Unit = {
                backStackViewModel.mainScreen.removeAndNavigateTo(
                    remove = NestedNavKey.VersionSettings::class,
                    screenKey = NormalNavKey.VersionsManager
                )
            }
            val toVersionSettingsScreen: () -> Unit = {
                VersionsManager.currentVersion.value?.let { version ->
                    navigateToVersions(version)
                }
            }
            val navigateToVersionSection: (NormalNavKey.Versions) -> Unit = { section ->
                val version = VersionsManager.currentVersion.value
                if (version == null) {
                    toVersionManageScreen()
                } else {
                    val versionSettings = NestedNavKey.VersionSettings(version).apply {
                        navigateTo(section)
                    }
                    backStackViewModel.mainScreen.navigateTo(
                        screenKey = versionSettings,
                        useClassEquality = true
                    )
                }
            }
            val openControlManager: () -> Unit = {
                val settings = NestedNavKey.Settings().apply {
                    navigateTo(NormalNavKey.Settings.ControlManager)
                }
                backStackViewModel.mainScreen.navigateTo(
                    screenKey = settings,
                    useClassEquality = true
                )
            }
            val currentAccount by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
            var showLogoutConfirmation by remember { mutableStateOf(false) }
            val accountToLogout = currentAccount

            if (showLogoutConfirmation && accountToLogout != null) {
                SimpleAlertDialog(
                    title = stringResource(R.string.home_logout_confirm_title),
                    text = stringResource(R.string.home_logout_confirm_message, accountToLogout.username),
                    confirmText = stringResource(R.string.home_nav_logout),
                    onConfirm = {
                        AccountsManager.deleteAccount(accountToLogout)
                        showLogoutConfirmation = false
                    },
                    onDismiss = {
                        showLogoutConfirmation = false
                    }
                )
            }

            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val dockedSide = LauncherSettings.launcherActionMenuSide.state
            val dragState = rememberActionMenuDragState(
                onCommit = { side -> LauncherSettings.launcherActionMenuSide.save(side) }
            )
            dragState.dockedSide = dockedSide
            dragState.isRtl = isRtl

            LaunchedEffect(isVisible) {
                if (!isVisible) dragState.onDragCancel()
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LauncherSidebar(
                    expanded = expandedSidebar,
                    onHome = {
                        backStackViewModel.mainScreen.clearWith(NormalNavKey.LauncherMain)
                    },
                    onTextures = {
                        navigateToVersionSection(NormalNavKey.Versions.ResourcePackManager)
                    },
                    onMods = {
                        navigateToVersionSection(NormalNavKey.Versions.ModsManager)
                    },
                    onControls = openControlManager,
                    onFolders = onOpenFiles,
                    onAccount = toAccountManageScreen,
                    onLogout = {
                        if (currentAccount == null) {
                            toAccountManageScreen()
                        } else {
                            showLogoutConfirmation = true
                        }
                    }
                )

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .onGloballyPositioned { coordinates ->
                            // Keep drag coordinates local to the area shared by the grid and launcher panel.
                            dragState.parentOrigin = coordinates.positionInRoot()
                        }
                ) {
                    val contentWeight = if (compactLayout) 0.85f else ContentWeight
                    val actionMenuWeight = if (compactLayout) 1.15f else ActionMenuWeight
                    val parentWidthPx = constraints.maxWidth.toFloat()
                    dragState.parentWidthPx = parentWidthPx
                    dragState.outerPaddingPx = with(LocalDensity.current) { ActionMenuOuterPadding.toPx() }
                    dragState.menuSpanPx = parentWidthPx * (actionMenuWeight / (actionMenuWeight + contentWeight))

                    val effectiveSide = dragState.previewSide ?: dockedSide
                    val cardWidth = maxWidth * (actionMenuWeight / (actionMenuWeight + contentWeight)) - ActionMenuOuterPadding
                    val cardHeight = maxHeight - ActionMenuOuterPadding * 2

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (dockedSide == ActionMenuSide.START) {
                            Spacer(modifier = Modifier.weight(actionMenuWeight))
                        }

                        CompositionLocalProvider(
                            LocalUriHandler provides object : UriHandler {
                                override fun openUri(uri: String) {
                                    onOpenLink(uri)
                                }
                            }
                        ) {
                            ContentMenu(
                                modifier = Modifier
                                    .guideNode(
                                        key = GuideKeys.Main.Step.CardTip,
                                        holeShape = RectangleShape
                                    )
                                    .weight(contentWeight)
                                    .offset { IntOffset(x = dragState.previewShift.value.roundToInt(), y = 0) },
                                isVisible = isVisible,
                                onLaunchGame = onLaunchGame,
                                onQuickPlayServer = onQuickPlayServer,
                                onOpenVersionSettings = navigateToVersions
                            )
                        }

                        if (dockedSide == ActionMenuSide.END) {
                            Spacer(modifier = Modifier.weight(actionMenuWeight))
                        }
                    }

                    CompositionLocalProvider(LocalActionMenuDrag provides dragState) {
                        Box(
                            modifier = Modifier
                                .offset {
                                    val translation = if (dragState.floating) {
                                        dragState.cardPosition
                                    } else {
                                        dragState.landingOf(effectiveSide) + dragState.settleOffset.value
                                    }
                                    val x = if (isRtl) parentWidthPx - cardWidth.toPx() - translation.x else translation.x
                                    IntOffset(x.roundToInt(), translation.y.roundToInt())
                                }
                                .size(cardWidth, cardHeight)
                        ) {
                            ActionMenu(
                                modifier = Modifier.fillMaxSize(),
                                isVisible = isVisible,
                                dockedSide = dockedSide,
                                compactLayout = compactLayout,
                                onLaunchGame = onLaunchGame,
                                swapDirection = if (dockedSide == ActionMenuSide.END) AnimatedDirection.Right else AnimatedDirection.Left,
                                pickUpScale = { dragState.scale },
                                toAccountManageScreen = toAccountManageScreen,
                                toVersionManageScreen = toVersionManageScreen,
                                toVersionSettingsScreen = toVersionSettingsScreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LauncherSidebar(
    expanded: Boolean,
    onHome: () -> Unit,
    onTextures: () -> Unit,
    onMods: () -> Unit,
    onControls: () -> Unit,
    onFolders: () -> Unit,
    onAccount: () -> Unit,
    onLogout: () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .width(if (expanded) 176.dp else 56.dp)
            .fillMaxSize()
            .liquidGlassSurface(
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tintOpacity = 0.48f,
                shadowElevation = 12.dp
            )
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (expanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    modifier = Modifier.size(30.dp),
                    painter = painterResource(R.drawable.ic_launcher_monochrome),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = BuildKeys.LAUNCHER_NAME,
                    maxLines = 1,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.size(30.dp),
                    painter = painterResource(R.drawable.ic_launcher_monochrome),
                    contentDescription = BuildKeys.LAUNCHER_NAME,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        LauncherSidebarItem(
            label = stringResource(R.string.home_nav_home),
            icon = R.drawable.ic_home_filled,
            expanded = expanded,
            selected = true,
            onClick = onHome
        )
        LauncherSidebarItem(
            label = stringResource(R.string.home_nav_textures),
            icon = R.drawable.ic_image_outlined,
            expanded = expanded,
            onClick = onTextures
        )
        LauncherSidebarItem(
            label = stringResource(R.string.home_nav_mods),
            icon = R.drawable.ic_extension_outlined,
            expanded = expanded,
            onClick = onMods
        )
        LauncherSidebarItem(
            label = stringResource(R.string.home_nav_controls),
            icon = R.drawable.ic_sports_esports_outlined,
            expanded = expanded,
            onClick = onControls
        )
        LauncherSidebarItem(
            label = stringResource(R.string.home_nav_folders),
            icon = R.drawable.ic_folder_filled,
            expanded = expanded,
            onClick = onFolders
        )
        LauncherSidebarItem(
            label = stringResource(R.string.home_nav_account),
            icon = R.drawable.ic_person_filled,
            expanded = expanded,
            onClick = onAccount
        )

        Spacer(modifier = Modifier.weight(1f))

        LauncherSidebarItem(
            label = stringResource(R.string.home_nav_logout),
            icon = R.drawable.ic_exit_to_app,
            expanded = expanded,
            onClick = onLogout
        )
    }
}

@Composable
private fun LauncherSidebarItem(
    label: String,
    icon: Int,
    expanded: Boolean,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    TextRailItem(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        selected = selected,
        onClick = onClick,
        shape = shape,
        selectedPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = if (expanded) 12.dp else 0.dp,
            vertical = 4.dp
        ),
        unSelectedPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = if (expanded) 12.dp else 0.dp,
            vertical = 4.dp
        ),
        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        role = Role.Button,
        icon = {
            if (!expanded) Spacer(modifier = Modifier.weight(1f))
            Icon(
                modifier = Modifier.size(21.dp),
                painter = painterResource(icon),
                contentDescription = null,
                tint = Color.Unspecified
            )
            if (expanded) {
                Spacer(modifier = Modifier.width(12.dp))
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        },
        text = {
            if (expanded) {
                Text(
                    text = label,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Unspecified
                )
            }
        }
    )
}

@Composable
private fun ContentMenu(
    isVisible: Boolean,
    onLaunchGame: (Version) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenVersionSettings: (Version) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val gridState = rememberCardGridState()

    CompositionLocalProvider(
        LocalHomeCardLauncher provides onLaunchGame,
        LocalHomeCardVersionSettings provides onOpenVersionSettings,
        LocalServerCardQuickPlay provides onQuickPlayServer
    ) {
        HomeGrid(
            state = gridState,
            isVisible = isVisible,
            modifier = modifier
                .fillMaxSize()
                .animated(ctx)
        )
    }
}

@Composable
private fun AccountAvatarRow(
    modifier: Modifier = Modifier,
    avatarSize: Dp = 48.dp,
    placeholderSize: Dp = 40.dp,
    textSpacer: Dp = 4.dp,
    refreshKey: Any? = null,
) {
    val account0 by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val account = account0

    Row(
        modifier = modifier.padding(all = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (account != null) {
            PlayerFace(
                modifier = Modifier.padding(horizontal = 4.dp),
                account = account,
                avatarSize = avatarSize,
                refreshKey = refreshKey
            )
        } else {
            Icon(
                modifier = Modifier
                    .padding(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                    .size(placeholderSize),
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null
            )
        }

        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(textSpacer)
        ) {
            Text(
                text = account?.username ?: stringResource(R.string.account_add_new_account),
                maxLines = 1,
                style = MaterialTheme.typography.titleSmall
            )
            if (account != null) {
                Text(
                    text = getAccountTypeName(account),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun VersionListMenu(
    show: Boolean,
    versions: List<Version>,
    menuAnchor: LayoutCoordinates?,
    version: Version?,
    onLaunchGame: (Version?) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val menuAnchorBounds = menuAnchor?.boundsInParent()
    val menuAnchorX = menuAnchorBounds?.left ?: 0f
    val menuAnchorHeight = menuAnchorBounds?.height ?: 0f

    DropdownMenu(
        expanded = show && menuAnchor != null && versions.isNotEmpty(),
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(260.dp),
        offset = DpOffset(
            x = with(LocalDensity.current) { menuAnchorX.toDp() },
            y = with(LocalDensity.current) { (-menuAnchorHeight).toDp() } - 8.dp
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        versions.forEach { version0 ->
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CommonVersionInfoLayout(
                            modifier = Modifier.weight(1f),
                            version = version0,
                            iconSize = 28.dp
                        )
                        IconButton(
                            onClick = {
                                onLaunchGame(version0)
                                onDismissRequest()
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_play_arrow_filled),
                                contentDescription = stringResource(R.string.main_launch_game),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                onClick = {
                    if (version != version0) VersionsManager.saveVersion(version0)
                    onDismissRequest()
                }
            )
        }
    }
}

@Composable
private fun VersionSelector(
    version: Version?,
    onLaunchGame: (Version?) -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit,
    compactLayout: Boolean,
    modifier: Modifier = Modifier,
) {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    var showList by remember { mutableStateOf(false) }
    var selectorCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    VersionListMenu(
        show = showList,
        versions = versions,
        menuAnchor = selectorCoordinates,
        version = version,
        onLaunchGame = onLaunchGame,
        onDismissRequest = { showList = false }
    )

    val openSettings = {
        if (version == null) toVersionManageScreen() else toVersionSettingsScreen()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (compactLayout) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_minecraft_version),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = openSettings) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings_filled),
                        contentDescription = stringResource(R.string.versions_manage_settings),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            VersionSelectorField(
                modifier = Modifier.fillMaxWidth(),
                compact = true,
                version = version,
                onClick = {
                    if (version == null) toVersionManageScreen() else showList = versions.isNotEmpty()
                },
                onPositioned = { selectorCoordinates = it }
            )
        } else {
            Text(
                text = stringResource(R.string.home_minecraft_version),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VersionSelectorField(
                    modifier = Modifier.weight(1f),
                    compact = false,
                    version = version,
                    onClick = {
                        if (version == null) toVersionManageScreen() else showList = versions.isNotEmpty()
                    },
                    onPositioned = { selectorCoordinates = it }
                )
                IconButton(onClick = openSettings) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings_filled),
                        contentDescription = stringResource(R.string.versions_manage_settings),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun VersionSelectorField(
    modifier: Modifier,
    compact: Boolean,
    version: Version?,
    onClick: () -> Unit,
    onPositioned: (LayoutCoordinates) -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .heightIn(min = if (compact) 58.dp else 64.dp)
            .liquidGlassSurface(
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tintOpacity = 0.48f,
                shadowElevation = 2.dp
            )
            .clickable(role = Role.Button, onClick = onClick)
            .onGloballyPositioned(onPositioned)
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp)
    ) {
        if (version != null) {
            VersionIconImage(
                modifier = Modifier.size(if (compact) 26.dp else 34.dp),
                version = version
            )
        } else {
            Icon(
                modifier = Modifier.size(if (compact) 26.dp else 30.dp),
                painter = painterResource(R.drawable.ic_android_filled),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            MarqueeText(
                text = version?.getVersionName()
                    ?: stringResource(R.string.versions_manage_no_versions),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            version?.takeIf { it.isValid() }?.let {
                MarqueeText(
                    text = it.getVersionSummary(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
            modifier = Modifier.size(if (compact) 18.dp else 24.dp),
            painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
            contentDescription = stringResource(R.string.home_version_select),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PetModelContent(
    dockedSide: ActionMenuSide,
    modifier: Modifier = Modifier,
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // 偏航角符号与停泊侧相反，让模型面向屏幕内容一侧
    val (yaw, lightAzimuth) = remember(dockedSide, isRtl) {
        fun sum(base: Float): Float {
            return ((if (dockedSide == ActionMenuSide.START) base else -base) * (if (isRtl) -1 else 1))
        }
        Math.toRadians(sum(35f).toDouble()).toFloat() to sum(20f)
    }

    val armModel = account?.skinModelType?.toArmModel()
    val skinStamp = account?.getSkinFile()?.lastModified()
    val capeStamp = account?.getCapeFile()?.lastModified()
    val skinBytes by produceState<ByteArray?>(null, account, refreshWardrobe, skinStamp) {
        value = withContext(Dispatchers.IO) {
            account?.getSkinFile()?.takeIf { it.exists() }
                ?.inputStream()?.use { it.readBytes() }
        }
    }
    val capeBytes by produceState<ByteArray?>(null, account, refreshWardrobe, capeStamp) {
        value = withContext(Dispatchers.IO) {
            account?.getCapeFile()?.takeIf { it.exists() }
                ?.inputStream()?.use { it.readBytes() }
        }
    }

    PetModelView(
        modifier = modifier,
        skin = skinBytes,
        cape = capeBytes,
        arm = armModel,
        yaw = yaw,
        lightAzimuth = lightAzimuth,
        animation = PetAnimation.Idle,
        tapReaction = PetTapReaction.Interact,
        dragYaw = false
    )
}

@Composable
private fun ActionMenuContent(
    modifier: Modifier = Modifier,
    dockedSide: ActionMenuSide,
    compactLayout: Boolean,
    onLaunchGame: (Version?) -> Unit,
    toAccountManageScreen: () -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .actionMenuDragAnchor()
            .guideNode(
                key = GuideKeys.Main.Step.CardDrag,
                holeShape = RoundedCornerShape(24.dp),
            )
            .then(modifier)
    ) {
        val panelShape = RoundedCornerShape(24.dp)
        val accountShape = RoundedCornerShape(16.dp)
        val tallPanel = maxHeight >= 480.dp
        val version0 by VersionsManager.currentVersion.collectAsStateWithLifecycle()
        val version = version0
        val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

        BackgroundCard(
            modifier = Modifier.fillMaxSize(),
            shape = panelShape,
            colors = CardDefaults.cardColors(
                containerColor = cardColor(),
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (tallPanel) Modifier
                        else Modifier.verticalScroll(rememberScrollState())
                    )
                    .padding(if (compactLayout) 10.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(30.dp),
                        painter = painterResource(R.drawable.ic_launcher_monochrome),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        modifier = Modifier.weight(1f),
                        text = BuildKeys.LAUNCHER_NAME,
                        maxLines = 1,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                BackgroundCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .guideNode(
                            key = GuideKeys.Main.Step.Account,
                            holeShape = accountShape,
                            preferSide = GuideSide.Below
                        ),
                    shape = accountShape,
                    colors = CardDefaults.cardColors(
                            containerColor = cardColor(),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    onClick = toAccountManageScreen,
                ) {
                    AccountAvatarRow(
                        modifier = Modifier.fillMaxWidth(),
                        avatarSize = 34.dp,
                        placeholderSize = 30.dp,
                        textSpacer = 0.dp,
                    )
                }

                if (tallPanel) {
                    PetModelContent(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .heightIn(min = 100.dp),
                        dockedSide = dockedSide
                    )
                }

                if (isRefreshing) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                } else {
                    VersionSelector(
                        version = version,
                        onLaunchGame = onLaunchGame,
                        toVersionManageScreen = toVersionManageScreen,
                        toVersionSettingsScreen = toVersionSettingsScreen,
                        compactLayout = compactLayout,
                        modifier = Modifier
                            .guideNode(
                                key = GuideKeys.Main.Step.VersionList,
                                holeShape = RoundedCornerShape(16.dp),
                                preferSide = GuideSide.Above
                            )
                            .alpha(
                                if (LocalGuideStep.current == GuideKeys.Main.Step.VersionList) 0f else 1f
                            )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            tintOpacity = 0.82f,
                            shadowElevation = 6.dp
                        )
                        .clickable(role = Role.Button, onClick = { onLaunchGame(null) })
                        .padding(horizontal = if (compactLayout) 6.dp else 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (compactLayout) 5.dp else 7.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(if (compactLayout) 18.dp else 20.dp),
                            painter = painterResource(R.drawable.ic_play_arrow_filled),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = stringResource(R.string.home_launch_game),
                            maxLines = 1,
                            style = if (compactLayout) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionMenu(
    isVisible: Boolean,
    dockedSide: ActionMenuSide,
    compactLayout: Boolean,
    onLaunchGame: (Version?) -> Unit,
    swapDirection: AnimatedDirection,
    pickUpScale: () -> Float,
    modifier: Modifier = Modifier,
    toAccountManageScreen: () -> Unit = {},
    toVersionManageScreen: () -> Unit = {},
    toVersionSettingsScreen: () -> Unit = {}
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    ActionMenuContent(
        modifier = modifier
            .graphicsLayer {
                val scale = pickUpScale()
                scaleX = scale
                scaleY = scale
            }
            .animated(ctx, from = swapDirection),
        dockedSide = dockedSide,
        compactLayout = compactLayout,
        onLaunchGame = onLaunchGame,
        toAccountManageScreen = toAccountManageScreen,
        toVersionManageScreen = toVersionManageScreen,
        toVersionSettingsScreen = toVersionSettingsScreen,
    )
}
