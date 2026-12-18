package com.example.data.repository

import com.example.data.firestore.OperationType
import com.example.data.firestore.handleFirestoreError
import com.example.data.local.PendingRegistrationDraft
import com.example.data.model.FriendRequestItem
import com.example.data.model.SiteSettings
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val BOOTSTRAPPED_ADMIN_EMAIL = "k70077798@gmail.com"

class AuthAndUserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeSiteSettings(): Flow<SiteSettings> =
        db.collection("site_settings").document("global")
            .snapshots()
            .map { snap ->
                snap.toObject(SiteSettings::class.java, ServerTimestampBehavior.ESTIMATE)
                    ?: SiteSettings()
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(SiteSettings())
            }

    fun observeIsAdmin(uid: String): Flow<Boolean> = flow {
        if (uid.isBlank()) {
            emit(false)
            return@flow
        }
        val currentUser = auth.currentUser
        val bootstrapped = currentUser?.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) &&
            currentUser?.isEmailVerified == true
        if (bootstrapped) {
            emit(true)
            return@flow
        }
        db.collection("admins").document(uid)
            .snapshots()
            .map { it.exists() }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(false)
            }
            .collect { emit(it) }
    }

    suspend fun ensureUserProfiles(
        firebaseUser: FirebaseUser,
        draft: PendingRegistrationDraft? = null
    ): Result<Unit> {
        val uid = firebaseUser.uid
        return try {
            val publicRef = db.collection("users_public").document(uid)
            val privateRef = db.collection("users").document(uid)

            val publicSnap = publicRef.get().await()
            val draftName = listOf(draft?.firstName.orEmpty(), draft?.lastName.orEmpty())
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .trim()
            val displayName = draftName.ifBlank {
                firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: firebaseUser.email?.substringBefore("@")
                    ?: "Member"
            }
            val parts = displayName.trim().split(" ")
            val firstName = draft?.firstName?.takeIf { it.isNotBlank() }?.take(40)
                ?: parts.firstOrNull().orEmpty().take(40)
            val lastName = draft?.lastName?.takeIf { it.isNotBlank() }?.take(40)
                ?: parts.drop(1).joinToString(" ").take(40)
            val baseUsername = (draft?.username?.takeIf { it.isNotBlank() }
                ?: firebaseUser.email?.substringBefore("@")
                ?: displayName)
                .lowercase()
                .replace(Regex("[^a-z0-9_]+"), "")
                .take(30)
                .ifBlank { "user_${uid.take(6)}" }
            val countryVal = draft?.country?.trim().orEmpty().take(60)
            val cityVal = draft?.city?.trim().orEmpty().take(60)
            val locVal = listOf(cityVal, countryVal).filter { it.isNotBlank() }.joinToString(", ").take(120)

            if (!publicSnap.exists()) {
                val publicPayload = mapOf(
                    "userId" to uid,
                    "username" to baseUsername,
                    "firstName" to firstName,
                    "lastName" to lastName,
                    "fullName" to displayName.take(80),
                    "avatarUrl" to (firebaseUser.photoUrl?.toString()?.take(500) ?: ""),
                    "coverUrl" to "",
                    "bio" to "",
                    "workTitle" to "",
                    "education" to "",
                    "location" to locVal,
                    "country" to countryVal,
                    "city" to cityVal,
                    "website" to "",
                    "gender" to (draft?.gender?.takeIf { it.isNotBlank() } ?: "unspecified").take(30),
                    "relationship" to "single",
                    "verified" to false,
                    "banned" to false,
                    "online" to true,
                    "proPackage" to "free",
                    "meritsBalance" to 5L,
                    "meritsReceived" to 0L,
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "friendsCount" to 0L,
                    "postsCount" to 0L,
                    "onboardingDone" to (draft != null),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                publicRef.set(publicPayload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "online" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (draft != null) {
                    if (draftName.isNotBlank()) updates["fullName"] = draftName.take(80)
                    if (firstName.isNotBlank()) updates["firstName"] = firstName
                    if (lastName.isNotBlank()) updates["lastName"] = lastName
                    if (countryVal.isNotBlank()) updates["country"] = countryVal
                    if (cityVal.isNotBlank()) updates["city"] = cityVal
                    if (locVal.isNotBlank()) updates["location"] = locVal
                    if (draft.gender.isNotBlank()) updates["gender"] = draft.gender.take(30)
                    updates["onboardingDone"] = true
                }
                publicRef.update(updates).await()
            }

            val privateSnap = privateRef.get().await()
            if (!privateSnap.exists()) {
                val privatePayload = mapOf(
                    "userId" to uid,
                    "email" to (firebaseUser.email ?: ""),
                    "phone" to "",
                    "birthday" to "",
                    "walletBalance" to 0.0,
                    "pointsBalance" to 0L,
                    "twoFactorEnabled" to false,
                    "privacyProfile" to "public",
                    "privacyMessages" to "everyone",
                    "privacyFriends" to "public",
                    "notifyLikes" to true,
                    "notifyComments" to true,
                    "notifyMessages" to true,
                    "notifySound" to true,
                    "friendIds" to emptyList<String>(),
                    "followingIds" to emptyList<String>(),
                    "blockedIds" to emptyList<String>(),
                    "savedPostIds" to emptyList<String>(),
                    "linkedAccounts" to emptyList<String>(),
                    "addresses" to emptyList<String>(),
                    "referralCode" to "REF_${uid.take(8).uppercase()}",
                    "referredBy" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                privateRef.set(privatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    fun observePublicUsers(): Flow<List<UserPublic>> =
        db.collection("users_public")
            .whereEqualTo("banned", false)
            .snapshots()
            .map { snap ->
                snap.toObjects(UserPublic::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.friendsCount + it.followersCount }
            }

    fun observeUserPrivate(uid: String): Flow<UserPrivate?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snap ->
                snap.toObject(UserPrivate::class.java, ServerTimestampBehavior.ESTIMATE)
            }

    fun observeFriendRequests(uid: String): Flow<List<FriendRequestItem>> {
        val incomingFlow = db.collection("friend_requests")
            .whereEqualTo("receiverId", uid)
            .snapshots()
            .map { it.toObjects(FriendRequestItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        val outgoingFlow = db.collection("friend_requests")
            .whereEqualTo("senderId", uid)
            .snapshots()
            .map { it.toObjects(FriendRequestItem::class.java, ServerTimestampBehavior.ESTIMATE) }
        return combine(incomingFlow, outgoingFlow) { inc, out ->
            (inc + out).distinctBy { it.id }
        }
    }

    suspend fun completeOnboarding(
        username: String,
        firstName: String,
        lastName: String,
        gender: String,
        location: String,
        bio: String,
        country: String = "",
        city: String = ""
    ): Result<Unit> = runCatchingMutation(OperationType.UPDATE, "users_public") {
        val uid = requireUserId()
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_]+"), "").take(40)
        require(cleanUsername.length >= 2) { "Username must be at least 2 characters" }
        val fullName = listOf(firstName.trim(), lastName.trim()).filter { it.isNotBlank() }.joinToString(" ").ifBlank { cleanUsername }
        val combinedLoc = location.trim().ifBlank {
            listOf(city.trim(), country.trim()).filter { it.isNotBlank() }.joinToString(", ")
        }
        db.collection("users_public").document(uid).update(
            mapOf(
                "username" to cleanUsername,
                "firstName" to firstName.trim().take(40),
                "lastName" to lastName.trim().take(40),
                "fullName" to fullName.take(80),
                "gender" to gender.trim().take(30),
                "location" to combinedLoc.take(120),
                "country" to country.trim().take(60),
                "city" to city.trim().take(60),
                "bio" to bio.trim().take(300),
                "onboardingDone" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updateProfile(
        firstName: String,
        lastName: String,
        username: String,
        bio: String,
        workTitle: String,
        education: String,
        location: String,
        website: String,
        gender: String,
        relationship: String,
        avatarUrl: String,
        coverUrl: String,
        country: String = "",
        city: String = ""
    ): Result<Unit> = runCatchingMutation(OperationType.UPDATE, "users_public") {
        val uid = requireUserId()
        val cleanUser = username.trim().lowercase().replace(Regex("[^a-z0-9_]+"), "").take(40)
        require(cleanUser.length >= 2) { "Username must be at least 2 characters" }
        val fullName = listOf(firstName.trim(), lastName.trim()).filter { it.isNotBlank() }.joinToString(" ").ifBlank { cleanUser }
        db.collection("users_public").document(uid).update(
            mapOf(
                "firstName" to firstName.trim().take(40),
                "lastName" to lastName.trim().take(40),
                "fullName" to fullName.take(80),
                "username" to cleanUser,
                "bio" to bio.trim().take(300),
                "workTitle" to workTitle.trim().take(120),
                "education" to education.trim().take(120),
                "location" to location.trim().take(120),
                "country" to country.trim().take(60),
                "city" to city.trim().take(60),
                "website" to website.trim().take(200),
                "gender" to gender.trim().take(30),
                "relationship" to relationship.trim().take(40),
                "avatarUrl" to avatarUrl.trim().take(500),
                "coverUrl" to coverUrl.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updatePrivacyAndSecurity(
        phone: String,
        birthday: String,
        twoFactorEnabled: Boolean,
        privacyProfile: String,
        privacyMessages: String,
        privacyFriends: String,
        notifyLikes: Boolean,
        notifyComments: Boolean,
        notifyMessages: Boolean,
        notifySound: Boolean
    ): Result<Unit> = runCatchingMutation(OperationType.UPDATE, "users") {
        val uid = requireUserId()
        db.collection("users").document(uid).update(
            mapOf(
                "phone" to phone.trim().take(40),
                "birthday" to birthday.trim().take(30),
                "twoFactorEnabled" to twoFactorEnabled,
                "privacyProfile" to privacyProfile,
                "privacyMessages" to privacyMessages,
                "privacyFriends" to privacyFriends,
                "notifyLikes" to notifyLikes,
                "notifyComments" to notifyComments,
                "notifyMessages" to notifyMessages,
                "notifySound" to notifySound,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun addAddress(address: String): Result<Unit> = runCatchingMutation(OperationType.UPDATE, "users") {
        val uid = requireUserId()
        val clean = address.trim()
        require(clean.isNotBlank()) { "Address cannot be empty" }
        db.collection("users").document(uid).update(
            mapOf(
                "addresses" to FieldValue.arrayUnion(clean),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun removeAddress(address: String): Result<Unit> = runCatchingMutation(OperationType.UPDATE, "users") {
        val uid = requireUserId()
        db.collection("users").document(uid).update(
            mapOf(
                "addresses" to FieldValue.arrayRemove(address),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun applyReferralCode(code: String): Result<Unit> = runCatchingMutation(OperationType.UPDATE, "users") {
        val uid = requireUserId()
        val clean = code.trim().uppercase()
        require(clean.length >= 4) { "Invalid referral code" }
        db.collection("users").document(uid).update(
            mapOf(
                "referredBy" to clean.take(60),
                "pointsBalance" to FieldValue.increment(25L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun sendFriendRequest(sender: UserPublic, receiver: UserPublic): Result<Unit> =
        runCatchingMutation(OperationType.CREATE, "friend_requests") {
            val uid = requireUserId()
            require(receiver.userId != uid) { "Cannot send request to yourself" }
            val reqRef = db.collection("friend_requests").document()
            reqRef.set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to sender.fullName.take(80),
                    "senderAvatar" to sender.avatarUrl.take(500),
                    "receiverId" to receiver.userId,
                    "receiverName" to receiver.fullName.take(80),
                    "status" to "pending",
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
                    "type" to "friend_request",
                    "message" to "${sender.fullName} sent you a friend request",
                    "targetId" to reqRef.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun respondFriendRequest(request: FriendRequestItem, accept: Boolean, responder: UserPublic): Result<Unit> =
        runCatchingMutation(OperationType.UPDATE, "friend_requests/${request.id}") {
            val uid = requireUserId()
            require(request.receiverId == uid)
            val status = if (accept) "accepted" else "declined"
            db.collection("friend_requests").document(request.id).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (accept) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "friendIds" to FieldValue.arrayUnion(request.senderId),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("users_public").document(uid).update(
                    mapOf("friendsCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
                db.collection("users_public").document(request.senderId).update(
                    mapOf("friendsCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
                db.collection("notifications").document().set(
                    mapOf(
                        "recipientId" to request.senderId,
                        "actorId" to uid,
                        "actorName" to responder.fullName.take(80),
                        "actorAvatar" to responder.avatarUrl.take(500),
                        "type" to "friend_accept",
                        "message" to "${responder.fullName} accepted your friend request",
                        "targetId" to uid,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun toggleFollow(
        targetUserId: String,
        currentlyFollowing: Boolean,
        actor: UserPublic? = null
    ): Result<Unit> =
        runCatchingMutation(OperationType.UPDATE, "users") {
            val uid = requireUserId()
            require(targetUserId != uid)
            db.collection("users").document(uid).update(
                mapOf(
                    "followingIds" to if (currentlyFollowing) FieldValue.arrayRemove(targetUserId) else FieldValue.arrayUnion(targetUserId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val delta = if (currentlyFollowing) -1L else 1L
            db.collection("users_public").document(uid).update(
                mapOf("followingCount" to FieldValue.increment(delta), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            db.collection("users_public").document(targetUserId).update(
                mapOf("followersCount" to FieldValue.increment(delta), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            if (!currentlyFollowing && actor != null) {
                db.collection("notifications").document().set(
                    mapOf(
                        "recipientId" to targetUserId,
                        "actorId" to uid,
                        "actorName" to actor.fullName.take(80),
                        "actorAvatar" to actor.avatarUrl.take(500),
                        "type" to "follow",
                        "message" to "${actor.fullName} started following you",
                        "targetId" to uid,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun toggleBlockUser(targetUserId: String, currentlyBlocked: Boolean): Result<Unit> =
        runCatchingMutation(OperationType.UPDATE, "users") {
            val uid = requireUserId()
            require(targetUserId != uid)
            db.collection("users").document(uid).update(
                mapOf(
                    "blockedIds" to if (currentlyBlocked) FieldValue.arrayRemove(targetUserId) else FieldValue.arrayUnion(targetUserId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun toggleSavePost(postId: String, currentlySaved: Boolean): Result<Unit> =
        runCatchingMutation(OperationType.UPDATE, "users") {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "savedPostIds" to if (currentlySaved) FieldValue.arrayRemove(postId) else FieldValue.arrayUnion(postId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun submitVerificationRequest(user: UserPublic, documentInfo: String, reason: String): Result<Unit> =
        runCatchingMutation(OperationType.CREATE, "verification_requests") {
            val uid = requireUserId()
            require(reason.trim().length >= 3) { "Please provide a reason for verification" }
            db.collection("verification_requests").document().set(
                mapOf(
                    "userId" to uid,
                    "username" to user.username.take(60),
                    "fullName" to user.fullName.take(100),
                    "documentInfo" to documentInfo.trim().take(500),
                    "reason" to reason.trim().take(1000),
                    "status" to "pending",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun deleteOwnAccount(): Result<Unit> = runCatchingMutation(OperationType.DELETE, "users") {
        val uid = requireUserId()
        db.collection("users_public").document(uid).delete().await()
        db.collection("users").document(uid).delete().await()
    }

    private inline fun runCatchingMutation(
        op: OperationType,
        path: String,
        block: () -> Unit
    ): Result<Unit> {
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
