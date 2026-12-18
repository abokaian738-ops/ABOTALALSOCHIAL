package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firestore.UiState
import com.example.data.firestore.asUiState
import com.example.data.model.AdCampaignItem
import com.example.data.model.CategoryItem
import com.example.data.model.CommunityItem
import com.example.data.model.HubEntryItem
import com.example.data.model.HubItem
import com.example.data.model.MarketplaceOrder
import com.example.data.model.MarketplaceProduct
import com.example.data.model.MeritAwardItem
import com.example.data.model.MonetizationPlanItem
import com.example.data.model.PostComment
import com.example.data.model.PostItem
import com.example.data.model.ProPackageItem
import com.example.data.model.StaticPageItem
import com.example.data.model.StoryItem
import com.example.data.model.SupportTicketItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.data.model.WalletTransactionItem
import com.example.data.model.WithdrawalRequestItem
import com.example.data.repository.CommerceAndMessagingRepository
import com.example.data.repository.FeedAndCommunityRepository
import com.example.domain.FeedRankingEngine
import com.example.ui.i18n.extractYoutubeVideoId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SocialModulesViewModel(
    private val feedRepo: FeedAndCommunityRepository,
    private val commerceRepo: CommerceAndMessagingRepository,
    private val currentUserId: String,
    private val onToast: (String) -> Unit
) : ViewModel() {

    private val _feedFilter = MutableStateFlow("all")
    val feedFilter: StateFlow<String> = _feedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCommentsPostId = MutableStateFlow<String?>(null)
    private val _selectedHubItem = MutableStateFlow<HubItem?>(null)

    val postsState: StateFlow<UiState<List<PostItem>>> = feedRepo.observePosts(currentUserId)
        .asUiState("SocialModulesVM", "Failed to load feed posts")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val allPosts: StateFlow<List<PostItem>> = postsState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val stories: StateFlow<List<StoryItem>> = feedRepo.observeStories()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val merits: StateFlow<List<MeritAwardItem>> = feedRepo.observeMerits()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val communities: StateFlow<List<CommunityItem>> = feedRepo.observeCommunities()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val hubItems: StateFlow<List<HubItem>> = feedRepo.observeHubItems(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val products: StateFlow<List<MarketplaceProduct>> = commerceRepo.observeActiveProducts(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val orders: StateFlow<List<MarketplaceOrder>> = commerceRepo.observeMyOrders(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val walletTransactions: StateFlow<List<WalletTransactionItem>> = commerceRepo.observeWalletTransactions(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val withdrawals: StateFlow<List<WithdrawalRequestItem>> = commerceRepo.observeMyWithdrawals(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val packages: StateFlow<List<ProPackageItem>> = commerceRepo.observeActivePackages()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adsCampaigns: StateFlow<List<AdCampaignItem>> = commerceRepo.observeAdsCampaigns(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val monetizationPlans: StateFlow<List<MonetizationPlanItem>> = commerceRepo.observeMonetizationPlans()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val supportTickets: StateFlow<List<SupportTicketItem>> = feedRepo.observeSupportTickets(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val categories: StateFlow<List<CategoryItem>> = feedRepo.observeActiveCategories()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val staticPages: StateFlow<List<StaticPageItem>> = feedRepo.observeActiveStaticPages()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activePostComments: StateFlow<List<PostComment>> = _selectedCommentsPostId
        .flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(emptyList())
            else feedRepo.observePostComments(postId).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeHubEntries: StateFlow<List<HubEntryItem>> = _selectedHubItem
        .flatMapLatest { item ->
            if (item == null) flowOf(emptyList())
            else feedRepo.observeHubEntries(item.id, currentUserId, item.authorId == currentUserId)
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun filteredPosts(
        mePublic: UserPublic?,
        mePrivate: UserPrivate?,
        allUsers: List<UserPublic>
    ): StateFlow<List<PostItem>> =
        combine(allPosts, _feedFilter, _searchQuery) { posts, filter, query ->
            val blocked = mePrivate?.blockedIds ?: emptyList()
            val saved = mePrivate?.savedPostIds ?: emptyList()
            val friendIds = mePrivate?.friendIds?.toSet() ?: emptySet()
            val followingIds = mePrivate?.followingIds?.toSet() ?: emptySet()
            val usersMap = allUsers.associateBy { it.userId }
            val base = posts.filter { it.authorId !in blocked }
            val byTab = when (filter) {
                "popular" -> base.filter { it.published }.sortedByDescending { it.userReactions.size + it.commentsCount + it.sharesCount }
                "friends" -> FeedRankingEngine.rankPosts(
                    base.filter { it.published && (it.authorId == currentUserId || it.authorId in friendIds || it.authorId in followingIds) },
                    mePublic,
                    mePrivate,
                    usersMap
                )
                "reels" -> base.filter { it.published && it.postType == "reel" }
                "youtube" -> base.filter { it.published && (it.postType == "youtube" || extractYoutubeVideoId(it.mediaUrl) != null) }
                "watch" -> base.filter { it.published && (it.postType == "video" || it.postType == "reel" || it.postType == "youtube") }
                "saved" -> base.filter { it.id in saved }
                "scheduled" -> base.filter { !it.published && it.authorId == currentUserId }
                "boosted" -> base.filter { it.boosted && it.published }
                else -> FeedRankingEngine.rankPosts(base.filter { it.published }, mePublic, mePrivate, usersMap)
            }
            if (query.isBlank()) byTab
            else byTab.filter {
                it.text.contains(query, true) ||
                    it.authorName.contains(query, true) ||
                    it.hashtags.any { tag -> tag.contains(query, true) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun setFeedFilter(filter: String) { _feedFilter.value = filter }
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun selectCommentsPost(postId: String?) { _selectedCommentsPostId.value = postId }
    fun selectHubItem(item: HubItem?) { _selectedHubItem.value = item }

    fun createPost(
        author: UserPublic,
        postType: String,
        text: String,
        mediaUrl: String,
        patternId: Long,
        feeling: String,
        location: String,
        privacy: String,
        pollOptions: List<String>,
        scheduledForMillis: Long
    ) {
        viewModelScope.launch {
            feedRepo.createPost(author, postType, text, mediaUrl, patternId, feeling, location, privacy, pollOptions, scheduledForMillis)
                .onSuccess { onToast(if (scheduledForMillis > System.currentTimeMillis()) "Post scheduled" else "Post published") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to publish post") }
        }
    }

    fun reactToPost(post: PostItem, reaction: String, actor: UserPublic) {
        viewModelScope.launch {
            feedRepo.reactToPost(post, reaction, actor)
                .onFailure { onToast(it.localizedMessage ?: "Failed to react") }
        }
    }

    fun votePoll(post: PostItem, index: Int) {
        viewModelScope.launch {
            feedRepo.votePoll(post, index)
                .onFailure { onToast(it.localizedMessage ?: "Failed to vote") }
        }
    }

    fun sharePost(post: PostItem, actor: UserPublic) {
        viewModelScope.launch {
            feedRepo.sharePost(post, actor)
                .onSuccess { onToast("Post shared to your feed") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to share") }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            feedRepo.deletePost(postId)
                .onSuccess { onToast("Post deleted") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to delete post") }
        }
    }

    fun addComment(post: PostItem, actor: UserPublic, text: String) {
        viewModelScope.launch {
            feedRepo.addComment(post, actor, text)
                .onFailure { onToast(it.localizedMessage ?: "Failed to add comment") }
        }
    }

    fun toggleCommentLike(postId: String, comment: PostComment) {
        viewModelScope.launch {
            feedRepo.toggleCommentLike(postId, comment)
        }
    }

    fun createStory(author: UserPublic, text: String, mediaUrl: String, bgColorHex: String) {
        viewModelScope.launch {
            feedRepo.createStory(author, text, mediaUrl, bgColorHex)
                .onSuccess { onToast("Story published") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to publish story") }
        }
    }

    fun markStoryViewed(story: StoryItem) {
        viewModelScope.launch { feedRepo.markStoryViewed(story) }
    }

    fun sendMerit(sender: UserPublic, receiver: UserPublic, category: String, points: Long, note: String) {
        viewModelScope.launch {
            feedRepo.sendMerit(sender, receiver, category, points, note)
                .onSuccess { onToast("Sent +$points merit to ${receiver.fullName}") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to send merit") }
        }
    }

    fun createCommunity(owner: UserPublic, kind: String, title: String, category: String, description: String, location: String, eventDateText: String, privacy: String) {
        viewModelScope.launch {
            feedRepo.createCommunity(owner, kind, title, category, description, location, eventDateText, privacy)
                .onSuccess { onToast("${kind.replaceFirstChar { it.uppercase() }} created") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to create") }
        }
    }

    fun toggleCommunityMembership(item: CommunityItem) {
        viewModelScope.launch {
            feedRepo.toggleCommunityMembership(item)
                .onFailure { onToast(it.localizedMessage ?: "Failed to update membership") }
        }
    }

    fun createHubItem(author: UserPublic, kind: String, title: String, category: String, summary: String, body: String, location: String, priceOrGoal: Double, discountPercent: Long, couponCode: String, externalUrl: String) {
        viewModelScope.launch {
            feedRepo.createHubItem(author, kind, title, category, summary, body, location, priceOrGoal, discountPercent, couponCode, externalUrl)
                .onSuccess { onToast("Published in $kind") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to publish") }
        }
    }

    fun addHubEntry(item: HubItem, user: UserPublic, entryType: String, text: String, amount: Double = 0.0) {
        viewModelScope.launch {
            feedRepo.addHubEntry(item, user, entryType, text, amount)
                .onSuccess { onToast("Submitted") }
                .onFailure { onToast(it.localizedMessage ?: "Submission failed") }
        }
    }

    fun updateHubEntryStatus(itemId: String, entryId: String, status: String) {
        viewModelScope.launch {
            feedRepo.updateHubEntryStatus(itemId, entryId, status)
                .onSuccess { onToast("Applicant status updated") }
                .onFailure { onToast(it.localizedMessage ?: "Update failed") }
        }
    }

    fun createProduct(seller: UserPublic, title: String, category: String, description: String, price: Double, currency: String, condition: String, location: String, stock: Long) {
        viewModelScope.launch {
            commerceRepo.createProduct(seller, title, category, description, price, currency, condition, location, stock)
                .onSuccess { onToast("Product listed") }
                .onFailure { onToast(it.localizedMessage ?: "Listing failed") }
        }
    }

    fun placeOrder(buyer: UserPublic, buyerPrivate: UserPrivate, product: MarketplaceProduct, qty: Long, address: String) {
        viewModelScope.launch {
            commerceRepo.placeOrder(buyer, buyerPrivate, product, qty, address)
                .onSuccess { onToast("Order placed!") }
                .onFailure { onToast(it.localizedMessage ?: "Checkout failed") }
        }
    }

    fun updateOrderStatus(order: MarketplaceOrder, status: String) {
        viewModelScope.launch {
            commerceRepo.updateOrderStatus(order, status)
                .onSuccess { onToast("Order marked $status") }
                .onFailure { onToast(it.localizedMessage ?: "Update failed") }
        }
    }

    fun claimIncomingTransfers() {
        viewModelScope.launch {
            commerceRepo.claimIncomingTransfers(currentUserId, walletTransactions.value)
                .onSuccess { count -> if (count > 0) onToast("Claimed $count incoming wallet transfer(s)") else onToast("No pending transfers to claim") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to claim") }
        }
    }

    fun sendWalletTransfer(sender: UserPublic, senderPrivate: UserPrivate, receiver: UserPublic, amount: Double, note: String) {
        viewModelScope.launch {
            commerceRepo.sendWalletTransfer(sender, senderPrivate, receiver, amount, note)
                .onSuccess { onToast("Sent $$amount to ${receiver.fullName}") }
                .onFailure { onToast(it.localizedMessage ?: "Transfer failed") }
        }
    }

    fun convertPointsToWallet(userPrivate: UserPrivate, points: Long, pointsPerCurrency: Long = 100L) {
        viewModelScope.launch {
            commerceRepo.convertPointsToWallet(userPrivate, points, pointsPerCurrency)
                .onSuccess { onToast("Converted $points pts to wallet") }
                .onFailure { onToast(it.localizedMessage ?: "Conversion failed") }
        }
    }

    fun submitWithdrawal(user: UserPublic, userPrivate: UserPrivate, amount: Double, method: String, accountDetails: String) {
        viewModelScope.launch {
            commerceRepo.submitWithdrawal(user, userPrivate, amount, method, accountDetails)
                .onSuccess { onToast("Withdrawal request submitted") }
                .onFailure { onToast(it.localizedMessage ?: "Withdrawal failed") }
        }
    }

    fun createAdCampaign(
        owner: UserPublic,
        ownerPrivate: UserPrivate,
        title: String,
        description: String,
        imageUrl: String,
        targetUrl: String,
        ctaLabel: String,
        targetAudience: String,
        durationDays: Long,
        budget: Double,
        placement: String
    ) {
        viewModelScope.launch {
            commerceRepo.createAdCampaign(owner, ownerPrivate, title, description, imageUrl, targetUrl, ctaLabel, targetAudience, durationDays, budget, placement)
                .onSuccess { onToast("Ad campaign submitted for Admin approval") }
                .onFailure { onToast(it.localizedMessage ?: "Campaign failed") }
        }
    }

    fun toggleAdOwnerStatus(ad: AdCampaignItem) {
        viewModelScope.launch {
            commerceRepo.toggleAdOwnerStatus(ad)
                .onSuccess { onToast("Campaign status updated") }
                .onFailure { onToast(it.localizedMessage ?: "Update failed") }
        }
    }

    fun recordAdInteraction(adId: String, isClick: Boolean) {
        viewModelScope.launch {
            commerceRepo.recordAdInteraction(adId, isClick)
        }
    }

    fun createMonetizationPlan(creator: UserPublic, title: String, priceMonthly: Double, perks: String) {
        viewModelScope.launch {
            commerceRepo.createMonetizationPlan(creator, title, priceMonthly, perks)
                .onSuccess { onToast("Monetization plan created") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to create plan") }
        }
    }

    fun subscribeMonetizationPlan(subscriber: UserPublic, subscriberPrivate: UserPrivate, plan: MonetizationPlanItem) {
        viewModelScope.launch {
            commerceRepo.subscribeToMonetizationPlan(subscriber, subscriberPrivate, plan)
                .onSuccess { onToast("Subscribed to ${plan.title}") }
                .onFailure { onToast(it.localizedMessage ?: "Subscription failed") }
        }
    }

    fun requestProPackage(buyer: UserPublic, buyerPrivate: UserPrivate, pkg: ProPackageItem) {
        viewModelScope.launch {
            commerceRepo.requestProPackage(buyer, buyerPrivate, pkg)
                .onSuccess { onToast("Pro upgrade submitted (${pkg.name})") }
                .onFailure { onToast(it.localizedMessage ?: "Package request failed") }
        }
    }

    fun submitReport(reporter: UserPublic, targetType: String, targetId: String, reason: String) {
        viewModelScope.launch {
            feedRepo.submitReport(reporter, targetType, targetId, reason)
                .onSuccess { onToast("Report submitted to moderation") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to submit report") }
        }
    }

    fun createSupportTicket(user: UserPublic, subject: String, category: String, message: String) {
        viewModelScope.launch {
            feedRepo.createSupportTicket(user, subject, category, message)
                .onSuccess { onToast("Support ticket opened") }
                .onFailure { onToast(it.localizedMessage ?: "Ticket submission failed") }
        }
    }

    fun submitContactMessage(name: String, email: String, subject: String, message: String) {
        viewModelScope.launch {
            feedRepo.submitContactMessage(name, email, subject, message)
                .onSuccess { onToast("Message sent to admins") }
                .onFailure { onToast(it.localizedMessage ?: "Failed to send message") }
        }
    }
}
