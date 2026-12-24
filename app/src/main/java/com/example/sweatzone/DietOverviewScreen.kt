package com.example.sweatzone

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sweatzone.data.dto.DietMealDto
import com.example.sweatzone.data.local.TokenManager
import com.example.sweatzone.viewmodel.DietState
import com.example.sweatzone.viewmodel.DietViewModel

data class LocalDietOption(
    val id: String,
    val slot: String,
    val name: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int,
    val prepTime: String,
    val items: List<String>,
    val isVeg: Boolean
)

data class CustomExtraFood(
    val id: String,
    val name: String,
    val calories: Int,
    val proteinG: Int
)

private val localDietCatalog = listOf(
    // VEG
    LocalDietOption("v1", "Breakfast", "Moong Dal Chilla & Mint Chutney", 340, 22, 42, 8, "12 min", listOf("2 Moong Dal Chillas (100g)", "50g Low-Fat Paneer", "Mint Chutney"), true),
    LocalDietOption("v2", "Breakfast", "Protein Oats & Chia Bowl", 380, 28, 46, 8, "6 min", listOf("50g Rolled Oats", "1 Scoop Whey/Plant Protein", "1 tbsp Chia Seeds", "Berries"), true),
    LocalDietOption("v3", "Lunch", "Grilled Paneer & Quinoa Bowl", 510, 34, 48, 17, "15 min", listOf("140g Low-Fat Paneer", "110g Cooked Quinoa", "Spinach & Tomatoes"), true),
    LocalDietOption("v4", "Lunch", "Soya & Rajma Rice Power Bowl", 580, 38, 76, 10, "18 min", listOf("50g Soya Chunks", "150g Rajma", "150g Brown Rice"), true),
    LocalDietOption("v5", "Snack", "Greek Yogurt & Roasted Makhana", 230, 18, 22, 6, "3 min", listOf("180g 0% Greek Yogurt", "25g Roasted Makhana", "10g Almonds"), true),
    LocalDietOption("v6", "Snack", "Sprouts Chaat Bowl", 210, 15, 30, 3, "5 min", listOf("120g Steamed Moong Sprouts", "Onion, Tomato, Lemon"), true),
    LocalDietOption("v7", "Dinner", "Tofu & Broccoli Stir-Fry", 440, 32, 30, 18, "14 min", listOf("180g Firm Tofu", "200g Broccoli & Peppers", "1 tsp Sesame Oil"), true),
    LocalDietOption("v8", "Dinner", "Palak Paneer & 2 Multigrain Rotis", 540, 34, 58, 18, "20 min", listOf("160g Paneer in Spinach", "2 Multigrain Rotis", "Salad"), true),
    // NON-VEG
    LocalDietOption("n1", "Breakfast", "Egg White Omelette & Toast", 360, 32, 32, 9, "10 min", listOf("5 Egg Whites + 1 Whole Egg", "Spinach", "1 Whole Grain Toast"), false),
    LocalDietOption("n2", "Breakfast", "4 Eggs, Toast & Banana", 610, 38, 60, 22, "10 min", listOf("4 Whole Eggs", "2 Whole Grain Slices", "1 Banana", "Peanut Butter"), false),
    LocalDietOption("n3", "Lunch", "Grilled Chicken Quinoa Bowl", 520, 48, 46, 13, "15 min", listOf("170g Chicken Breast", "100g Quinoa", "Mixed Greens"), false),
    LocalDietOption("n4", "Lunch", "Lean Chicken Biryani & Raita", 690, 52, 78, 18, "22 min", listOf("200g Chicken Breast", "180g Basmati Rice", "150g Curd Raita"), false),
    LocalDietOption("n5", "Snack", "Greek Yogurt & Whey", 240, 30, 14, 4, "2 min", listOf("180g Greek Yogurt", "1/2 Scoop Whey", "10g Almonds"), false),
    LocalDietOption("n6", "Snack", "2 Boiled Eggs & Apple", 220, 14, 24, 10, "5 min", listOf("2 Whole Boiled Eggs", "1 Crisp Apple"), false),
    LocalDietOption("n7", "Dinner", "Herb Baked Salmon & Broccoli", 520, 44, 26, 22, "16 min", listOf("170g Salmon Fillet", "200g Broccoli", "100g Sweet Potato"), false),
    LocalDietOption("n8", "Dinner", "Tandoori Chicken & Stir-Fry", 460, 48, 22, 16, "18 min", listOf("200g Chicken Breast", "200g Bell Peppers", "Mint Chutney"), false)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietOverviewScreen(
    navController: NavController,
    dietViewModel: DietViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        dietViewModel.getTodayDietPlan(userViewModel.userId)
        dietViewModel.getWater(userViewModel.userId)
    }

    val dietState = dietViewModel.dietState.collectAsState().value
    val waterGlasses = dietViewModel.waterGlasses.collectAsState().value

    var isVeg by remember { mutableStateOf(false) }
    var exclusions by remember { mutableStateOf(setOf<String>()) }
    val slotIndices = remember { mutableStateMapOf("Breakfast" to 0, "Lunch" to 0, "Snack" to 0, "Dinner" to 0) }
    var eatenIds by remember { mutableStateOf(setOf<String>()) }
    var extraFoods by remember { mutableStateOf(listOf<CustomExtraFood>()) }

    var showGroceryDialog by remember { mutableStateOf(false) }
    var showExtraFoodDialog by remember { mutableStateOf(false) }

    val userGoal = TokenManager.getUserGoal() ?: "Build Muscle"
    val targetCalories = when {
        dietState is DietState.TodayPlan -> dietState.data.total_calories
        userGoal.contains("Lose", ignoreCase = true) -> 1850
        userGoal.contains("Maintain", ignoreCase = true) -> 2250
        else -> 2650
    }

    fun isExcluded(m: LocalDietOption): Boolean {
        val text = (m.name + " " + m.items.joinToString(" ")).lowercase()
        if ("Eggless" in exclusions && "egg" in text) return true
        if ("Dairy-Free" in exclusions && listOf("paneer", "milk", "yogurt", "curd", "whey", "raita").any { it in text }) return true
        if ("Nut-Free" in exclusions && listOf("peanut", "almond", "cashew", "walnut").any { it in text }) return true
        return false
    }

    val slots = listOf("Breakfast", "Lunch", "Snack", "Dinner")
    val activeMeals = slots.mapNotNull { slot ->
        val pool = localDietCatalog.filter { it.isVeg == isVeg && it.slot == slot && !isExcluded(it) }
            .ifEmpty { localDietCatalog.filter { it.isVeg == isVeg && it.slot == slot } }
        if (pool.isEmpty()) null else pool[(slotIndices[slot] ?: 0) % pool.size]
    }

    val consumedCalories = activeMeals.filter { it.id in eatenIds }.sumOf { it.calories } + extraFoods.sumOf { it.calories }
    val consumedProtein = activeMeals.filter { it.id in eatenIds }.sumOf { it.proteinG } + extraFoods.sumOf { it.proteinG }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Smart Diet & Water", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showGroceryDialog = true }) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Grocery List")
                    }
                    IconButton(onClick = { showExtraFoodDialog = true }) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = "Log Extra Food")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CalorieDashboardCard(
                    targetCalories = targetCalories,
                    assignedCalories = consumedCalories,
                    consumedProtein = consumedProtein
                )
            }

            item {
                WaterTrackerCard(
                    glasses = waterGlasses,
                    onAdd = { dietViewModel.logWater(userViewModel.userId, "add") },
                    onRemove = { dietViewModel.logWater(userViewModel.userId, "remove") }
                )
            }

            // Veg / Non-Veg + Exclusion Filters
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = isVeg,
                        onClick = { isVeg = true; eatenIds = emptySet() },
                        label = { Text("Veg", fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(Icons.Default.Eco, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = !isVeg,
                        onClick = { isVeg = false; eatenIds = emptySet() },
                        label = { Text("Non-Veg", fontWeight = FontWeight.Bold) }
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showGroceryDialog = true }) {
                        Text("Grocery List", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Eggless", "Dairy-Free", "Nut-Free").forEach { tag ->
                        val active = tag in exclusions
                        FilterChip(
                            selected = active,
                            onClick = {
                                exclusions = if (active) exclusions - tag else exclusions + tag
                            },
                            label = { Text(tag, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Extra Custom Foods logged today
            if (extraFoods.isNotEmpty()) {
                item {
                    Text("EXTRA FOODS LOGGED", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                }
                items(extraFoods, key = { it.id }) { ef ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF3F4F6),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(ef.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${ef.calories} kcal • ${ef.proteinG}g protein", fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { extraFoods = extraFoods.filterNot { it.id == ef.id } }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red)
                            }
                        }
                    }
                }
            }

            // Active Swappable Meal Cards
            items(activeMeals, key = { it.id }) { meal ->
                val eaten = meal.id in eatenIds
                SmartMealCard(
                    meal = meal,
                    eaten = eaten,
                    onSwap = { slotIndices[meal.slot] = (slotIndices[meal.slot] ?: 0) + 1 },
                    onToggleEaten = {
                        eatenIds = if (eaten) eatenIds - meal.id else eatenIds + meal.id
                    }
                )
            }

            // Also show backend synced meals if available
            if (dietState is DietState.TodayPlan && dietState.data.meals.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("SYNCED SERVER PLAN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                }
                dietState.data.meals.forEach { (_, mealList) ->
                    items(mealList) { m -> MealItem(m) }
                }
            }
        }
    }

    // 1-Click Grocery List Dialog
    if (showGroceryDialog) {
        var weeklyMode by remember { mutableStateOf(false) }
        var checkedItems by remember { mutableStateOf(setOf<String>()) }
        val allItems = activeMeals.flatMap { m -> m.items.map { item -> "${m.slot}: $item" } }

        Dialog(onDismissRequest = { showGroceryDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp).heightIn(max = 480.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Grocery List", fontWeight = FontWeight.Black, fontSize = 20.sp)
                        IconButton(onClick = { showGroceryDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !weeklyMode, onClick = { weeklyMode = false }, label = { Text("1-Day Shop") })
                        FilterChip(selected = weeklyMode, onClick = { weeklyMode = true }, label = { Text("7-Day Weekly") })
                    }
                    Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        allItems.forEach { label ->
                            val checked = label in checkedItems
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF3F4F6))
                                    .clickable { checkedItems = if (checked) checkedItems - label else checkedItems + label }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (weeklyMode) "$label (×7)" else label,
                                    fontSize = 13.sp,
                                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (checked) Color.Gray else Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // + Log Extra Food Dialog
    if (showExtraFoodDialog) {
        var name by remember { mutableStateOf("") }
        var cal by remember { mutableStateOf("150") }
        var prot by remember { mutableStateOf("12") }

        Dialog(onDismissRequest = { showExtraFoodDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Log Extra Food", fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple("1 Scoop Whey", 120, 24),
                            Triple("Banana", 105, 1),
                            Triple("2 Boiled Eggs", 140, 12)
                        ).forEach { (pName, pCal, pProt) ->
                            AssistChip(
                                onClick = {
                                    extraFoods = extraFoods + CustomExtraFood("ef-${System.currentTimeMillis()}", pName, pCal, pProt)
                                    showExtraFoodDialog = false
                                },
                                label = { Text("+ $pName") }
                            )
                        }
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = cal, onValueChange = { cal = it }, label = { Text("Calories") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = prot, onValueChange = { prot = it }, label = { Text("Protein (g)") }, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                extraFoods = extraFoods + CustomExtraFood(
                                    "ef-${System.currentTimeMillis()}",
                                    name.trim(),
                                    cal.toIntOrNull() ?: 0,
                                    prot.toIntOrNull() ?: 0
                                )
                                showExtraFoodDialog = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add to Today's Intake")
                    }
                }
            }
        }
    }
}

@Composable
fun SmartMealCard(
    meal: LocalDietOption,
    eaten: Boolean,
    onSwap: () -> Unit,
    onToggleEaten: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (eaten) Color(0xFFE8F5E9) else Color.White),
        border = BorderStroke(1.dp, if (eaten) Color(0xFF4CAF50) else Color(0xFFE5E7EB)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFF1A1A1A), shape = RoundedCornerShape(99.dp)) {
                    Text(
                        "${meal.slot} • ${meal.prepTime}",
                        color = Color(0xFFE0FF63),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                TextButton(onClick = onSwap) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Swap", fontWeight = FontWeight.Bold)
                }
            }

            Text(meal.name, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Text(
                "${meal.calories} kcal • ${meal.proteinG}g P • ${meal.carbsG}g C • ${meal.fatsG}g F",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.SemiBold
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                meal.items.forEach { item ->
                    Text("• $item", fontSize = 12.sp, color = Color(0xFF374151))
                }
            }

            Button(
                onClick = onToggleEaten,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (eaten) Color(0xFF2E7D32) else Color(0xFF1A1A1A)
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (eaten) Color.White else Color(0xFFE0FF63))
                Spacer(Modifier.width(6.dp))
                Text(if (eaten) "Logged as Eaten" else "Mark as Eaten", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MealItem(meal: DietMealDto) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = meal.meal_name, fontWeight = FontWeight.Bold)
                    Text(text = meal.meal_type.replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = Color.Gray)
                }
                Text(text = "${meal.calories} kcal", fontWeight = FontWeight.Bold)
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    MacroItem("Protein", "${meal.protein}g", Color(0xFF388E3C))
                    MacroItem("Carbs", "${meal.carbs}g", Color(0xFF1976D2))
                    MacroItem("Fats", "${meal.fats}g", Color(0xFFF57C00))
                }
            }
        }
    }
}

@Composable
fun MacroItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.Bold, color = color, fontSize = 16.sp)
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun CalorieDashboardCard(targetCalories: Int, assignedCalories: Int, consumedProtein: Int = 0) {
    val progress = if (targetCalories > 0) (assignedCalories.toFloat() / targetCalories.toFloat()).coerceIn(0f, 1f) else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("DAILY TARGET", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(text = "$targetCalories", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                Text("KCAL", color = Color(0xFFE0FF63), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Text("CONSUMED TODAY", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "$assignedCalories kcal • ${consumedProtein}g Protein",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(96.dp)) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White.copy(alpha = 0.1f),
                    strokeWidth = 10.dp
                )
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFE0FF63),
                    strokeWidth = 10.dp,
                    strokeCap = StrokeCap.Round
                )
                Text(text = "${(progress * 100).toInt()}%", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun WaterTrackerCard(glasses: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = "Water",
                    tint = Color(0xFF1E88E5),
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("Daily Hydration", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = "$glasses Glasses", color = Color(0xFF1565C0), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(38.dp).background(Color.White, CircleShape)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Remove", tint = Color(0xFF1E88E5))
                }
                IconButton(
                    onClick = onAdd,
                    modifier = Modifier.size(38.dp).background(Color(0xFF1E88E5), CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                }
            }
        }
    }
}
