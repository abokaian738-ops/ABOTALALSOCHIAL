package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdCampaignItem
import com.example.data.model.AdminRecord
import com.example.data.model.CategoryItem
import com.example.data.model.CommunityItem
import com.example.data.model.ContactMessageItem
import com.example.data.model.MarketplaceOrder
import com.example.data.model.PostItem
import com.example.data.model.ProPackageItem
import com.example.data.model.ReportItem
import com.example.data.model.SiteSettings
import com.example.data.model.StaticPageItem
import com.example.data.model.SupportTicketItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.data.model.VerificationRequestItem
import com.example.data.model.WalletTransactionItem
import com.example.data.model.WithdrawalRequestItem
import com.example.data.repository.AdminRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepo: AdminRepository,
    private val onToast: (String) -> Unit
) : ViewModel() {

    val allUsers: StateFlow<List<UserPublic>> = adminRepo.observeAllUsersAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allUsersPrivate: StateFlow<List<UserPrivate>> = adminRepo.observeAllUsersPrivateAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminRecords: StateFlow<List<AdminRecord>> = adminRepo.observeAllAdmins()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allPosts: StateFlow<List<PostItem>> = adminRepo.observeAllPostsAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val reports: StateFlow<List<ReportItem>> = adminRepo.observeAllReportsAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val verificationRequests: StateFlow<List<VerificationRequestItem>> = adminRepo.observeAllVerificationRequestsAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allCommunities: StateFlow<List<CommunityItem>> = adminRepo.observeAllCommunitiesAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allOrders: StateFlow<List<MarketplaceOrder>> = adminRepo.observeAllOrdersAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val withdrawals: StateFlow<List<WithdrawalRequestItem>> = adminRepo.observeAllWithdrawalsAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val walletTransactions: StateFlow<List<WalletTransactionItem>> = adminRepo.observeAllWalletTransactionsAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val packages: StateFlow<List<ProPackageItem>> = adminRepo.observeAllPackagesAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adsCampaigns: StateFlow<List<AdCampaignItem>> = adminRepo.observeAllAdsAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val supportTickets: StateFlow<List<SupportTicketItem>> = adminRepo.observeAllSupportTicketsAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val contactMessages: StateFlow<List<ContactMessageItem>> = adminRepo.observeAllContactMessagesAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val categories: StateFlow<List<CategoryItem>> = adminRepo.observeAllCategoriesAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val staticPages: StateFlow<List<StaticPageItem>> = adminRepo.observeAllStaticPagesAdmin()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun saveSiteSettings(settings: SiteSettings) {
        viewModelScope.launch {
            adminRepo.saveSiteSettings(settings)
                .onSuccess { onToast("Site settings saved") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to save settings") }
        }
    }

    fun updateUserAdmin(
        targetUid: String,
        verified: Boolean,
        banned: Boolean,
        proPackage: String,
        walletDelta: Double,
        pointsDelta: Long,
        meritsDelta: Long,
        targetName: String = "Member",
        auditNote: String = "Admin wallet adjustment"
    ) {
        viewModelScope.launch {
            adminRepo.adminUpdateUser(targetUid, verified, banned, proPackage, walletDelta, pointsDelta, meritsDelta, targetName, auditNote)
                .onSuccess { onToast("User updated") }
                .onFailure { onToast(it.localizedMessage ?: "Update failed") }
        }
    }

    fun grantAdmin(targetUid: String, email: String, role: String) {
        viewModelScope.launch {
            adminRepo.grantAdminRole(targetUid, email, role)
                .onSuccess { onToast("Admin role granted") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to grant admin role") }
        }
    }

    fun revokeAdmin(targetUid: String) {
        viewModelScope.launch {
            adminRepo.revokeAdminRole(targetUid)
                .onSuccess { onToast("Admin role revoked") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to revoke role") }
        }
    }

    fun pinOrBoostPost(postId: String, pinned: Boolean, boosted: Boolean) {
        viewModelScope.launch {
            adminRepo.adminPinOrBoostPost(postId, pinned, boosted)
                .onSuccess { onToast("Post moderation updated") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            adminRepo.adminDeletePost(postId)
                .onSuccess { onToast("Post removed") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun resolveReport(report: ReportItem, status: String, note: String) {
        viewModelScope.launch {
            adminRepo.adminResolveReport(report, status, note)
                .onSuccess { onToast("Report marked $status") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun reviewVerification(req: VerificationRequestItem, approve: Boolean, note: String) {
        viewModelScope.launch {
            adminRepo.adminReviewVerification(req, approve, note)
                .onSuccess { onToast(if (approve) "User verified" else "Request declined") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun verifyCommunity(communityId: String, verified: Boolean, boosted: Boolean) {
        viewModelScope.launch {
            adminRepo.adminVerifyCommunity(communityId, verified, boosted)
                .onSuccess { onToast("Community updated") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun deleteCommunity(communityId: String) {
        viewModelScope.launch {
            adminRepo.adminDeleteCommunity(communityId)
                .onSuccess { onToast("Community deleted") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun processWithdrawal(wd: WithdrawalRequestItem, status: String, note: String) {
        viewModelScope.launch {
            adminRepo.adminProcessWithdrawal(wd, status, note)
                .onSuccess { onToast("Withdrawal $status") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun savePackage(name: String, price: Double, days: Long, verified: Boolean, boostQuota: Long, features: String) {
        viewModelScope.launch {
            adminRepo.adminSavePackage(name, price, days, verified, boostQuota, features)
                .onSuccess { onToast("Package saved") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun deletePackage(pkgId: String) {
        viewModelScope.launch {
            adminRepo.adminDeletePackage(pkgId)
                .onSuccess { onToast("Package deleted") }
        }
    }

    fun updateAdStatus(adId: String, status: String) {
        viewModelScope.launch {
            adminRepo.adminUpdateAdStatus(adId, status)
                .onSuccess { onToast("Ad campaign $status") }
        }
    }

    fun replySupportTicket(ticketId: String, status: String, reply: String) {
        viewModelScope.launch {
            adminRepo.adminReplySupportTicket(ticketId, status, reply)
                .onSuccess { onToast("Ticket updated") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun markContactReviewed(msgId: String) {
        viewModelScope.launch {
            adminRepo.adminMarkContactReviewed(msgId)
                .onSuccess { onToast("Marked reviewed") }
        }
    }

    fun saveCategory(module: String, name: String, description: String) {
        viewModelScope.launch {
            adminRepo.adminSaveCategory(module, name, description)
                .onSuccess { onToast("Category saved") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun deleteCategory(catId: String) {
        viewModelScope.launch {
            adminRepo.adminDeleteCategory(catId)
                .onSuccess { onToast("Category deleted") }
        }
    }

    fun saveStaticPage(slug: String, title: String, content: String) {
        viewModelScope.launch {
            adminRepo.adminSaveStaticPage(slug, title, content)
                .onSuccess { onToast("Static page saved") }
                .onFailure { onToast(it.localizedMessage ?: "Failed") }
        }
    }

    fun deleteStaticPage(pageId: String) {
        viewModelScope.launch {
            adminRepo.adminDeleteStaticPage(pageId)
                .onSuccess { onToast("Static page deleted") }
        }
    }

    fun broadcastAnnouncement(message: String) {
        val uids = allUsers.value.map { it.userId }.distinct()
        viewModelScope.launch {
            adminRepo.adminBroadcastAnnouncement(message, uids)
                .onSuccess { onToast("Announcement sent to ${uids.size} user(s)") }
                .onFailure { onToast(it.localizedMessage ?: "Broadcast failed") }
        }
    }
}
