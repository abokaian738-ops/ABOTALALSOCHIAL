package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserPublic(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val fullName: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val bio: String = "",
    val workTitle: String = "",
    val education: String = "",
    val location: String = "",
    val country: String = "",
    val city: String = "",
    val website: String = "",
    val gender: String = "",
    val relationship: String = "",
    val verified: Boolean = false,
    val banned: Boolean = false,
    val online: Boolean = true,
    val proPackage: String = "free",
    val meritsBalance: Long = 5L,
    val meritsReceived: Long = 0L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val friendsCount: Long = 0L,
    val postsCount: Long = 0L,
    val onboardingDone: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPrivate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val phone: String = "",
    val birthday: String = "",
    val walletBalance: Double = 0.0,
    val pointsBalance: Long = 0L,
    val twoFactorEnabled: Boolean = false,
    val privacyProfile: String = "public",
    val privacyMessages: String = "everyone",
    val privacyFriends: String = "public",
    val notifyLikes: Boolean = true,
    val notifyComments: Boolean = true,
    val notifyMessages: Boolean = true,
    val notifySound: Boolean = true,
    val friendIds: List<String> = emptyList(),
    val followingIds: List<String> = emptyList(),
    val blockedIds: List<String> = emptyList(),
    val savedPostIds: List<String> = emptyList(),
    val linkedAccounts: List<String> = emptyList(),
    val addresses: List<String> = emptyList(),
    val referralCode: String = "",
    val referredBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val role: String = "moderator",
    val addedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SiteSettings(
    @DocumentId val id: String = "",
    val siteTitle: String = "ABOTALAL",
    val siteTagline: String = "منصة التواصل العربية الذكية",
    val footerText: String = "جميع الحقوق محفوظة - ابوطلال",
    val logoUrl: String = "",
    val siteEmail: String = "",
    val currencySymbol: String = "$",
    val fontFamilyKey: String = "cairo",
    val customFontName: String = "",
    val primaryColorHex: String = "#1565C0",
    val secondaryColorHex: String = "#D32F2F",
    val backgroundColorHex: String = "#F4F7FC",
    val surfaceColorHex: String = "#FFFFFF",
    val registrationOpen: Boolean = true,
    val emailVerificationRequired: Boolean = false,
    val maintenanceMode: Boolean = false,
    val censoredWords: String = "",
    val maxPostLength: Long = 5000L,
    val pointsPerCurrency: Long = 100L,
    val minWithdrawal: Double = 10.0,
    val transferFeePercent: Double = 0.0,
    val welcomeBonus: Double = 0.0,
    val storiesEnabled: Boolean = true,
    val friendSuggestionsEnabled: Boolean = true,
    val reactionsEnabled: Boolean = true,
    val walletEnabled: Boolean = true,
    val pointsEnabled: Boolean = true,
    val meritsEnabled: Boolean = true,
    val adsEnabled: Boolean = true,
    val packagesEnabled: Boolean = true,
    val marketplaceEnabled: Boolean = true,
    val reelsEnabled: Boolean = true,
    val watchEnabled: Boolean = true,
    val blogsEnabled: Boolean = true,
    val forumsEnabled: Boolean = true,
    val jobsEnabled: Boolean = true,
    val coursesEnabled: Boolean = true,
    val fundingEnabled: Boolean = true,
    val offersEnabled: Boolean = true,
    val moviesEnabled: Boolean = true,
    val gamesEnabled: Boolean = true,
    val directoryEnabled: Boolean = true,
    val liveEnabled: Boolean = true,
    val supportEnabled: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val authorVerified: Boolean = false,
    val postType: String = "text",
    val text: String = "",
    val mediaUrl: String = "",
    val patternId: Long = 0L,
    val feeling: String = "",
    val location: String = "",
    val privacy: String = "public",
    val hashtags: List<String> = emptyList(),
    val pollOptions: List<String> = emptyList(),
    val pollVotes: List<Long> = emptyList(),
    val pollVoterIds: List<String> = emptyList(),
    val userReactions: Map<String, String> = emptyMap(),
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    val viewsCount: Long = 0L,
    val pinned: Boolean = false,
    val boosted: Boolean = false,
    val published: Boolean = true,
    val scheduledForMillis: Long = 0L,
    val communityId: String = "",
    val communityName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val text: String = "",
    val visibility: String = "public",
    val likedBy: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoryItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val text: String = "",
    val mediaUrl: String = "",
    val bgColorHex: String = "#5E72E4",
    val visibility: String = "public",
    val viewerIds: List<String> = emptyList(),
    val expiresAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendRequestItem(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatar: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConversationItem(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val title: String = "",
    val groupChat: Boolean = false,
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val typingUserIds: List<String> = emptyList(),
    val seenBy: List<String> = emptyList(),
    val unreadFor: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageItem(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val participantIds: List<String> = emptyList(),
    val text: String = "",
    val mediaUrl: String = "",
    val voiceDurationSec: Long = 0L,
    val reactions: Map<String, String> = emptyMap(),
    val deleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CallLogItem(
    @DocumentId val id: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val participantIds: List<String> = emptyList(),
    val callType: String = "audio",
    val status: String = "ended",
    val durationSec: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotificationItem(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val actorAvatar: String = "",
    val type: String = "",
    val message: String = "",
    val targetId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MeritAwardItem(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val category: String = "Collaboration",
    val points: Long = 1L,
    val note: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityItem(
    @DocumentId val id: String = "",
    val kind: String = "page",
    val ownerId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val category: String = "General",
    val description: String = "",
    val coverUrl: String = "",
    val location: String = "",
    val eventDateText: String = "",
    val privacy: String = "public",
    val visibility: String = "public",
    val verified: Boolean = false,
    val boosted: Boolean = false,
    val memberIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MarketplaceProduct(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val title: String = "",
    val category: String = "General",
    val description: String = "",
    val price: Double = 0.0,
    val currency: String = "$",
    val condition: String = "new",
    val location: String = "",
    val imageUrl: String = "",
    val stock: Long = 1L,
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MarketplaceOrder(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val quantity: Long = 1L,
    val totalAmount: Double = 0.0,
    val shippingAddress: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransactionItem(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val type: String = "transfer",
    val amount: Double = 0.0,
    val note: String = "",
    val claimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequestItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val amount: Double = 0.0,
    val method: String = "bank",
    val accountDetails: String = "",
    val status: String = "pending",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProPackageItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val periodDays: Long = 30L,
    val verifiedBadge: Boolean = true,
    val boostQuota: Long = 5L,
    val features: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdCampaignItem(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val targetUrl: String = "",
    val ctaLabel: String = "تعرّف أكثر",
    val targetAudience: String = "الكل",
    val durationDays: Long = 7L,
    val budget: Double = 10.0,
    val placement: String = "feed",
    val status: String = "pending",
    val clicks: Long = 0L,
    val views: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MonetizationPlanItem(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val title: String = "",
    val priceMonthly: Double = 0.0,
    val perks: String = "",
    val subscribersCount: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HubItem(
    @DocumentId val id: String = "",
    val kind: String = "blog",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val category: String = "General",
    val summary: String = "",
    val body: String = "",
    val mediaUrl: String = "",
    val location: String = "",
    val priceOrGoal: Double = 0.0,
    val raisedAmount: Double = 0.0,
    val discountPercent: Long = 0L,
    val couponCode: String = "",
    val externalUrl: String = "",
    val status: String = "active",
    val pinned: Boolean = false,
    val viewsCount: Long = 0L,
    val repliesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HubEntryItem(
    @DocumentId val id: String = "",
    val itemId: String = "",
    val itemOwnerId: String = "",
    val userId: String = "",
    val userName: String = "",
    val entryType: String = "reply",
    val visibility: String = "public",
    val text: String = "",
    val amount: Double = 0.0,
    val status: String = "submitted",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VerificationRequestItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val fullName: String = "",
    val documentInfo: String = "",
    val reason: String = "",
    val status: String = "pending",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportItem(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val targetType: String = "post",
    val targetId: String = "",
    val reason: String = "",
    val status: String = "open",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicketItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val subject: String = "",
    val category: String = "General",
    val message: String = "",
    val status: String = "open",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContactMessageItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "new",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryItem(
    @DocumentId val id: String = "",
    val module: String = "marketplace",
    val name: String = "",
    val description: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaticPageItem(
    @DocumentId val id: String = "",
    val slug: String = "",
    val title: String = "",
    val content: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
