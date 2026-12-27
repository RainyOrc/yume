// MochySettingsScreen.kt

package com.mochyy.mochymusic.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mochyy.mochymusic.BuildConfig
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.ProfilePicUriKey
import com.mochyy.mochymusic.constants.UsernameKey
import com.mochyy.mochymusic.link.phone.PhoneLinkHost
import com.mochyy.mochymusic.modules.browser.ModuleFeed
import com.mochyy.mochymusic.modules.skin.ActiveSkin
import com.mochyy.mochymusic.ui.component.LocalZoomOutOverlayState
import com.mochyy.mochymusic.ui.component.SettingsHighlight
import com.mochyy.mochymusic.ui.component.crescent.CrescentSearchField
import com.mochyy.mochymusic.ui.component.crescent.EmptyState
import com.mochyy.mochymusic.ui.component.crescent.GroupedRow
import com.mochyy.mochymusic.ui.component.crescent.GroupedSection
import com.mochyy.mochymusic.ui.component.crescent.LargeTitleScaffold
import com.mochyy.mochymusic.ui.component.crescent.YumeIcons
import com.mochyy.mochymusic.ui.component.crescent.crescentRadiusShape
import com.mochyy.mochymusic.ui.component.navigateToTab
import com.mochyy.mochymusic.ui.screens.devices.DeviceIntegrationRoute
import com.mochyy.mochymusic.ui.screens.devices.SteeredSettingsCategories
import com.mochyy.mochymusic.ui.screens.devices.rememberDevicesLink
import com.mochyy.mochymusic.ui.screens.devices.rememberSteeredSections
import com.mochyy.mochymusic.ui.screens.devices.showDeviceIntegration
import com.mochyy.mochymusic.ui.screens.devices.steeredSettingsRoute
import com.mochyy.mochymusic.ui.screens.setup.onboarding.idCardName
import com.mochyy.mochymusic.ui.screens.search.SearchAvatar
import com.mochyy.mochymusic.ui.screens.settings.appmanager.AppManagerRoute
import com.mochyy.mochymusic.ui.screens.settings.integrations.IntegrationsRoute
import com.mochyy.mochymusic.ui.screens.settings.modules.ModuleBrowserRoute
import com.mochyy.mochymusic.ui.screens.settings.modules.ModuleSettingsGroupedRows
import com.mochyy.mochymusic.ui.screens.settings.modules.ModulesRoute
import com.mochyy.mochymusic.ui.screens.settings.modules.rememberModuleSettingsRows
import com.mochyy.mochymusic.ui.screens.settings.storage.StorageRoute
import com.mochyy.mochymusic.ui.screens.update.rememberUpdateState
import com.mochyy.mochymusic.ui.screens.update.showAboutSheet
import com.mochyy.mochymusic.ui.screens.update.showUpdateSheet
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.theme.crescent.CrescentTheme
import com.mochyy.mochymusic.utils.rememberPreference

// wait for an actual search before loading the catalog, then resolve the labels off the keyboard frame
@Composable
internal fun rememberSettingsSearch(query: String): List<SettingsEntry> {
    if (query.isBlank()) return emptyList()
    val context = LocalContext.current
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales.toLanguageTags()
    return androidx.compose.runtime.produceState<List<SettingsEntry>>(emptyList(), context, locale, query) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { searchSettings(context, query) }
    }.value
}

// Crescent tokens keep module looks winning: CrescentTheme resolves LookTheme overrides first.
internal val BubbleColor: Color
    @Composable get() = CrescentTheme.colors.surface1
private val SelectedBubbleColor: Color
    @Composable get() = CrescentTheme.colors.surface3
internal val IconBgColor: Color
    @Composable get() = CrescentTheme.colors.surface3
private val CategoryBubbleShape = RoundedCornerShape(22.dp)

// the gap under each grouped card, on top of GroupedSection's own header/footer padding
private val SettingsGroupGap = 22.dp

private data class SettingsLink(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String,
)

// the iOS-style grouped settings list: large title, capsule search, profile card, then every destination SettingsCatalog has
@Composable
fun MochySettingsScreen(navController: NavController, pane: SettingsPane? = null) {
    val focusManager = LocalFocusManager.current
    val sheets = LocalZoomOutOverlayState.current
    val devices = rememberDevicesLink()
    // on a wide screen the list stays put and its pages open beside it; device integration is a sheet over either
    val open: (String) -> Unit = remember(navController, pane, sheets, devices) {
        { route ->
            SettingsGridTransition.clearPending()
            when {
                route == DeviceIntegrationRoute -> sheets.showDeviceIntegration(devices)
                pane != null -> navController.openSettingsPage(route)
                else -> navController.navigate(route)
            }
        }
    }
    val selected = pane?.selectedRoute
    val context = LocalContext.current
    val updateState by rememberUpdateState()

    val (profilePicUri) = rememberPreference(ProfilePicUriKey, "")
    val (localUsername) = rememberPreference(UsernameKey, "")
    var query by remember { mutableStateOf("") }

    BackHandler(enabled = query.isNotEmpty()) {
        query = ""
        focusManager.clearFocus()
    }

    LaunchedEffect(context) { refreshPlaybackBatteryStatus(context) }
    // keep phone link dormant when nothing is paired so opening settings never spins up its server
    val linkLive by PhoneLinkHost.instantiated.collectAsState()
    val linkActive = remember(context, linkLive) {
        linkLive || PhoneLinkHost.hasPairedDevices(context)
    }
    val steeredDevice by remember(linkActive, devices) {
        if (linkActive) devices.remote.target else kotlinx.coroutines.flow.MutableStateFlow(null)
    }.collectAsState()
    val steeredSections = steeredDevice?.let { rememberSteeredSections(it) } ?: emptyList()
    // picked off the main thread so opening settings never stalls on system ipc
    val recommendations = rememberRecommendations(context)
    val results = if (steeredDevice == null) rememberSettingsSearch(query) else emptyList()
    val steeredResults = remember(query, steeredSections, steeredDevice) {
        val q = query.trim()
        if (steeredDevice == null || q.isEmpty()) emptyList()
        else steeredSections.flatMap { section ->
            section.items
                .filter { it.title.contains(q, ignoreCase = true) || section.title.contains(q, ignoreCase = true) }
                .map { section to it }
        }
    }

    val customBg = ActiveSkin.appBackground?.let { bg ->
        bg.background.screens.isEmpty() || "mochy_settings" in bg.background.screens || "settings" in bg.background.screens
    } == true

    val openProfile: () -> Unit = {
        // back to the profile page these were opened from, not a second copy of it on top
        if (!navController.popBackStack("settings", inclusive = false)) navController.navigateToTab("settings")
    }
    val openDevSpace: (Int) -> Unit = remember(sheets, navController) {
        { personIndex ->
            sheets.dismissAll()
            navController.navigate("developer_space?person=$personIndex")
        }
    }
    val versionLabel = "v" + BuildConfig.VERSION_NAME.substringBefore(' ')
    val searching = query.isNotBlank()

    val appearanceRows = remember {
        listOf(
            SettingsLink(YumeIcons.edit, "customisation_settings"),
            SettingsLink(YumeIcons.settings, "general_settings"),
        )
    }
    val audioRows = remember {
        listOf(
            SettingsLink(YumeIcons.sparkle, "audio_lab"),
            SettingsLink(YumeIcons.headphones, "audio_quality"),
            SettingsLink(YumeIcons.play, PlaybackSettingsRoute),
            SettingsLink(YumeIcons.lyrics, NowPlayingSettingsRoute),
            SettingsLink(YumeIcons.sliders, "equalizer"),
        )
    }
    val moduleRows = remember {
        listOf(
            SettingsLink(YumeIcons.grid, ModulesRoute),
            SettingsLink(YumeIcons.download, ModuleBrowserRoute),
            SettingsLink(YumeIcons.radio, AppManagerRoute),
            SettingsLink(YumeIcons.link, IntegrationsRoute),
            SettingsLink(YumeIcons.cast, DeviceIntegrationRoute),
        )
    }
    val advancedRows = remember {
        listOf(
            SettingsLink(YumeIcons.lock, SecuritySettingsRoute),
            SettingsLink(YumeIcons.wifi, ProxySettingsRoute),
            SettingsLink(YumeIcons.compass, "experimental_settings"),
        )
    }
    val modulePages = rememberModuleSettingsRows()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (customBg) Color.Transparent else CrescentTheme.colors.bgBase),
    ) {
        LargeTitleScaffold(title = stringResource(R.string.settings)) {
            item(key = "crescent_search") {
                CrescentSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(R.string.settings_search_placeholder),
                    clearContentDescription = stringResource(R.string.settings_clear_search),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CrescentTheme.spacing.gutter)
                        .padding(bottom = 18.dp),
                )
            }

            if (searching) {
                val steered = steeredDevice
                if (steered != null) {
                    if (steeredResults.isEmpty()) {
                        item(key = "steered_empty") {
                            EmptyState(
                                title = stringResource(R.string.settings_nothing_matches, query),
                                message = stringResource(R.string.search_no_results),
                            )
                        }
                    } else {
                        item(key = "steered_results") {
                            GroupedSection(modifier = Modifier.padding(bottom = SettingsGroupGap)) {
                                steeredResults.forEachIndexed { index, (section, item) ->
                                    GroupedRow(
                                        title = item.title,
                                        subtitle = section.title,
                                        showChevron = true,
                                        showSeparator = index != steeredResults.lastIndex,
                                        onClick = {
                                            SettingsHighlight.pending = item.key
                                            open(steeredSettingsRoute(section.id))
                                        },
                                        leading = { PainterIconTile(section.iconRes) },
                                    )
                                }
                            }
                        }
                    }
                } else if (results.isEmpty()) {
                    item(key = "search_empty") {
                        EmptyState(
                            title = stringResource(R.string.settings_nothing_matches, query),
                            message = stringResource(R.string.search_no_results),
                        )
                    }
                } else {
                    item(key = "search_results") {
                        GroupedSection(modifier = Modifier.padding(bottom = SettingsGroupGap)) {
                            results.forEachIndexed { index, entry ->
                                GroupedRow(
                                    title = (entry.titleRes ?: LocalizedSettingsTitles[entry.title])?.let { stringResource(it) } ?: entry.title,
                                    subtitle = (entry.pageRes ?: LocalizedSettingsPages[entry.page])?.let { stringResource(it) } ?: entry.page,
                                    showChevron = true,
                                    showSeparator = index != results.lastIndex,
                                    onClick = {
                                        SettingsHighlight.pending = entry.highlightKey
                                        open(entry.route)
                                    },
                                    leading = { PainterIconTile(R.drawable.settings) },
                                )
                            }
                        }
                    }
                }
            } else if (steeredDevice != null) {
                item(key = "steered_categories") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SteeringNote(devices)
                        SteeredSettingsCategories(
                            sections = steeredSections,
                            selected = selected,
                            open = open,
                            onStop = devices.remote::stop,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
            } else {
                item(key = "profile_card") {
                    GroupedSection(modifier = Modifier.padding(bottom = SettingsGroupGap)) {
                        ProfileCardRow(
                            imageUrl = profilePicUri.ifBlank { null },
                            name = idCardName(localUsername),
                            onClick = openProfile,
                        )
                    }
                }

                if (recommendations.isNotEmpty()) {
                    item(key = "recommendations") {
                        GroupedSection(
                            header = stringResource(R.string.settings_recommended_item),
                            modifier = Modifier.padding(bottom = SettingsGroupGap),
                        ) {
                            recommendations.forEachIndexed { index, recommendation ->
                                GroupedRow(
                                    title = stringResource(recommendation.titleRes),
                                    subtitle = stringResource(R.string.settings_crumb, stringResource(recommendation.pageRes)),
                                    showChevron = true,
                                    showSeparator = index != recommendations.lastIndex,
                                    onClick = {
                                        recommendation.highlight?.let { SettingsHighlight.pending = it }
                                        open(recommendation.route)
                                    },
                                    leading = { PainterIconTile(recommendation.icon()) },
                                )
                            }
                        }
                    }
                }

                item(key = "group_appearance") {
                    GroupedSection(
                        header = stringResource(R.string.appearance),
                        modifier = Modifier.padding(bottom = SettingsGroupGap),
                    ) {
                        LinkRows(
                            links = appearanceRows,
                            titles = listOf(
                                stringResource(R.string.settings_customisation_category),
                                stringResource(R.string.settings_app_behaviour),
                            ),
                            open = open,
                        )
                    }
                }

                item(key = "group_audio") {
                    GroupedSection(
                        header = stringResource(R.string.settings_playback_category) + " & " + stringResource(R.string.fx_title_audio),
                        modifier = Modifier.padding(bottom = SettingsGroupGap),
                    ) {
                        LinkRows(
                            links = audioRows,
                            titles = listOf(
                                stringResource(R.string.settings_audio_lab_category),
                                stringResource(R.string.aq_page_title),
                                stringResource(R.string.settings_playback_category),
                                stringResource(R.string.settings_now_playing),
                                stringResource(R.string.equalizer),
                            ),
                            open = open,
                        )
                    }
                }

                item(key = "group_storage") {
                    GroupedSection(
                        header = stringResource(R.string.action_download) + " & " + stringResource(R.string.storage),
                        modifier = Modifier.padding(bottom = SettingsGroupGap),
                    ) {
                        LinkRows(
                            links = listOf(SettingsLink(YumeIcons.folder, StorageRoute)),
                            titles = listOf(stringResource(R.string.storage)),
                            open = open,
                        )
                    }
                }

                item(key = "group_modules") {
                    val showStore = ModuleFeed.FeedUrl.isNotBlank()
                    val links = if (showStore) moduleRows else moduleRows.filterNot { it.route == ModuleBrowserRoute }
                    val titles = buildList {
                        add(stringResource(R.string.settings_modules_category))
                        if (showStore) add(stringResource(R.string.settings_module_store))
                        add(stringResource(R.string.app_manager))
                        add(stringResource(R.string.integrations))
                        add(stringResource(R.string.devices_title))
                    }
                    GroupedSection(
                        header = stringResource(R.string.security_section_modules),
                        modifier = Modifier.padding(bottom = SettingsGroupGap),
                    ) {
                        LinkRows(
                            links = links,
                            titles = titles,
                            open = open,
                            showLastSeparator = modulePages.isNotEmpty(),
                        )
                        // pages switched-on modules add to settings, each with the module's own icon
                        ModuleSettingsGroupedRows(rows = modulePages, open = open)
                    }
                }

                item(key = "group_advanced") {
                    GroupedSection(
                        header = stringResource(R.string.eq_advanced),
                        modifier = Modifier.padding(bottom = SettingsGroupGap),
                    ) {
                        LinkRows(
                            links = advancedRows,
                            titles = listOf(
                                stringResource(R.string.security_settings),
                                stringResource(R.string.proxy),
                                stringResource(R.string.experimental_settings_title),
                            ),
                            open = open,
                        )
                    }
                }

                item(key = "group_about") {
                    GroupedSection(
                        header = stringResource(R.string.about),
                        modifier = Modifier.padding(bottom = SettingsGroupGap),
                    ) {
                        GroupedRow(
                            title = stringResource(R.string.about_app),
                            value = versionLabel,
                            leadingIcon = YumeIcons.crescent,
                            showChevron = true,
                            onClick = { sheets.showAboutSheet(onOpenDevSpace = openDevSpace) },
                        )
                        GroupedRow(
                            title = stringResource(R.string.module_update_title),
                            leadingIcon = YumeIcons.downloadDone,
                            showChevron = true,
                            showSeparator = false,
                            onClick = { sheets.showUpdateSheet(updateState, onOpenDevSpace = openDevSpace) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkRows(
    links: List<SettingsLink>,
    titles: List<String>,
    open: (String) -> Unit,
    showLastSeparator: Boolean = false,
) {
    links.forEachIndexed { index, link ->
        GroupedRow(
            title = titles.getOrElse(index) { "" },
            leadingIcon = link.icon,
            showChevron = true,
            showSeparator = index != links.lastIndex || showLastSeparator,
            onClick = { open(link.route) },
        )
    }
}

@Composable
private fun PainterIconTile(painter: Painter) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(28.dp)
            .clip(crescentRadiusShape(8.dp))
            .background(CrescentTheme.colors.surface3),
    ) {
        Icon(
            painter = painter,
            contentDescription = null,
            tint = CrescentTheme.colors.labelPrimary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun PainterIconTile(resId: Int) {
    PainterIconTile(painter = painterResource(resId))
}

@Composable
private fun ProfileCardRow(
    imageUrl: String?,
    name: String,
    onClick: () -> Unit,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        SearchAvatar(
            imageUrl = imageUrl,
            onClick = onClick,
            size = 48.dp,
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = name,
                style = type.headline,
                color = colors.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.profile_label),
                style = type.footnote,
                color = colors.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = YumeIcons.chevronRight,
            contentDescription = null,
            tint = colors.labelTertiary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
internal fun CategoryBubble(
    title: String,
    iconRes: Int,
    onClick: () -> Unit,
    // lit while its page is open beside the list on a wide screen
    selected: Boolean = false,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(CategoryBubbleShape)
            .background(if (selected) SelectedBubbleColor else BubbleColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(IconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = CrescentTheme.colors.labelPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = CrescentTheme.type.headline,
                color = CrescentTheme.colors.labelPrimary,
            )
        }
    }
}

// while this phone steers a device, the settings here win there too, so a line up top says so
@Composable
private fun SteeringNote(link: com.mochyy.mochymusic.ui.screens.devices.DevicesLink) {
    val context = LocalContext.current
    val linkLive by PhoneLinkHost.instantiated.collectAsState()
    val linkActive = remember(context, linkLive) {
        linkLive || PhoneLinkHost.hasPairedDevices(context)
    }
    if (!linkActive) return
    val target by link.remote.target.collectAsState()
    val steered = target ?: return
    Text(
        stringResource(R.string.remote_settings_follow, steered.name),
        fontFamily = InterFontFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = Color.White.copy(alpha = 0.6f),
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 14.dp),
    )
}
