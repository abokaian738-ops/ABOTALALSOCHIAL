package com.example.data.repository

import com.example.data.firestore.OperationType
import com.example.data.firestore.handleFirestoreError
import com.example.data.model.CategoryItem
import com.example.data.model.CommunityItem
import com.example.data.model.HubEntryItem
import com.example.data.model.HubItem
import com.example.data.model.MeritAwardItem
import com.example.data.model.PostComment
import com.example.data.model.PostItem
import com.example.data.model.StaticPageItem
import com.example.data.model.StoryItem
import com.example.data.model.SupportTicketItem
import com.example.data.model.UserPublic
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

class FeedAndCommunityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observePosts(uid: String): Flow<List<PostItem>> {
        val publicFlow = db.collection("posts")
            .whereEqualTo("privacy", "public")
            .snapshots()
            .map { it.toObjects(PostItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        val mineFlow = db.collection("posts")
            .whereEqualTo("authorId", uid)
            .snapshots()
            .map { it.toObjects(PostItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        return combine(publicFlow, mineFlow) { pub, mine ->
            (pub + mine)
                .distinctBy { it.id }
                .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
        }
    }

    fun observePostComments(postId: String): Flow<List<PostComment>> =
        db.collection("posts").document(postId).collection("comments")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snap ->
                snap.toObjects(PostComment::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeStories(): Flow<List<StoryItem>> =
        db.collection("stories")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snap ->
                val now = System.currentTimeMillis()
                snap.toObjects(StoryItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .filter { it.expiresAtMillis == 0L || it.expiresAtMillis > now }
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeMerits(): Flow<List<MeritAwardItem>> =
        db.collection("merits")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snap ->
                snap.toObjects(MeritAwardItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeCommunities(): Flow<List<CommunityItem>> =
        db.collection("communities")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snap ->
                snap.toObjects(CommunityItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeHubItems(uid: String): Flow<List<HubItem>> {
        val activeFlow = db.collection("hub_items")
            .whereEqualTo("status", "active")
            .snapshots()
            .map { it.toObjects(HubItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        val mineFlow = db.collection("hub_items")
            .whereEqualTo("authorId", uid)
            .snapshots()
            .map { it.toObjects(HubItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        return combine(activeFlow, mineFlow) { active, mine ->
            (active + mine).distinctBy { it.id }
                .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
        }
    }

    fun observeHubEntries(itemId: String, uid: String, isOwner: Boolean): Flow<List<HubEntryItem>> {
        val publicFlow = db.collection("hub_items").document(itemId).collection("entries")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { it.toObjects(HubEntryItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        val ownerOrApplicantFlow = if (isOwner) {
            db.collection("hub_items").document(itemId).collection("entries")
                .whereEqualTo("itemOwnerId", uid)
                .snapshots()
                .map { it.toObjects(HubEntryItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        } else {
            db.collection("hub_items").document(itemId).collection("entries")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { it.toObjects(HubEntryItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        }
        return combine(publicFlow, ownerOrApplicantFlow) { pub, priv ->
            (pub + priv).distinctBy { it.id }
                .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
        }
    }

    fun observeSupportTickets(uid: String): Flow<List<SupportTicketItem>> =
        db.collection("support_tickets")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(SupportTicketItem::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { (it.createdAt ?: Timestamp(0, 0)).seconds }
            }

    fun observeActiveCategories(): Flow<List<CategoryItem>> =
        db.collection("categories")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap -> snap.toObjects(CategoryItem::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeActiveStaticPages(): Flow<List<StaticPageItem>> =
        db.collection("static_pages")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap -> snap.toObjects(StaticPageItem::class.java, ServerTimestampBehavior.ESTIMATE) }

    suspend fun createPost(
        author: UserPublic,
        postType: String,
        text: String,
        mediaUrl: String,
        patternId: Long,
        feeling: String,
        location: String,
        privacy: String,
        pollOptions: List<String>,
        scheduledForMillis: Long,
        communityId: String = "",
        communityName: String = ""
    ): Result<Unit> = runMutation(OperationType.CREATE, "posts") {
        val uid = requireUserId()
        val hashtags = Regex("#([\\p{L}0-9_]+)").findAll(text)
            .map { it.groupValues[1] }
            .distinct()
            .take(15)
            .toList()
        val cleanPoll = pollOptions.map { it.trim() }.filter { it.isNotBlank() }.take(6)
        val published = scheduledForMillis <= System.currentTimeMillis()
        val postRef = db.collection("posts").document()
        postRef.set(
            mapOf(
                "authorId" to uid,
                "authorName" to author.fullName.take(80),
                "authorAvatar" to author.avatarUrl.take(500),
                "authorVerified" to author.verified,
                "postType" to postType.take(30),
                "text" to text.trim().take(5000),
                "mediaUrl" to mediaUrl.trim().take(1000),
                "patternId" to patternId,
                "feeling" to feeling.trim().take(80),
                "location" to location.trim().take(120),
                "privacy" to privacy,
                "hashtags" to hashtags,
                "pollOptions" to cleanPoll,
                "pollVotes" to List(cleanPoll.size) { 0L },
                "pollVoterIds" to emptyList<String>(),
                "userReactions" to emptyMap<String, String>(),
                "commentsCount" to 0L,
                "sharesCount" to 0L,
                "viewsCount" to 0L,
                "pinned" to false,
                "boosted" to false,
                "published" to published,
                "scheduledForMillis" to scheduledForMillis,
                "communityId" to communityId.take(128),
                "communityName" to communityName.take(100),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("users_public").document(uid).update(
            mapOf(
                "postsCount" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("users").document(uid).update(
            mapOf(
                "pointsBalance" to FieldValue.increment(5L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun reactToPost(post: PostItem, reaction: String, actor: UserPublic): Result<Unit> =
        runMutation(OperationType.UPDATE, "posts/${post.id}") {
            val uid = requireUserId()
            val updated = post.userReactions.toMutableMap()
            if (updated[uid] == reaction) {
                updated.remove(uid)
            } else {
                updated[uid] = reaction
            }
            db.collection("posts").document(post.id).update(
                mapOf(
                    "userReactions" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (post.authorId != uid && updated[uid] != null) {
                db.collection("notifications").document().set(
                    mapOf(
                        "recipientId" to post.authorId,
                        "actorId" to uid,
                        "actorName" to actor.fullName.take(80),
                        "actorAvatar" to actor.avatarUrl.take(500),
                        "type" to "reaction",
                        "message" to "${actor.fullName} reacted ($reaction) to your post",
                        "targetId" to post.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun votePoll(post: PostItem, optionIndex: Int): Result<Unit> =
        runMutation(OperationType.UPDATE, "posts/${post.id}") {
            val uid = requireUserId()
            require(uid !in post.pollVoterIds) { "You have already voted in this poll" }
            require(optionIndex in post.pollOptions.indices)
            val newVotes = post.pollVotes.toMutableList()
            while (newVotes.size < post.pollOptions.size) newVotes.add(0L)
            newVotes[optionIndex] = newVotes[optionIndex] + 1L
            val newVoters = (post.pollVoterIds + uid).distinct()
            db.collection("posts").document(post.id).update(
                mapOf(
                    "pollVotes" to newVotes,
                    "pollVoterIds" to newVoters,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun sharePost(post: PostItem, actor: UserPublic): Result<Unit> =
        runMutation(OperationType.CREATE, "posts") {
            val uid = requireUserId()
            db.collection("posts").document(post.id).update(
                mapOf(
                    "sharesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("posts").document().set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to actor.fullName.take(80),
                    "authorAvatar" to actor.avatarUrl.take(500),
                    "authorVerified" to actor.verified,
                    "postType" to "shared",
                    "text" to "Shared from ${post.authorName}: ${post.text}".take(5000),
                    "mediaUrl" to post.mediaUrl,
                    "patternId" to 0L,
                    "feeling" to "",
                    "location" to "",
                    "privacy" to "public",
                    "hashtags" to post.hashtags.take(15),
                    "pollOptions" to emptyList<String>(),
                    "pollVotes" to emptyList<Long>(),
                    "pollVoterIds" to emptyList<String>(),
                    "userReactions" to emptyMap<String, String>(),
                    "commentsCount" to 0L,
                    "sharesCount" to 0L,
                    "viewsCount" to 0L,
                    "pinned" to false,
                    "boosted" to false,
                    "published" to true,
                    "scheduledForMillis" to 0L,
                    "communityId" to "",
                    "communityName" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun deletePost(postId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "posts/$postId") {
            requireUserId()
            db.collection("posts").document(postId).delete().await()
        }

    suspend fun addComment(post: PostItem, actor: UserPublic, text: String): Result<Unit> =
        runMutation(OperationType.CREATE, "posts/${post.id}/comments") {
            val uid = requireUserId()
            val clean = text.trim()
            require(clean.isNotBlank()) { "Comment cannot be empty" }
            db.collection("posts").document(post.id).collection("comments").document().set(
                mapOf(
                    "postId" to post.id,
                    "authorId" to uid,
                    "authorName" to actor.fullName.take(80),
                    "authorAvatar" to actor.avatarUrl.take(500),
                    "text" to clean.take(1000),
                    "visibility" to "public",
                    "likedBy" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("posts").document(post.id).update(
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (post.authorId != uid) {
                db.collection("notifications").document().set(
                    mapOf(
                        "recipientId" to post.authorId,
                        "actorId" to uid,
                        "actorName" to actor.fullName.take(80),
                        "actorAvatar" to actor.avatarUrl.take(500),
                        "type" to "comment",
                        "message" to "${actor.fullName} commented on your post",
                        "targetId" to post.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun toggleCommentLike(postId: String, comment: PostComment): Result<Unit> =
        runMutation(OperationType.UPDATE, "posts/$postId/comments/${comment.id}") {
            val uid = requireUserId()
            val already = uid in comment.likedBy
            db.collection("posts").document(postId).collection("comments").document(comment.id).update(
                mapOf(
                    "likedBy" to if (already) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun createStory(author: UserPublic, text: String, mediaUrl: String, bgColorHex: String): Result<Unit> =
        runMutation(OperationType.CREATE, "stories") {
            val uid = requireUserId()
            val expires = System.currentTimeMillis() + 24L * 3600L * 1000L
            db.collection("stories").document().set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to author.fullName.take(80),
                    "authorAvatar" to author.avatarUrl.take(500),
                    "text" to text.trim().take(500),
                    "mediaUrl" to mediaUrl.trim().take(1000),
                    "bgColorHex" to bgColorHex.take(20),
                    "visibility" to "public",
                    "viewerIds" to emptyList<String>(),
                    "expiresAtMillis" to expires,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun markStoryViewed(story: StoryItem): Result<Unit> =
        runMutation(OperationType.UPDATE, "stories/${story.id}") {
            val uid = requireUserId()
            if (uid !in story.viewerIds) {
                db.collection("stories").document(story.id).update(
                    mapOf(
                        "viewerIds" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun sendMerit(sender: UserPublic, receiver: UserPublic, category: String, points: Long, note: String): Result<Unit> =
        runMutation(OperationType.CREATE, "merits") {
            val uid = requireUserId()
            require(sender.meritsBalance >= points) { "Insufficient merits balance" }
            require(receiver.userId != uid) { "Cannot send merit to yourself" }
            val meritRef = db.collection("merits").document()
            meritRef.set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to sender.fullName.take(80),
                    "receiverId" to receiver.userId,
                    "receiverName" to receiver.fullName.take(80),
                    "category" to category.take(50),
                    "points" to points.coerceIn(1L, 10L),
                    "note" to note.trim().take(300),
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users_public").document(uid).update(
                mapOf(
                    "meritsBalance" to FieldValue.increment(-points),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users_public").document(receiver.userId).update(
                mapOf(
                    "meritsReceived" to FieldValue.increment(points),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("notifications").document().set(
                mapOf(
                    "recipientId" to receiver.userId,
                    "actorId" to uid,
                    "actorName" to sender.fullName.take(80),
                    "actorAvatar" to sender.avatarUrl.take(500),
                    "type" to "merit",
                    "message" to "${sender.fullName} awarded you +$points $category merit",
                    "targetId" to meritRef.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun createCommunity(
        owner: UserPublic,
        kind: String,
        title: String,
        category: String,
        description: String,
        location: String,
        eventDateText: String,
        privacy: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "communities") {
        val uid = requireUserId()
        require(title.trim().length >= 2) { "Title must be at least 2 characters" }
        db.collection("communities").document().set(
            mapOf(
                "kind" to kind,
                "ownerId" to uid,
                "ownerName" to owner.fullName.take(80),
                "title" to title.trim().take(100),
                "category" to category.trim().take(60),
                "description" to description.trim().take(1000),
                "coverUrl" to "",
                "location" to location.trim().take(120),
                "eventDateText" to eventDateText.trim().take(80),
                "privacy" to privacy,
                "visibility" to "public",
                "verified" to false,
                "boosted" to false,
                "memberIds" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun toggleCommunityMembership(item: CommunityItem): Result<Unit> =
        runMutation(OperationType.UPDATE, "communities/${item.id}") {
            val uid = requireUserId()
            val joined = uid in item.memberIds
            db.collection("communities").document(item.id).update(
                mapOf(
                    "memberIds" to if (joined) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun createHubItem(
        author: UserPublic,
        kind: String,
        title: String,
        category: String,
        summary: String,
        body: String,
        location: String,
        priceOrGoal: Double,
        discountPercent: Long,
        couponCode: String,
        externalUrl: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "hub_items") {
        val uid = requireUserId()
        require(title.trim().length >= 2) { "Title must be at least 2 characters" }
        db.collection("hub_items").document().set(
            mapOf(
                "kind" to kind,
                "authorId" to uid,
                "authorName" to author.fullName.take(80),
                "title" to title.trim().take(160),
                "category" to category.trim().take(60),
                "summary" to summary.trim().take(400),
                "body" to body.trim().take(8000),
                "mediaUrl" to "",
                "location" to location.trim().take(120),
                "priceOrGoal" to priceOrGoal.coerceAtLeast(0.0),
                "raisedAmount" to 0.0,
                "discountPercent" to discountPercent.coerceIn(0L, 100L),
                "couponCode" to couponCode.trim().take(40),
                "externalUrl" to externalUrl.trim().take(500),
                "status" to "active",
                "pinned" to false,
                "viewsCount" to 0L,
                "repliesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun addHubEntry(
        item: HubItem,
        user: UserPublic,
        entryType: String,
        text: String,
        amount: Double = 0.0
    ): Result<Unit> = runMutation(OperationType.CREATE, "hub_items/${item.id}/entries") {
        val uid = requireUserId()
        val visibility = if (entryType == "application" || entryType == "enrollment") "private" else "public"
        db.collection("hub_items").document(item.id).collection("entries").document().set(
            mapOf(
                "itemId" to item.id,
                "itemOwnerId" to item.authorId,
                "userId" to uid,
                "userName" to user.fullName.take(80),
                "entryType" to entryType,
                "visibility" to visibility,
                "text" to text.trim().take(2000),
                "amount" to amount.coerceAtLeast(0.0),
                "status" to "submitted",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        val hubUpdates = mutableMapOf<String, Any>(
            "repliesCount" to FieldValue.increment(1L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (entryType == "donation" && amount > 0.0) {
            hubUpdates["raisedAmount"] = FieldValue.increment(amount)
        }
        db.collection("hub_items").document(item.id).update(hubUpdates).await()
    }

    suspend fun updateHubEntryStatus(itemId: String, entryId: String, status: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "hub_items/$itemId/entries/$entryId") {
            requireUserId()
            db.collection("hub_items").document(itemId).collection("entries").document(entryId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun submitReport(reporter: UserPublic, targetType: String, targetId: String, reason: String): Result<Unit> =
        runMutation(OperationType.CREATE, "reports") {
            val uid = requireUserId()
            require(reason.trim().length >= 2) { "Please describe the reason" }
            db.collection("reports").document().set(
                mapOf(
                    "reporterId" to uid,
                    "reporterName" to reporter.fullName.take(80),
                    "targetType" to targetType.take(40),
                    "targetId" to targetId.take(128),
                    "reason" to reason.trim().take(500),
                    "status" to "open",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun createSupportTicket(user: UserPublic, subject: String, category: String, message: String): Result<Unit> =
        runMutation(OperationType.CREATE, "support_tickets") {
            val uid = requireUserId()
            require(subject.trim().length >= 2 && message.trim().length >= 2) { "Subject and message are required" }
            db.collection("support_tickets").document().set(
                mapOf(
                    "userId" to uid,
                    "userName" to user.fullName.take(80),
                    "subject" to subject.trim().take(160),
                    "category" to category.trim().take(60),
                    "message" to message.trim().take(2000),
                    "status" to "open",
                    "adminReply" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun submitContactMessage(name: String, email: String, subject: String, message: String): Result<Unit> =
        runMutation(OperationType.CREATE, "contact_messages") {
            val uid = requireUserId()
            require(subject.trim().length >= 2 && message.trim().length >= 2) { "Subject and message are required" }
            db.collection("contact_messages").document().set(
                mapOf(
                    "userId" to uid,
                    "name" to name.trim().take(100),
                    "email" to email.trim().take(160),
                    "subject" to subject.trim().take(160),
                    "message" to message.trim().take(2000),
                    "status" to "new",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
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
