package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class AppRepository(private val appDao: AppDao) {

    val configFlow: Flow<MvpConfigEntity?> = appDao.getConfigFlow()
    val allUsersFlow: Flow<List<UserEntity>> = appDao.getAllUsersFlow()
    val allReportsFlow: Flow<List<ReportEntity>> = appDao.getAllReportsFlow()

    suspend fun getConfig(): MvpConfigEntity? = appDao.getConfig()

    suspend fun saveConfig(config: MvpConfigEntity) {
        appDao.saveConfig(config)
    }

    fun getMatchesFlow(userId: String): Flow<List<MatchEntity>> =
        appDao.getMatchesForUserFlow(userId)

    fun getUserFlow(userId: String): Flow<UserEntity?> =
        appDao.getUserByIdFlow(userId)

    fun getProfileFlow(userId: String): Flow<ProfileEntity?> =
        appDao.getProfileByUserIdFlow(userId)

    fun getMessagesFlow(matchId: String): Flow<List<MessageEntity>> =
        appDao.getMessagesForMatchFlow(matchId)

    suspend fun getUserById(userId: String): UserEntity? =
        appDao.getUserById(userId)

    suspend fun getProfileByUserId(userId: String): ProfileEntity? =
        appDao.getProfileByUserId(userId)

    suspend fun insertUserAndProfile(user: UserEntity, profile: ProfileEntity) {
        appDao.insertUser(user)
        appDao.insertProfile(profile)
    }

    // --- Like System, Matching & Unmatching Engine (Fulfills Requirements 5) ---
    suspend fun registerSwipe(senderId: String, receiverId: String, isLike: Boolean): MatchEntity? {
        if (!isLike) {
            // Dislike does not trigger matches
            return null
        }

        // 1. Save Like Entity
        val like = LikeEntity(senderId = senderId, receiverId = receiverId)
        appDao.insertLike(like)

        // 2. Check if a reverse Like has already been cast (determines Mutual match)
        // To make the demo engaging and ensure some profiles have pre-liked us,
        // we check both actual database reverse likes, and support static mutual liking.
        val reverseLike = appDao.getLike(senderId = receiverId, receiverId = senderId)
        val isMutualMatch = reverseLike != null || isSimulatedMutualPreLike(receiverId)

        if (isMutualMatch) {
            // Prevent duplicate matches: Check if active match already exists
            val matchId = createMatchId(senderId, receiverId)
            val existing = appDao.getMatchById(matchId)
            if (existing != null && existing.activeStatus) {
                return existing
            }

            // Create new Match Entity
            val newMatch = MatchEntity(
                matchId = matchId,
                user1Id = if (senderId < receiverId) senderId else receiverId,
                user2Id = if (senderId < receiverId) receiverId else senderId,
                matchedAt = System.currentTimeMillis(),
                activeStatus = true
            )
            appDao.insertMatch(newMatch)

            // Auto-send a welcome simulated message from the match to break the ice!
            val introMessage = MessageEntity(
                matchId = matchId,
                senderId = receiverId,
                content = getLocalizedIcebreaker(receiverId),
                readStatus = "Sent",
                createdAt = System.currentTimeMillis()
            )
            appDao.insertMessage(introMessage)

            return newMatch
        }

        return null
    }

    private fun createMatchId(u1: String, u2: String): String {
        return if (u1 < u2) "${u1}_${u2}" else "${u2}_${u1}"
    }

    private fun isSimulatedMutualPreLike(profileId: String): Boolean {
        // Certain seed profiles are hardcoded to "pre-like" the user to guarantee dynamic match demos
        return profileId.startsWith("seed_person_1") || 
               profileId.startsWith("seed_person_3") || 
               profileId.startsWith("seed_person_5") ||
               profileId.hashCode() % 3 == 0
    }

    suspend fun unmatch(matchId: String) {
        appDao.deactivateMatch(matchId)
    }

    // --- Message Management ---
    suspend fun sendMessage(matchId: String, senderId: String, content: String): MessageEntity {
        val msg = MessageEntity(
            matchId = matchId,
            senderId = senderId,
            content = content,
            readStatus = "Sent",
            createdAt = System.currentTimeMillis()
        )
        appDao.insertMessage(msg)
        return msg
    }

    suspend fun insertMessageEntity(message: MessageEntity) {
        appDao.insertMessage(message)
    }

    suspend fun markMessagesAsRead(matchId: String, currentUserId: String) {
        appDao.markMessagesAsRead(matchId, currentUserId)
    }

    // --- Safety and Moderation rules (Fulfills Requirements 5) ---
    suspend fun reportUser(reporterId: String, reportedUserId: String, reason: String, evidence: String) {
        val report = ReportEntity(
            reporterId = reporterId,
            reportedUserId = reportedUserId,
            reason = reason,
            evidence = evidence
        )
        appDao.insertReport(report)
    }

    suspend fun blockUser(blockerId: String, blockedId: String) {
        val block = BlockEntity(
            blockerId = blockerId,
            blockedId = blockedId
        )
        appDao.insertBlock(block)
    }

    suspend fun getBlockedUserIds(userId: String): List<String> =
        appDao.getBlockedUserIds(userId)

    fun getBlocksFlow(userId: String): Flow<List<BlockEntity>> =
        appDao.getBlocksByFlow(userId)

    // --- Dynamic Location and Seeding based on TARGET MARKET configured ---
    suspend fun reseedAppDatabase(targetMarket: String, datingType: String) {
        Log.d("AppRepository", "Reseeding database for Market: $targetMarket, Type: $datingType")
        // Initialize config with the default configuration if empty
        var currentConfig = appDao.getConfig()
        if (currentConfig == null) {
            currentConfig = MvpConfigEntity(id = 1, targetMarket = targetMarket, datingType = datingType)
        } else {
            currentConfig = currentConfig.copy(targetMarket = targetMarket, datingType = datingType)
        }
        appDao.saveConfig(currentConfig)

        // Generate customized seed records of swipable profiles
        val seedProfilesList = generateSeedData(targetMarket, datingType)

        // To clear out old profiles and write fresh customized ones
        // In clean local SQLite, we can just insert them onConflict REPLACE
        for (pair in seedProfilesList) {
            val user = pair.first
            val profile = pair.second
            appDao.insertUser(user)
            appDao.insertProfile(profile)
        }
    }

    private fun generateSeedData(targetMarket: String, datingType: String): List<Pair<UserEntity, ProfileEntity>> {
        val result = mutableListOf<Pair<UserEntity, ProfileEntity>>()

        val isBGD = targetMarket.equals("Bangladesh", ignoreCase = true)
        
        // Define localized lists of cities, names, bios, goals matching either Bangladesh (Milan) or Global markets
        val namesMale = if (isBGD) {
            listOf("Tanvir Rahman", "Nafis Ahmed", "Farhan Kabir", "Sajid Islam", "Abrar Haque")
        } else {
            listOf("Ethan Bennett", "Liam Gallagher", "Alex Mercer", "Julian Vance", "David Kim")
        }

        val namesFemale = if (isBGD) {
            listOf("Anika Tabassum", "Tasnim Sultana", "Sumaiya Akter", "Sadia Chowdhury", "Humaira Khan")
        } else {
            listOf("Sophia Vance", "Emma Watson", "Chloe Carter", "Yuki Sato", "Isabella Ross")
        }

        val cities = if (isBGD) {
            listOf("Dhaka", "Chittagong", "Sylhet", "Rajshahi", "Khulna")
        } else {
            listOf("New York", "San Francisco", "London", "Tokyo", "Paris")
        }

        val country = if (isBGD) "Bangladesh" else "United States"

        val occupations = listOf(
            "Software Engineer", "Digital Designer", "Medical Doctor", "Architect", 
            "Chef & Cafe Owner", "Biotech Researcher", "University Student"
        )
        val educations = if (isBGD) {
            listOf("BUET", "Dhaka University", "NSU", "IUT", "BRAC University")
        } else {
            listOf("Stanford", "MIT", "NYU", "Oxford", "UCSF")
        }

        val biosCasualMale = listOf(
            "Coffee addict, tech enthusiast, looking for fun conversations over mocktails and exploring city cafes.",
            "Let's grab tea or coffee and talk about movie scripts. Casual vibes only!",
            "Enjoy photography, rock climbing, and EDM festivals. Let's hang out and see where things go."
        )

        val biosSeriousMale = listOf(
            "Looking for an honest companion to plan a beautiful future together. Family-oriented and serious.",
            "Value dedication, deep compatibility, and intellectual bonding. Hoping to find my true soulmate.",
            "Architect who loves sketching, traveling, and quiet dinners. Seeking a serious relationship leading to marriage."
        )

        val biosCasualFemale = listOf(
            "Art lover, foodie, exploring hidden gems in the city. Tell me your favorite band!",
            "Looking to meet interesting friends and see if a spark flies. Always down for pizza.",
            "Aspiring writer and book collector. Casual meetups, deep chats, looking for fun human connections."
        )

        val biosSeriousFemale = listOf(
            "Seeking a companion with matching values, supportive nature, and looking toward a lifetime bond.",
            "Looking for someone responsible, loyal, and mature. Let's build a home, not just an algorithm match.",
            "Genuinely seeking marriage. Let's learn about our values and families. No casual flirts please."
        )

        val interestsList = listOf(
            listOf("Music", "Coding", "Anime", "Coffee", "Photography"),
            listOf("Reading", "Traveling", "Baking", "Hiking", "Boardgames"),
            listOf("Fitness", "Foodie", "Cinema", "Gardening", "Art"),
            listOf("Fashion", "Startup Labs", "Nature", "Cycling", "Volunteering")
        )

        // Generate 6 high-quality mock profiles
        for (i in 1..6) {
            val gender = if (i % 2 == 0) "Female" else "Male"
            val id = "seed_person_$i"
            val name = if (gender == "Female") {
                namesFemale[(i / 2 - 1).coerceAtLeast(0) % namesFemale.size]
            } else {
                namesMale[(i / 2).coerceAtLeast(0) % namesMale.size]
            }

            val age = 22 + (i * 2) % 10
            val city = cities[i % cities.size]
            
            // Choose bio and relationship goal based on dating type config
            val isSeriousRepo = datingType.contains("Serious", ignoreCase = true) || datingType.contains("Marriage", ignoreCase = true)
            val relGoal = if (isSeriousRepo) {
                if (datingType.equals("Marriage", ignoreCase = true)) "Marriage" else "Long-term"
            } else {
                if (datingType.equals("Friendship", ignoreCase = true)) "Friendship" else "Casual"
            }

            val bio = if (gender == "Female") {
                if (isSeriousRepo) biosSeriousFemale[i % biosSeriousFemale.size] else biosCasualFemale[i % biosCasualFemale.size]
            } else {
                if (isSeriousRepo) biosSeriousMale[i % biosSeriousMale.size] else biosCasualMale[i % biosCasualMale.size]
            }

            val occ = occupations[i % occupations.size]
            val edu = educations[i % educations.size]
            val interestsStr = interestsList[i % interestsList.size].joinToString(",")
            val photoId = i // We will map integer index to a generated avatar representation or drawable asset

            val user = UserEntity(
                userId = id,
                email = "seed_${i}@example.com",
                passwordHash = "seeded_pass_hash",
                name = name,
                age = age,
                gender = gender,
                interestedIn = if (gender == "Female") "Male" else "Female",
                bio = bio,
                photosCsv = "$photoId",
                city = city,
                country = country,
                latitude = 23.8103 + (i * 0.01), // Dhaka centered variance
                longitude = 90.4125 + (i * 0.01),
                verificationStatus = if (i % 2 == 0) "Verified" else "Pending",
                subscriptionType = if (i == 1) "VIP" else if (i == 3) "Premium" else "Free"
            )

            val profile = ProfileEntity(
                profileId = "profile_$id",
                userId = id,
                interestsCsv = interestsStr,
                occupation = occ,
                education = edu,
                heightCm = 155 + (i * 3) % 25,
                relationshipGoal = relGoal,
                visibility = "Public"
            )

            result.add(Pair(user, profile))
        }

        return result
    }

    private fun getLocalizedIcebreaker(profileId: String): String {
        return when (profileId) {
            "seed_person_1" -> "Assalamu Alaikum! Heard you liked my bio. Let's talk about coffee?"
            "seed_person_2" -> "Hey there! Realized we had high compatibility. What are you looking for here?"
            "seed_person_3" -> "Hey! Your profile looks really interesting. What's your absolute favorite place to visit in town?"
            "seed_person_4" -> "Assalamu Alaikum, glad we matched! Hope you are having a wonderful day."
            "seed_person_5" -> "Oh neat, a match! What's the best book you've read recently?"
            else -> "Hey! Thanks for swiping right. Let's introduce ourselves!"
        }
    }
}
