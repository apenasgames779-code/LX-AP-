package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.GamerNewsApplication
import com.example.R
import com.example.auth.GoogleAuthHelper
import com.example.auth.GoogleSignInResult
import com.example.auth.LinkedAccountsState
import com.example.auth.SteamAuthHelper
import com.example.community.CommunityLocalState
import com.example.community.LocalInviteDraft
import com.example.community.LocalRoomDraft
import com.example.community.LocalSocialProfile
import com.example.community.RoomDirectoryEntry
import com.example.data.local.CustomListEntity
import com.example.data.local.CustomListItemEntity
import com.example.data.local.GameOfferEntity
import com.example.data.local.LanguagePreferences
import com.example.data.local.NewsEntity
import com.example.data.local.TranslatedContentEntity
import com.example.data.model.FreeGameFilter
import com.example.data.model.MainTab
import com.example.data.model.NewsCategory
import com.example.data.model.NotificationPreferences
import com.example.data.model.OfferType
import com.example.data.model.SavedSubTab
import com.example.data.model.SyncState
import com.example.data.remote.StoreResolver
import com.example.i18n.AppLanguage
import com.example.i18n.applySystemAppLocale
import com.example.i18n.createLocalizedContext
import com.example.notifications.SyncJobService
import com.example.support.ActivePixCharge
import com.example.support.BackendCapabilities
import com.example.support.ConfirmedContribution
import com.example.support.LivePixConstants
import com.example.support.PaymentStatus
import com.example.support.SupportConfigState
import com.example.support.SupportPlanConfig
import com.example.support.SupporterTier
import com.example.util.UrlUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ListPickerTarget(
    val itemId: String,
    val itemType: String, // "NEWS" or "GAME"
    val title: String
)

sealed interface ItemTranslationState {
    data object Idle : ItemTranslationState
    data object Loading : ItemTranslationState
    data class Ready(val entity: TranslatedContentEntity) : ItemTranslationState
    data class Error(val message: String) : ItemTranslationState
}

class GamerNewsViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as GamerNewsApplication
    private val repository = app.repository
    private val notificationHelper = app.notificationHelper
    private val accountStore = app.accountStore
    private val supportStore = app.supportStore
    private val communityStore = app.communityStore
    private val livePixClient = app.livePixBackendClient

    // Community local preferences & unpublished drafts (honest offline-backend mode)
    val communityLocalState: StateFlow<CommunityLocalState> = communityStore.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CommunityLocalState())

    private val _selectedCommunityRoom = MutableStateFlow<RoomDirectoryEntry?>(null)
    val selectedCommunityRoom: StateFlow<RoomDirectoryEntry?> = _selectedCommunityRoom.asStateFlow()

    private val _showInviteSheet = MutableStateFlow(false)
    val showInviteSheet: StateFlow<Boolean> = _showInviteSheet.asStateFlow()

    private val _showCreateRoomSheet = MutableStateFlow(false)
    val showCreateRoomSheet: StateFlow<Boolean> = _showCreateRoomSheet.asStateFlow()

    private val _showSocialProfileSheet = MutableStateFlow(false)
    val showSocialProfileSheet: StateFlow<Boolean> = _showSocialProfileSheet.asStateFlow()

    private val _showSearchScreen = MutableStateFlow(false)
    val showSearchScreen: StateFlow<Boolean> = _showSearchScreen.asStateFlow()

    // LivePix Support state (plans, thank-you message, authorized-only supporters wall)
    val supportConfigState: StateFlow<SupportConfigState> = supportStore.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SupportConfigState())

    private val _backendCapabilities = MutableStateFlow(BackendCapabilities(configured = livePixClient.isConfigured))
    val backendCapabilities: StateFlow<BackendCapabilities> = _backendCapabilities.asStateFlow()

    private val _activePixCharge = MutableStateFlow<ActivePixCharge?>(null)
    val activePixCharge: StateFlow<ActivePixCharge?> = _activePixCharge.asStateFlow()

    private val _confirmedHistory = MutableStateFlow<List<ConfirmedContribution>>(emptyList())
    val confirmedHistory: StateFlow<List<ConfirmedContribution>> = _confirmedHistory.asStateFlow()

    private val _isSupportBusy = MutableStateFlow(false)
    val isSupportBusy: StateFlow<Boolean> = _isSupportBusy.asStateFlow()

    private val _showSupportScreen = MutableStateFlow(false)
    val showSupportScreen: StateFlow<Boolean> = _showSupportScreen.asStateFlow()

    private val _showSupportAdminSheet = MutableStateFlow(false)
    val showSupportAdminSheet: StateFlow<Boolean> = _showSupportAdminSheet.asStateFlow()

    private val _isSupportAdminUnlocked = MutableStateFlow(false)
    val isSupportAdminUnlocked: StateFlow<Boolean> = _isSupportAdminUnlocked.asStateFlow()

    private val _supportAdminError = MutableStateFlow<String?>(null)
    val supportAdminError: StateFlow<String?> = _supportAdminError.asStateFlow()

    private val _showSupportThankYouDialog = MutableStateFlow(false)
    val showSupportThankYouDialog: StateFlow<Boolean> = _showSupportThankYouDialog.asStateFlow()

    // Tracks external launch to the official LivePix page ONLY to display an unconfirmed thank-you note on return.
    private var pendingLivePixReturn: Boolean = false

    // Linked external accounts & privacy consent
    val linkedAccountsState: StateFlow<LinkedAccountsState> = accountStore.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LinkedAccountsState())

    private val _showAccountSheet = MutableStateFlow(false)
    val showAccountSheet: StateFlow<Boolean> = _showAccountSheet.asStateFlow()

    private val _showPrivacySheet = MutableStateFlow(false)
    val showPrivacySheet: StateFlow<Boolean> = _showPrivacySheet.asStateFlow()

    private val _isGoogleBusy = MutableStateFlow(false)
    val isGoogleBusy: StateFlow<Boolean> = _isGoogleBusy.asStateFlow()

    private val _isSteamBusy = MutableStateFlow(false)
    val isSteamBusy: StateFlow<Boolean> = _isSteamBusy.asStateFlow()

    // Language state
    val languagePreferences: StateFlow<LanguagePreferences> = repository.languagePreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LanguagePreferences(languageSetting = "pt-BR"))

    val resolvedLanguage: StateFlow<AppLanguage> = languagePreferences
        .map { it.resolvedLanguage }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.PT_BR)

    @OptIn(ExperimentalCoroutinesApi::class)
    val translationsForActiveLanguage: StateFlow<Map<String, TranslatedContentEntity>> = resolvedLanguage
        .flatMapLatest { lang ->
            repository.observeTranslations(lang.code).map { list ->
                list.associateBy { "${it.itemType}:${it.itemId}" }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _detailTranslationState = MutableStateFlow<ItemTranslationState>(ItemTranslationState.Idle)
    val detailTranslationState: StateFlow<ItemTranslationState> = _detailTranslationState.asStateFlow()

    private val _showTranslatedInDetail = MutableStateFlow(false)
    val showTranslatedInDetail: StateFlow<Boolean> = _showTranslatedInDetail.asStateFlow()

    // Navigation & UI state
    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow(NewsCategory.ALL)
    val selectedCategory: StateFlow<NewsCategory> = _selectedCategory.asStateFlow()

    private val _selectedFreeFilter = MutableStateFlow(FreeGameFilter.ALL)
    val selectedFreeFilter: StateFlow<FreeGameFilter> = _selectedFreeFilter.asStateFlow()

    private val _savedSubTab = MutableStateFlow(SavedSubTab.NEWS)
    val savedSubTab: StateFlow<SavedSubTab> = _savedSubTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    // Modal sheets & dialogs
    private val _selectedNews = MutableStateFlow<NewsEntity?>(null)
    val selectedNews: StateFlow<NewsEntity?> = _selectedNews.asStateFlow()

    private val _selectedOffer = MutableStateFlow<GameOfferEntity?>(null)
    val selectedOffer: StateFlow<GameOfferEntity?> = _selectedOffer.asStateFlow()

    private val _listPickerTarget = MutableStateFlow<ListPickerTarget?>(null)
    val listPickerTarget: StateFlow<ListPickerTarget?> = _listPickerTarget.asStateFlow()

    private val _showCreateListDialog = MutableStateFlow(false)
    val showCreateListDialog: StateFlow<Boolean> = _showCreateListDialog.asStateFlow()

    private val _showNotificationSheet = MutableStateFlow(false)
    val showNotificationSheet: StateFlow<Boolean> = _showNotificationSheet.asStateFlow()

    private val _showLanguageSheet = MutableStateFlow(false)
    val showLanguageSheet: StateFlow<Boolean> = _showLanguageSheet.asStateFlow()

    private val _selectedCustomListId = MutableStateFlow<Long?>(null)
    val selectedCustomListId: StateFlow<Long?> = _selectedCustomListId.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Data streams from Room
    val allNews: StateFlow<List<NewsEntity>> = repository.allNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val releaseNews: StateFlow<List<NewsEntity>> = repository.releaseNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val updateNews: StateFlow<List<NewsEntity>> = repository.updateNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredNews: StateFlow<List<NewsEntity>> = combine(allNews, _selectedCategory) { list, category ->
        if (category == NewsCategory.ALL) list else list.filter { it.category == category.key }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOffers: StateFlow<List<GameOfferEntity>> = repository.allOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val popularGames: StateFlow<List<GameOfferEntity>> = repository.popularGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredOffers: StateFlow<List<GameOfferEntity>> = combine(allOffers, _selectedFreeFilter) { list, filter ->
        val now = System.currentTimeMillis()
        val live = list.filter { it.endDateMillis == 0L || it.endDateMillis > now }
        when (filter) {
            FreeGameFilter.ALL -> live
            FreeGameFilter.LIMITED -> live.filter { it.offerType == OfferType.LIMITED_TIME.key }
            FreeGameFilter.PERMANENT -> live.filter { it.offerType == OfferType.PERMANENT_FREE.key }
            FreeGameFilter.CLAIMABLE -> live.filter { StoreResolver.isClaimableGiveaway(it) }
            FreeGameFilter.FREE_WEEKEND -> live.filter { StoreResolver.isFreeWeekendOffer(it) }
            FreeGameFilter.PC -> live.filter { it.platformCategory.contains("PC") }
            FreeGameFilter.ANDROID -> live.filter { it.platformCategory.contains("ANDROID") }
            FreeGameFilter.PLAYSTATION -> live.filter {
                val p = it.platforms.lowercase()
                p.contains("playstation") || p.contains("ps4") || p.contains("ps5")
            }
            FreeGameFilter.XBOX -> live.filter { it.platforms.lowercase().contains("xbox") }
            FreeGameFilter.NINTENDO -> live.filter {
                val p = it.platforms.lowercase()
                p.contains("nintendo") || p.contains("switch")
            }
            FreeGameFilter.DEALS -> live.filter { it.offerType == OfferType.DEAL.key }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResultsNews: StateFlow<List<NewsEntity>> = combine(allNews, _searchQuery, translationsForActiveLanguage) { list, q, trans ->
        val trimmed = q.trim().lowercase()
        if (trimmed.isBlank()) emptyList()
        else list.filter {
            val t = trans["NEWS:${it.id}"]
            it.title.lowercase().contains(trimmed) ||
                it.description.lowercase().contains(trimmed) ||
                it.sourceName.lowercase().contains(trimmed) ||
                it.platformTags.lowercase().contains(trimmed) ||
                it.category.lowercase().contains(trimmed) ||
                (t?.translatedTitle?.lowercase()?.contains(trimmed) == true) ||
                (t?.translatedDescription?.lowercase()?.contains(trimmed) == true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResultsOffers: StateFlow<List<GameOfferEntity>> = combine(allOffers, _searchQuery, translationsForActiveLanguage) { list, q, trans ->
        val trimmed = q.trim().lowercase()
        if (trimmed.isBlank()) emptyList()
        else list.filter {
            val t = trans["GAME:${it.id}"]
            val typeKeywords = when (it.offerType) {
                OfferType.LIMITED_TIME.key -> "limited temporary temporario resgate giveaway free gratis"
                OfferType.PERMANENT_FREE.key -> "permanent permanente free to play f2p gratis"
                else -> "deal sale promo promocao oferta discount"
            }
            it.title.lowercase().contains(trimmed) ||
                it.description.lowercase().contains(trimmed) ||
                it.developer.lowercase().contains(trimmed) ||
                it.publisher.lowercase().contains(trimmed) ||
                it.sourceName.lowercase().contains(trimmed) ||
                it.platforms.lowercase().contains(trimmed) ||
                it.genre.lowercase().contains(trimmed) ||
                it.releaseDate.lowercase().contains(trimmed) ||
                it.rawEndDate.lowercase().contains(trimmed) ||
                typeKeywords.contains(trimmed) ||
                (t?.translatedTitle?.lowercase()?.contains(trimmed) == true) ||
                (t?.translatedDescription?.lowercase()?.contains(trimmed) == true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteNewsIds: StateFlow<Set<String>> = repository.favoriteNewsIds
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteGameIds: StateFlow<Set<String>> = repository.favoriteGameIds
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteNews: StateFlow<List<NewsEntity>> = repository.favoriteNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteGames: StateFlow<List<GameOfferEntity>> = repository.favoriteGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customLists: StateFlow<List<CustomListEntity>> = repository.customLists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allListItems: StateFlow<List<CustomListItemEntity>> = repository.allListItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recommendedOffers: StateFlow<List<GameOfferEntity>> = combine(
        allOffers,
        favoriteGames,
        repository.notificationPreferences
    ) { offers, favs, prefs ->
        if (offers.isEmpty()) return@combine emptyList()
        val favGenres = favs.map { it.genre.lowercase() }.toSet()
        val favIds = favs.map { it.id }.toSet()
        val preferred = prefs.preferredPlatforms.map { it.lowercase() }
        offers
            .filter { it.id !in favIds }
            .sortedByDescending { offer ->
                var score = 0
                if (offer.offerType == OfferType.LIMITED_TIME.key) score += 3
                if (offer.genre.lowercase() in favGenres) score += 4
                if (preferred.any { offer.platforms.lowercase().contains(it) }) score += 2
                if (offer.isPopular) score += 1
                score
            }
            .take(10)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notificationPreferences: StateFlow<NotificationPreferences> = repository.notificationPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotificationPreferences())

    private fun localizedCtx(): Context = createLocalizedContext(app, resolvedLanguage.value)

    init {
        viewModelScope.launch {
            refresh(force = false)
        }
    }

    fun selectTab(tab: MainTab) {
        _showSearchScreen.value = false
        _selectedCommunityRoom.value = null
        _currentTab.value = tab
    }

    fun openSearchScreen() { _showSearchScreen.value = true }
    fun closeSearchScreen() { _showSearchScreen.value = false }

    fun openCommunityRoom(room: RoomDirectoryEntry) { _selectedCommunityRoom.value = room }
    fun closeCommunityRoom() { _selectedCommunityRoom.value = null }

    fun openInviteSheet() { _showInviteSheet.value = true }
    fun closeInviteSheet() { _showInviteSheet.value = false }

    fun openCreateRoomSheet() { _showCreateRoomSheet.value = true }
    fun closeCreateRoomSheet() { _showCreateRoomSheet.value = false }

    fun openSocialProfileSheet() { _showSocialProfileSheet.value = true }
    fun closeSocialProfileSheet() { _showSocialProfileSheet.value = false }

    fun toggleFavoriteCommunityRoom(roomId: String) {
        viewModelScope.launch { communityStore.toggleFavoriteRoom(roomId) }
    }

    fun toggleMutedCommunityRoom(roomId: String) {
        viewModelScope.launch { communityStore.toggleMutedRoom(roomId) }
    }

    fun saveCommunityProfile(profile: LocalSocialProfile) {
        viewModelScope.launch {
            communityStore.saveProfile(profile)
            _showSocialProfileSheet.value = false
            _messages.tryEmit(localizedCtx().getString(R.string.community_toast_profile_saved))
        }
    }

    fun saveInviteDraft(draft: LocalInviteDraft) {
        viewModelScope.launch {
            communityStore.addInviteDraft(draft)
            _showInviteSheet.value = false
            _messages.tryEmit(localizedCtx().getString(R.string.community_toast_draft_saved))
        }
    }

    fun deleteInviteDraft(draftId: String) {
        viewModelScope.launch {
            communityStore.deleteInviteDraft(draftId)
            _messages.tryEmit(localizedCtx().getString(R.string.community_toast_draft_deleted))
        }
    }

    fun saveRoomDraft(draft: LocalRoomDraft) {
        viewModelScope.launch {
            communityStore.addRoomDraft(draft)
            _showCreateRoomSheet.value = false
            _messages.tryEmit(localizedCtx().getString(R.string.community_toast_draft_saved))
        }
    }

    fun deleteRoomDraft(draftId: String) {
        viewModelScope.launch {
            communityStore.deleteRoomDraft(draftId)
            _messages.tryEmit(localizedCtx().getString(R.string.community_toast_draft_deleted))
        }
    }

    fun notifyCommunityBackendRequired() {
        _messages.tryEmit(localizedCtx().getString(R.string.community_toast_backend_required))
    }

    fun openTabByRoute(route: String?) {
        when (route) {
            "free" -> _currentTab.value = MainTab.FREE
            "news" -> _currentTab.value = MainTab.NEWS
            "community" -> _currentTab.value = MainTab.COMMUNITY
            "search" -> _showSearchScreen.value = true
            "saved" -> _currentTab.value = MainTab.SAVED
            "support" -> openSupportScreen()
        }
    }

    fun selectCategory(category: NewsCategory) { _selectedCategory.value = category }
    fun navigateToCategory(category: NewsCategory) {
        _selectedCategory.value = category
        _currentTab.value = MainTab.NEWS
    }

    fun selectFreeFilter(filter: FreeGameFilter) { _selectedFreeFilter.value = filter }
    fun navigateToFreeFilter(filter: FreeGameFilter) {
        _selectedFreeFilter.value = filter
        _currentTab.value = MainTab.FREE
    }

    fun selectSavedSubTab(tab: SavedSubTab) {
        _savedSubTab.value = tab
        if (tab != SavedSubTab.LISTS) _selectedCustomListId.value = null
    }

    fun updateSearchQuery(query: String) { _searchQuery.value = query }

    fun openNewsDetail(article: NewsEntity) {
        _selectedNews.value = article
        val targetLang = resolvedLanguage.value
        val existing = translationsForActiveLanguage.value["NEWS:${article.id}"]
        if (existing != null) {
            _detailTranslationState.value = ItemTranslationState.Ready(existing)
            _showTranslatedInDetail.value = true
        } else {
            _detailTranslationState.value = ItemTranslationState.Idle
            _showTranslatedInDetail.value = false
            if (languagePreferences.value.autoTranslateNews && !AppLanguage.isSameLanguageFamily(article.sourceLanguage, targetLang)) {
                translateSelectedNews()
            }
        }
    }

    fun closeNewsDetail() {
        _selectedNews.value = null
        _detailTranslationState.value = ItemTranslationState.Idle
        _showTranslatedInDetail.value = false
    }

    fun openOfferDetail(offer: GameOfferEntity) {
        _selectedOffer.value = offer
        val targetLang = resolvedLanguage.value
        val existing = translationsForActiveLanguage.value["GAME:${offer.id}"]
        if (existing != null) {
            _detailTranslationState.value = ItemTranslationState.Ready(existing)
            _showTranslatedInDetail.value = true
        } else {
            _detailTranslationState.value = ItemTranslationState.Idle
            _showTranslatedInDetail.value = false
            if (languagePreferences.value.autoTranslateNews && !AppLanguage.isSameLanguageFamily(offer.sourceLanguage, targetLang)) {
                translateSelectedOffer()
            }
        }
    }

    fun closeOfferDetail() {
        _selectedOffer.value = null
        _detailTranslationState.value = ItemTranslationState.Idle
        _showTranslatedInDetail.value = false
    }

    fun toggleShowTranslated() {
        _showTranslatedInDetail.value = !_showTranslatedInDetail.value
    }

    fun translateSelectedNews() {
        val article = _selectedNews.value ?: return
        val targetLang = resolvedLanguage.value
        if (AppLanguage.isSameLanguageFamily(article.sourceLanguage, targetLang)) return
        viewModelScope.launch {
            _detailTranslationState.value = ItemTranslationState.Loading
            val res = repository.getOrTranslateNews(article, targetLang)
            res.fold(
                onSuccess = { entity ->
                    _detailTranslationState.value = ItemTranslationState.Ready(entity)
                    _showTranslatedInDetail.value = true
                },
                onFailure = { err ->
                    _detailTranslationState.value = ItemTranslationState.Error(
                        localizedCtx().getString(R.string.detail_translation_error)
                    )
                    _messages.tryEmit(err.message ?: localizedCtx().getString(R.string.detail_translation_error))
                }
            )
        }
    }

    fun translateSelectedOffer() {
        val offer = _selectedOffer.value ?: return
        val targetLang = resolvedLanguage.value
        if (AppLanguage.isSameLanguageFamily(offer.sourceLanguage, targetLang)) return
        viewModelScope.launch {
            _detailTranslationState.value = ItemTranslationState.Loading
            val res = repository.getOrTranslateOffer(offer, targetLang)
            res.fold(
                onSuccess = { entity ->
                    _detailTranslationState.value = ItemTranslationState.Ready(entity)
                    _showTranslatedInDetail.value = true
                },
                onFailure = { err ->
                    _detailTranslationState.value = ItemTranslationState.Error(
                        localizedCtx().getString(R.string.detail_translation_error)
                    )
                    _messages.tryEmit(err.message ?: localizedCtx().getString(R.string.detail_translation_error))
                }
            )
        }
    }

    fun openListPicker(target: ListPickerTarget) { _listPickerTarget.value = target }
    fun closeListPicker() { _listPickerTarget.value = null }
    fun openCreateListDialog() { _showCreateListDialog.value = true }
    fun closeCreateListDialog() { _showCreateListDialog.value = false }
    fun openNotificationSheet() { _showNotificationSheet.value = true }
    fun closeNotificationSheet() { _showNotificationSheet.value = false }
    fun openLanguageSheet() { _showLanguageSheet.value = true }
    fun closeLanguageSheet() { _showLanguageSheet.value = false }
    fun openAccountSheet() { _showAccountSheet.value = true }
    fun closeAccountSheet() { _showAccountSheet.value = false }
    fun openPrivacySheet() { _showPrivacySheet.value = true }
    fun closePrivacySheet() { _showPrivacySheet.value = false }
    fun openSupportScreen() {
        _showSupportScreen.value = true
        refreshSupportBackend()
    }
    fun closeSupportScreen() { _showSupportScreen.value = false }
    fun openSupportAdminSheet() {
        _supportAdminError.value = null
        _showSupportAdminSheet.value = true
        refreshSupportBackend()
    }
    fun closeSupportAdminSheet() {
        _showSupportAdminSheet.value = false
        _isSupportAdminUnlocked.value = false
        _supportAdminError.value = null
    }
    fun lockSupportAdmin() {
        _isSupportAdminUnlocked.value = false
        _supportAdminError.value = null
    }
    fun openCustomList(listId: Long) { _selectedCustomListId.value = listId }
    fun closeCustomList() { _selectedCustomListId.value = null }

    fun refreshSupportBackend() {
        if (!livePixClient.isConfigured) {
            _backendCapabilities.value = BackendCapabilities(configured = false)
            return
        }
        viewModelScope.launch {
            _isSupportBusy.value = true
            try {
                val caps = livePixClient.fetchCapabilities()
                _backendCapabilities.value = caps
                if (caps.reachable) {
                    syncConfirmedHistoryInternal()
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSupportBusy.value = false
            }
        }
    }

    private suspend fun syncConfirmedHistoryInternal() {
        val result = livePixClient.fetchConfirmedHistory()
        result.onSuccess { list ->
            _confirmedHistory.value = list
            val alreadyNotified = supportStore.getSnapshot().notifiedPaymentIds
            val newlyConfirmed = list.filter {
                it.status == PaymentStatus.CONFIRMED && it.id !in alreadyNotified
            }
            if (newlyConfirmed.isNotEmpty()) {
                val lang = resolvedLanguage.value
                newlyConfirmed.forEach { payment ->
                    val label = payment.planName.ifBlank { localizedCtx().getString(payment.tier.labelRes) }
                    notificationHelper.sendPaymentConfirmedNotification(payment.id, label, lang)
                }
                supportStore.markPaymentsNotified(newlyConfirmed.map { it.id })
            }
        }
    }

    fun selectPlanSupport(context: Context, plan: SupportPlanConfig) {
        if (!_backendCapabilities.value.supportsDynamicPix) {
            launchLivePixSupport(context)
            return
        }
        viewModelScope.launch {
            _isSupportBusy.value = true
            try {
                val ctx = localizedCtx()
                livePixClient.createPixCharge(plan).fold(
                    onSuccess = { charge ->
                        _activePixCharge.value = charge
                    },
                    onFailure = {
                        _messages.tryEmit(ctx.getString(R.string.toast_support_charge_error))
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSupportBusy.value = false
            }
        }
    }

    fun checkActiveChargeStatus(chargeId: String) {
        if (!livePixClient.isConfigured) return
        viewModelScope.launch {
            _isSupportBusy.value = true
            try {
                val ctx = localizedCtx()
                livePixClient.checkChargeStatus(chargeId).fold(
                    onSuccess = { status ->
                        _activePixCharge.value = _activePixCharge.value?.copy(status = status)
                        _messages.tryEmit(ctx.getString(R.string.toast_support_status_checked, ctx.getString(status.labelRes)))
                        if (status == PaymentStatus.CONFIRMED) {
                            syncConfirmedHistoryInternal()
                        }
                    },
                    onFailure = {
                        _messages.tryEmit(ctx.getString(R.string.error_sync_failed))
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSupportBusy.value = false
            }
        }
    }

    fun cancelRecurringSubscription(subscriptionId: String) {
        if (!livePixClient.isConfigured) return
        viewModelScope.launch {
            _isSupportBusy.value = true
            try {
                val ctx = localizedCtx()
                livePixClient.cancelRecurringSubscription(subscriptionId).fold(
                    onSuccess = {
                        _messages.tryEmit(ctx.getString(R.string.toast_support_recurring_cancelled))
                        syncConfirmedHistoryInternal()
                    },
                    onFailure = {
                        _messages.tryEmit(ctx.getString(R.string.toast_support_cancel_error))
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSupportBusy.value = false
            }
        }
    }

    fun launchLivePixSupport(context: Context) {
        val opened = UrlUtils.openOfficialUrl(context, LivePixConstants.OFFICIAL_SUPPORT_URL)
        if (opened) {
            pendingLivePixReturn = true
        } else {
            pendingLivePixReturn = false
            _messages.tryEmit(localizedCtx().getString(R.string.error_open_link))
        }
    }

    fun onAppResumed() {
        if (pendingLivePixReturn) {
            pendingLivePixReturn = false
            // Never marks a payment as approved or confirmed — only shows an unconfirmed thank-you note.
            _showSupportThankYouDialog.value = true
        }
    }

    fun dismissSupportThankYou() {
        _showSupportThankYouDialog.value = false
    }

    fun setupSupportAdminPasscode(pin: String, confirm: String) {
        val ctx = localizedCtx()
        val clean = pin.trim()
        val cleanConfirm = confirm.trim()
        when {
            clean.length < LivePixConstants.MIN_ADMIN_PIN_LENGTH ||
                clean.length > LivePixConstants.MAX_ADMIN_PIN_LENGTH -> {
                _supportAdminError.value = ctx.getString(R.string.support_admin_err_short)
                return
            }
            clean != cleanConfirm -> {
                _supportAdminError.value = ctx.getString(R.string.support_admin_err_mismatch)
                return
            }
        }
        viewModelScope.launch {
            try {
                val ok = supportStore.setupAdminPasscode(clean)
                if (ok) {
                    _supportAdminError.value = null
                    _isSupportAdminUnlocked.value = true
                } else {
                    _supportAdminError.value = ctx.getString(R.string.support_admin_err_wrong)
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun unlockSupportAdmin(pin: String) {
        val ctx = localizedCtx()
        viewModelScope.launch {
            try {
                val valid = supportStore.verifyAdminPasscode(pin)
                if (valid) {
                    _supportAdminError.value = null
                    _isSupportAdminUnlocked.value = true
                } else {
                    _supportAdminError.value = ctx.getString(R.string.support_admin_err_wrong)
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun saveSupportPlan(plan: SupportPlanConfig) {
        if (!_isSupportAdminUnlocked.value) return
        viewModelScope.launch {
            try {
                supportStore.savePlan(plan)
                val ctx = localizedCtx()
                val label = plan.customName.ifBlank { ctx.getString(plan.tier.labelRes) }
                _messages.tryEmit(ctx.getString(R.string.toast_support_plan_saved, label))
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun toggleSupportPlanActive(planId: String, active: Boolean) {
        if (!_isSupportAdminUnlocked.value) return
        viewModelScope.launch {
            try {
                supportStore.togglePlanActive(planId, active)
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun deleteSupportPlan(planId: String) {
        if (!_isSupportAdminUnlocked.value) return
        viewModelScope.launch {
            try {
                if (supportStore.deletePlan(planId)) {
                    _messages.tryEmit(localizedCtx().getString(R.string.toast_support_plan_deleted))
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun saveSupportThankYou(message: String) {
        if (!_isSupportAdminUnlocked.value) return
        viewModelScope.launch {
            try {
                supportStore.saveThankYouMessage(message)
                _messages.tryEmit(localizedCtx().getString(R.string.toast_support_thanks_saved))
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun addAuthorizedSupporter(
        name: String,
        tier: SupporterTier,
        note: String,
        consent: Boolean,
        showAmount: Boolean,
        amountLabel: String
    ) {
        if (!_isSupportAdminUnlocked.value) return
        val ctx = localizedCtx()
        if (!consent || name.trim().length < 2) {
            _messages.tryEmit(ctx.getString(R.string.support_wall_consent_note))
            return
        }
        viewModelScope.launch {
            try {
                val added = supportStore.addAuthorizedSupporter(
                    displayName = name,
                    tier = tier,
                    publicNote = note,
                    publicConsentGranted = consent,
                    showAmountPublicly = showAmount,
                    publicAmountLabel = amountLabel
                )
                _messages.tryEmit(
                    ctx.getString(
                        if (added) R.string.toast_support_supporter_added
                        else R.string.support_wall_consent_note
                    )
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun removeAuthorizedSupporter(id: String) {
        if (!_isSupportAdminUnlocked.value) return
        viewModelScope.launch {
            try {
                supportStore.removeSupporter(id)
                _messages.tryEmit(localizedCtx().getString(R.string.toast_support_supporter_removed))
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun resetSupportDefaults() {
        if (!_isSupportAdminUnlocked.value) return
        viewModelScope.launch {
            try {
                supportStore.resetPlansAndMessage()
                _messages.tryEmit(localizedCtx().getString(R.string.toast_support_reset))
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun acceptPrivacyConsent() {
        viewModelScope.launch {
            accountStore.acceptPrivacyConsent()
            _messages.tryEmit(localizedCtx().getString(R.string.toast_consent_accepted))
        }
    }

    private fun requireConsentOrPrompt(): Boolean {
        if (linkedAccountsState.value.consent.accepted) return true
        _messages.tryEmit(localizedCtx().getString(R.string.toast_consent_needed))
        _showPrivacySheet.value = true
        return false
    }

    fun connectGoogle(activityContext: Context) {
        if (!requireConsentOrPrompt()) return
        if (_isGoogleBusy.value) return
        viewModelScope.launch {
            _isGoogleBusy.value = true
            try {
                val ctx = localizedCtx()
                when (val result = GoogleAuthHelper.signInWithGoogle(activityContext)) {
                    is GoogleSignInResult.Success -> {
                        accountStore.saveGoogleAccount(result.profile)
                        val label = result.profile.displayName.ifBlank { result.profile.email }
                        _messages.tryEmit(ctx.getString(R.string.toast_google_connected, label))
                    }
                    is GoogleSignInResult.Cancelled -> {
                        _messages.tryEmit(ctx.getString(R.string.toast_google_cancelled))
                    }
                    is GoogleSignInResult.NotConfigured -> {
                        _messages.tryEmit(ctx.getString(R.string.accounts_google_not_configured))
                    }
                    is GoogleSignInResult.Failure -> {
                        _messages.tryEmit(ctx.getString(R.string.toast_google_error))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isGoogleBusy.value = false
            }
        }
    }

    fun disconnectGoogle(context: Context) {
        viewModelScope.launch {
            accountStore.disconnectGoogle()
            GoogleAuthHelper.clearGoogleCredentialState(context)
            _messages.tryEmit(localizedCtx().getString(R.string.toast_google_disconnected))
        }
    }

    fun launchSteamOpenId(context: Context) {
        if (!requireConsentOrPrompt()) return
        val launched = SteamAuthHelper.launchOfficialSteamLogin(context)
        if (!launched) {
            _messages.tryEmit(localizedCtx().getString(R.string.toast_steam_browser_error))
        }
    }

    fun handleSteamOpenIdCallback(uri: Uri) {
        _showAccountSheet.value = true
        if (!requireConsentOrPrompt()) return
        if (_isSteamBusy.value) return
        viewModelScope.launch {
            _isSteamBusy.value = true
            try {
                val ctx = localizedCtx()
                SteamAuthHelper.verifyOpenIdCallback(uri).fold(
                    onSuccess = { profile ->
                        accountStore.saveSteamAccount(profile)
                        _messages.tryEmit(ctx.getString(R.string.toast_steam_verified, profile.personaName))
                    },
                    onFailure = {
                        _messages.tryEmit(ctx.getString(R.string.toast_steam_error))
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSteamBusy.value = false
            }
        }
    }

    fun lookupPublicSteam(input: String) {
        if (!requireConsentOrPrompt()) return
        if (_isSteamBusy.value) return
        viewModelScope.launch {
            _isSteamBusy.value = true
            try {
                val ctx = localizedCtx()
                SteamAuthHelper.lookupPublicSteamProfile(input).fold(
                    onSuccess = { profile ->
                        accountStore.saveSteamAccount(profile)
                        _messages.tryEmit(ctx.getString(R.string.toast_steam_connected, profile.personaName))
                    },
                    onFailure = {
                        _messages.tryEmit(ctx.getString(R.string.toast_steam_error))
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSteamBusy.value = false
            }
        }
    }

    fun disconnectSteam() {
        viewModelScope.launch {
            accountStore.disconnectSteam()
            _messages.tryEmit(localizedCtx().getString(R.string.toast_steam_disconnected))
        }
    }

    fun revokeAllAccounts(context: Context) {
        viewModelScope.launch {
            accountStore.revokeAllAndClear()
            GoogleAuthHelper.clearGoogleCredentialState(context)
            _messages.tryEmit(localizedCtx().getString(R.string.toast_all_revoked))
        }
    }

    fun applyLanguageSettings(codeOrAuto: String, autoTranslate: Boolean) {
        viewModelScope.launch {
            repository.setLanguageCode(codeOrAuto)
            repository.setAutoTranslateNews(autoTranslate)
            applySystemAppLocale(app, codeOrAuto)
            val resolved = if (codeOrAuto == "auto") AppLanguage.detectSystemLanguage() else AppLanguage.fromCode(codeOrAuto)
            notificationHelper.ensureChannels(resolved)
            _showLanguageSheet.value = false
            val ctx = createLocalizedContext(app, resolved)
            _messages.tryEmit(ctx.getString(R.string.lang_changed_toast, resolved.nativeName))
        }
    }

    fun refresh(force: Boolean = true) {
        if (_syncState.value is SyncState.Refreshing) return
        viewModelScope.launch {
            val hasCache = repository.hasCachedData()
            if (!force && hasCache && !repository.isCacheStale()) return@launch
            _syncState.value = SyncState.Refreshing
            val result = repository.refreshAll(force = force)
            val ctx = localizedCtx()
            result.fold(
                onSuccess = { summary ->
                    _syncState.value = SyncState.Success(
                        timestampMillis = System.currentTimeMillis(),
                        newsCount = allNews.value.size,
                        offersCount = allOffers.value.size
                    )
                    if (force && (summary.newFreeGamesCount > 0 || summary.newNewsCount > 0)) {
                        _messages.tryEmit(ctx.getString(R.string.toast_sources_updated))
                    }
                    notificationHelper.dispatchForNewItems(
                        summary = summary,
                        prefs = notificationPreferences.value,
                        language = resolvedLanguage.value
                    )
                },
                onFailure = {
                    val stillHasCache = repository.hasCachedData()
                    val msg = ctx.getString(R.string.error_sync_failed)
                    _syncState.value = SyncState.Error(message = msg, hasCachedData = stillHasCache)
                    if (force) {
                        _messages.tryEmit(ctx.getString(R.string.sync_offline_fallback))
                    }
                }
            )
        }
    }

    fun toggleFavoriteNews(newsId: String) {
        viewModelScope.launch {
            val saved = favoriteNewsIds.value.contains(newsId)
            repository.toggleFavoriteNews(newsId, saved)
            val ctx = localizedCtx()
            _messages.tryEmit(ctx.getString(if (saved) R.string.toast_news_removed else R.string.toast_news_saved))
        }
    }

    fun toggleFavoriteGame(gameId: String) {
        viewModelScope.launch {
            val saved = favoriteGameIds.value.contains(gameId)
            repository.toggleFavoriteGame(gameId, saved)
            val ctx = localizedCtx()
            _messages.tryEmit(ctx.getString(if (saved) R.string.toast_game_removed else R.string.toast_game_saved))
        }
    }

    fun createList(name: String, description: String, accentKey: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createCustomList(name, description, accentKey)
            _showCreateListDialog.value = false
            _messages.tryEmit(localizedCtx().getString(R.string.toast_list_created, name))
        }
    }

    fun deleteList(listId: Long) {
        viewModelScope.launch {
            repository.deleteCustomList(listId)
            if (_selectedCustomListId.value == listId) _selectedCustomListId.value = null
            _messages.tryEmit(localizedCtx().getString(R.string.toast_list_deleted))
        }
    }

    fun toggleItemInList(listId: Long, itemId: String, itemType: String) {
        viewModelScope.launch {
            val exists = allListItems.value.any {
                it.listId == listId && it.itemId == itemId && it.itemType == itemType
            }
            repository.toggleItemInList(listId, itemId, itemType, exists)
            val ctx = localizedCtx()
            _messages.tryEmit(ctx.getString(if (exists) R.string.toast_list_item_removed else R.string.toast_list_item_added))
        }
    }

    fun updateNotifyNewNews(enabled: Boolean) { viewModelScope.launch { repository.updateNotifyNewNews(enabled) } }
    fun updateNotifyFreeGames(enabled: Boolean) { viewModelScope.launch { repository.updateNotifyFreeGames(enabled) } }
    fun updateNotifyExpiringOffers(enabled: Boolean) { viewModelScope.launch { repository.updateNotifyExpiringOffers(enabled) } }
    fun updateNotifyImportantUpdates(enabled: Boolean) { viewModelScope.launch { repository.updateNotifyImportantUpdates(enabled) } }
    fun updateNotifyWishlistDeals(enabled: Boolean) { viewModelScope.launch { repository.updateNotifyWishlistDeals(enabled) } }
    fun updateSyncInterval(hours: Int) {
        viewModelScope.launch {
            repository.updateSyncInterval(hours)
            SyncJobService.schedulePeriodicSync(app, hours)
            _messages.tryEmit(localizedCtx().getString(R.string.toast_interval_updated, hours))
        }
    }
    fun togglePreferredPlatform(platform: String) { viewModelScope.launch { repository.togglePreferredPlatform(platform) } }

    fun triggerTestNotification() {
        val ctx = localizedCtx()
        val sent = notificationHelper.sendTestNotification(resolvedLanguage.value)
        _messages.tryEmit(ctx.getString(if (sent) R.string.toast_test_notif_sent else R.string.toast_test_notif_denied))
    }

    fun showMessage(msg: String) { _messages.tryEmit(msg) }
}
