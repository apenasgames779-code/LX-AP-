package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.auth.GoogleAuthHelper
import com.example.auth.LinkedAccountsState
import com.example.auth.SteamAuthHelper
import com.example.data.model.MainTab
import com.example.data.model.SyncState
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalLocalizedContext
import com.example.i18n.createLocalizedContext
import com.example.i18n.i18nString
import com.example.support.LivePixConstants
import com.example.ui.components.AccountConnectionsSheet
import com.example.ui.components.CreateListDialog
import com.example.ui.components.LanguageSettingsSheet
import com.example.ui.components.ListPickerDialog
import com.example.ui.components.LivePulseDot
import com.example.ui.components.NewsDetailSheet
import com.example.ui.components.NotificationSettingsSheet
import com.example.ui.components.OfferDetailSheet
import com.example.ui.components.PrivacyPolicySheet
import com.example.ui.components.SafeAsyncImage
import com.example.ui.components.SupportAdminSheet
import com.example.ui.screens.FreeGamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.SupportThankYouDialog
import com.example.ui.screens.community.CommunityRoomScreen
import com.example.ui.screens.community.CommunityScreen
import com.example.ui.screens.community.CreateInviteSheet
import com.example.ui.screens.community.CreateRoomSheet
import com.example.ui.screens.community.SocialProfileSheet
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.GamerNewsTheme
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseRed
import com.example.ui.viewmodel.GamerNewsViewModel
import com.example.ui.viewmodel.ListPickerTarget
import com.example.util.DateUtils
import com.example.util.UrlUtils

class MainActivity : ComponentActivity() {

    private val viewModel: GamerNewsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check before ViewModel/Compose accesses Gemini AI Logic
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        handleIncomingIntent(intent)

        setContent {
            val resolvedLanguage by viewModel.resolvedLanguage.collectAsStateWithLifecycle()
            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, resolvedLanguage) {
                createLocalizedContext(baseContext, resolvedLanguage)
            }
            CompositionLocalProvider(
                LocalAppLanguage provides resolvedLanguage,
                LocalLocalizedContext provides localizedContext
            ) {
                GamerNewsTheme(language = resolvedLanguage) {
                    GamerNewsAppRoot(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val data = intent?.data
        if (SteamAuthHelper.isSteamOpenIdCallback(data) && data != null) {
            viewModel.handleSteamOpenIdCallback(data)
            // Clear consumed callback URI so screen rotation does not replay it
            intent.data = null
        } else {
            viewModel.openTabByRoute(intent?.getStringExtra("target_tab"))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamerNewsAppRoot(viewModel: GamerNewsViewModel) {
    val baseContext = LocalContext.current
    val localizedContext = LocalLocalizedContext.current
    val appLanguage = LocalAppLanguage.current
    val app = baseContext.applicationContext as GamerNewsApplication
    val snackbarHostState = remember { SnackbarHostState() }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedFreeFilter by viewModel.selectedFreeFilter.collectAsStateWithLifecycle()
    val savedSubTab by viewModel.savedSubTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val prefs by viewModel.notificationPreferences.collectAsStateWithLifecycle()
    val languagePrefs by viewModel.languagePreferences.collectAsStateWithLifecycle()
    val translationsMap by viewModel.translationsForActiveLanguage.collectAsStateWithLifecycle()

    val allNews by viewModel.allNews.collectAsStateWithLifecycle()
    val releaseNews by viewModel.releaseNews.collectAsStateWithLifecycle()
    val updateNews by viewModel.updateNews.collectAsStateWithLifecycle()
    val filteredNews by viewModel.filteredNews.collectAsStateWithLifecycle()
    val allOffers by viewModel.allOffers.collectAsStateWithLifecycle()
    val popularGames by viewModel.popularGames.collectAsStateWithLifecycle()
    val filteredOffers by viewModel.filteredOffers.collectAsStateWithLifecycle()
    val recommendedOffers by viewModel.recommendedOffers.collectAsStateWithLifecycle()
    val searchResultsNews by viewModel.searchResultsNews.collectAsStateWithLifecycle()
    val searchResultsOffers by viewModel.searchResultsOffers.collectAsStateWithLifecycle()

    val favoriteNewsIds by viewModel.favoriteNewsIds.collectAsStateWithLifecycle()
    val favoriteGameIds by viewModel.favoriteGameIds.collectAsStateWithLifecycle()
    val favoriteNews by viewModel.favoriteNews.collectAsStateWithLifecycle()
    val favoriteGames by viewModel.favoriteGames.collectAsStateWithLifecycle()
    val customLists by viewModel.customLists.collectAsStateWithLifecycle()
    val allListItems by viewModel.allListItems.collectAsStateWithLifecycle()
    val selectedCustomListId by viewModel.selectedCustomListId.collectAsStateWithLifecycle()

    val selectedNews by viewModel.selectedNews.collectAsStateWithLifecycle()
    val selectedOffer by viewModel.selectedOffer.collectAsStateWithLifecycle()
    val detailTranslationState by viewModel.detailTranslationState.collectAsStateWithLifecycle()
    val showTranslatedInDetail by viewModel.showTranslatedInDetail.collectAsStateWithLifecycle()
    val listPickerTarget by viewModel.listPickerTarget.collectAsStateWithLifecycle()
    val showCreateListDialog by viewModel.showCreateListDialog.collectAsStateWithLifecycle()
    val showNotificationSheet by viewModel.showNotificationSheet.collectAsStateWithLifecycle()
    val showLanguageSheet by viewModel.showLanguageSheet.collectAsStateWithLifecycle()
    val linkedAccountsState by viewModel.linkedAccountsState.collectAsStateWithLifecycle()
    val showAccountSheet by viewModel.showAccountSheet.collectAsStateWithLifecycle()
    val showPrivacySheet by viewModel.showPrivacySheet.collectAsStateWithLifecycle()
    val isGoogleBusy by viewModel.isGoogleBusy.collectAsStateWithLifecycle()
    val isSteamBusy by viewModel.isSteamBusy.collectAsStateWithLifecycle()
    val isGoogleConfigured = remember(baseContext) { GoogleAuthHelper.isConfigured(baseContext) }

    val supportConfigState by viewModel.supportConfigState.collectAsStateWithLifecycle()
    val backendCapabilities by viewModel.backendCapabilities.collectAsStateWithLifecycle()
    val activePixCharge by viewModel.activePixCharge.collectAsStateWithLifecycle()
    val confirmedHistory by viewModel.confirmedHistory.collectAsStateWithLifecycle()
    val isSupportBusy by viewModel.isSupportBusy.collectAsStateWithLifecycle()
    val showSupportScreen by viewModel.showSupportScreen.collectAsStateWithLifecycle()
    val showSupportAdminSheet by viewModel.showSupportAdminSheet.collectAsStateWithLifecycle()
    val isSupportAdminUnlocked by viewModel.isSupportAdminUnlocked.collectAsStateWithLifecycle()
    val supportAdminError by viewModel.supportAdminError.collectAsStateWithLifecycle()
    val showSupportThankYouDialog by viewModel.showSupportThankYouDialog.collectAsStateWithLifecycle()

    val communityLocalState by viewModel.communityLocalState.collectAsStateWithLifecycle()
    val selectedCommunityRoom by viewModel.selectedCommunityRoom.collectAsStateWithLifecycle()
    val showInviteSheet by viewModel.showInviteSheet.collectAsStateWithLifecycle()
    val showCreateRoomSheet by viewModel.showCreateRoomSheet.collectAsStateWithLifecycle()
    val showSocialProfileSheet by viewModel.showSocialProfileSheet.collectAsStateWithLifecycle()
    val showSearchScreen by viewModel.showSearchScreen.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler closes active overlays first, otherwise returns secondary tabs to Home
    if (showSupportScreen) {
        BackHandler { viewModel.closeSupportScreen() }
    } else if (showSearchScreen) {
        BackHandler { viewModel.closeSearchScreen() }
    } else if (selectedCommunityRoom != null) {
        BackHandler { viewModel.closeCommunityRoom() }
    } else if (currentTab != MainTab.HOME && selectedCustomListId == null) {
        BackHandler { viewModel.selectTab(MainTab.HOME) }
    }

    val openSafeUrl: (String) -> Unit = { rawUrl ->
        val ok = UrlUtils.openOfficialUrl(baseContext, rawUrl)
        if (!ok) {
            viewModel.showMessage(localizedContext.getString(R.string.error_open_link))
        }
    }

    val copySupportPayload: (String) -> Unit = { payload ->
        val clipboard = baseContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val isUrl = payload.startsWith("https://")
        clipboard?.setPrimaryClip(ClipData.newPlainText(if (isUrl) "LivePix" else "PIX", payload))
        viewModel.showMessage(
            localizedContext.getString(
                if (isUrl) R.string.support_link_copied else R.string.toast_support_pix_copied
            )
        )
    }

    val shareSupportLink: () -> Unit = {
        UrlUtils.shareLink(
            localizedContext,
            localizedContext.getString(R.string.support_screen_title),
            LivePixConstants.OFFICIAL_SUPPORT_URL
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isWideScreen && !showSupportScreen && !showSearchScreen && selectedCommunityRoom == null) {
                    GamerBottomBar(
                        currentTab = currentTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            if (showSupportScreen) {
                SupportScreen(
                    config = supportConfigState,
                    capabilities = backendCapabilities,
                    activePixCharge = activePixCharge,
                    confirmedHistory = confirmedHistory,
                    isSupportBusy = isSupportBusy,
                    onBack = viewModel::closeSupportScreen,
                    onSupportNow = { viewModel.launchLivePixSupport(baseContext) },
                    onSelectPlanSupport = { plan -> viewModel.selectPlanSupport(baseContext, plan) },
                    onCopyPayload = copySupportPayload,
                    onShareOfficialLink = shareSupportLink,
                    onCheckChargeStatus = viewModel::checkActiveChargeStatus,
                    onRefreshHistory = viewModel::refreshSupportBackend,
                    onCancelRecurring = viewModel::cancelRecurringSubscription,
                    onOpenAdmin = viewModel::openSupportAdminSheet,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else if (showSearchScreen) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(ObsidianBg)
                ) {
                    Surface(color = ObsidianSurface, tonalElevation = 2.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = viewModel::closeSearchScreen,
                                modifier = Modifier.testTag("search_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = i18nString(R.string.action_back),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Text(
                                text = i18nString(R.string.nav_search),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    SearchScreen(
                        query = searchQuery,
                        newsResults = searchResultsNews,
                        offerResults = searchResultsOffers,
                        favoriteNewsIds = favoriteNewsIds,
                        favoriteGameIds = favoriteGameIds,
                        translationsMap = translationsMap,
                        onQueryChange = viewModel::updateSearchQuery,
                        onNewsClick = viewModel::openNewsDetail,
                        onToggleSaveNews = viewModel::toggleFavoriteNews,
                        onOfferClick = viewModel::openOfferDetail,
                        onToggleFavoriteGame = viewModel::toggleFavoriteGame,
                        onOpenOfficial = openSafeUrl,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
                }
            } else if (selectedCommunityRoom != null) {
                val room = selectedCommunityRoom!!
                CommunityRoomScreen(
                    room = room,
                    isFavorite = room.id in communityLocalState.favoriteRoomIds,
                    isMuted = room.id in communityLocalState.mutedRoomIds,
                    onBack = viewModel::closeCommunityRoom,
                    onToggleFavorite = { viewModel.toggleFavoriteCommunityRoom(room.id) },
                    onToggleMuted = { viewModel.toggleMutedCommunityRoom(room.id) },
                    onBackendRequiredNotice = viewModel::notifyCommunityBackendRequired,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWideScreen) {
                        GamerNavRail(
                            currentTab = currentTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        GamerTopBar(
                            currentTab = currentTab,
                            syncState = syncState,
                            activeLanguage = appLanguage,
                            accountsState = linkedAccountsState,
                            lastUpdatedMillis = prefs.lastSyncTimestamp,
                            onOpenSearch = viewModel::openSearchScreen,
                            onRefresh = { viewModel.refresh(force = true) },
                            onOpenLanguage = viewModel::openLanguageSheet,
                            onOpenAccounts = viewModel::openAccountSheet,
                            onOpenNotifications = viewModel::openNotificationSheet
                        )

                        PullToRefreshBox(
                            isRefreshing = syncState is SyncState.Refreshing,
                            onRefresh = { viewModel.refresh(force = true) },
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) {
                            Crossfade(
                                targetState = currentTab,
                                animationSpec = tween(220),
                                label = "tabTransition"
                            ) { tab ->
                                when (tab) {
                                    MainTab.HOME -> HomeScreen(
                                        allNews = allNews,
                                        releaseNews = releaseNews,
                                        updateNews = updateNews,
                                        allOffers = allOffers,
                                        popularGames = popularGames,
                                        recommendedOffers = recommendedOffers,
                                        favoriteNewsIds = favoriteNewsIds,
                                        translationsMap = translationsMap,
                                        syncState = syncState,
                                        onRetryRefresh = { viewModel.refresh(force = true) },
                                        onNewsClick = viewModel::openNewsDetail,
                                        onToggleSaveNews = viewModel::toggleFavoriteNews,
                                        onOfferClick = viewModel::openOfferDetail,
                                        onOpenNewsCategory = viewModel::navigateToCategory,
                                        onOpenFreeFilter = viewModel::navigateToFreeFilter,
                                        onOpenSupport = viewModel::openSupportScreen
                                    )
                                MainTab.NEWS -> NewsScreen(
                                    selectedCategory = selectedCategory,
                                    articles = filteredNews,
                                    favoriteNewsIds = favoriteNewsIds,
                                    translationsMap = translationsMap,
                                    syncState = syncState,
                                    onSelectCategory = viewModel::selectCategory,
                                    onRetryRefresh = { viewModel.refresh(force = true) },
                                    onNewsClick = viewModel::openNewsDetail,
                                    onToggleSaveNews = viewModel::toggleFavoriteNews
                                )
                                MainTab.FREE -> FreeGamesScreen(
                                    selectedFilter = selectedFreeFilter,
                                    allOffers = allOffers,
                                    filteredOffers = filteredOffers,
                                    favoriteGameIds = favoriteGameIds,
                                    translationsMap = translationsMap,
                                    syncState = syncState,
                                    onSelectFilter = viewModel::selectFreeFilter,
                                    onRetryRefresh = { viewModel.refresh(force = true) },
                                    onOfferClick = viewModel::openOfferDetail,
                                    onToggleFavoriteGame = viewModel::toggleFavoriteGame,
                                    onOpenOfficial = openSafeUrl
                                )
                                MainTab.COMMUNITY -> CommunityScreen(
                                    localState = communityLocalState,
                                    accountsState = linkedAccountsState,
                                    onOpenRoom = viewModel::openCommunityRoom,
                                    onToggleFavoriteRoom = viewModel::toggleFavoriteCommunityRoom,
                                    onToggleMutedRoom = viewModel::toggleMutedCommunityRoom,
                                    onOpenInviteSheet = viewModel::openInviteSheet,
                                    onOpenCreateRoomSheet = viewModel::openCreateRoomSheet,
                                    onOpenProfileSheet = viewModel::openSocialProfileSheet,
                                    onDeleteInviteDraft = viewModel::deleteInviteDraft,
                                    onDeleteRoomDraft = viewModel::deleteRoomDraft
                                )
                                MainTab.SAVED -> SavedScreen(
                                    subTab = savedSubTab,
                                    favoriteNews = favoriteNews,
                                    favoriteGames = favoriteGames,
                                    favoriteNewsIds = favoriteNewsIds,
                                    favoriteGameIds = favoriteGameIds,
                                    translationsMap = translationsMap,
                                    customLists = customLists,
                                    allListItems = allListItems,
                                    allNews = allNews,
                                    allOffers = allOffers,
                                    selectedListId = selectedCustomListId,
                                    onSelectSubTab = viewModel::selectSavedSubTab,
                                    onOpenList = viewModel::openCustomList,
                                    onCloseList = viewModel::closeCustomList,
                                    onCreateListClick = viewModel::openCreateListDialog,
                                    onDeleteList = viewModel::deleteList,
                                    onRemoveItemFromList = viewModel::toggleItemInList,
                                    onNewsClick = viewModel::openNewsDetail,
                                    onToggleSaveNews = viewModel::toggleFavoriteNews,
                                    onOfferClick = viewModel::openOfferDetail,
                                    onToggleFavoriteGame = viewModel::toggleFavoriteGame,
                                    onOpenOfficial = openSafeUrl
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }

    // Modal Bottom Sheets & Dialogs
    selectedNews?.let { article ->
        NewsDetailSheet(
            article = article,
            isSaved = article.id in favoriteNewsIds,
            translationState = detailTranslationState,
            showTranslated = showTranslatedInDetail,
            onTranslate = viewModel::translateSelectedNews,
            onToggleShowTranslated = viewModel::toggleShowTranslated,
            onDismiss = viewModel::closeNewsDetail,
            onToggleSave = { viewModel.toggleFavoriteNews(article.id) },
            onAddToList = {
                val title = translationsMap["NEWS:${article.id}"]?.translatedTitle ?: article.title
                viewModel.openListPicker(ListPickerTarget(article.id, "NEWS", title))
            },
            onOpenOriginal = { openSafeUrl(article.articleUrl) },
            onShare = { displayTitle -> UrlUtils.shareLink(localizedContext, displayTitle, article.articleUrl) }
        )
    }

    selectedOffer?.let { offer ->
        OfferDetailSheet(
            offer = offer,
            isFavorite = offer.id in favoriteGameIds,
            translationState = detailTranslationState,
            showTranslated = showTranslatedInDetail,
            onTranslate = viewModel::translateSelectedOffer,
            onToggleShowTranslated = viewModel::toggleShowTranslated,
            onDismiss = viewModel::closeOfferDetail,
            onToggleFavorite = { viewModel.toggleFavoriteGame(offer.id) },
            onAddToList = {
                val title = translationsMap["GAME:${offer.id}"]?.translatedTitle ?: offer.title
                viewModel.openListPicker(ListPickerTarget(offer.id, "GAME", title))
            },
            onOpenOfficial = { openSafeUrl(offer.officialUrl) },
            onShare = { displayTitle -> UrlUtils.shareLink(localizedContext, displayTitle, offer.officialUrl) }
        )
    }

    listPickerTarget?.let { target ->
        ListPickerDialog(
            target = target,
            lists = customLists,
            allListItems = allListItems,
            onToggleItemInList = { listId ->
                viewModel.toggleItemInList(listId, target.itemId, target.itemType)
            },
            onCreateNewList = viewModel::openCreateListDialog,
            onDismiss = viewModel::closeListPicker
        )
    }

    if (showCreateListDialog) {
        CreateListDialog(
            onCreate = viewModel::createList,
            onDismiss = viewModel::closeCreateListDialog
        )
    }

    if (showNotificationSheet) {
        NotificationSettingsSheet(
            prefs = prefs,
            languagePrefs = languagePrefs,
            accountsState = linkedAccountsState,
            hasPermission = app.notificationHelper.hasNotificationPermission(),
            onToggleNewNews = viewModel::updateNotifyNewNews,
            onToggleFreeGames = viewModel::updateNotifyFreeGames,
            onToggleExpiringOffers = viewModel::updateNotifyExpiringOffers,
            onToggleImportantUpdates = viewModel::updateNotifyImportantUpdates,
            onToggleWishlistDeals = viewModel::updateNotifyWishlistDeals,
            onSelectInterval = viewModel::updateSyncInterval,
            onTogglePlatform = viewModel::togglePreferredPlatform,
            onOpenLanguage = {
                viewModel.closeNotificationSheet()
                viewModel.openLanguageSheet()
            },
            onOpenAccounts = {
                viewModel.closeNotificationSheet()
                viewModel.openAccountSheet()
            },
            onOpenSupport = {
                viewModel.closeNotificationSheet()
                viewModel.openSupportScreen()
            },
            onTriggerTest = viewModel::triggerTestNotification,
            onDismiss = viewModel::closeNotificationSheet
        )
    }

    if (showLanguageSheet) {
        LanguageSettingsSheet(
            currentPrefs = languagePrefs,
            onConfirm = viewModel::applyLanguageSettings,
            onDismiss = viewModel::closeLanguageSheet
        )
    }

    if (showAccountSheet) {
        AccountConnectionsSheet(
            accountsState = linkedAccountsState,
            isGoogleConfigured = isGoogleConfigured,
            isGoogleBusy = isGoogleBusy,
            isSteamBusy = isSteamBusy,
            onAcceptConsent = viewModel::acceptPrivacyConsent,
            onOpenPrivacyPolicy = viewModel::openPrivacySheet,
            onConnectGoogle = { viewModel.connectGoogle(baseContext) },
            onDisconnectGoogle = { viewModel.disconnectGoogle(baseContext) },
            onLaunchSteamOpenId = { viewModel.launchSteamOpenId(baseContext) },
            onLookupSteamPublic = viewModel::lookupPublicSteam,
            onDisconnectSteam = viewModel::disconnectSteam,
            onOpenSteamProfile = openSafeUrl,
            onRevokeAll = { viewModel.revokeAllAccounts(baseContext) },
            onDismiss = viewModel::closeAccountSheet
        )
    }

    if (showPrivacySheet) {
        PrivacyPolicySheet(
            consentAccepted = linkedAccountsState.consent.accepted,
            onAcceptConsent = viewModel::acceptPrivacyConsent,
            onDismiss = viewModel::closePrivacySheet
        )
    }

    if (showSupportAdminSheet) {
        SupportAdminSheet(
            config = supportConfigState,
            capabilities = backendCapabilities,
            confirmedHistory = confirmedHistory,
            isSyncingPayments = isSupportBusy,
            isUnlocked = isSupportAdminUnlocked,
            authError = supportAdminError,
            onSetupPasscode = viewModel::setupSupportAdminPasscode,
            onUnlock = viewModel::unlockSupportAdmin,
            onLock = viewModel::lockSupportAdmin,
            onSavePlan = viewModel::saveSupportPlan,
            onTogglePlanActive = viewModel::toggleSupportPlanActive,
            onDeletePlan = viewModel::deleteSupportPlan,
            onRefreshPayments = viewModel::refreshSupportBackend,
            onSaveThankYou = viewModel::saveSupportThankYou,
            onAddSupporter = viewModel::addAuthorizedSupporter,
            onRemoveSupporter = viewModel::removeAuthorizedSupporter,
            onResetDefaults = viewModel::resetSupportDefaults,
            onDismiss = viewModel::closeSupportAdminSheet
        )
    }

    if (showSupportThankYouDialog) {
        SupportThankYouDialog(
            customMessage = supportConfigState.customThankYouMessage,
            onDismiss = viewModel::dismissSupportThankYou
        )
    }

    if (showInviteSheet) {
        CreateInviteSheet(
            defaultCountryCode = communityLocalState.profile.countryCode,
            defaultLanguageCode = appLanguage.code,
            onSaveDraft = viewModel::saveInviteDraft,
            onDismiss = viewModel::closeInviteSheet
        )
    }

    if (showCreateRoomSheet) {
        CreateRoomSheet(
            defaultCountryCode = communityLocalState.profile.countryCode,
            defaultLanguageCode = appLanguage.code,
            onSaveDraft = viewModel::saveRoomDraft,
            onDismiss = viewModel::closeCreateRoomSheet
        )
    }

    if (showSocialProfileSheet) {
        SocialProfileSheet(
            profile = communityLocalState.profile,
            accountsState = linkedAccountsState,
            onSaveProfile = viewModel::saveCommunityProfile,
            onOpenAccounts = {
                viewModel.closeSocialProfileSheet()
                viewModel.openAccountSheet()
            },
            onDismiss = viewModel::closeSocialProfileSheet
        )
    }
}

@Composable
private fun GamerTopBar(
    currentTab: MainTab,
    syncState: SyncState,
    activeLanguage: AppLanguage,
    accountsState: LinkedAccountsState,
    lastUpdatedMillis: Long,
    onOpenSearch: () -> Unit,
    onRefresh: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val ctx = LocalLocalizedContext.current
    val brandGradient = Brush.horizontalGradient(listOf(NeonPurple, CyberBlue, PulseRed))
    Surface(
        color = ObsidianSurface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LivePulseDot(color = if (syncState is SyncState.Refreshing) CyberBlue else PulseRed)
                    Text(
                        text = if (currentTab == MainTab.HOME) {
                            i18nString(R.string.brand_header)
                        } else {
                            i18nString(currentTab.labelRes).uppercase()
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            brush = if (currentTab == MainTab.HOME) brandGradient else null,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (currentTab == MainTab.HOME) Color.Unspecified else MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (syncState is SyncState.Refreshing) {
                        i18nString(R.string.updating_now)
                    } else {
                        i18nString(
                            R.string.last_updated_prefix,
                            DateUtils.formatLastUpdated(ctx, activeLanguage, lastUpdatedMillis)
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("topbar_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = i18nString(R.string.nav_search),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onOpenLanguage,
                    modifier = Modifier.testTag("topbar_language_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = i18nString(R.string.action_language),
                            tint = CyberBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = activeLanguage.flagEmoji,
                            fontSize = 9.sp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(ObsidianSurface)
                        )
                    }
                }
                IconButton(
                    onClick = onOpenAccounts,
                    modifier = Modifier.testTag("topbar_accounts_button")
                ) {
                    val avatarUrl = accountsState.googleAccount?.photoUrl ?: accountsState.steamAccount?.avatarUrl
                    val anyConnected = accountsState.googleAccount != null || accountsState.steamAccount != null
                    Box(contentAlignment = Alignment.Center) {
                        if (avatarUrl != null) {
                            SafeAsyncImage(
                                url = avatarUrl,
                                contentDescription = i18nString(R.string.action_accounts),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, EmeraldFree, CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = i18nString(R.string.action_accounts),
                                tint = if (anyConnected) EmeraldFree else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        if (anyConnected) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldFree)
                                    .align(Alignment.BottomEnd)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("topbar_refresh_button")
                ) {
                    if (syncState is SyncState.Refreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = CyberBlue
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = i18nString(R.string.action_refresh),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("topbar_notifications_button")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = i18nString(R.string.action_notifications),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(NeonPurple)
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GamerBottomBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = ObsidianSurface,
        tonalElevation = 4.dp
    ) {
        MainTab.entries.forEach { tab ->
            val selected = currentTab == tab
            val label = i18nString(tab.labelRes)
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) selectedTabIcon(tab) else unselectedTabIcon(tab),
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NeonPurple,
                    selectedTextColor = NeonPurple,
                    indicatorColor = ObsidianElevated,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_${tab.route}")
            )
        }
    }
}

@Composable
private fun GamerNavRail(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = ObsidianSurface,
        modifier = Modifier
            .fillMaxHeight()
            .width(80.dp)
            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
    ) {
        Spacer(modifier = Modifier.weight(1f))
        MainTab.entries.forEach { tab ->
            val selected = currentTab == tab
            val label = i18nString(tab.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) selectedTabIcon(tab) else unselectedTabIcon(tab),
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = NeonPurple,
                    selectedTextColor = NeonPurple,
                    indicatorColor = ObsidianElevated,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("rail_${tab.route}")
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

private fun selectedTabIcon(tab: MainTab) = when (tab) {
    MainTab.HOME -> Icons.Rounded.Home
    MainTab.NEWS -> Icons.Rounded.Newspaper
    MainTab.FREE -> Icons.Rounded.CardGiftcard
    MainTab.COMMUNITY -> Icons.Rounded.Groups
    MainTab.SAVED -> Icons.Rounded.Bookmark
}

private fun unselectedTabIcon(tab: MainTab) = when (tab) {
    MainTab.HOME -> Icons.Outlined.Home
    MainTab.NEWS -> Icons.Outlined.Newspaper
    MainTab.FREE -> Icons.Outlined.CardGiftcard
    MainTab.COMMUNITY -> Icons.Outlined.Groups
    MainTab.SAVED -> Icons.Outlined.BookmarkBorder
}
