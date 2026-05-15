package com.karthik.nammamistri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ============== COLOR PALETTE (earthy tones) ==============
val PrimaryBrown = Color(0xFF8B4513)
val DarkBrown = Color(0xFF5C2E0A)
val LightBrown = Color(0xFFD2691E)
val Cream = Color(0xFFFFF8DC)
val SoftCream = Color(0xFFFAF0E6)
val DeepGreen = Color(0xFF2E7D32)
val LightGreen = Color(0xFF66BB6A)
val Amber = Color(0xFFFFC107)
val DangerRed = Color(0xFFD32F2F)
val SurfaceWhite = Color(0xFFFFFBF5)

// ============== DATA CLASSES ==============
data class Worker(
    val id: Int,
    val name: String,
    val role: String,
    val dailyWage: Double,
    var daysWorked: Int = 0,
    var advancePaid: Double = 0.0
) {
    val earned: Double get() = daysWorked * dailyWage
    val balanceDue: Double get() = earned - advancePaid
}

data class Site(
    val id: Int,
    val name: String,
    val location: String,
    val ownerName: String,
    val budget: Double,
    val spent: Double = 0.0,
    val progress: Int = 0 // 0-100 percentage
)

data class CalculationHistory(
    val id: Int,
    val type: String,
    val description: String,
    val totalCost: Double,
    val timestamp: String
)

data class MaterialRate(
    val item: String,
    var price: Double,
    val unit: String,
    val icon: String
)

// ============== MAIN ACTIVITY ==============
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = PrimaryBrown,
                    secondary = DeepGreen,
                    background = SurfaceWhite,
                    surface = SurfaceWhite
                )
            ) {
                AppEntry()
            }
        }
    }
}

// ============== APP ENTRY (with splash) ==============
@Composable
fun AppEntry() {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1800)
        showSplash = false
    }

    AnimatedContent(
        targetState = showSplash,
        transitionSpec = {
            fadeIn(tween(600)) togetherWith fadeOut(tween(600))
        },
        label = "splash"
    ) { splash ->
        if (splash) SplashScreen() else MainScreen()
    }
}

@Composable
fun SplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(PrimaryBrown, DarkBrown))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size((120 * scale).dp)
                    .clip(CircleShape)
                    .background(Cream),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Construction,
                    contentDescription = null,
                    tint = PrimaryBrown,
                    modifier = Modifier.size(70.dp)
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Namma-Mistri",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = Cream
            )
            Text(
                "Construction Assistant",
                fontSize = 16.sp,
                color = Cream.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(40.dp))
            CircularProgressIndicator(color = Cream, strokeWidth = 3.dp)
        }
    }
}

// ============== MAIN SCREEN WITH BOTTOM NAV ==============
@Composable
fun MainScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    // Shared state across the app
    val workers = remember {
        mutableStateListOf(
            Worker(1, "Ramesh Kumar", "Mason", 800.0, 12, 5000.0),
            Worker(2, "Suresh", "Helper", 500.0, 10, 2000.0),
            Worker(3, "Manjunath", "Mason", 850.0, 8, 3000.0),
            Worker(4, "Lakshman", "Helper", 500.0, 14, 4000.0)
        )
    }

    val sites = remember {
        mutableStateListOf(
            Site(1, "Patel Residence", "RR Nagar, Bengaluru", "Mr. Rakesh Patel", 850000.0, 425000.0, 50),
            Site(2, "Sharma House", "Mysuru Road", "Mrs. Anjali Sharma", 1200000.0, 320000.0, 27),
            Site(3, "Compound Wall", "Tumakuru Highway", "Mr. Venkatesh", 180000.0, 165000.0, 92)
        )
    }

    val history = remember {
        mutableStateListOf(
            CalculationHistory(1, "Brick Wall", "Living room wall (5x3m, 9\")", 28500.0, "Today, 10:32 AM"),
            CalculationHistory(2, "Concrete", "Bedroom slab (4x4m, M20)", 42000.0, "Today, 09:15 AM"),
            CalculationHistory(3, "Plaster", "Front wall plaster (12 sqm)", 4800.0, "Yesterday"),
            CalculationHistory(4, "Tiles", "Kitchen flooring (8 sqm)", 12000.0, "Yesterday"),
            CalculationHistory(5, "Brick Wall", "Compound wall (10x2m, 9\")", 38500.0, "2 days ago")
        )
    }

    val rates = remember {
        mutableStateListOf(
            MaterialRate("Cement (50kg bag)", 380.0, "per bag", "🏭"),
            MaterialRate("Red Brick", 8.0, "per piece", "🧱"),
            MaterialRate("River Sand", 75.0, "per cft", "⏳"),
            MaterialRate("Crushed Stone", 65.0, "per cft", "🪨"),
            MaterialRate("Steel Rod (TMT)", 70.0, "per kg", "🔩"),
            MaterialRate("Mason Wage", 800.0, "per day", "👷"),
            MaterialRate("Helper Wage", 500.0, "per day", "🧑"),
            MaterialRate("White Cement", 40.0, "per kg", "⚪"),
            MaterialRate("Tile (2x2 ft)", 55.0, "per sqft", "⬜")
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                val items = listOf(
                    Triple("Home", Icons.Default.Dashboard, 0),
                    Triple("Calc", Icons.Default.Calculate, 1),
                    Triple("Team", Icons.Default.Groups, 2),
                    Triple("Sites", Icons.Default.LocationCity, 3),
                    Triple("More", Icons.Default.MoreHoriz, 4)
                )
                items.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryBrown,
                            selectedTextColor = PrimaryBrown,
                            indicatorColor = Cream,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SurfaceWhite)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                },
                label = "tab"
            ) { tab ->
                when (tab) {
                    0 -> DashboardScreen(sites, workers, history)
                    1 -> CalculatorScreen(rates, history)
                    2 -> LaborDiaryScreen(workers)
                    3 -> SitesScreen(sites)
                    4 -> MoreScreen(rates)
                }
            }
        }
    }
}

// ============== 1) DASHBOARD ==============
@Composable
fun DashboardScreen(
    sites: List<Site>,
    workers: List<Worker>,
    history: List<CalculationHistory>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top header with gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(PrimaryBrown, LightBrown)))
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Cream),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Construction, null, tint = PrimaryBrown)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Namaskara, Mistri!", fontSize = 14.sp, color = Cream.copy(alpha = 0.9f))
                        Text("Karthik V", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Cream)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "You have ${sites.size} active sites and ${workers.size} workers",
                    fontSize = 13.sp,
                    color = Cream.copy(alpha = 0.85f)
                )
            }
        }

        // Stats cards (2x2 grid)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.LocationCity,
                value = "${sites.size}",
                label = "Active Sites",
                color = PrimaryBrown
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Groups,
                value = "${workers.size}",
                label = "Workers",
                color = DeepGreen
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.AccountBalanceWallet,
                value = "₹${(workers.sumOf { it.balanceDue } / 1000).toInt()}K",
                label = "Total Owed",
                color = LightBrown
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Calculate,
                value = "${history.size}",
                label = "Calculations",
                color = Amber
            )
        }

        // Project budget card with progress
        Text(
            "Active Project Status",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBrown,
            modifier = Modifier.padding(top = 8.dp)
        )

        sites.take(2).forEach { site ->
            ProjectStatusCard(site)
        }

        // Recent activity
        Text(
            "Recent Activity",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBrown,
            modifier = Modifier.padding(top = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                history.take(4).forEach { item ->
                    ActivityRow(item)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
                Text(label, fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun ProjectStatusCard(site: Site) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(site.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
                    Text(site.location, fontSize = 12.sp, color = Color.Gray)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                site.progress >= 80 -> DeepGreen.copy(alpha = 0.15f)
                                site.progress >= 40 -> Amber.copy(alpha = 0.2f)
                                else -> LightBrown.copy(alpha = 0.15f)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${site.progress}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            site.progress >= 80 -> DeepGreen
                            site.progress >= 40 -> Color(0xFFB8860B)
                            else -> LightBrown
                        }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { site.progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryBrown,
                trackColor = Cream
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Spent", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${(site.spent / 1000).toInt()}K", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DangerRed)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Remaining", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${((site.budget - site.spent) / 1000).toInt()}K", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepGreen)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Budget", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${(site.budget / 1000).toInt()}K", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
                }
            }
        }
    }
}

@Composable
fun ActivityRow(item: CalculationHistory) {
    val (icon, color) = when (item.type) {
        "Brick Wall" -> Icons.Default.Apartment to PrimaryBrown
        "Concrete" -> Icons.Default.Foundation to Color.Gray
        "Plaster" -> Icons.Default.Brush to LightBrown
        "Tiles" -> Icons.Default.GridOn to DeepGreen
        else -> Icons.Default.Calculate to Amber
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.description, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DarkBrown)
            Text(item.timestamp, fontSize = 11.sp, color = Color.Gray)
        }
        Text(
            "₹${item.totalCost.toInt()}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = DeepGreen
        )
    }
}

// ============== 2) CALCULATOR (4 calculators in tabs) ==============
@Composable
fun CalculatorScreen(rates: List<MaterialRate>, history: MutableList<CalculationHistory>) {
    var selectedCalc by remember { mutableIntStateOf(0) }
    val calcTabs = listOf(
        "Brick Wall" to Icons.Default.Apartment,
        "Concrete" to Icons.Default.Foundation,
        "Plaster" to Icons.Default.Brush,
        "Tiles" to Icons.Default.GridOn
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(PrimaryBrown, LightBrown)))
                .padding(20.dp)
        ) {
            Column {
                Text("Material Calculator", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Cream)
                Text("Smart estimation for every job", fontSize = 13.sp, color = Cream.copy(alpha = 0.85f))
            }
        }

        // Calculator type selector (horizontal scrollable chips)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(calcTabs.size) { i ->
                val (label, icon) = calcTabs[i]
                FilterChip(
                    selected = selectedCalc == i,
                    onClick = { selectedCalc = i },
                    label = { Text(label, fontSize = 13.sp) },
                    leadingIcon = { Icon(icon, null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBrown,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedCalc) {
                0 -> BrickWallCalculator(rates, history)
                1 -> ConcreteCalculator(rates, history)
                2 -> PlasterCalculator(rates, history)
                3 -> TileCalculator(rates, history)
            }
        }
    }
}

@Composable
fun BrickWallCalculator(rates: List<MaterialRate>, history: MutableList<CalculationHistory>) {
    var length by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var thicknessOption by remember { mutableIntStateOf(1) }
    var result by remember { mutableStateOf<Triple<Int, Double, Double>?>(null) }
    var totalCost by remember { mutableDoubleStateOf(0.0) }

    val thicknessValues = listOf(0.115, 0.230, 0.345)
    val thicknessLabels = listOf("4.5\" (Partition)", "9\" (Standard)", "13.5\" (Load-bearing)")

    val brickRate = rates.find { it.item.contains("Brick") }?.price ?: 8.0
    val cementRate = rates.find { it.item.contains("Cement (50kg") }?.price ?: 380.0
    val sandRate = rates.find { it.item.contains("Sand") }?.price ?: 75.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InputCard {
            OutlinedTextField(
                value = length,
                onValueChange = { length = it },
                label = { Text("Wall Length (meters)") },
                leadingIcon = { Icon(Icons.Default.Straighten, null, tint = PrimaryBrown) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown, focusedLabelColor = PrimaryBrown)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = height,
                onValueChange = { height = it },
                label = { Text("Wall Height (meters)") },
                leadingIcon = { Icon(Icons.Default.Height, null, tint = PrimaryBrown) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown, focusedLabelColor = PrimaryBrown)
            )
            Spacer(Modifier.height(16.dp))
            Text("Wall Thickness", fontWeight = FontWeight.SemiBold, color = DarkBrown)
            Spacer(Modifier.height(8.dp))
            thicknessLabels.forEachIndexed { i, label ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (thicknessOption == i) Cream else Color.Transparent)
                        .clickable { thicknessOption = i }
                        .padding(8.dp)
                ) {
                    RadioButton(
                        selected = thicknessOption == i,
                        onClick = { thicknessOption = i },
                        colors = RadioButtonDefaults.colors(selectedColor = PrimaryBrown)
                    )
                    Text(label, fontSize = 15.sp, color = DarkBrown)
                }
            }
        }

        Button(
            onClick = {
                val L = length.toDoubleOrNull() ?: 0.0
                val H = height.toDoubleOrNull() ?: 0.0
                val T = thicknessValues[thicknessOption]
                val volume = L * H * T
                val bricks = (volume * 500).toInt()
                val cement = volume * 1.76
                val sand = volume * 12.5
                result = Triple(bricks, cement, sand)
                totalCost = bricks * brickRate + cement * cementRate + sand * sandRate

                if (L > 0 && H > 0) {
                    history.add(0, CalculationHistory(
                        history.size + 1, "Brick Wall",
                        "${L}x${H}m, ${thicknessLabels[thicknessOption].take(5)}",
                        totalCost, "Just now"
                    ))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBrown),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Calculate, null)
            Spacer(Modifier.width(8.dp))
            Text("CALCULATE", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(
            visible = result != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            result?.let { (bricks, cement, sand) ->
                ResultCard(
                    items = listOf(
                        Triple("Bricks", "$bricks pcs", "₹${(bricks * brickRate).toInt()}"),
                        Triple("Cement", "%.1f bags".format(cement), "₹${(cement * cementRate).toInt()}"),
                        Triple("Sand", "%.1f cft".format(sand), "₹${(sand * sandRate).toInt()}")
                    ),
                    totalCost = totalCost
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun ConcreteCalculator(rates: List<MaterialRate>, history: MutableList<CalculationHistory>) {
    var length by remember { mutableStateOf("") }
    var width by remember { mutableStateOf("") }
    var depth by remember { mutableStateOf("") }
    var mixGrade by remember { mutableIntStateOf(1) }
    var result by remember { mutableStateOf<Triple<Double, Double, Double>?>(null) }
    var totalCost by remember { mutableDoubleStateOf(0.0) }
    var steelKg by remember { mutableDoubleStateOf(0.0) }

    val mixLabels = listOf("M15 (1:2:4)", "M20 (1:1.5:3)", "M25 (1:1:2)")
    // (cement bags, sand cft, aggregate cft) per cubic meter
    val mixRatios = listOf(
        Triple(6.5, 14.7, 29.4),   // M15
        Triple(8.0, 14.7, 29.4),   // M20
        Triple(11.0, 13.0, 27.0)   // M25
    )

    val cementRate = rates.find { it.item.contains("Cement (50kg") }?.price ?: 380.0
    val sandRate = rates.find { it.item.contains("Sand") }?.price ?: 75.0
    val stoneRate = rates.find { it.item.contains("Stone") }?.price ?: 65.0
    val steelRate = rates.find { it.item.contains("Steel") }?.price ?: 70.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InputCard {
            Text("RCC Slab / Beam / Column Calculator", fontWeight = FontWeight.Bold, color = DarkBrown)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = length, onValueChange = { length = it },
                    label = { Text("Length (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
                )
                OutlinedTextField(
                    value = width, onValueChange = { width = it },
                    label = { Text("Width (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = depth, onValueChange = { depth = it },
                label = { Text("Depth / Thickness (m, e.g. 0.15 for 6\")") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
            )
            Spacer(Modifier.height(12.dp))
            Text("Concrete Mix Grade", fontWeight = FontWeight.SemiBold, color = DarkBrown)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                mixLabels.forEachIndexed { i, lbl ->
                    FilterChip(
                        selected = mixGrade == i,
                        onClick = { mixGrade = i },
                        label = { Text(lbl, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBrown,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        Button(
            onClick = {
                val L = length.toDoubleOrNull() ?: 0.0
                val W = width.toDoubleOrNull() ?: 0.0
                val D = depth.toDoubleOrNull() ?: 0.0
                val volume = L * W * D
                val (cBags, sCft, aCft) = mixRatios[mixGrade]
                val cement = volume * cBags
                val sand = volume * sCft
                val aggregate = volume * aCft
                steelKg = volume * 80.0 // ~80 kg steel per cubic meter for slab
                result = Triple(cement, sand, aggregate)
                totalCost = cement * cementRate + sand * sandRate + aggregate * stoneRate + steelKg * steelRate

                if (L > 0 && W > 0 && D > 0) {
                    history.add(0, CalculationHistory(
                        history.size + 1, "Concrete",
                        "${L}x${W}m slab, ${mixLabels[mixGrade].substringBefore(" ")}",
                        totalCost, "Just now"
                    ))
                }
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBrown),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Calculate, null)
            Spacer(Modifier.width(8.dp))
            Text("CALCULATE", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(visible = result != null, enter = fadeIn() + expandVertically()) {
            result?.let { (cement, sand, aggregate) ->
                ResultCard(
                    items = listOf(
                        Triple("Cement", "%.1f bags".format(cement), "₹${(cement * cementRate).toInt()}"),
                        Triple("Sand", "%.1f cft".format(sand), "₹${(sand * sandRate).toInt()}"),
                        Triple("Aggregate", "%.1f cft".format(aggregate), "₹${(aggregate * stoneRate).toInt()}"),
                        Triple("Steel", "%.0f kg".format(steelKg), "₹${(steelKg * steelRate).toInt()}")
                    ),
                    totalCost = totalCost
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun PlasterCalculator(rates: List<MaterialRate>, history: MutableList<CalculationHistory>) {
    var area by remember { mutableStateOf("") }
    var thickness by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var totalCost by remember { mutableDoubleStateOf(0.0) }

    val thicknessOptions = listOf("12mm (Internal)", "20mm (External)")
    val thicknessValues = listOf(0.012, 0.020)

    val cementRate = rates.find { it.item.contains("Cement (50kg") }?.price ?: 380.0
    val sandRate = rates.find { it.item.contains("Sand") }?.price ?: 75.0

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InputCard {
            Text("Wall Plastering Calculator", fontWeight = FontWeight.Bold, color = DarkBrown)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = area, onValueChange = { area = it },
                label = { Text("Plastering Area (sq.m)") },
                leadingIcon = { Icon(Icons.Default.SquareFoot, null, tint = PrimaryBrown) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
            )
            Spacer(Modifier.height(12.dp))
            Text("Plaster Thickness", fontWeight = FontWeight.SemiBold, color = DarkBrown)
            Spacer(Modifier.height(8.dp))
            thicknessOptions.forEachIndexed { i, lbl ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (thickness == i) Cream else Color.Transparent)
                        .clickable { thickness = i }
                        .padding(8.dp)
                ) {
                    RadioButton(
                        selected = thickness == i,
                        onClick = { thickness = i },
                        colors = RadioButtonDefaults.colors(selectedColor = PrimaryBrown)
                    )
                    Text(lbl, fontSize = 15.sp, color = DarkBrown)
                }
            }
        }

        Button(
            onClick = {
                val A = area.toDoubleOrNull() ?: 0.0
                val volume = A * thicknessValues[thickness] * 1.3 // 30% wastage factor
                // 1:4 cement-sand mortar
                val cement = volume * 6.0  // bags
                val sand = volume * 16.0   // cft
                result = Pair(cement, sand)
                totalCost = cement * cementRate + sand * sandRate

                if (A > 0) {
                    history.add(0, CalculationHistory(
                        history.size + 1, "Plaster",
                        "${A} sqm, ${thicknessOptions[thickness].take(5)}",
                        totalCost, "Just now"
                    ))
                }
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBrown),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Calculate, null)
            Spacer(Modifier.width(8.dp))
            Text("CALCULATE", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(visible = result != null, enter = fadeIn() + expandVertically()) {
            result?.let { (cement, sand) ->
                ResultCard(
                    items = listOf(
                        Triple("Cement", "%.1f bags".format(cement), "₹${(cement * cementRate).toInt()}"),
                        Triple("Sand", "%.1f cft".format(sand), "₹${(sand * sandRate).toInt()}")
                    ),
                    totalCost = totalCost
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun TileCalculator(rates: List<MaterialRate>, history: MutableList<CalculationHistory>) {
    var floorLength by remember { mutableStateOf("") }
    var floorWidth by remember { mutableStateOf("") }
    var tileSize by remember { mutableIntStateOf(1) }
    var result by remember { mutableStateOf<Pair<Int, Double>?>(null) }
    var totalCost by remember { mutableDoubleStateOf(0.0) }

    val tileSizes = listOf("1x1 ft", "2x2 ft", "2x4 ft", "Vitrified 2x2")
    val tilesPerSqm = listOf(10.7, 2.7, 1.3, 2.7)
    val tilePrices = listOf(35.0, 55.0, 85.0, 95.0)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InputCard {
            Text("Floor Tile Estimator", fontWeight = FontWeight.Bold, color = DarkBrown)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = floorLength, onValueChange = { floorLength = it },
                    label = { Text("Length (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
                )
                OutlinedTextField(
                    value = floorWidth, onValueChange = { floorWidth = it },
                    label = { Text("Width (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("Tile Size", fontWeight = FontWeight.SemiBold, color = DarkBrown)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tileSizes.size) { i ->
                    FilterChip(
                        selected = tileSize == i,
                        onClick = { tileSize = i },
                        label = { Text(tileSizes[i], fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBrown,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        Button(
            onClick = {
                val L = floorLength.toDoubleOrNull() ?: 0.0
                val W = floorWidth.toDoubleOrNull() ?: 0.0
                val area = L * W
                val tilesNeeded = (area * tilesPerSqm[tileSize] * 1.1).toInt() // 10% wastage
                val tileCost = tilesNeeded * tilePrices[tileSize]
                result = Pair(tilesNeeded, tileCost)
                totalCost = tileCost + (area * 200) // ₹200/sqm labor + adhesive

                if (L > 0 && W > 0) {
                    history.add(0, CalculationHistory(
                        history.size + 1, "Tiles",
                        "${area.toInt()} sqm, ${tileSizes[tileSize]}",
                        totalCost, "Just now"
                    ))
                }
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBrown),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Calculate, null)
            Spacer(Modifier.width(8.dp))
            Text("CALCULATE", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(visible = result != null, enter = fadeIn() + expandVertically()) {
            result?.let { (tiles, tileCost) ->
                ResultCard(
                    items = listOf(
                        Triple("Tiles needed", "$tiles pcs", "₹${tileCost.toInt()}"),
                        Triple("Labor + adhesive", "estimated", "₹${(totalCost - tileCost).toInt()}")
                    ),
                    totalCost = totalCost
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun InputCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun ResultCard(items: List<Triple<String, String, String>>, totalCost: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Cream),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, null, tint = DeepGreen)
                Spacer(Modifier.width(8.dp))
                Text("Material Required", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = PrimaryBrown.copy(alpha = 0.3f))
            Spacer(Modifier.height(8.dp))
            items.forEach { (label, qty, cost) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, fontSize = 15.sp, color = DarkBrown, modifier = Modifier.weight(1f))
                    Text(qty, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = DarkBrown)
                    Spacer(Modifier.width(12.dp))
                    Text(cost, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DeepGreen,
                        modifier = Modifier.width(80.dp), textAlign = TextAlign.End)
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = PrimaryBrown.copy(alpha = 0.3f))
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TOTAL ESTIMATED COST", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
                Text(
                    "₹${"%,d".format(totalCost.toInt())}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBrown
                )
            }
        }
    }
}

// ============== 3) LABOR DIARY ==============
@Composable
fun LaborDiaryScreen(workers: MutableList<Worker>) {
    var showAddDialog by remember { mutableStateOf(false) }
    var nextId by remember { mutableIntStateOf(workers.maxOfOrNull { it.id }?.plus(1) ?: 1) }

    val totalEarned = workers.sumOf { it.earned }
    val totalAdvance = workers.sumOf { it.advancePaid }
    val totalDue = workers.sumOf { it.balanceDue }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(PrimaryBrown, LightBrown)))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Labor Diary", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Cream)
                    Text("${workers.size} workers • ${workers.sumOf { it.daysWorked }} total man-days", fontSize = 13.sp, color = Cream.copy(alpha = 0.85f))
                }
            }

            // Summary stats
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryPill("Earned", "₹${(totalEarned / 1000).toInt()}K", DeepGreen, Modifier.weight(1f))
                SummaryPill("Advance", "₹${(totalAdvance / 1000).toInt()}K", LightBrown, Modifier.weight(1f))
                SummaryPill("Due", "₹${(totalDue / 1000).toInt()}K", DangerRed, Modifier.weight(1f))
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(workers) { worker ->
                    WorkerCard(
                        worker = worker,
                        onMarkDay = {
                            val idx = workers.indexOfFirst { it.id == worker.id }
                            if (idx != -1) workers[idx] = worker.copy(daysWorked = worker.daysWorked + 1)
                        },
                        onAdvance = { amount ->
                            val idx = workers.indexOfFirst { it.id == worker.id }
                            if (idx != -1) workers[idx] = worker.copy(advancePaid = worker.advancePaid + amount)
                        },
                        onDelete = { workers.removeAll { it.id == worker.id } }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = PrimaryBrown
        ) {
            Icon(Icons.Default.Add, "Add Worker", tint = Color.White)
        }
    }

    if (showAddDialog) {
        AddWorkerDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, role, wage ->
                workers.add(Worker(id = nextId++, name = name, role = role, dailyWage = wage))
                showAddDialog = false
            }
        )
    }
}

@Composable
fun SummaryPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 11.sp, color = color)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun WorkerCard(worker: Worker, onMarkDay: () -> Unit, onAdvance: (Double) -> Unit, onDelete: () -> Unit) {
    var showAdvanceDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PrimaryBrown.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        worker.name.first().toString(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBrown
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(worker.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
                    Text("${worker.role} • ₹${worker.dailyWage.toInt()}/day", fontSize = 12.sp, color = Color.Gray)
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, null, tint = Color.Gray)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            leadingIcon = { Icon(Icons.Default.Delete, null) },
                            onClick = { onDelete(); showMenu = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricColumn("Days", "${worker.daysWorked}")
                MetricColumn("Earned", "₹${worker.earned.toInt()}")
                MetricColumn("Advance", "₹${worker.advancePaid.toInt()}")
            }
            Spacer(Modifier.height(12.dp))
            // Balance bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (worker.balanceDue >= 0) DeepGreen.copy(alpha = 0.12f)
                        else DangerRed.copy(alpha = 0.12f)
                    )
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("BALANCE DUE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
                    Text(
                        "₹${worker.balanceDue.toInt()}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (worker.balanceDue >= 0) DeepGreen else DangerRed
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onMarkDay,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("+1 Day")
                }
                OutlinedButton(
                    onClick = { showAdvanceDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBrown),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBrown),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Advance")
                }
            }
        }
    }

    if (showAdvanceDialog) {
        var amount by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdvanceDialog = false },
            title = { Text("Advance Payment to ${worker.name}") },
            text = {
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onAdvance(amount.toDoubleOrNull() ?: 0.0)
                    showAdvanceDialog = false
                }) { Text("Add", color = PrimaryBrown) }
            },
            dismissButton = {
                TextButton(onClick = { showAdvanceDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun MetricColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
    }
}

@Composable
fun AddWorkerDialog(onDismiss: () -> Unit, onAdd: (String, String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Mason") }
    var wage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Worker") },
        text = {
            Column {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Worker Name") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Mason", "Helper", "Carpenter").forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBrown,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = wage, onValueChange = { wage = it },
                    label = { Text("Daily Wage (₹)") },
                    leadingIcon = { Icon(Icons.Default.CurrencyRupee, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBrown)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank() && wage.toDoubleOrNull() != null) {
                    onAdd(name, role, wage.toDouble())
                }
            }) { Text("Add Worker", color = PrimaryBrown) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// ============== 4) SITES SCREEN ==============
@Composable
fun SitesScreen(sites: MutableList<Site>) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(PrimaryBrown, LightBrown)))
                .padding(20.dp)
        ) {
            Column {
                Text("My Sites", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Cream)
                Text("${sites.size} active construction projects", fontSize = 13.sp, color = Cream.copy(alpha = 0.85f))
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sites) { site ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PrimaryBrown.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Home, null, tint = PrimaryBrown)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(site.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(site.location, fontSize = 12.sp, color = Color.Gray)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(site.ownerName, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Progress", fontSize = 12.sp, color = Color.Gray)
                            Text("${site.progress}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryBrown)
                        }
                        LinearProgressIndicator(
                            progress = { site.progress / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = PrimaryBrown,
                            trackColor = Cream
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            BudgetBox("Budget", "₹${(site.budget / 1000).toInt()}K", DarkBrown)
                            BudgetBox("Spent", "₹${(site.spent / 1000).toInt()}K", DangerRed)
                            BudgetBox("Left", "₹${((site.budget - site.spent) / 1000).toInt()}K", DeepGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetBox(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

// ============== 5) MORE SCREEN (Rates, About) ==============
@Composable
fun MoreScreen(rates: MutableList<MaterialRate>) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(PrimaryBrown, LightBrown)))
                .padding(20.dp)
        ) {
            Column {
                Text("More", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Cream)
                Text("Rates, settings, and info", fontSize = 13.sp, color = Cream.copy(alpha = 0.85f))
            }
        }

        // Material Rates section
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Icon(Icons.Default.PriceChange, null, tint = PrimaryBrown)
                Spacer(Modifier.width(8.dp))
                Text("Standard Rates", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    rates.forEachIndexed { index, rate ->
                        var editing by remember { mutableStateOf(false) }
                        var newPrice by remember { mutableStateOf(rate.price.toString()) }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(rate.icon, fontSize = 20.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rate.item, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DarkBrown)
                                Text(rate.unit, fontSize = 11.sp, color = Color.Gray)
                            }
                            if (editing) {
                                OutlinedTextField(
                                    value = newPrice,
                                    onValueChange = { newPrice = it },
                                    modifier = Modifier.width(100.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                                IconButton(onClick = {
                                    rates[index] = rate.copy(price = newPrice.toDoubleOrNull() ?: rate.price)
                                    editing = false
                                }) { Icon(Icons.Default.Check, null, tint = DeepGreen) }
                            } else {
                                Text(
                                    "₹${rate.price.toInt()}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBrown
                                )
                                IconButton(onClick = { editing = true }) {
                                    Icon(Icons.Default.Edit, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        if (index < rates.size - 1) HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // About section
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Icon(Icons.Default.Info, null, tint = PrimaryBrown)
                Spacer(Modifier.width(8.dp))
                Text("About", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cream),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Namma-Mistri v1.0", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkBrown)
                    Text("A construction assistant built for rural builders.", fontSize = 13.sp, color = DarkBrown)
                    Spacer(Modifier.height(8.dp))
                    Text("Built by Karthik V (1AM22CS090)", fontSize = 12.sp, color = Color.Gray)
                    Text("AMC Engineering College", fontSize = 12.sp, color = Color.Gray)
                    Text("MindMatrix • Android App Dev using GenAI", fontSize = 12.sp, color = Color.Gray)
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}