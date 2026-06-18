package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- MVP Config Operations ---
    @Query("SELECT * FROM mvp_configs WHERE id = 1 LIMIT 1")
    fun getConfigFlow(): Flow<MvpConfigEntity?>

    @Query("SELECT * FROM mvp_configs WHERE id = 1 LIMIT 1")
    suspend fun getConfig(): MvpConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfig(config: MvpConfigEntity)

    // --- User & Profile Operations ---
    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun getUserByIdFlow(userId: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfileByUserId(userId: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE userId = :userId LIMIT 1")
    fun getProfileByUserIdFlow(userId: String): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    // --- Likes ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: LikeEntity)

    @Query("SELECT * FROM likes WHERE senderId = :senderId")
    suspend fun getLikesSentBy(senderId: String): List<LikeEntity>

    @Query("SELECT * FROM likes WHERE senderId = :senderId AND receiverId = :receiverId LIMIT 1")
    suspend fun getLike(senderId: String, receiverId: String): LikeEntity?

    // --- Matches ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity)

    @Query("SELECT * FROM matches WHERE (user1Id = :userId OR user2Id = :userId) AND activeStatus = 1")
    fun getMatchesForUserFlow(userId: String): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE matchId = :matchId LIMIT 1")
    suspend fun getMatchById(matchId: String): MatchEntity?

    @Query("UPDATE matches SET activeStatus = 0 WHERE matchId = :matchId")
    suspend fun deactivateMatch(matchId: String)

    // --- Messages ---
    @Query("SELECT * FROM messages WHERE matchId = :matchId ORDER BY createdAt ASC")
    fun getMessagesForMatchFlow(matchId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("UPDATE messages SET readStatus = 'Read' WHERE matchId = :matchId AND senderId != :currentUserId")
    suspend fun markMessagesAsRead(matchId: String, currentUserId: String)

    // --- Reports ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Query("SELECT * FROM reports ORDER BY reportId DESC")
    fun getAllReportsFlow(): Flow<List<ReportEntity>>

    // --- Blocks ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlock(block: BlockEntity)

    @Query("SELECT * FROM blocks WHERE blockerId = :blockerId")
    fun getBlocksByFlow(blockerId: String): Flow<List<BlockEntity>>

    @Query("SELECT blockedId FROM blocks WHERE blockerId = :userId")
    suspend fun getBlockedUserIds(userId: String): List<String>
}
