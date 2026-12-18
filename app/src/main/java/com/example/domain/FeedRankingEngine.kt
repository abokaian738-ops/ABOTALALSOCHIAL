package com.example.domain

import com.example.data.model.PostItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import kotlin.math.ln
import kotlin.math.max

/**
 * Facebook EdgeRank-inspired feed & friend suggestion ranking engine.
 * Combines relationship affinity, engagement weight, media/reel/YouTube signal,
 * recency time decay, and pinned/boosted priority.
 */
object FeedRankingEngine {

    fun rankPosts(
        posts: List<PostItem>,
        currentUser: UserPublic?,
        currentPrivate: UserPrivate?,
        allUsersById: Map<String, UserPublic>
    ): List<PostItem> {
        val nowMs = System.currentTimeMillis()
        val myUid = currentUser?.userId.orEmpty()
        val myFriends = currentPrivate?.friendIds?.toSet().orEmpty()
        val myFollowing = currentPrivate?.followingIds?.toSet().orEmpty()
        val myCity = currentUser?.city?.trim()?.lowercase().orEmpty()
        val myCountry = currentUser?.country?.trim()?.lowercase().orEmpty()

        return posts.sortedByDescending { post ->
            scorePost(
                post = post,
                nowMs = nowMs,
                myUid = myUid,
                myFriends = myFriends,
                myFollowing = myFollowing,
                myCity = myCity,
                myCountry = myCountry,
                author = allUsersById[post.authorId]
            )
        }
    }

    fun scorePost(
        post: PostItem,
        nowMs: Long,
        myUid: String,
        myFriends: Set<String>,
        myFollowing: Set<String>,
        myCity: String,
        myCountry: String,
        author: UserPublic?
    ): Double {
        // 1. Relationship Affinity
        var affinity = 1.0
        if (post.authorId == myUid && myUid.isNotBlank()) affinity += 3.5
        if (myFriends.contains(post.authorId)) affinity += 5.5
        if (myFollowing.contains(post.authorId)) affinity += 3.2
        if (author != null) {
            if (myCity.isNotBlank() && author.city.trim().lowercase() == myCity) affinity += 2.0
            if (myCountry.isNotBlank() && author.country.trim().lowercase() == myCountry) affinity += 1.2
            if (author.verified) affinity += 0.8
        }

        // 2. Engagement Weight (comments & shares weighted higher than reactions)
        val reactions = post.userReactions.size.toLong().coerceAtLeast(0L)
        val comments = post.commentsCount.coerceAtLeast(0L)
        val shares = post.sharesCount.coerceAtLeast(0L)
        val views = post.viewsCount.coerceAtLeast(0L)
        val engagementScore = (reactions * 1.6) + (comments * 3.4) + (shares * 4.5) + (ln((views + 1).toDouble()) * 0.8)

        // 3. Content Type & Rich Media Boost
        val mediaBoost = when (post.postType.lowercase()) {
            "reel" -> 4.6
            "youtube" -> 3.8
            "video" -> 3.6
            "photo" -> 2.5
            "poll" -> 2.3
            else -> 1.0
        }

        // 4. Boost / Pin Priority
        val priorityBoost = (if (post.pinned) 30.0 else 0.0) + (if (post.boosted) 15.0 else 0.0)

        // 5. Recency Gravity Decay
        val createdMs = post.createdAt?.toDate()?.time ?: nowMs
        val ageHours = max(0.25, (nowMs - createdMs) / 3_600_000.0)
        val recencyMultiplier = 1.0 / Math.pow(ageHours + 2.0, 0.72)

        return (affinity * 2.2 + engagementScore + mediaBoost) * recencyMultiplier * 10.0 + priorityBoost
    }

    fun rankFriendSuggestions(
        candidates: List<UserPublic>,
        currentUser: UserPublic?,
        currentPrivate: UserPrivate?,
        pendingRequestUserIds: Set<String> = emptySet()
    ): List<UserPublic> {
        val me = currentUser ?: return emptyList()
        val myFriends = currentPrivate?.friendIds?.toSet().orEmpty()
        val myBlocked = currentPrivate?.blockedIds?.toSet().orEmpty()
        val excluded = buildSet {
            add(me.userId)
            addAll(myFriends)
            addAll(myBlocked)
            addAll(pendingRequestUserIds)
        }
        val myCity = me.city.trim().lowercase()
        val myCountry = me.country.trim().lowercase()

        return candidates
            .asSequence()
            .filter { it.userId.isNotBlank() && !excluded.contains(it.userId) && !it.banned }
            .map { user ->
                var score = 0.0
                if (myCity.isNotBlank() && user.city.trim().lowercase() == myCity) score += 10.0
                if (myCountry.isNotBlank() && user.country.trim().lowercase() == myCountry) score += 5.0
                if (user.location.isNotBlank() && me.location.isNotBlank() &&
                    user.location.contains(me.location, ignoreCase = true)
                ) {
                    score += 4.0
                }
                if (user.verified) score += 2.5
                if (user.online) score += 1.5
                score += ln((user.followersCount + 1).toDouble()) * 1.6
                score += ln((user.postsCount + 1).toDouble()) * 1.2
                user to score
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(16)
            .toList()
    }
}
