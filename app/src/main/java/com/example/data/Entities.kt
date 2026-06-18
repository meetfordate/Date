package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mvp_configs")
data class MvpConfigEntity(
    @PrimaryKey val id: Int = 1,
    val targetMarket: String = "Bangladesh", // "Bangladesh", "USA", "Europe", "Asia", "Global"
    val ageRangeStart: Int = 18,
    val ageRangeEnd: Int = 35,
    val datingType: String = "Mixed", // "Casual", "Serious Relationships", "Marriage", "Friendship", "Mixed"
    val isFeaturesProfilesEnabled: Boolean = true,
    val isFeaturesBrowseEnabled: Boolean = true,
    val isFeaturesLikeEnabled: Boolean = true,
    val isFeaturesMatchEnabled: Boolean = true,
    val isFeaturesMessagingEnabled: Boolean = true,
    val isFeaturesLocationEnabled: Boolean = true,
    val isFeaturesVerificationEnabled: Boolean = true,
    val isFeaturesReportingEnabled: Boolean = true,
    val isSubscriptionEnabled: Boolean = true,
    val isWebPlatform: Boolean = false,
    val isMobilePlatform: Boolean = true
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val passwordHash: String,
    val name: String,
    val age: Int,
    val gender: String, // "Male", "Female", "Non-binary"
    val interestedIn: String, // "Male", "Female", "Everyone"
    val bio: String,
    val photosCsv: String, // Comma separated URLs or drawable resource indices
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val verificationStatus: String, // "Unverified", "Pending", "Verified"
    val subscriptionType: String, // "Free", "Premium", "VIP"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val profileId: String,
    val userId: String, // Foreign key linking to UserEntity
    val interestsCsv: String, // Comma separated interests
    val occupation: String,
    val education: String,
    val heightCm: Int,
    val relationshipGoal: String, // "Casual", "Marriage", "Friendship", "Long-term"
    val visibility: String // "Public", "Hidden", "Incognito"
)

@Entity(tableName = "likes")
data class LikeEntity(
    @PrimaryKey(autoGenerate = true) val likeId: Long = 0L,
    val senderId: String,
    val receiverId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val matchId: String, // Usually compound, e.g. "user1_user2"
    val user1Id: String,
    val user2Id: String,
    val matchedAt: Long = System.currentTimeMillis(),
    val activeStatus: Boolean = true
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val messageId: Long = 0L,
    val matchId: String,
    val senderId: String,
    val content: String,
    val mediaUrl: String? = null,
    val readStatus: String = "Sent", // "Sent", "Delivered", "Read"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val reportId: Long = 0L,
    val reporterId: String,
    val reportedUserId: String,
    val reason: String,
    val evidence: String,
    val status: String = "Pending" // "Pending", "Reviewed", "Resolved", "Dismissed"
)

@Entity(tableName = "blocks")
data class BlockEntity(
    @PrimaryKey(autoGenerate = true) val blockId: Long = 0L,
    val blockerId: String,
    val blockedId: String,
    val timestamp: Long = System.currentTimeMillis()
)
