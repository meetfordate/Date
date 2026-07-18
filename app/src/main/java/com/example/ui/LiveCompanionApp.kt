package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MvpConfigEntity
import com.example.data.ProfileEntity
import com.example.data.UserEntity
import com.example.data.MessageEntity
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun LiveCompanionApp(viewModel: AppViewModel) {
    val config by viewModel.configState.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val activeMatches by viewModel.activeMatches.collectAsState()
    val currentUser by viewModel.currentUserFlow.collectAsState()
    val currentProfile by viewModel.currentUserProfileFlow.collectAsState()
    val selectedMatchId by viewModel.selectedMatchId.collectAsState()
    val isMatchedPerson by viewModel.isMatchedCelebration.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    var activeScreen by remember { mutableStateOf("WELCOME") } // "WELCOME" | "ONBOARDING" | "BROWSE" | "MATCHES" | "PROFILE"

    // Sync screen flow: if user is logged in, skip welcome
    LaunchedEffect(currentUser) {
        if (currentUser != null && currentUser!!.name != "Ami") {
            if (activeScreen == "WELCOME" || activeScreen == "ONBOARDING") {
                activeScreen = "BROWSE"
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // --- Professional Polish Top App Header ---
            if (activeScreen in listOf("BROWSE", "MATCHES", "PROFILE") && selectedMatchId == null) {
                val appTitle = "Chat For Date"
                val initialLogo = "C"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color(0xFF6750A4),
                            shadowElevation = 3.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initialLogo,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Text(
                            text = appTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    // Preferences / Settings trigger button matching Design HTML outline/button theme
                    IconButton(
                        onClick = { viewModel.selectMatch(null) ; activeScreen = "PROFILE" },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Preferences",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // --- Live Screen Body Content ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeScreen) {
                    "WELCOME" -> {
                        LandingWelcomeView(
                            config = config,
                            onStartAuth = { activeScreen = "ONBOARDING" },
                            onDemoAccess = { activeScreen = "BROWSE" }
                        )
                    }
                    "ONBOARDING" -> {
                        OnboardingFormView(
                            config = config,
                            onSubmit = { name, age, gender, interestedIn, city, bio, interests, goal ->
                                viewModel.submitOnboarding(name, age, gender, interestedIn, city, bio, interests, goal)
                                activeScreen = "BROWSE"
                            }
                        )
                    }
                    "BROWSE" -> {
                        val cards by viewModel.browsableProfiles.collectAsState()
                        BrowseUsersSwipeView(
                            config = config,
                            profilesList = cards,
                            onSwipeLeft = { profileId -> viewModel.onSwipe(profileId, isLike = false) },
                            onSwipeRight = { profileId -> viewModel.onSwipe(profileId, isLike = true) },
                            onBlockUser = { profileId -> viewModel.blockActiveUser(profileId) },
                            onReportUser = { profileId, reason -> viewModel.reportActiveUser(profileId, reason) }
                        )
                    }
                    "MATCHES" -> {
                        MatchesAndChatView(
                            activeMatches = activeMatches,
                            allUsers = allUsers,
                            selectedMatchId = selectedMatchId,
                            chatMessages = viewModel.chatMessages,
                            currentUserId = viewModel.currentUserId,
                            onSelectMatch = { matchId -> viewModel.selectMatch(matchId) },
                            onSendMessage = { matchId, txt -> viewModel.sendChatMessage(matchId, txt) },
                            onUnmatch = { matchId -> 
                                viewModel.selectMatch(null)
                                coroutineScope.launch { viewModel.blockActiveUser(matchId) }
                            }
                        )
                    }
                    "PROFILE" -> {
                        UserProfileAndPricingView(
                            config = config,
                            currentUser = currentUser,
                            currentProfile = currentProfile,
                            onUpgrade = { planType -> viewModel.performPlanUpgrade(planType) },
                            onLogOut = {
                                coroutineScope.launch {
                                    viewModel.blockActiveUser("reset_all")
                                    activeScreen = "WELCOME"
                                }
                            },
                            onUpdateProfile = { age, gender, city, purpose ->
                                viewModel.updateUserProfile(age, gender, city, purpose)
                            }
                        )
                    }
                }
            }

            // --- Companion Navigation Bar (Professional Polish Themed) ---
            NavigationBar(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color(0xFFF3EDF7) // Exact container color from Design HTML spec
            ) {
                val navBarItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF1D192B),
                    selectedTextColor = Color(0xFF1D192B),
                    indicatorColor = Color(0xFFE8DEF8), // Exact selection capsule color from HTML
                    unselectedIconColor = Color(0xFF1D192B).copy(alpha = 0.6f),
                    unselectedTextColor = Color(0xFF1D192B).copy(alpha = 0.6f)
                )

                NavigationBarItem(
                    selected = activeScreen == "BROWSE",
                    onClick = { activeScreen = "BROWSE" ; viewModel.selectMatch(null) },
                    icon = { Icon(imageVector = Icons.Default.Favorite, contentDescription = "Browse") },
                    label = { Text("Swipe", style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)) },
                    colors = navBarItemColors,
                    modifier = Modifier.testTag("nav_btn_swipe")
                )
                NavigationBarItem(
                    selected = activeScreen == "MATCHES",
                    onClick = { activeScreen = "MATCHES" },
                    icon = { 
                        BadgedBox(badge = {
                            if (activeMatches.isNotEmpty()) {
                                Badge { Text("${activeMatches.size}") }
                            }
                        }) {
                            Icon(imageVector = Icons.Default.ChatBubble, contentDescription = "Chats")
                        }
                    },
                    label = { Text("Matches", style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)) },
                    colors = navBarItemColors,
                    modifier = Modifier.testTag("nav_btn_chats")
                )
                NavigationBarItem(
                    selected = activeScreen == "PROFILE",
                    onClick = { activeScreen = "PROFILE" },
                    icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)) },
                    colors = navBarItemColors,
                    modifier = Modifier.testTag("nav_btn_profile")
                )
            }
        }

        // --- CELEBRATION INSTANT MATCH SPLASH OVERLAY ---
        AnimatedVisibility(
            visible = isMatchedPerson != null,
            enter = fadeIn() + scaleIn(animationSpec = spring(stiffness = Spring.StiffnessHigh)),
            exit = fadeOut() + scaleOut()
        ) {
            val person = isMatchedPerson
            if (person != null) {
                InstantMatchSplashOverlay(
                    matchedUser = person,
                    onDismiss = { viewModel.dismissCelebration() ; activeScreen = "MATCHES" }
                )
            }
        }
    }
}

// ------ VIEW: LANDING WELCOME PAGE ------
@Composable
fun LandingWelcomeView(
    config: MvpConfigEntity,
    onStartAuth: () -> Unit,
    onDemoAccess: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFEF7FF),
                        Color(0xFFE8DEF8)
                    )
                )
            )
            .padding(24.dp)
    ) {
        // Decorative background abstract dynamic circle 1
        Box(
            modifier = Modifier
                .size(220.dp)
                .offset(x = (-60).dp, y = (-40).dp)
                .background(Color(0xFF6750A4).copy(alpha = 0.04f), CircleShape)
        )

        // Decorative background abstract dynamic circle 2
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 50.dp, y = 50.dp)
                .background(Color(0xFFB3261E).copy(alpha = 0.03f), CircleShape)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Heart Brand Logo Symbol - Polished with double shadow and custom linear gradient
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .shadow(8.dp, CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF6750A4),
                                Color(0xFFE91E63)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Heart logo",
                    tint = Color.White,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Professional badge tag
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6750A4).copy(alpha = 0.12f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "DIVERSE & VERIFIED RELATIONSHIPS",
                    color = Color(0xFF6750A4),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Chat For Date",
                fontSize = 44.sp,
                color = Color(0xFF1D1B20),
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp
            )

            Text(
                text = if (config.targetMarket == "Bangladesh") {
                    "Bangladesh’s Premier Relational Space"
                } else {
                    "Find genuine compatibility and real human matching."
                },
                color = Color(0xFF49454F),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp)
            )

            Spacer(modifier = Modifier.height(44.dp))

            // Action: Signup/Register (Themed Primary Button)
            Button(
                onClick = onStartAuth,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(4.dp, RoundedCornerShape(26.dp))
                    .testTag("start_registration_btn"),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HowToReg,
                        contentDescription = "Register Icon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Account Registration Signup",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Option: Skip / Run demo directly (Dynamic Outlined Theme Button)
            OutlinedButton(
                onClick = onDemoAccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("skip_demo_btn"),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(2.dp, Color(0xFF6750A4)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6750A4))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Launch,
                        contentDescription = "Explore Icon",
                        tint = Color(0xFF6750A4),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Explore Seeding Simulated Profiles",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF6750A4)
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Trust badge info with security symbol
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.5f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Shield",
                    tint = Color(0xFF388E3C),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "100% Secure SSL & Verified Profiles",
                    color = Color(0xFF1D1B20).copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ------ VIEW: ONBOARDING REGISTRATION FORM WIZARD ------
@Composable
fun OnboardingFormView(
    config: MvpConfigEntity,
    onSubmit: (name: String, age: Int, gender: String, interestedIn: String, city: String, bio: String, interests: String, goal: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("24") }
    var gender by remember { mutableStateOf("Male") }
    var interestedIn by remember { mutableStateOf("Female") }
    var city by remember { mutableStateOf(if (config.targetMarket == "Bangladesh") "Dhaka" else "New York") }
    var bio by remember { mutableStateOf("") }
    var interests by remember { mutableStateOf("Coffee,Movies,Music,Biking") }
    var goal by remember { mutableStateOf(if (config.datingType == "Marriage") "Marriage" else "Long-term") }

    val stateScroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(stateScroll)
                .padding(24.dp)
        ) {
            Text(
                text = "Onboarding Profile Wizard",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Fulfill onboarding criteria and synchronize detail collection profiles inside SQLite room repository tables.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your Full Name") },
                placeholder = { Text("e.g., Tanvir Rahman") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("onboard_name_input")
            )

            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Your Verified Age") },
                placeholder = { Text("e.g., 24 (min 18)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("onboard_age_input")
            )

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Your City Residence") },
                placeholder = { Text("e.g., Dhaka or Sylhet") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("onboard_city_input")
            )

            Text(
                text = "Gender Identity Selection:",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                listOf("Male", "Female", "Everyone").forEach { g ->
                    ElevatedFilterChip(
                        selected = gender == g,
                        onClick = { gender = g },
                        label = { Text(g) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            Text(
                text = "Interested In:",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                listOf("Male", "Female", "Everyone").forEach { i ->
                    ElevatedFilterChip(
                        selected = interestedIn == i,
                        onClick = { interestedIn = i },
                        label = { Text(i) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Share Your Biography") },
                placeholder = { Text("Loving music, coffee walks, and sincere connections.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(vertical = 8.dp)
                    .testTag("onboard_bio_input")
            )

            OutlinedTextField(
                value = interests,
                onValueChange = { interests = it },
                label = { Text("Search Interests (Comma separated)") },
                placeholder = { Text("Music,Coding,Travel,Fitness") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("onboard_interests_input")
            )

            Text(
                text = "Your Relationship Goals:",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                listOf("Marriage", "Long-term", "Casual", "Friendship").forEach { rGoal ->
                    ElevatedFilterChip(
                        selected = goal == rGoal,
                        onClick = { goal = rGoal },
                        label = { Text(rGoal) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isNotEmpty() && age.isNotEmpty()) {
                        onSubmit(name, age.toIntOrNull() ?: 24, gender, interestedIn, city, bio, interests, goal)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("onboarding_submit_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Complete Profile Settings", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ------ VIEW: BROWSE CARDS SWIPE INTERFACE ------
@Composable
fun BrowseUsersSwipeView(
    config: MvpConfigEntity,
    profilesList: List<UserEntity>,
    onSwipeLeft: (profileId: String) -> Unit,
    onSwipeRight: (profileId: String) -> Unit,
    onBlockUser: (profileId: String) -> Unit,
    onReportUser: (profileId: String, reason: String) -> Unit
) {
    var reportDialogTarget by remember { mutableStateOf<UserEntity?>(null) }
    var reportReason by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
            .padding(16.dp)
    ) {
        if (profilesList.isEmpty()) {
            // Cards Exhausted View
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "Empty profiles",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Swiping Profiles Nearby!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (config.targetMarket == "Bangladesh") {
                        "All local profiles in Dhaka/Chittagong/Sylhet swiped. Try toggling Dating Focus or changing locations!"
                    } else {
                        "All global profiles cleared. Toggle dating focus parameters to reset custom seed listings."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp)
                )
            }
        } else {
            // Swipe Stack Card view (Professional Polish Themed)
            val topPerson = profilesList.first()

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF201A1B))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        
                        // Main Avatar Profile Canvas - Dark premium backdrop matching HTML
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF36343B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(116.dp)
                                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                                        .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(92.dp)
                                            .background(getDynamicThemeColor(topPerson.name), CircleShape)
                                            .border(3.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = topPerson.name.take(1) + (topPerson.name.split(" ").lastOrNull()?.take(1) ?: ""),
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                // Verified Profile badge matching HTML container scheme
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Profile Tag",
                                        tint = Color(0xFFD0BCFF),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "VERIFIED PROFILE",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }

                        // Bottom-to-top Dark Gradient overlay for maximum readability
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.15f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.85f)
                                        ),
                                        startY = 100f
                                    )
                                )
                        )

                        // Relative overlaid details panel at the bottom of the card
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            // Name & Age with customized checked badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${topPerson.name}, ${topPerson.age}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                if (topPerson.verificationStatus == "Verified") {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(Color(0xFFD0BCFF), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Verified status indicator",
                                            tint = Color(0xFF381E72),
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Location Pin info matching HTML Dhaka details
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Location Pin",
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${topPerson.city} • ${topPerson.country}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.Normal
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Biography text box with auto truncation
                            Text(
                                text = topPerson.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 19.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Custom backdrop blur glassmorphic badges from HTML config spec
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(
                                    "Design",
                                    "Photography",
                                    "Travel"
                                ).forEach { interest ->
                                    Box(
                                        modifier = Modifier
                                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = interest,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        // Top Right block / reporting quick controls
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { onBlockUser(topPerson.userId) },
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                                    .testTag("block_user_btn")
                            ) {
                                Icon(imageVector = Icons.Default.Block, contentDescription = "Block", tint = Color.White)
                            }
                            IconButton(
                                onClick = { reportDialogTarget = topPerson },
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                                    .testTag("report_user_btn")
                            ) {
                                Icon(imageVector = Icons.Default.Report, contentDescription = "Report", tint = Color.White)
                            }
                        }
                    }
                }

                // Swiping Action Controls - Exact match to HTML bottom buttons layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Pass Button (White circle, border #CAC4D0, Close icon colored error Red)
                    IconButton(
                        onClick = { onSwipeLeft(topPerson.userId) },
                        modifier = Modifier
                            .shadow(6.dp, CircleShape)
                            .size(56.dp)
                            .background(Color.White, CircleShape)
                            .border(1.dp, Color(0xFFCAC4D0), CircleShape)
                            .testTag("pass_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Pass profile",
                            tint = Color(0xFFB3261E),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    // 2. Star / Superlike midway button (White circle, blue star, border #CAC4D0)
                    IconButton(
                        onClick = { onSwipeRight(topPerson.userId) },
                        modifier = Modifier
                            .shadow(4.dp, CircleShape)
                            .size(48.dp)
                            .background(Color.White, CircleShape)
                            .border(1.dp, Color(0xFFCAC4D0), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Super like profile",
                            tint = Color(0xFF0061A4),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    // 3. Like Button (Heart icon, solid purple background #6750A4)
                    IconButton(
                        onClick = { onSwipeRight(topPerson.userId) },
                        modifier = Modifier
                            .shadow(6.dp, CircleShape)
                            .size(56.dp)
                            .background(Color(0xFF6750A4), CircleShape)
                            .testTag("like_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Like profile",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

    // --- REPORT CONTEXT POPUP DIALOGUE ---
    if (reportDialogTarget != null) {
        val target = reportDialogTarget!!
        AlertDialog(
            onDismissRequest = { reportDialogTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (reportReason.isNotEmpty()) {
                            onReportUser(target.userId, reportReason)
                            reportDialogTarget = null
                            reportReason = ""
                        }
                    },
                    modifier = Modifier.testTag("confirm_report_btn")
                ) {
                    Text("Submit Report", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { reportDialogTarget = null }) {
                    Text("Cancel")
                }
            },
            title = { Text("Report Profile") },
            text = {
                Column {
                    Text("Please explain why you are reporting ${target.name}. We investigate all requests to ensure community guidelines compliance.")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("Reason (e.g. offensive bio, fake avatar)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .testTag("report_reason_input")
                    )
                }
            }
        )
    }
}
}

// ------ VIEW: INSTANT MATCH CELEBRATION OVERLAY SPLASH PANEL ------
@Composable
fun InstantMatchSplashOverlay(
    matchedUser: UserEntity,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
            .clickable { onDismiss() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Glow Heart",
                tint = Color(0xFFEF5350),
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    .padding(16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "It's a Mutual Match!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "You and ${matchedUser.name} have swiped each other! Hearts are matched.",
                color = Color.LightGray,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Dual Profile Nodes
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color.Gray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Ami", color = Color.White, fontWeight = FontWeight.Bold) 
                }
                Spacer(modifier = Modifier.width(16.dp))
                Icon(imageVector = Icons.Default.Link, contentDescription = "Matched", tint = Color.White, modifier = Modifier.size(34.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(getDynamicThemeColor(matchedUser.name), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(matchedUser.name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("dismiss_celebration_btn")
            ) {
                Text("Send Chat Icebreaker Now", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// ------ VIEW: MATCHES DIRECTORY & PREMIUM CHAT VIEWER ------
@Composable
fun MatchesAndChatView(
    activeMatches: List<com.example.data.MatchEntity>,
    allUsers: List<UserEntity>,
    selectedMatchId: String?,
    chatMessages: StateFlow<List<MessageEntity>>,
    currentUserId: String,
    onSelectMatch: (matchId: String?) -> Unit,
    onSendMessage: (matchId: String, content: String) -> Unit,
    onUnmatch: (matchId: String) -> Unit
) {
    val messages by chatMessages.collectAsState(initial = emptyList())

    if (selectedMatchId == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Chat For Date Lounge",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Only mutual matching companions are cleared to establish text exchange according to privacy laws.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (activeMatches.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Empty",
                        tint = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No Established Matches Available",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "Keep swiping right on profiles! Matches establish automatically when cards like you back.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 6.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        Text(
                            text = "My Direct Connects (${activeMatches.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }

                    items(activeMatches) { match ->
                        val partnerId = if (match.user1Id == currentUserId) match.user2Id else match.user1Id
                        val partner = allUsers.find { it.userId == partnerId }
                        
                        if (partner != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectMatch(match.matchId) }
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                                    .testTag("match_item_${partner.userId}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(getDynamicThemeColor(partner.name), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = partner.name.take(2).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 14.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = partner.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        if (partner.verificationStatus == "Verified") {
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = "Verified tag",
                                                tint = Color(0xFF29B6F6),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Status: Match established on local Room database. Tap to chat.",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Open Chat",
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    } else {
        val activeMatchId = selectedMatchId
        val currentMatch = activeMatches.find { it.matchId == activeMatchId }
        val partnerId = currentMatch?.let { if (it.user1Id == currentUserId) it.user2Id else it.user1Id }
        val partner = allUsers.find { it.userId == partnerId }

        var messageText by remember { mutableStateOf("") }

        if (partner != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Header Panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onSelectMatch(null) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(getDynamicThemeColor(partner.name), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(partner.name.take(2).uppercase(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = partner.name,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Active chat room • Verified Connected",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = { onUnmatch(activeMatchId) },
                        modifier = Modifier.testTag("unmatch_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Cancel, contentDescription = "Cancel connection", tint = Color.Red.copy(alpha = 0.8f))
                    }
                }

                // Messages Log Scrolling Box
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    items(messages) { msg ->
                        val isSelf = msg.senderId == currentUserId
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentAlignment = if (isSelf) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isSelf) 12.dp else 0.dp,
                                    bottomEnd = if (isSelf) 0.dp else 12.dp
                                ),
                                color = if (isSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = msg.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelf) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.End,
                                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                                    ) {
                                        Text(
                                            text = msg.readStatus, 
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = if (isSelf) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Message Text Entry bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            placeholder = { Text("Write your message...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("message_input_field"),
                            maxLines = 2,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (messageText.isNotEmpty()) {
                                    onSendMessage(activeMatchId, messageText)
                                    messageText = ""
                                }
                            },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .testTag("send_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }
    }
}

// ------ VIEW: USER PROFILE AND BILLING / PRICING OPTIONS ------
@Composable
fun UserProfileAndPricingView(
    config: MvpConfigEntity,
    currentUser: UserEntity?,
    currentProfile: ProfileEntity?,
    onUpgrade: (String) -> Unit,
    onLogOut: () -> Unit,
    onUpdateProfile: (age: Int, gender: String, city: String, purpose: String) -> Unit
) {
    val scrollState = rememberScrollState()

    // Form inputs state synced with DB when DB changes
    var isEditing by remember { mutableStateOf(false) }
    var ageState by remember(currentUser) { mutableStateOf(currentUser?.age ?: 24) }
    var genderState by remember(currentUser) { mutableStateOf(currentUser?.gender ?: "Male") }
    var cityState by remember(currentUser) { mutableStateOf(currentUser?.city ?: "Dhaka") }
    var purposeState by remember(currentProfile) { mutableStateOf(currentProfile?.relationshipGoal ?: "Mixed") }
    var showSuccessBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header profile display
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (currentUser?.name != "Ami") currentUser?.name?.take(2)?.uppercase() ?: "AM" else "AM",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentUser?.name ?: "Guest User",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = (currentUser?.city ?: "Dhaka") + ", " + (currentUser?.country ?: "Bangladesh"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Current Tier: " + (currentUser?.subscriptionType ?: "Free"),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Details Section (Supports real-time inline editing)
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "Edit My Profile Details" else "My Profile Details",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                if (!isEditing) {
                    TextButton(
                        onClick = { isEditing = true },
                        modifier = Modifier.testTag("edit_profile_toggle_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Success Alert Banner
            if (showSuccessBanner) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE8F5E9)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Profile details updated successfully!",
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
                LaunchedEffect(Unit) {
                    delay(3000)
                    showSuccessBanner = false
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                if (isEditing) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. AGE INPUT (with dynamic Slider pairing)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Select Age",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$ageState Years Old",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Slider(
                                value = ageState.toFloat(),
                                onValueChange = { ageState = it.toInt() },
                                valueRange = 18f..80f,
                                modifier = Modifier.testTag("profile_age_slider")
                            )
                        }

                        // 2. GENDER SELECTION (Dynamic chips row)
                        Column {
                            Text(
                                text = "Gender",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Male", "Female", "Non-binary").forEach { g ->
                                    val isSelected = genderState.equals(g, ignoreCase = true)
                                    val chipColor = if (isSelected) {
                                        FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            labelColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        FilterChipDefaults.filterChipColors()
                                    }
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { genderState = g },
                                        label = { Text(g, fontWeight = FontWeight.SemiBold) },
                                        colors = chipColor,
                                        leadingIcon = if (isSelected) {
                                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        } else null,
                                        modifier = Modifier.testTag("gender_chip_$g")
                                    )
                                }
                            }
                        }

                        // 3. LOCATION / CITY INPUT
                        Column {
                            Text(
                                text = "Current Location (City)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            OutlinedTextField(
                                value = cityState,
                                onValueChange = { cityState = it },
                                placeholder = { Text("Enter city name (e.g. Dhaka, Banani)") },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Location Pin", tint = MaterialTheme.colorScheme.primary)
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_location_input"),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                )
                            )
                        }

                        // 4. PURPOSE TO JOIN THE COMMUNITY (Dating / Relationship Goals Selection)
                        Column {
                            Text(
                                text = "Community Join Purpose",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Marriage", "Long-term", "Casual", "Friendship", "Mixed").forEach { purpose ->
                                    val isSelected = purposeState.equals(purpose, ignoreCase = true)
                                    val chipColor = if (isSelected) {
                                        FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.secondary,
                                            labelColor = MaterialTheme.colorScheme.onSecondary
                                        )
                                    } else {
                                        FilterChipDefaults.filterChipColors()
                                    }
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { purposeState = purpose },
                                        label = { Text(purpose, fontWeight = FontWeight.SemiBold) },
                                        colors = chipColor,
                                        leadingIcon = if (isSelected) {
                                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        } else null,
                                        modifier = Modifier.testTag("purpose_chip_$purpose")
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Actions Panel (Save / Cancel)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    // Reset fields to current and dismiss
                                    ageState = currentUser?.age ?: 24
                                    genderState = currentUser?.gender ?: "Male"
                                    cityState = currentUser?.city ?: "Dhaka"
                                    purposeState = currentProfile?.relationshipGoal ?: "Mixed"
                                    isEditing = false
                                },
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Text("Cancel", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    onUpdateProfile(ageState, genderState, cityState, purposeState)
                                    isEditing = false
                                    showSuccessBanner = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f).height(46.dp).testTag("save_profile_details_btn")
                            ) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = "Save Icon", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Info", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // Read only display mode
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Age", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = "${currentUser?.age ?: "N/A"} years old", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "Gender", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = currentUser?.gender ?: "N/A", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Location", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = (currentUser?.city ?: "N/A") + ", " + (currentUser?.country ?: "N/A"), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "Purpose of Joining", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = currentProfile?.relationshipGoal ?: "N/A", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Text(text = "Biography", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = currentUser?.bio ?: "N/A", fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = "Dating Interests", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = currentProfile?.interestsCsv ?: "N/A", fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Regional Pricing Plans ---
            Text(
                text = "Upgrade Connect Subscription Plans",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Pricing localization automatically adapts according to the Target Market parameters checked in our Simulator panel.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Localized Plan options cards
            PrdData.subscriptionPlans.forEach { plan ->
                val localizedPrice = when (config.targetMarket) {
                    "Bangladesh" -> plan.priceAsia
                    "Europe" -> plan.priceEurope
                    else -> plan.priceUSA
                }

                val isCurrentRole = currentUser?.subscriptionType == plan.name.split(" ").last() || 
                                    (currentUser?.subscriptionType == "Free" && plan.name.startsWith("Free"))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(
                            2.dp,
                            if (isCurrentRole) MaterialTheme.colorScheme.primary else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrentRole) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = plan.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(text = localizedPrice, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, fontSize = 15.sp)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        plan.features.forEach { feature ->
                            Text(text = "✓ $feature", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        if (!isCurrentRole) {
                            Button(
                                onClick = { onUpgrade(plan.name.split(" ").last()) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .testTag("upgrade_btn_${plan.name.split(" ").last()}"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Select " + plan.name + " Plan", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- GDPR Instant Data Erasure (Req 8) ---
            Text(
                text = "Privacy Regulations & Security",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "GDPR requires immediate, comprehensive deletion of digital residues upon user demand.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Button(
                onClick = onLogOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("gdpr_erase_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
            ) {
                Icon(imageVector = Icons.Default.DeleteForever, contentDescription = "Trash Icon")
                Spacer(modifier = Modifier.width(6.dp))
                Text("GDPR Instant Data Erasure (Reset)", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

fun getDynamicThemeColor(name: String): Color {
    val hash = name.hashCode()
    val colors = listOf(
        Color(0xFFFF5252), // Vibrant Red
        Color(0xFFE040FB), // Vibrant Purple
        Color(0xFF29B6F6), // Sky Blue
        Color(0xFF66BB6A), // Fresh Green
        Color(0xFFFFA726), // Warm Orange
        Color(0xFF8D6E63)  // Clean Brown
    )
    return colors[kotlin.math.abs(hash) % colors.size]
}

