package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firestore.UiState
import com.example.data.firestore.asUiState
import com.example.data.model.AppNotificationItem
import com.example.data.model.CallLogItem
import com.example.data.model.ChatMessageItem
import com.example.data.model.ConversationItem
import com.example.data.model.FriendRequestItem
import com.example.data.local.PreferencesRepository
import com.example.data.model.SiteSettings
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.data.repository.AuthAndUserRepository
import com.example.data.repository.CommerceAndMessagingRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AuthAndMainViewModel(
    private val authUserRepo: AuthAndUserRepository,
    private val commerceMsgRepo: CommerceAndMessagingRepository,
    val currentUserId: String,
    private val prefsRepo: PreferencesRepository? = null
) : ViewModel() {

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val toastMessage = _toastMessage.asSharedFlow()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    init {
        viewModelScope.launch {
            val firebaseUser = FirebaseAuth.getInstance().currentUser
            if (firebaseUser != null && firebaseUser.uid == currentUserId) {
                val draft = prefsRepo?.getPendingDraftOnce()
                authUserRepo.ensureUserProfiles(firebaseUser, draft)
                    .onSuccess { if (draft != null) prefsRepo?.savePendingDraft(null) }
                    .onFailure { emitToast(it.localizedMessage ?: "Failed to sync user profile") }
            }
        }
    }

    val siteSettings: StateFlow<SiteSettings> = authUserRepo.observeSiteSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SiteSettings())

    val isAdmin: StateFlow<Boolean> = authUserRepo.observeIsAdmin(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val publicUsersState: StateFlow<UiState<List<UserPublic>>> = authUserRepo.observePublicUsers()
        .asUiState("AuthMainVM", "Failed to load members")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val allPublicUsers: StateFlow<List<UserPublic>> = publicUsersState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val mePublic: StateFlow<UserPublic?> = allPublicUsers
        .map { list -> list.firstOrNull { it.userId == currentUserId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val mePrivate: StateFlow<UserPrivate?> = authUserRepo.observeUserPrivate(currentUserId)
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val friendRequests: StateFlow<List<FriendRequestItem>> = authUserRepo.observeFriendRequests(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<AppNotificationItem>> = commerceMsgRepo.observeNotifications(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val conversations: StateFlow<List<ConversationItem>> = commerceMsgRepo.observeConversations(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val unreadMessagesCount: StateFlow<Int> = conversations
        .map { list -> list.count { currentUserId in it.unreadFor } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val activeMessages: StateFlow<List<ChatMessageItem>> = _activeConversationId
        .flatMapLatest { convId ->
            if (convId.isNullOrBlank()) flowOf(emptyList())
            else commerceMsgRepo.observeMessages(convId, currentUserId).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val callLogs: StateFlow<List<CallLogItem>> = commerceMsgRepo.observeCalls(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun emitToast(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    fun completeOnboarding(
        username: String,
        firstName: String,
        lastName: String,
        gender: String,
        location: String,
        bio: String,
        country: String = "",
        city: String = ""
    ) {
        viewModelScope.launch {
            authUserRepo.completeOnboarding(username, firstName, lastName, gender, location, bio, country, city)
                .onSuccess { emitToast("Welcome to ABOTALAL!") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to save profile") }
        }
    }

    fun updateProfile(
        firstName: String, lastName: String, username: String, bio: String,
        workTitle: String, education: String, location: String, website: String,
        gender: String, relationship: String, avatarUrl: String, coverUrl: String,
        country: String = "", city: String = ""
    ) {
        viewModelScope.launch {
            authUserRepo.updateProfile(firstName, lastName, username, bio, workTitle, education, location, website, gender, relationship, avatarUrl, coverUrl, country, city)
                .onSuccess { emitToast("Profile updated") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to update profile") }
        }
    }

    fun updatePrivacyAndSecurity(
        phone: String, birthday: String, twoFactorEnabled: Boolean,
        privacyProfile: String, privacyMessages: String, privacyFriends: String,
        notifyLikes: Boolean, notifyComments: Boolean, notifyMessages: Boolean, notifySound: Boolean
    ) {
        viewModelScope.launch {
            authUserRepo.updatePrivacyAndSecurity(phone, birthday, twoFactorEnabled, privacyProfile, privacyMessages, privacyFriends, notifyLikes, notifyComments, notifyMessages, notifySound)
                .onSuccess { emitToast("Settings saved") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to save settings") }
        }
    }

    fun addAddress(address: String) {
        viewModelScope.launch {
            authUserRepo.addAddress(address)
                .onSuccess { emitToast("Address added") }
                .onFailure { emitToast(it.localizedMessage ?: "Could not add address") }
        }
    }

    fun removeAddress(address: String) {
        viewModelScope.launch {
            authUserRepo.removeAddress(address)
                .onFailure { emitToast(it.localizedMessage ?: "Could not remove address") }
        }
    }

    fun applyReferralCode(code: String) {
        viewModelScope.launch {
            authUserRepo.applyReferralCode(code)
                .onSuccess { emitToast("Referral applied (+25 pts)") }
                .onFailure { emitToast(it.localizedMessage ?: "Invalid referral code") }
        }
    }

    fun sendFriendRequest(target: UserPublic) {
        val me = mePublic.value ?: return
        viewModelScope.launch {
            authUserRepo.sendFriendRequest(me, target)
                .onSuccess { emitToast("Friend request sent") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to send request") }
        }
    }

    fun respondFriendRequest(request: FriendRequestItem, accept: Boolean) {
        val me = mePublic.value ?: return
        viewModelScope.launch {
            authUserRepo.respondFriendRequest(request, accept, me)
                .onSuccess { emitToast(if (accept) "Friend added" else "Request declined") }
                .onFailure { emitToast(it.localizedMessage ?: "Action failed") }
        }
    }

    fun toggleFollow(targetUserId: String) {
        val following = targetUserId in (mePrivate.value?.followingIds ?: emptyList())
        val actor = mePublic.value
        viewModelScope.launch {
            authUserRepo.toggleFollow(targetUserId, following, actor)
                .onFailure { emitToast(it.localizedMessage ?: "Action failed") }
        }
    }

    fun toggleBlockUser(targetUserId: String) {
        val blocked = targetUserId in (mePrivate.value?.blockedIds ?: emptyList())
        viewModelScope.launch {
            authUserRepo.toggleBlockUser(targetUserId, blocked)
                .onSuccess { emitToast(if (blocked) "User unblocked" else "User blocked") }
                .onFailure { emitToast(it.localizedMessage ?: "Action failed") }
        }
    }

    fun toggleSavePost(postId: String) {
        val saved = postId in (mePrivate.value?.savedPostIds ?: emptyList())
        viewModelScope.launch {
            authUserRepo.toggleSavePost(postId, saved)
                .onSuccess { emitToast(if (saved) "Removed from saved" else "Saved post") }
                .onFailure { emitToast(it.localizedMessage ?: "Action failed") }
        }
    }

    fun submitVerificationRequest(documentInfo: String, reason: String) {
        val me = mePublic.value ?: return
        viewModelScope.launch {
            authUserRepo.submitVerificationRequest(me, documentInfo, reason)
                .onSuccess { emitToast("Verification request submitted") }
                .onFailure { emitToast(it.localizedMessage ?: "Submission failed") }
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            authUserRepo.deleteOwnAccount()
                .onSuccess { onDeleted() }
                .onFailure { emitToast(it.localizedMessage ?: "Could not delete account") }
        }
    }

    fun openConversation(conv: ConversationItem) {
        _activeConversationId.value = conv.id
        viewModelScope.launch {
            commerceMsgRepo.markConversationSeen(conv)
        }
    }

    fun closeConversation() {
        _activeConversationId.value = null
    }

    fun startChatWithUser(peer: UserPublic, onReady: () -> Unit) {
        val me = mePublic.value ?: return
        viewModelScope.launch {
            commerceMsgRepo.startOrGetConversation(me, peer, conversations.value)
                .onSuccess { convId ->
                    _activeConversationId.value = convId
                    onReady()
                }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to start chat") }
        }
    }

    fun sendMessage(text: String, mediaUrl: String = "", voiceDurationSec: Long = 0L) {
        val me = mePublic.value ?: return
        val convId = _activeConversationId.value ?: return
        val conv = conversations.value.firstOrNull { it.id == convId } ?: return
        viewModelScope.launch {
            commerceMsgRepo.sendMessage(conv, me, text, mediaUrl, voiceDurationSec)
                .onFailure { emitToast(it.localizedMessage ?: "Failed to send message") }
        }
    }

    fun reactToMessage(msg: ChatMessageItem, emoji: String) {
        val convId = _activeConversationId.value ?: return
        viewModelScope.launch {
            commerceMsgRepo.reactToMessage(convId, msg, emoji)
        }
    }

    fun deleteMessage(msgId: String) {
        val convId = _activeConversationId.value ?: return
        viewModelScope.launch {
            commerceMsgRepo.deleteMessage(convId, msgId)
        }
    }

    fun logCall(peer: UserPublic, callType: String) {
        val me = mePublic.value ?: return
        viewModelScope.launch {
            commerceMsgRepo.createCallLog(me, peer, callType)
                .onSuccess { emitToast("${callType.replaceFirstChar { it.uppercase() }} call logged") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to log call") }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            commerceMsgRepo.markNotificationRead(notifId)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            commerceMsgRepo.markAllNotificationsRead(notifications.value)
                .onSuccess { emitToast("All notifications marked read") }
        }
    }
}
