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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MvpConfigEntity
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrdAndSandboxScreen(viewModel: AppViewModel) {
    val config by viewModel.configState.collectAsState()
    val testLogs by viewModel.testLogs.collectAsState()
    val scope = rememberCoroutineScope()

    var activeSubTab by remember { mutableStateOf("PRD_DOCS") } // "PRD_DOCS" | "DATABASE_SCHEMA" | "TESTING_ROADMAP"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Header Section with Gradient ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = "Specs Simulator",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (config.targetMarket == "Bangladesh") "Milan • Product Studio & MVP" else "HeartSync • Product Studio & MVP",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "Configure MVP params in real-time. Changes filter immediately into the Android swipe companion app, pricing menus, and locations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // --- MVP Configurator Panel (Fulfills Req 1) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "1. Interactive MVP Customizer",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                // Market Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Target Market:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.width(110.dp)
                    )
                    FlowRow(
                        modifier = Modifier.weight(1f),
                    ) {
                        listOf("Bangladesh", "USA", "Europe", "Global").forEach { market ->
                            val isSelected = config.targetMarket.equals(market, ignoreCase = true)
                            ElevatedFilterChip(
                                selected = isSelected,
                                onClick = { viewModel.changeMvpConfig(market, config.datingType) },
                                label = { Text(market) },
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("market_chip_$market")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Dating Style Focus
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dating Focus:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.width(110.dp)
                    )
                    FlowRow(
                        modifier = Modifier.weight(1f)
                    ) {
                        listOf("Mixed", "Marriage", "Casual", "Friendship").forEach { focus ->
                            val isSelected = config.datingType.equals(focus, ignoreCase = true)
                            ElevatedFilterChip(
                                selected = isSelected,
                                onClick = { viewModel.changeMvpConfig(config.targetMarket, focus) },
                                label = { Text(focus) },
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("focus_chip_$focus")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Config hint",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (config.targetMarket == "Bangladesh") {
                            "Status: Bangladesh profiles enabled. Cities: Dhaka, Chittagong, Sylhet. Currency: Taka (৳)."
                        } else {
                            "Status: Global profiles enabled. Cities: New York, San Francisco. Currency: USD ($)."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- Tab Controls for PRD Explorer & Tester ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { activeSubTab = "PRD_DOCS" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "PRD_DOCS") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (activeSubTab == "PRD_DOCS") MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
                    .testTag("tab_prd_docs")
            ) {
                Text("PRD Specs", fontSize = 12.sp)
            }
            Button(
                onClick = { activeSubTab = "DATABASE_SCHEMA" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "DATABASE_SCHEMA") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (activeSubTab == "DATABASE_SCHEMA") MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .weight(1.1f)
                    .padding(horizontal = 2.dp)
                    .testTag("tab_database")
            ) {
                Text("Visual DB", fontSize = 12.sp)
            }
            Button(
                onClick = { activeSubTab = "TESTING_ROADMAP" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "TESTING_ROADMAP") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (activeSubTab == "TESTING_ROADMAP") MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
                    .testTag("tab_testing")
            ) {
                Text("Sandbox Test", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- Tab Contents Area ---
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            when (activeSubTab) {
                "PRD_DOCS" -> {
                    PRDDocsExplorerView()
                }
                "DATABASE_SCHEMA" -> {
                    DatabaseVisualizerView()
                }
                "TESTING_ROADMAP" -> {
                    SandboxTestingView(testLogs) {
                        viewModel.runInteractiveTestCases()
                    }
                }
            }
        }
    }
}

// ------ SECTION: PRD DOCS EXTENSIVE SPECIFICATION VIEW ------
@Composable
fun PRDDocsExplorerView() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 2. Install Required Modules Block
        item {
            PRDSectionHeader(title = "2. Required Modules Design", icon = Icons.Default.Extension)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    PrdData.modulesList.forEach { module ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Icon(
                                imageVector = if (module.isMandatory) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "Requirement status",
                                tint = if (module.isMandatory) Color(0xFF4CAF50) else MaterialTheme.colorScheme.outline,
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = module.name + " (" + (if (module.isMandatory) "Mandatory" else "Optional") + ")",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Purpose: ${module.purpose}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Scope Need: ${module.reasonNeeded}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                        Divider(
                            modifier = Modifier.padding(vertical = 6.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // 5. Build Core Workflows Block
        item {
            PRDSectionHeader(title = "5. Core Workflows", icon = Icons.Default.AltRoute)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    PrdData.workflowSteps.forEach { step ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = step.first.take(1),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = step.first, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = step.second,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        // 6. User Experience sequential node flow chart
        item {
            PRDSectionHeader(title = "6. Unified UX Operational Flow", icon = Icons.Default.Timeline)
            Text(
                text = "The lifecycle sequence transitions logically from onboarding to conversion:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                UXFlowGlowNodes()
            }
        }

        // 8. Legal Policies blocks
        item {
            PRDSectionHeader(title = "8. Legal Policies & GDPR Outline", icon = Icons.Default.Gavel)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = PrdData.safetyPolicySummary,
                        style = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Compliance Badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "GDPR Shield",
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GDPR CHECKPOINT COMPLIANT\n✓ Delete accounts destroys everything in local Room SQLite instantly.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }
    }
}

// ------ SECTION: ER DIAGRAM SCHEMA DRAWING ------
@Composable
fun DatabaseVisualizerView() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            PRDSectionHeader(title = "3. Visual Entities & Relationships", icon = Icons.Default.Hub)
            Text(
                text = "Below is the structural SQLite schema mapped onto Room ORM entities:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Animated relationships Canvas drawing
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                // Let's sketch a stylized relational map using Canvas & Texts
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw relational links with dashed lines
                    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    
                    // Users to Profiles Link
                    drawLine(
                        color = Color(0xFFEF5350),
                        start = Offset(size.width * 0.25f, size.height * 0.25f),
                        end = Offset(size.width * 0.25f, size.height * 0.65f),
                        strokeWidth = 3f,
                        pathEffect = pathEffect
                    )
                    
                    // Users to Likes Link
                    drawLine(
                        color = Color(0xFFAB47BC),
                        start = Offset(size.width * 0.25f, size.height * 0.25f),
                        end = Offset(size.width * 0.75f, size.height * 0.25f),
                        strokeWidth = 3f,
                        pathEffect = pathEffect
                    )

                    // Likes to Matches Link
                    drawLine(
                        color = Color(0xFF42A5F5),
                        start = Offset(size.width * 0.75f, size.height * 0.25f),
                        end = Offset(size.width * 0.75f, size.height * 0.65f),
                        strokeWidth = 3f,
                        pathEffect = pathEffect
                    )

                    // Matches to Messages Link
                    drawLine(
                        color = Color(0xFF26A69A),
                        start = Offset(size.width * 0.75f, size.height * 0.65f),
                        end = Offset(size.width * 0.5f, size.height * 0.85f),
                        strokeWidth = 3f,
                        pathEffect = pathEffect
                    )
                }

                // Cards over Canvas for visual table nodes
                VisualTableNode(
                    tableName = "users", 
                    keys = "PK: userId",
                    modifier = Modifier.align(Alignment.TopStart).padding(top = 16.dp, start = 16.dp),
                    color = Color(0xFFEF5350)
                )

                VisualTableNode(
                    tableName = "profiles", 
                    keys = "PK: profileId\nFK: userId",
                    modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 16.dp, start = 16.dp),
                    color = Color(0xFF66BB6A)
                )

                VisualTableNode(
                    tableName = "likes", 
                    keys = "PK: likeId\nFK: sender, receiver",
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 16.dp),
                    color = Color(0xFFAB47BC)
                )

                VisualTableNode(
                    tableName = "matches", 
                    keys = "PK: matchId\nFK: user1, user2",
                    modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 16.dp, end = 16.dp),
                    color = Color(0xFF42A5F5)
                )

                VisualTableNode(
                    tableName = "messages", 
                    keys = "PK: messageId\nFK: matchId",
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                    color = Color(0xFF26A69A)
                )
            }
        }

        // Schema Details Lists
        items(PrdData.databaseSchema) { table ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Table: ${table.tableName}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    table.fields.forEach { field ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• " + field.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1.2f)
                            )
                            Text(
                                text = field.type,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = field.description,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.8f),
                                textAlign = Alignment.End.let { TextAlign.End }
                            )
                        }
                    }
                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                    Text(
                        text = "Relationship Constraint: ${table.relationshipsDescription}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
fun VisualTableNode(tableName: String, keys: String, modifier: Modifier, color: Color) {
    Box(
        modifier = modifier
            .width(130.dp)
            .background(color.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Column {
            Text(
                text = "📁 $tableName",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = keys,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.85f),
                lineHeight = 12.sp
            )
        }
    }
}

// ------ SECTION: SANDBOX TESTING / ROADMAP VIEW ------
@Composable
fun SandboxTestingView(testLogs: List<TestReport>, onRunTests: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Run Button
        item {
            PRDSectionHeader(title = "9. Sandbox Integration Testing", icon = Icons.Default.PlayArrow)
            Text(
                text = "Simulate and verify the integrity of the local Room database, signup flows, duplicate likes matching blockades, and blocking criteria directly inside the sandbox container.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onRunTests,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("run_tests_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Run Icon")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Execute Sandbox JUnit Suite", fontWeight = FontWeight.Bold)
            }
        }

        // Test Output Log Screen
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 280.dp)
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                    .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                if (testLogs.isEmpty()) {
                    Text(
                        text = "> SQLite Room Test Console idle.\n> Click button above to execute automated scenario scripts...",
                        color = Color(0xFF00FF00),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(testLogs) { log ->
                            val color = when (log.outcome) {
                                "PASS" -> Color(0xFF4CAF50)
                                "FAIL" -> Color(0xFFF44336)
                                "COMPLETE" -> Color(0xFF00BCD4)
                                else -> Color(0xFFFFEB3B)
                            }
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "> [${log.testId}]",
                                        color = color,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = log.outcome,
                                        color = color,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = log.description,
                                    color = Color.LightGray,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 10. Launch Roadmap Visual Progress
        item {
            PRDSectionHeader(title = "10. Phased Launch Roadmap", icon = Icons.Default.LocationOn)
            Spacer(modifier = Modifier.height(4.dp))
            PrdData.roadmapPhases.forEach { phase ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = phase.phaseId + ": " + phase.title,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (phase.percentCompleted == 100) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (phase.percentCompleted == 100) "Completed" else "${phase.percentCompleted}%",
                                    color = if (phase.percentCompleted == 100) Color(0xFF2E7D32) else Color(0xFFE65100),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Text(
                            text = "Estimated: ${phase.duration}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Priorities:", 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 12.sp
                        )
                        phase.priorities.forEach { priority ->
                            Text(
                                text = "• $priority",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Success Metrics:", 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        phase.successMetrics.forEach { metric ->
                            Text(
                                text = "✓ $metric",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Draw a sequential UX Node Flow Chart
@Composable
fun UXFlowGlowNodes() {
    val steps = listOf("Visitor", "Sign Up", "Verify", "Profile Done", "Swipe", "Match Alert", "Happy Chat", "VIP Upgrade")
    
    // We will draw a responsive vertical node layout with glowing links
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        steps.forEachIndexed { index, step ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Colored Indicator Dot
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = step,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = when (step) {
                            "Visitor" -> "Lands on Welcome hero page with registration call-to-actions."
                            "Sign Up" -> "Submits email checks & secures password hash credentials."
                            "Verify" -> "Identity matching verification with custom visual tick marks."
                            "Profile Done" -> "Registers location profile details inside local SQLite Room."
                            "Swipe" -> "Evaluates interactive profiles stack with customized local settings."
                            "Match Alert" -> "Celebration modal showing double-likes match completion."
                            "Happy Chat" -> "Exchanges real-time typing conversations & icebreakers."
                            else -> "Upgrades plan tiers to experience passport modes & VIP reading logs."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (index < steps.size - 1) {
                // Draw connecting vertical bar
                Box(
                    modifier = Modifier
                        .padding(start = 13.dp)
                        .width(2.dp)
                        .height(24.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
    }
}

@Composable
fun PRDSectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = "Decor", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

