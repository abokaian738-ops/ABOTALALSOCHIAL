package com.example.data.repository

import com.example.data.firestore.OperationType
import com.example.data.firestore.handleFirestoreError
import com.example.data.model.AdCampaignItem
import com.example.data.model.AppNotificationItem
import com.example.data.model.CallLogItem
import com.example.data.model.ChatMessageItem
import com.example.data.model.ConversationItem
import com.example.data.model.MarketplaceOrder
import com.example.data.model.MarketplaceProduct
import com.example.data.model.MonetizationPlanItem
import com.example.data.model.ProPackageItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CommerceAndMessagingRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeActiveProducts(uid: String): Flow<List<MarketplaceProduct>> {
        val activeFlow = db.collection("products")
            .whereEqualTo("status", "active")
            .snapshots()
            .map { it.toObjects(MarketplaceProduct::class.java, ServerTimestampBehavior.ESTIMATE) }
        val mineFlow = db.collection("products")
            .whereEqualTo("sellerId", uid)
            .snapshots()
            .map { it.toObjects(MarketplaceProduct::class.java, ServerTimestampBehavior.ESTIMATE) }
        return combine(activeFlow, mineFlow) { active, mine ->
            (active + mine).distinctBy { it.id }
                .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
        }
    }

    fun observeMyOrders(uid: String): Flow<List<MarketplaceOrder>> {
        val buyerFlow = db.collection("orders")
            .whereEqualTo("buyerId", uid)
            .snapshots()
            .map { it.toObjects(MarketplaceOrder::class.java, ServerTimestampBehavior.ESTIMATE) }
        val sellerFlow = db.collection("orders")
            .whereEqualTo("sellerId", uid)
            .snapshots()
            .map { it.toObjects(MarketplaceOrder::class.java, ServerTimestampBehavior.ESTIMATE) }
        return combine(buyerFlow, sellerFlow) { bought, sold ->
            (bought + sold).distinctBy { it.id }
                .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
        }
    }

    fun observeWalletTransactions(uid: String): Flow<List<WalletTransactionItem>> {
        val sentFlow = db.collection("wallet_transactions")
            .whereEqualTo("senderId", uid)
            .snapshots()
            .map { it.toObjects(WalletTransactionItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        val receivedFlow = db.collection("wallet_transactions")
            .whereEqualTo("receiverId", uid)
            .snapshots()
            .map { it.toObjects(WalletTransactionItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        return combine(sentFlow, receivedFlow) { sent, recv ->
            (sent + recv).distinctBy { it.id }
                .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
        }
    }

    fun observeMyWithdrawals(uid: String): Flow<List<WithdrawalRequestItem>> =
        db.collection("withdrawals")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequestItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeActivePackages(): Flow<List<ProPackageItem>> =
        db.collection("packages")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(ProPackageItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.price }
            }

    fun observeAdsCampaigns(uid: String): Flow<List<AdCampaignItem>> {
        val activeFlow = db.collection("ads_campaigns")
            .whereEqualTo("status", "active")
            .snapshots()
            .map { it.toObjects(AdCampaignItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        val mineFlow = db.collection("ads_campaigns")
            .whereEqualTo("ownerId", uid)
            .snapshots()
            .map { it.toObjects(AdCampaignItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        return combine(activeFlow, mineFlow) { active, mine ->
            (active + mine).distinctBy { it.id }
                .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
        }
    }

    fun observeMonetizationPlans(): Flow<List<MonetizationPlanItem>> =
        db.collection("monetization_plans")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(MonetizationPlanItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeConversations(uid: String): Flow<List<ConversationItem>> =
        db.collection("conversations")
            .whereArrayContains("participantIds", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ConversationItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.updatedAt ?: it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeMessages(convId: String, uid: String): Flow<List<ChatMessageItem>> =
        db.collection("conversations").document(convId).collection("messages")
            .whereArrayContains("participantIds", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatMessageItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeCalls(uid: String): Flow<List<CallLogItem>> =
        db.collection("calls")
            .whereArrayContains("participantIds", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(CallLogItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeNotifications(uid: String): Flow<List<AppNotificationItem>> =
        db.collection("notifications")
            .whereEqualTo("recipientId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(AppNotificationItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    suspend fun createProduct(
        seller: UserPublic,
        title: String,
        category: String,
        description: String,
        price: Double,
        currency: String,
        condition: String,
        location: String,
        stock: Long
    ): Result<Unit> = runMutation(OperationType.CREATE, "products") {
        val uid = requireUserId()
        require(title.trim().length >= 2) { "Title must be at least 2 characters" }
        db.collection("products").document().set(
            mapOf(
                "sellerId" to uid,
                "sellerName" to seller.fullName.take(80),
                "title" to title.trim().take(120),
                "category" to category.trim().take(60),
                "description" to description.trim().take(2000),
                "price" to price.coerceAtLeast(0.0),
                "currency" to currency.take(10),
                "condition" to condition.take(30),
                "location" to location.trim().take(120),
                "imageUrl" to "",
                "stock" to stock.coerceAtLeast(1L),
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun placeOrder(
        buyer: UserPublic,
        buyerPrivate: UserPrivate,
        product: MarketplaceProduct,
        quantity: Long,
        shippingAddress: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "orders") {
        val uid = requireUserId()
        require(product.sellerId != uid) { "Cannot order your own listing" }
        require(product.stock >= quantity && quantity >= 1L) { "Requested quantity unavailable" }
        val total = product.price * quantity
        require(buyerPrivate.walletBalance >= total) { "Insufficient wallet balance for checkout" }

        val orderRef = db.collection("orders").document()
        orderRef.set(
            mapOf(
                "productId" to product.id,
                "productTitle" to product.title.take(120),
                "buyerId" to uid,
                "buyerName" to buyer.fullName.take(80),
                "sellerId" to product.sellerId,
                "sellerName" to product.sellerName.take(80),
                "quantity" to quantity,
                "totalAmount" to total,
                "shippingAddress" to shippingAddress.trim().take(300),
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("users").document(uid).update(
            mapOf(
                "walletBalance" to FieldValue.increment(-total),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        val nextStock = (product.stock - quantity).coerceAtLeast(0L)
        db.collection("products").document(product.id).update(
            mapOf(
                "stock" to nextStock,
                "status" to if (nextStock == 0L) "sold" else "active",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("wallet_transactions").document().set(
            mapOf(
                "senderId" to uid,
                "senderName" to buyer.fullName.take(80),
                "receiverId" to product.sellerId,
                "receiverName" to product.sellerName.take(80),
                "type" to "order",
                "amount" to total,
                "note" to "Order for ${product.title} (x$quantity)".take(300),
                "claimed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("notifications").document().set(
            mapOf(
                "recipientId" to product.sellerId,
                "actorId" to uid,
                "actorName" to buyer.fullName.take(80),
                "actorAvatar" to buyer.avatarUrl.take(500),
                "type" to "order",
                "message" to "${buyer.fullName} ordered ${product.title} (x$quantity)",
                "targetId" to orderRef.id,
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updateOrderStatus(order: MarketplaceOrder, newStatus: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "orders/${order.id}") {
            requireUserId()
            db.collection("orders").document(order.id).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun claimIncomingTransfers(uid: String, transactions: List<WalletTransactionItem>): Result<Int> {
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid)
            val unclaimed = transactions.filter { it.receiverId == uid && !it.claimed && it.amount > 0.0 }
            if (unclaimed.isEmpty()) return Result.success(0)
            var totalClaimed = 0.0
            unclaimed.forEach { tx ->
                db.collection("wallet_transactions").document(tx.id).update(
                    mapOf("claimed" to true, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
                totalClaimed += tx.amount
            }
            if (totalClaimed > 0.0) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "walletBalance" to FieldValue.increment(totalClaimed),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(unclaimed.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "wallet_transactions")
            Result.failure(e)
        }
    }

    suspend fun sendWalletTransfer(
        sender: UserPublic,
        senderPrivate: UserPrivate,
        receiver: UserPublic,
        amount: Double,
        note: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "wallet_transactions") {
        val uid = requireUserId()
        require(receiver.userId != uid) { "Cannot transfer to yourself" }
        require(amount > 0.0 && senderPrivate.walletBalance >= amount) { "Insufficient wallet balance" }
        db.collection("users").document(uid).update(
            mapOf(
                "walletBalance" to FieldValue.increment(-amount),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        val txRef = db.collection("wallet_transactions").document()
        txRef.set(
            mapOf(
                "senderId" to uid,
                "senderName" to sender.fullName.take(80),
                "receiverId" to receiver.userId,
                "receiverName" to receiver.fullName.take(80),
                "type" to "transfer",
                "amount" to amount,
                "note" to note.trim().take(300),
                "claimed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("notifications").document().set(
            mapOf(
                "recipientId" to receiver.userId,
                "actorId" to uid,
                "actorName" to sender.fullName.take(80),
                "actorAvatar" to sender.avatarUrl.take(500),
                "type" to "wallet",
                "message" to "${sender.fullName} sent you $amount via Wallet. Open Wallet to claim.",
                "targetId" to txRef.id,
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun convertPointsToWallet(
        userPrivate: UserPrivate,
        pointsToConvert: Long,
        pointsPerCurrency: Long = 100L
    ): Result<Unit> =
        runMutation(OperationType.UPDATE, "users/${userPrivate.userId}") {
            val uid = requireUserId()
            val rate = pointsPerCurrency.coerceAtLeast(1L)
            require(pointsToConvert >= rate && userPrivate.pointsBalance >= pointsToConvert) {
                "Minimum $rate points required"
            }
            val cashValue = pointsToConvert.toDouble() / rate.toDouble()
            db.collection("users").document(uid).update(
                mapOf(
                    "pointsBalance" to FieldValue.increment(-pointsToConvert),
                    "walletBalance" to FieldValue.increment(cashValue),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun submitWithdrawal(
        user: UserPublic,
        userPrivate: UserPrivate,
        amount: Double,
        method: String,
        accountDetails: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "withdrawals") {
        val uid = requireUserId()
        require(amount > 0.0 && userPrivate.walletBalance >= amount) { "Insufficient wallet balance" }
        require(accountDetails.trim().length >= 3) { "Account details required" }
        db.collection("users").document(uid).update(
            mapOf(
                "walletBalance" to FieldValue.increment(-amount),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("withdrawals").document().set(
            mapOf(
                "userId" to uid,
                "username" to user.username.take(60),
                "amount" to amount,
                "method" to method.take(40),
                "accountDetails" to accountDetails.trim().take(300),
                "status" to "pending",
                "adminNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun createAdCampaign(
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
    ): Result<Unit> = runMutation(OperationType.CREATE, "ads_campaigns") {
        val uid = requireUserId()
        require(title.trim().length >= 2 && budget >= 1.0) { "Enter valid title and budget >= 1" }
        require(ownerPrivate.walletBalance >= budget) { "Insufficient wallet balance for ad budget" }
        db.collection("users").document(uid).update(
            mapOf(
                "walletBalance" to FieldValue.increment(-budget),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("ads_campaigns").document().set(
            mapOf(
                "ownerId" to uid,
                "ownerName" to owner.fullName.take(80),
                "title" to title.trim().take(120),
                "description" to description.trim().take(600),
                "imageUrl" to imageUrl.trim().take(1000),
                "targetUrl" to targetUrl.trim().take(500),
                "ctaLabel" to ctaLabel.trim().ifBlank { "تعرّف أكثر" }.take(40),
                "targetAudience" to targetAudience.trim().ifBlank { "الكل" }.take(160),
                "durationDays" to durationDays.coerceIn(1L, 365L),
                "budget" to budget,
                "placement" to placement.take(40),
                "status" to "pending",
                "clicks" to 0L,
                "views" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun toggleAdOwnerStatus(ad: AdCampaignItem): Result<Unit> =
        runMutation(OperationType.UPDATE, "ads_campaigns/${ad.id}") {
            val uid = requireUserId()
            require(ad.ownerId == uid)
            val nextStatus = if (ad.status == "active") "paused" else "active"
            require(ad.status in listOf("active", "paused")) { "Pending or rejected ads cannot be toggled" }
            db.collection("ads_campaigns").document(ad.id).update(
                mapOf("status" to nextStatus, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun recordAdInteraction(adId: String, isClick: Boolean): Result<Unit> =
        runMutation(OperationType.UPDATE, "ads_campaigns/$adId") {
            requireUserId()
            val field = if (isClick) "clicks" else "views"
            db.collection("ads_campaigns").document(adId).update(
                mapOf(field to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun createMonetizationPlan(
        creator: UserPublic,
        title: String,
        priceMonthly: Double,
        perks: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "monetization_plans") {
        val uid = requireUserId()
        require(title.trim().length >= 2 && priceMonthly >= 0.0) { "Valid title and price required" }
        db.collection("monetization_plans").document().set(
            mapOf(
                "creatorId" to uid,
                "creatorName" to creator.fullName.take(80),
                "title" to title.trim().take(100),
                "priceMonthly" to priceMonthly,
                "perks" to perks.trim().take(500),
                "subscribersCount" to 0L,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun subscribeToMonetizationPlan(
        subscriber: UserPublic,
        subscriberPrivate: UserPrivate,
        plan: MonetizationPlanItem
    ): Result<Unit> = runMutation(OperationType.UPDATE, "monetization_plans/${plan.id}") {
        val uid = requireUserId()
        require(plan.creatorId != uid) { "Cannot subscribe to your own plan" }
        require(subscriberPrivate.walletBalance >= plan.priceMonthly) { "Insufficient wallet balance" }
        if (plan.priceMonthly > 0.0) {
            db.collection("users").document(uid).update(
                mapOf(
                    "walletBalance" to FieldValue.increment(-plan.priceMonthly),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("wallet_transactions").document().set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to subscriber.fullName.take(80),
                    "receiverId" to plan.creatorId,
                    "receiverName" to plan.creatorName.take(80),
                    "type" to "monetization",
                    "amount" to plan.priceMonthly,
                    "note" to "Subscription: ${plan.title}".take(300),
                    "claimed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        db.collection("monetization_plans").document(plan.id).update(
            mapOf(
                "subscribersCount" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun requestProPackage(
        buyer: UserPublic,
        buyerPrivate: UserPrivate,
        pkg: ProPackageItem
    ): Result<Unit> = runMutation(OperationType.CREATE, "support_tickets") {
        val uid = requireUserId()
        require(buyerPrivate.walletBalance >= pkg.price) { "Insufficient wallet balance for ${pkg.name}" }
        if (pkg.price > 0.0) {
            db.collection("users").document(uid).update(
                mapOf(
                    "walletBalance" to FieldValue.increment(-pkg.price),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("wallet_transactions").document().set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to buyer.fullName.take(80),
                    "receiverId" to "platform",
                    "receiverName" to "Abotalal Social Pro",
                    "type" to "package",
                    "amount" to pkg.price,
                    "note" to "Pro Package: ${pkg.name} (${pkg.periodDays}d)".take(300),
                    "claimed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        db.collection("support_tickets").document().set(
            mapOf(
                "userId" to uid,
                "userName" to buyer.fullName.take(80),
                "subject" to "Pro Upgrade: ${pkg.name}".take(160),
                "category" to "Pro Package",
                "message" to "Package ${pkg.name} (${pkg.periodDays} days, ${pkg.boostQuota} boosts). Features: ${pkg.features}".take(2000),
                "status" to "open",
                "adminReply" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun startOrGetConversation(
        me: UserPublic,
        peer: UserPublic,
        existingConversations: List<ConversationItem>
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val existing = existingConversations.firstOrNull {
                !it.groupChat && it.participantIds.contains(uid) && it.participantIds.contains(peer.userId)
            }
            if (existing != null) return Result.success(existing.id)
            val convRef = db.collection("conversations").document()
            convRef.set(
                mapOf(
                    "participantIds" to listOf(uid, peer.userId),
                    "participantNames" to mapOf(uid to me.fullName, peer.userId to peer.fullName),
                    "title" to "",
                    "groupChat" to false,
                    "lastMessage" to "",
                    "lastSenderId" to uid,
                    "typingUserIds" to emptyList<String>(),
                    "seenBy" to listOf(uid),
                    "unreadFor" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(convRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "conversations")
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        conversation: ConversationItem,
        sender: UserPublic,
        text: String,
        mediaUrl: String = "",
        voiceDurationSec: Long = 0L
    ): Result<Unit> = runMutation(OperationType.CREATE, "conversations/${conversation.id}/messages") {
        val uid = requireUserId()
        require(text.isNotBlank() || mediaUrl.isNotBlank() || voiceDurationSec > 0L)
        val preview = when {
            voiceDurationSec > 0L -> "Voice note (${voiceDurationSec}s)"
            mediaUrl.isNotBlank() && text.isBlank() -> "Sent an attachment"
            else -> text.trim()
        }.take(500)
        db.collection("conversations").document(conversation.id).collection("messages").document().set(
            mapOf(
                "conversationId" to conversation.id,
                "senderId" to uid,
                "senderName" to sender.fullName.take(80),
                "participantIds" to conversation.participantIds,
                "text" to text.trim().take(2000),
                "mediaUrl" to mediaUrl.trim().take(1000),
                "voiceDurationSec" to voiceDurationSec,
                "reactions" to emptyMap<String, String>(),
                "deleted" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        val others = conversation.participantIds.filter { it != uid }
        db.collection("conversations").document(conversation.id).update(
            mapOf(
                "lastMessage" to preview,
                "lastSenderId" to uid,
                "seenBy" to listOf(uid),
                "unreadFor" to others,
                "typingUserIds" to FieldValue.arrayRemove(uid),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun markConversationSeen(conversation: ConversationItem): Result<Unit> =
        runMutation(OperationType.UPDATE, "conversations/${conversation.id}") {
            val uid = requireUserId()
            if (uid in conversation.unreadFor || uid !in conversation.seenBy) {
                db.collection("conversations").document(conversation.id).update(
                    mapOf(
                        "seenBy" to FieldValue.arrayUnion(uid),
                        "unreadFor" to FieldValue.arrayRemove(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun reactToMessage(convId: String, message: ChatMessageItem, emoji: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "conversations/$convId/messages/${message.id}") {
            val uid = requireUserId()
            val updated = message.reactions.toMutableMap()
            if (updated[uid] == emoji) updated.remove(uid) else updated[uid] = emoji
            db.collection("conversations").document(convId).collection("messages").document(message.id).update(
                mapOf(
                    "reactions" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun deleteMessage(convId: String, msgId: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "conversations/$convId/messages/$msgId") {
            requireUserId()
            db.collection("conversations").document(convId).collection("messages").document(msgId).update(
                mapOf(
                    "text" to "",
                    "deleted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun createCallLog(caller: UserPublic, receiver: UserPublic, callType: String): Result<Unit> =
        runMutation(OperationType.CREATE, "calls") {
            val uid = requireUserId()
            db.collection("calls").document().set(
                mapOf(
                    "callerId" to uid,
                    "callerName" to caller.fullName.take(80),
                    "receiverId" to receiver.userId,
                    "receiverName" to receiver.fullName.take(80),
                    "participantIds" to listOf(uid, receiver.userId),
                    "callType" to callType,
                    "status" to "ringing",
                    "durationSec" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun markNotificationRead(notifId: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "notifications/$notifId") {
            requireUserId()
            db.collection("notifications").document(notifId).update(
                mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun markAllNotificationsRead(notifications: List<AppNotificationItem>): Result<Unit> =
        runMutation(OperationType.UPDATE, "notifications") {
            requireUserId()
            notifications.filter { !it.read }.forEach { notif ->
                db.collection("notifications").document(notif.id).update(
                    mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())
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
