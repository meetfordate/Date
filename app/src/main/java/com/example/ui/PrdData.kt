package com.example.ui

// Fulfills Requirements 2 (Modules)
data class PrdModule(
    val name: String,
    val isMandatory: Boolean,
    val purpose: String,
    val reasonNeeded: String
)

// Fulfills Requirements 3 (Database Schema)
data class SchemaField(val name: String, val type: String, val description: String)
data class SchemaTable(
    val tableName: String,
    val fields: List<SchemaField>,
    val relationshipsDescription: String
)

// Fulfills Requirements 7 (Monetization Pricing)
data class PlanFeature(val name: String, val isAvailable: Boolean)
data class SubPlan(
    val name: String,
    val priceUSA: String,
    val priceEurope: String,
    val priceAsia: String,
    val features: List<String>
)

// Fulfills Requirements 10 (Launch Roadmap)
data class RoadmapPhase(
    val phaseId: String,
    val title: String,
    val duration: String,
    val priorities: List<String>,
    val successMetrics: List<String>,
    val percentCompleted: Int
)

object PrdData {

    val targetMarketQuestions = listOf(
        "Target Market: Bangladesh vs Global?",
        "Dating Focus: Serious/Marrige vs Casual?",
        "Monetization: Subscription Tiers vs Free?",
        "Required Features: Matches, Chat, Reporting, Verification?"
    )

    val modulesList = listOf(
        PrdModule(
            name = "Members Area & Authentication",
            isMandatory = true,
            purpose = "Validates user logins via password hashing & email check.",
            reasonNeeded = "Prevents identity spoofing, secures private profiles, and provides a continuous experience across sessions."
        ),
        PrdModule(
            name = "CMS & SQLite Local Database",
            isMandatory = true,
            purpose = "Manages relational profile states, swipes, match records, and chat logs.",
            reasonNeeded = "Provides local data integrity in low-bandwidth regions (like rural Bangladesh) and holds structured offline states."
        ),
        PrdModule(
            name = "User Management Console",
            isMandatory = true,
            purpose = "Controls user profile settings, visual filters, visibility flags, and block records.",
            reasonNeeded = "Required to enforce system-wide safety, visibility settings (hidden vs search), and GDPR data erasure requests."
        ),
        PrdModule(
            name = "Real-time Messaging & Chat Engine",
            isMandatory = false,
            purpose = "Enables instantaneous textual exchange, typing signs, and read receipts between matches.",
            reasonNeeded = "Crucial for turning swipe interest into real conversations, establishing an interactive social loop."
        ),
        PrdModule(
            name = "AI Moderation & Smart Chat Filters",
            isMandatory = false,
            purpose = "Scans bios, chat contents, and reports programmatically for abusive behavior.",
            reasonNeeded = "Reduces human moderator overhead, scans profile pictures, and proactively blocks bots and fake catfish registrations."
        ),
        PrdModule(
            name = "Subscription and Payment Gateway",
            isMandatory = false,
            purpose = "Handles multi-region billing plans (Google Pay, SSLCommerz in BD, Stripe globally).",
            reasonNeeded = "Essential for transitioning from search matching to self-funding, driving revenue generation via Premium and VIP plans."
        )
    )

    val databaseSchema = listOf(
        SchemaTable(
            tableName = "mvp_configs (Platform State)",
            fields = listOf(
                SchemaField("id", "Integer (PK)", "Primary key (always 1)"),
                SchemaField("targetMarket", "String", "Markets: Bangladesh, USA, Europe, Asia"),
                SchemaField("datingType", "String", "Focus: Casual, Marriage, mixed, friendship"),
                SchemaField("isFeaturesMatchEnabled", "Boolean", "Toggle matching logic in-app")
            ),
            relationshipsDescription = "Uniquely configures the localized profile generators."
        ),
        SchemaTable(
            tableName = "users (Registered Core Members)",
            fields = listOf(
                SchemaField("userId", "String (PK)", "Unique UUID identifier"),
                SchemaField("email", "String", "Unique contact email address"),
                SchemaField("name", "String", "Legal/Display name of the user"),
                SchemaField("age", "Integer", "Verified age of the user"),
                SchemaField("gender", "String", "Male, Female, Non-binary"),
                SchemaField("verificationStatus", "String", "Status: Unverified, Pending, Verified"),
                SchemaField("subscriptionType", "String", "Billing: Free, Premium, VIP")
            ),
            relationshipsDescription = "Master table. Has 1-to-1 matching with 'profiles', 1-to-many parent relations with Likes (senderId/receiverId), Matches (user1/user2), Messages, Reports, and Blocks."
        ),
        SchemaTable(
            tableName = "profiles (Personal Extensible Attributes)",
            fields = listOf(
                SchemaField("profileId", "String (PK)", "Unique identifier"),
                SchemaField("userId", "String (FK)", "Reference to parent users table"),
                SchemaField("interestsCsv", "String", "Comma-separated search tags"),
                SchemaField("relationshipGoal", "String", "Casual, Marriage, Friendship"),
                SchemaField("visibility", "String", "Public, Hidden, Incognito")
            ),
            relationshipsDescription = "Linked 1-to-1 with 'users' as a detailed metadata container."
        ),
        SchemaTable(
            tableName = "likes (Swiping Actions Cast)",
            fields = listOf(
                SchemaField("likeId", "Integer (PK)", "Auto-increment primary key"),
                SchemaField("senderId", "String (FK)", "User who cast the like"),
                SchemaField("receiverId", "String (FK)", "User being liked"),
                SchemaField("timestamp", "Long", "UTC millisecond epoch")
            ),
            relationshipsDescription = "Linked many-to-1 with 'users'. Two mutual reverse entries trigger an active 'matches' row insertion."
        ),
        SchemaTable(
            tableName = "matches (Established Connections)",
            fields = listOf(
                SchemaField("matchId", "String (PK)", "Compound identifier (e.g. 'user1_user2')"),
                SchemaField("user1Id", "String (FK)", "First matched user entity"),
                SchemaField("user2Id", "String (FK)", "Second matched user entity"),
                SchemaField("matchedAt", "Long", "UTC establishment timestamp"),
                SchemaField("activeStatus", "Boolean", "False if unmatched/blocked")
            ),
            relationshipsDescription = "Has 1-to-many relationship with 'messages' using 'matchId' as outer key constraint."
        ),
        SchemaTable(
            tableName = "messages (Textual Conversational Log)",
            fields = listOf(
                SchemaField("messageId", "Integer (PK)", "Auto-incrementing key"),
                SchemaField("matchId", "String (FK)", "Linked match room"),
                SchemaField("senderId", "String (FK)", "Message author"),
                SchemaField("content", "String", "Textual content of message"),
                SchemaField("readStatus", "String", "Sent, Delivered, Read")
            ),
            relationshipsDescription = "Belongs many-to-1 with 'matches'."
        ),
        SchemaTable(
            tableName = "reports / blocks (Trust & Safety Console)",
            fields = listOf(
                SchemaField("reportId / blockId", "Integer (PK)", "Auto-incrementing primary key"),
                SchemaField("reporterId / blockerId", "String (FK)", "User reporting/blocking"),
                SchemaField("reportedUserId / blockedId", "String (FK)", "User being targeted"),
                SchemaField("reason", "String", "Abuse/bot context (Reports only)"),
                SchemaField("status", "String", "Status: Pending, Reviewed, Resolved")
            ),
            relationshipsDescription = "Many-to-1 with 'users' core data. Blocks immediately hide swipable profiles."
        )
    )

    val workflowSteps = listOf(
        "1. Like Registered" to "User A swipes right on User B. A 'likes' database record is saved in Room with metadata.",
        "2. Mutual Check" to "Database scan checks if a pre-existing like from User B to User A resides in the 'likes' table.",
        "3. Match Created" to "TRUE? A compound 'matches' record is initialized. BOTH users now view each other in the Chat room list.",
        "4. Chat Initiation" to "Any participant can send message logs. Messages table accepts row indices. Block validations are continuously active.",
        "5. Moderation/Safety" to "If either reports/blocks, 'matches' activeStatus drops to false. Chat vanishes, and user is blacklisted from browser."
    )

    val subscriptionPlans = listOf(
        SubPlan(
            name = "Free Plan",
            priceUSA = "$0.00 / mo",
            priceEurope = "€0.00 / mo",
            priceAsia = "৳0 / mo",
            features = listOf(
                "Limited swiping cards (25 per day)",
                "Standard geographic filters",
                "Text messages solely to mutual matches"
            )
        ),
        SubPlan(
            name = "Premium Connect",
            priceUSA = "$14.99 / mo",
            priceEurope = "€13.50 / mo",
            priceAsia = "৳250 / mo",
            features = listOf(
                "Infinite swipe cards everyday",
                "Advanced category tags & interests filters",
                "Access to the 'See Who Liked Me' deck",
                "Weekly profile boost (+200% visibility)"
            )
        ),
        SubPlan(
            name = "Chat For Date VIP",
            priceUSA = "$29.99 / mo",
            priceEurope = "€27.00 / mo",
            priceAsia = "৳499 / mo",
            features = listOf(
                "Absolute priority visibility in swipe decks",
                "Real-time message read receipts (delivered vs read)",
                "Incognito mode browsing (visible solely to those you liked)",
                "Passport mode (change cities and match globally)",
                "AI compatibility helper highlights"
            )
        )
    )

    val roadmapPhases = listOf(
        RoadmapPhase(
            phaseId = "Phase 1",
            title = "MVP - Core Foundation",
            duration = "Months 1 - 2",
            priorities = listOf(
                "Set up robust SQLite/Room local persistence",
                "Integrate edge-to-edge Compose UI card animations",
                "Enforce Trust & Safety blocks and reports",
                "Launch basic localized onboarding wizard"
            ),
            successMetrics = listOf(
                "Crash-free sessions > 99.5%",
                "Card swiping lag below 16ms (60fps)",
                "Local database write latency < 5ms"
            ),
            percentCompleted = 100
        ),
        RoadmapPhase(
            phaseId = "Phase 2",
            title = "Growth & Engagement",
            duration = "Months 3 - 4",
            priorities = listOf(
                "Add push notifications on matches & incoming messages",
                "Integrate SSLCommerz (BD mobile wallets) & Stripe Gateway",
                "Implement photo identity verification via face scan matching"
            ),
            successMetrics = listOf(
                "DAU/MAU ratio target > 35%",
                "First-day onboarding drop-off below 15%",
                "Premium plan subscription conversion rate > 3.2%"
            ),
            percentCompleted = 45
        ),
        RoadmapPhase(
            phaseId = "Phase 3",
            title = "AI Companion & Smart Matching",
            duration = "Months 5 - 6",
            priorities = listOf(
                "Deploy server-side Google Gemini Flash AI analyzer",
                "Read bio keywords and generate conversational match prompts",
                "Implement automated harmful/inappropriate picture filtering"
            ),
            successMetrics = listOf(
                "Chat exchange length per match climbs +40%",
                "False-positive report rates fall under 2%",
                "AI icebreakers click-through rate over 65%"
            ),
            percentCompleted = 15
        ),
        RoadmapPhase(
            phaseId = "Phase 4",
            title = "Global Scaling & Advanced Monetization",
            duration = "Months 7+",
            priorities = listOf(
                "Rollout hyper-local Passport features in international hubs",
                "Introduce Group Events and local cafe booking sponsorships",
                "Enable user-generated live profile streaming for VIPs"
            ),
            successMetrics = listOf(
                "Active paying VIP members exceed 10,000",
                "Month-over-month ARR expansion of 20%",
                "Net Promoter Score (NPS) > 65"
            ),
            percentCompleted = 0
        )
    )

    val safetyPolicySummary = """
        Chat For Date is built on the pillars of respect, cultural sensitivity, and uncompromised safety.
        
        1. ANTI-HARASSMENT MANDATE
        Any user committing verbal abuse, unsolicited vulgarity, microaggressions, or persistent spam will be flagged.
        Our system executes a ZERO-tolerance instant ban on profiles verified with multiple reports.
        
        2. GDPR & DATA PRIVACY COMPLIANCE
        The application respects local and international laws. Users can demand:
        • Instant Data Erasure: Triggering "Delete Account" deletes their User, Profile, Likes, Matches, and Chat logs completely from Room.
        • Safe Encryption: Private messages and authentications are securely compiled.
        
        3. CATFISH AND FRAUD PREVENTION
        • Verification Checkmarks are assigned to members submitting secure face scans.
        • Standard matching restricts interactions to confirmed users, keeping the pipeline free of anonymous bots.
    """.trimIndent()
}
