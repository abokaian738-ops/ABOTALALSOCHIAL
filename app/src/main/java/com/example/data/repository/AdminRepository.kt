package com.example.data.repository

import com.example.data.firestore.OperationType
import com.example.data.firestore.handleFirestoreError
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
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Admin must be signed in with Google.")

    fun observeAllUsersAdmin(): Flow<List<UserPublic>> =
        db.collection("users_public").snapshots()
            .map { it.toObjects(UserPublic::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAllUsersPrivateAdmin(): Flow<List<UserPrivate>> =
        db.collection("users").snapshots()
            .map { it.toObjects(UserPrivate::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAllAdmins(): Flow<List<AdminRecord>> =
        db.collection("admins").snapshots()
            .map { it.toObjects(AdminRecord::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAllPostsAdmin(): Flow<List<PostItem>> =
        db.collection("posts").snapshots()
            .map { snap ->
                snap.toObjects(PostItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllReportsAdmin(): Flow<List<ReportItem>> =
        db.collection("reports").snapshots()
            .map { snap ->
                snap.toObjects(ReportItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllVerificationRequestsAdmin(): Flow<List<VerificationRequestItem>> =
        db.collection("verification_requests").snapshots()
            .map { snap ->
                snap.toObjects(VerificationRequestItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllCommunitiesAdmin(): Flow<List<CommunityItem>> =
        db.collection("communities").snapshots()
            .map { it.toObjects(CommunityItem::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAllOrdersAdmin(): Flow<List<MarketplaceOrder>> =
        db.collection("orders").snapshots()
            .map { snap ->
                snap.toObjects(MarketplaceOrder::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllWithdrawalsAdmin(): Flow<List<WithdrawalRequestItem>> =
        db.collection("withdrawals").snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequestItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllWalletTransactionsAdmin(): Flow<List<WalletTransactionItem>> =
        db.collection("wallet_transactions").snapshots()
            .map { snap ->
                snap.toObjects(WalletTransactionItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllPackagesAdmin(): Flow<List<ProPackageItem>> =
        db.collection("packages").snapshots()
            .map { it.toObjects(ProPackageItem::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAllAdsAdmin(): Flow<List<AdCampaignItem>> =
        db.collection("ads_campaigns").snapshots()
            .map { snap ->
                snap.toObjects(AdCampaignItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllSupportTicketsAdmin(): Flow<List<SupportTicketItem>> =
        db.collection("support_tickets").snapshots()
            .map { snap ->
                snap.toObjects(SupportTicketItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllContactMessagesAdmin(): Flow<List<ContactMessageItem>> =
        db.collection("contact_messages").snapshots()
            .map { snap ->
                snap.toObjects(ContactMessageItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeAllCategoriesAdmin(): Flow<List<CategoryItem>> =
        db.collection("categories").snapshots()
            .map { it.toObjects(CategoryItem::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAllStaticPagesAdmin(): Flow<List<StaticPageItem>> =
        db.collection("static_pages").snapshots()
            .map { it.toObjects(StaticPageItem::class.java, ServerTimestampBehavior.ESTIMATE) }

    suspend fun saveSiteSettings(settings: SiteSettings): Result<Unit> =
        runMutation(OperationType.WRITE, "site_settings/global") {
            val uid = requireUserId()
            val ref = db.collection("site_settings").document("global")
            val exists = ref.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "siteTitle" to settings.siteTitle.trim().ifBlank { "ABOTALAL" }.take(80),
                "siteTagline" to settings.siteTagline.trim().take(200),
                "footerText" to settings.footerText.trim().take(200),
                "logoUrl" to settings.logoUrl.trim().take(500),
                "siteEmail" to settings.siteEmail.trim().take(160),
                "currencySymbol" to settings.currencySymbol.trim().ifBlank { "$" }.take(10),
                "fontFamilyKey" to settings.fontFamilyKey.trim().ifBlank { "cairo" }.take(40),
                "customFontName" to settings.customFontName.trim().take(100),
                "primaryColorHex" to settings.primaryColorHex.trim().ifBlank { "#1565C0" }.take(20),
                "secondaryColorHex" to settings.secondaryColorHex.trim().ifBlank { "#D32F2F" }.take(20),
                "backgroundColorHex" to settings.backgroundColorHex.trim().ifBlank { "#F4F7FC" }.take(20),
                "surfaceColorHex" to settings.surfaceColorHex.trim().ifBlank { "#FFFFFF" }.take(20),
                "registrationOpen" to settings.registrationOpen,
                "emailVerificationRequired" to settings.emailVerificationRequired,
                "maintenanceMode" to settings.maintenanceMode,
                "censoredWords" to settings.censoredWords.take(1000),
                "maxPostLength" to settings.maxPostLength.coerceIn(200L, 5000L),
                "pointsPerCurrency" to settings.pointsPerCurrency.coerceAtLeast(1L),
                "minWithdrawal" to settings.minWithdrawal.coerceAtLeast(1.0),
                "transferFeePercent" to settings.transferFeePercent.coerceIn(0.0, 50.0),
                "welcomeBonus" to settings.welcomeBonus.coerceIn(0.0, 1000.0),
                "storiesEnabled" to settings.storiesEnabled,
                "friendSuggestionsEnabled" to settings.friendSuggestionsEnabled,
                "reactionsEnabled" to settings.reactionsEnabled,
                "walletEnabled" to settings.walletEnabled,
                "pointsEnabled" to settings.pointsEnabled,
                "meritsEnabled" to settings.meritsEnabled,
                "adsEnabled" to settings.adsEnabled,
                "packagesEnabled" to settings.packagesEnabled,
                "marketplaceEnabled" to settings.marketplaceEnabled,
                "reelsEnabled" to settings.reelsEnabled,
                "watchEnabled" to settings.watchEnabled,
                "blogsEnabled" to settings.blogsEnabled,
                "forumsEnabled" to settings.forumsEnabled,
                "jobsEnabled" to settings.jobsEnabled,
                "coursesEnabled" to settings.coursesEnabled,
                "fundingEnabled" to settings.fundingEnabled,
                "offersEnabled" to settings.offersEnabled,
                "moviesEnabled" to settings.moviesEnabled,
                "gamesEnabled" to settings.gamesEnabled,
                "directoryEnabled" to settings.directoryEnabled,
                "liveEnabled" to settings.liveEnabled,
                "supportEnabled" to settings.supportEnabled,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
        }

    suspend fun adminUpdateUser(
        targetUid: String,
        verified: Boolean,
        banned: Boolean,
        proPackage: String,
        walletBalanceDelta: Double,
        pointsDelta: Long,
        meritsDelta: Long,
        targetName: String = "Member",
        auditNote: String = "Admin wallet adjustment"
    ): Result<Unit> = runMutation(OperationType.UPDATE, "users_public/$targetUid") {
        val adminUid = requireUserId()
        db.collection("users_public").document(targetUid).update(
            mapOf(
                "verified" to verified,
                "banned" to banned,
                "proPackage" to proPackage.take(60),
                "meritsBalance" to FieldValue.increment(meritsDelta),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        if (walletBalanceDelta != 0.0 || pointsDelta != 0L) {
            db.collection("users").document(targetUid).update(
                mapOf(
                    "walletBalance" to FieldValue.increment(walletBalanceDelta),
                    "pointsBalance" to FieldValue.increment(pointsDelta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        if (walletBalanceDelta != 0.0) {
            val isCredit = walletBalanceDelta > 0.0
            db.collection("wallet_transactions").document().set(
                mapOf(
                    "senderId" to if (isCredit) adminUid else targetUid,
                    "senderName" to if (isCredit) "ABOTALAL Admin" else targetName.take(80),
                    "receiverId" to if (isCredit) targetUid else adminUid,
                    "receiverName" to if (isCredit) targetName.take(80) else "ABOTALAL Admin",
                    "type" to if (isCredit) "admin_credit" else "admin_deduct",
                    "amount" to kotlin.math.abs(walletBalanceDelta),
                    "note" to auditNote.trim().ifBlank { "Admin adjustment" }.take(300),
                    "claimed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun grantAdminRole(targetUid: String, email: String, role: String): Result<Unit> =
        runMutation(OperationType.CREATE, "admins/$targetUid") {
            val uid = requireUserId()
            db.collection("admins").document(targetUid).set(
                mapOf(
                    "userId" to targetUid,
                    "email" to email.trim().take(160),
                    "role" to role,
                    "addedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun revokeAdminRole(targetUid: String): Result<Unit> =
        runMutation(OperationType.DELETE, "admins/$targetUid") {
            requireUserId()
            db.collection("admins").document(targetUid).delete().await()
        }

    suspend fun adminPinOrBoostPost(postId: String, pinned: Boolean, boosted: Boolean): Result<Unit> =
        runMutation(OperationType.UPDATE, "posts/$postId") {
            requireUserId()
            db.collection("posts").document(postId).update(
                mapOf(
                    "pinned" to pinned,
                    "boosted" to boosted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun adminDeletePost(postId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "posts/$postId") {
            requireUserId()
            db.collection("posts").document(postId).delete().await()
        }

    suspend fun adminResolveReport(report: ReportItem, status: String, adminNote: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "reports/${report.id}") {
            requireUserId()
            db.collection("reports").document(report.id).update(
                mapOf(
                    "status" to status,
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun adminReviewVerification(
        req: VerificationRequestItem,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> = runMutation(OperationType.UPDATE, "verification_requests/${req.id}") {
        val uid = requireUserId()
        val newStatus = if (approve) "approved" else "declined"
        db.collection("verification_requests").document(req.id).update(
            mapOf(
                "status" to newStatus,
                "adminNote" to adminNote.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        if (approve) {
            db.collection("users_public").document(req.userId).update(
                mapOf(
                    "verified" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        db.collection("notifications").document().set(
            mapOf(
                "recipientId" to req.userId,
                "actorId" to uid,
                "actorName" to "Admin",
                "actorAvatar" to "",
                "type" to "verification",
                "message" to if (approve) "Your verification badge request was approved!" else "Your verification request was declined: $adminNote",
                "targetId" to req.id,
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun adminVerifyCommunity(communityId: String, verified: Boolean, boosted: Boolean): Result<Unit> =
        runMutation(OperationType.UPDATE, "communities/$communityId") {
            requireUserId()
            db.collection("communities").document(communityId).update(
                mapOf(
                    "verified" to verified,
                    "boosted" to boosted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun adminDeleteCommunity(communityId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "communities/$communityId") {
            requireUserId()
            db.collection("communities").document(communityId).delete().await()
        }

    suspend fun adminProcessWithdrawal(wd: WithdrawalRequestItem, status: String, adminNote: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "withdrawals/${wd.id}") {
            requireUserId()
            db.collection("withdrawals").document(wd.id).update(
                mapOf(
                    "status" to status,
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (status == "declined") {
                db.collection("users").document(wd.userId).update(
                    mapOf(
                        "walletBalance" to FieldValue.increment(wd.amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun adminSavePackage(
        name: String,
        price: Double,
        periodDays: Long,
        verifiedBadge: Boolean,
        boostQuota: Long,
        features: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "packages") {
        requireUserId()
        db.collection("packages").document().set(
            mapOf(
                "name" to name.trim().take(80),
                "price" to price.coerceAtLeast(0.0),
                "periodDays" to periodDays.coerceAtLeast(1L),
                "verifiedBadge" to verifiedBadge,
                "boostQuota" to boostQuota.coerceAtLeast(0L),
                "features" to features.trim().take(500),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun adminDeletePackage(pkgId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "packages/$pkgId") {
            requireUserId()
            db.collection("packages").document(pkgId).delete().await()
        }

    suspend fun adminUpdateAdStatus(adId: String, status: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "ads_campaigns/$adId") {
            requireUserId()
            db.collection("ads_campaigns").document(adId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun adminReplySupportTicket(ticketId: String, status: String, reply: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "support_tickets/$ticketId") {
            requireUserId()
            db.collection("support_tickets").document(ticketId).update(
                mapOf(
                    "status" to status,
                    "adminReply" to reply.trim().take(2000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun adminMarkContactReviewed(msgId: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "contact_messages/$msgId") {
            requireUserId()
            db.collection("contact_messages").document(msgId).update(
                mapOf("status" to "reviewed", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun adminSaveCategory(module: String, name: String, description: String): Result<Unit> =
        runMutation(OperationType.CREATE, "categories") {
            requireUserId()
            db.collection("categories").document().set(
                mapOf(
                    "module" to module.trim().take(40),
                    "name" to name.trim().take(80),
                    "description" to description.trim().take(300),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun adminDeleteCategory(catId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "categories/$catId") {
            requireUserId()
            db.collection("categories").document(catId).delete().await()
        }

    suspend fun adminSaveStaticPage(slug: String, title: String, content: String): Result<Unit> =
        runMutation(OperationType.CREATE, "static_pages") {
            requireUserId()
            val docId = slug.trim().lowercase().replace(Regex("[^a-z0-9_\\-]+"), "_").take(80)
            db.collection("static_pages").document(docId).set(
                mapOf(
                    "slug" to docId,
                    "title" to title.trim().take(120),
                    "content" to content.trim().take(10000),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun adminDeleteStaticPage(pageId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "static_pages/$pageId") {
            requireUserId()
            db.collection("static_pages").document(pageId).delete().await()
        }

    suspend fun adminBroadcastAnnouncement(message: String, targetUserIds: List<String>): Result<Unit> =
        runMutation(OperationType.CREATE, "notifications") {
            val uid = requireUserId()
            require(message.trim().isNotBlank()) { "Announcement message required" }
            targetUserIds.forEach { targetUid ->
                db.collection("notifications").document().set(
                    mapOf(
                        "recipientId" to targetUid,
                        "actorId" to uid,
                        "actorName" to "System Admin",
                        "actorAvatar" to "",
                        "type" to "announcement",
                        "message" to message.trim().take(400),
                        "targetId" to "announcement",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    private inline fun runMutation(op: OperationType, path: String, block: () -> Unit): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, path)
            Result.failure(e)
        }
    }
}
