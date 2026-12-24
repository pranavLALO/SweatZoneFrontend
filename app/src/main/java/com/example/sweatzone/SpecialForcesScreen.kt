package com.example.sweatzone

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.sweatzone.ui.components.AppBottomNavigationBar

data class SpecialForceExercise(
    val name: String,
    val setsReps: String,
    val tip: String
)

data class SpecialForceUnit(
    val id: String,
    val name: String,
    val branch: String,
    val country: String,
    val region: String,
    val motto: String,
    val duration: String,
    val accent: Color,
    val founded: String,
    val overview: String,
    val selection: String,
    val benchmarks: List<String>,
    val exercises: List<SpecialForceExercise>
)

private val specialForceUnits = listOf(
    SpecialForceUnit(
        id = "para-sf",
        name = "Para SF (Balidan)",
        branch = "Indian Army Special Forces",
        country = "India",
        region = "india",
        motto = "Men Apart, Every Man an Emperor",
        duration = "45 min",
        accent = Color(0xFFE0FF63),
        founded = "1966 • Parachute Regiment (Special Forces)",
        overview = "India's premier airborne special operations force. Known for earning the coveted Balidan ('Sacrifice') badge, Para SF operatives specialize in direct action, special reconnaissance, counter-insurgency, and high-altitude warfare.",
        selection = "90-day grueling probation including 40 km speed marches with full combat load, sleep deprivation, and airborne jump qualification.",
        benchmarks = listOf("5 km run < 20 min", "15+ strict pull-ups", "60+ combat push-ups", "40 kg ruck endurance"),
        exercises = listOf(
            SpecialForceExercise("Strict Pull-Ups", "5 × 12–15", "Full dead-hang to chin clear over bar."),
            SpecialForceExercise("Combat Push-Ups", "5 × 25", "Chest touches fist-height off floor."),
            SpecialForceExercise("Bodyweight Squats", "4 × 30", "Continuous tempo for ruck-march endurance."),
            SpecialForceExercise("Burpees", "4 × 15", "Explode upward on every jump."),
            SpecialForceExercise("Plank Hold", "3 × 90 sec", "Lock ribs down and breathe steadily.")
        )
    ),
    SpecialForceUnit(
        id = "marcos",
        name = "MARCOS",
        branch = "Indian Navy Marine Commandos",
        country = "India",
        region = "india",
        motto = "The Few, The Fearless",
        duration = "40 min",
        accent = Color(0xFF38BDF8),
        founded = "1987 • Indian Navy Marine Commandos",
        overview = "Trained in amphibious warfare, counter-terrorism at sea, and coastal reconnaissance, MARCOS operate across sea, air, and land with elite cardiovascular and core stamina.",
        selection = "Multi-month amphibious & 'Death Crawl' selection testing cold-water endurance, combat diving, and extreme mental resilience.",
        benchmarks = listOf("20+ km swim & run", "15+ dips & pull-ups", "Breath-hold drills", "Full-kit obstacle course"),
        exercises = listOf(
            SpecialForceExercise("Parallel Dips", "4 × 15", "90-degree elbow depth, shoulders packed."),
            SpecialForceExercise("Jump Squats", "4 × 20", "Soft landing straight into next rep."),
            SpecialForceExercise("Mountain Climbers", "4 × 45 sec", "Keep hips low and drive knees fast."),
            SpecialForceExercise("Hanging Leg Raises", "4 × 15", "Avoid swinging; curl pelvis upward.")
        )
    ),
    SpecialForceUnit(
        id = "nsg",
        name = "NSG Black Cats",
        branch = "National Security Guard",
        country = "India",
        region = "india",
        motto = "Sarvatra Sarvottam Suraksha",
        duration = "35 min",
        accent = Color(0xFFFF5A36),
        founded = "1984 • National Security Guard",
        overview = "India's elite federal counter-terrorism and hostage-rescue force. Black Cats rely on explosive lower-body power, shoulder stability, and rapid anaerobic recovery.",
        selection = "14-month intensive selection & Special Action Group conditioning focused on CQB speed, reflexes, and explosive power.",
        benchmarks = listOf("Sub-4.5s 40m sprint", "Obstacle course < 3 min", "Explosive plyometrics", "Rapid reaction drills"),
        exercises = listOf(
            SpecialForceExercise("Pike Push-Ups", "4 × 12", "Hips high in an inverted V."),
            SpecialForceExercise("Walking Lunges", "4 × 20 / leg", "Torso upright, back knee kisses floor."),
            SpecialForceExercise("High Knees", "4 × 45 sec", "Pump arms aggressively."),
            SpecialForceExercise("Flutter Kicks", "4 × 40 sec", "Press lower back flat into floor.")
        )
    ),
    SpecialForceUnit(
        id = "navy-seals",
        name = "US Navy SEALs (BUD/S)",
        branch = "Naval Special Warfare",
        country = "United States",
        region = "international",
        motto = "The Only Easy Day Was Yesterday",
        duration = "45 min",
        accent = Color(0xFFC084FC),
        founded = "1962 • US Naval Special Warfare",
        overview = "Naval Special Warfare operators built around the Physical Screening Test (PST) foundation—high-volume calisthenics, iron core endurance, and mental toughness.",
        selection = "24-week BUD/S training featuring Hell Week—5.5 days of continuous physical conditioning on minimal sleep.",
        benchmarks = listOf("500-yd swim < 9:30", "80+ push-ups in 2 min", "80+ curl-ups in 2 min", "15+ strict pull-ups"),
        exercises = listOf(
            SpecialForceExercise("Push-Ups (PST)", "5 × 20", "Crisp lockout on every rep."),
            SpecialForceExercise("Strict Pull-Ups", "4 × 10", "Overhand grip, full extension."),
            SpecialForceExercise("Crunches (PST)", "4 × 30", "Steady breathing rhythm."),
            SpecialForceExercise("Bodyweight Squats", "4 × 25", "Controlled descent, fast drive.")
        )
    ),
    SpecialForceUnit(
        id = "uk-sas",
        name = "UK SAS (22 Regiment)",
        branch = "British Special Air Service",
        country = "United Kingdom",
        region = "international",
        motto = "Who Dares Wins",
        duration = "45 min",
        accent = Color(0xFF60A5FA),
        founded = "1941 • British Army SAS",
        overview = "One of the world's oldest and most respected special forces units, pioneering modern counter-terrorism and long-range reconnaissance.",
        selection = "Famous 'Fan Dance' & 64 km Endurance March across the Brecon Beacons carrying a 25 kg Bergen pack against strict cutoffs.",
        benchmarks = listOf("Fan Dance 24 km < 4h", "15+ strict pull-ups", "50+ push-ups in 2 min", "2.4 km run < 8:30"),
        exercises = listOf(
            SpecialForceExercise("Walking Lunges", "5 × 24 / leg", "Keep torso tall for mountain stamina."),
            SpecialForceExercise("Pull-Ups", "4 × 12", "Controlled eccentric on every rep."),
            SpecialForceExercise("Push-Ups", "4 × 25", "Fast, crisp reps."),
            SpecialForceExercise("Plank Hold", "3 × 90 sec", "Brace core for heavy pack stability.")
        )
    ),
    SpecialForceUnit(
        id = "spetsnaz",
        name = "Spetsnaz (Alpha Group)",
        branch = "Russian Special Purpose Forces",
        country = "Russia",
        region = "international",
        motto = "Victory Loves Preparation",
        duration = "40 min",
        accent = Color(0xFFF87171),
        founded = "1974 • Alpha Group",
        overview = "Known for extreme physical conditioning, combat sambo toughness, and explosive full-body strength endurance.",
        selection = "Intense physical trials including 12 km cross-country run, obstacle sprints, high-rep calisthenics, and 12-minute hand-to-hand sparring.",
        benchmarks = listOf("3 km run < 10:30", "20+ pull-ups", "90+ push-ups", "High-rep burpees"),
        exercises = listOf(
            SpecialForceExercise("Burpees", "5 × 18", "Max speed from floor to jump."),
            SpecialForceExercise("Parallel Dips", "4 × 15", "Deep stretch, explosive press."),
            SpecialForceExercise("Hanging Leg Raises", "4 × 15", "Toes to bar if possible."),
            SpecialForceExercise("Jump Squats", "4 × 20", "Explode off balls of feet.")
        )
    ),
    SpecialForceUnit(
        id = "gign",
        name = "French GIGN",
        branch = "National Gendarmerie Intervention",
        country = "France",
        region = "international",
        motto = "To Save Lives Without Regard to One's Own",
        duration = "38 min",
        accent = Color(0xFF34D399),
        founded = "1973 • French Counter-Terrorism",
        overview = "France's elite counter-terrorism and hostage rescue unit, combining gymnastic upper-body control with calm precision under extreme stress.",
        selection = "Only ~8% pass selection involving 8 km weighted runs, rope climbs, claustrophobia tests, and precision marksmanship under fatigue.",
        benchmarks = listOf("8 km run < 40 min", "20+ strict pull-ups", "Legless rope climb", "100m sprint & agility"),
        exercises = listOf(
            SpecialForceExercise("Strict Pull-Ups", "5 × 12", "Builds rope-climb pulling power."),
            SpecialForceExercise("Pike Push-Ups", "4 × 12", "Control the descent."),
            SpecialForceExercise("High Knees", "4 × 45 sec", "Rapid cadence."),
            SpecialForceExercise("Mountain Climbers", "4 × 45 sec", "Keep hips flat.")
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecialForcesScreen(navController: NavController) {
    var selectedUnit by remember { mutableStateOf<SpecialForceUnit?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Special Forces Intel",
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF0A0B0E)
                )
            )
        },
        bottomBar = { AppBottomNavigationBar(navController = navController) },
        containerColor = Color(0xFF0A0B0E)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // BOX 1: INDIAN SPECIAL FORCES WITH TRICOLOR BACKDROP
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFF9933).copy(alpha = 0.20f),
                                Color(0xFFFFFFFF).copy(alpha = 0.08f),
                                Color(0xFF138808).copy(alpha = 0.22f)
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "INDIAN SPECIAL FORCES",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                            Text(
                                "Tap any unit for detailed history & standards",
                                color = Color(0xFFD1D5DB),
                                fontSize = 12.sp
                            )
                        }
                        Surface(
                            color = Color(0xFF13151B),
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF272B36))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(Modifier.size(8.dp).background(Color(0xFFFF9933), CircleShape))
                                Box(Modifier.size(8.dp).background(Color.White, CircleShape))
                                Box(Modifier.size(8.dp).background(Color(0xFF138808), CircleShape))
                                Spacer(Modifier.width(2.dp))
                                Text("Jai Hind", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    specialForceUnits.filter { it.region == "india" }.forEach { unit ->
                        SpecialForceUnitCard(unit = unit, onClick = { selectedUnit = unit })
                    }
                }
            }

            // BOX 2: INTERNATIONAL SPECIAL FORCES
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF13151B))
                    .border(1.dp, Color(0xFF272B36), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "GLOBAL ELITE UNITS",
                    color = Color(0xFF60A5FA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    "INTERNATIONAL SPECIAL FORCES",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
                specialForceUnits.filter { it.region == "international" }.forEach { unit ->
                    SpecialForceUnitCard(unit = unit, onClick = { selectedUnit = unit })
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // UNIT DOSSIER MODAL
    selectedUnit?.let { unit ->
        Dialog(onDismissRequest = { selectedUnit = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF13151B),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF272B36)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                unit.founded,
                                color = unit.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                unit.name,
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                "\"${unit.motto}\"",
                                color = Color(0xFFE0FF63),
                                fontStyle = FontStyle.Italic,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { selectedUnit = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                        }
                    }

                    DossierBlock("ABOUT THE UNIT", unit.overview, Color(0xFFE0FF63))
                    DossierBlock("SELECTION & PROBATION", unit.selection, Color(0xFFFF5A36))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0A0B0E))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "PHYSICAL BENCHMARKS",
                            color = Color(0xFF34D399),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        unit.benchmarks.forEach { b ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFFE0FF63),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(b, color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0A0B0E))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "SIGNATURE CONDITIONING ROUTINE",
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        unit.exercises.forEach { ex ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(ex.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(ex.setsReps, color = Color(0xFFE0FF63), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Text(ex.tip, color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }

                    Button(
                        onClick = { selectedUnit = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF272B36)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close Dossier", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialForceUnitCard(unit: SpecialForceUnit, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0A0B0E).copy(alpha = 0.88f),
        border = androidx.compose.foundation.BorderStroke(1.dp, unit.accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${unit.country.uppercase()} • ${unit.branch}",
                        color = unit.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        unit.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Icon(Icons.Default.Shield, contentDescription = null, tint = unit.accent)
            }
            Text(
                "\"${unit.motto}\"",
                color = Color(0xFFE0FF63),
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp
            )
            Text(
                "Tap to read detailed history, selection & benchmarks →",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DossierBlock(title: String, body: String, titleColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0B0E))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, color = titleColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(body, color = Color(0xFFD1D5DB), fontSize = 12.sp, lineHeight = 17.sp)
    }
}
