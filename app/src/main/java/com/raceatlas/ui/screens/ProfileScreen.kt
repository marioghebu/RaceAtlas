package com.raceatlas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.raceatlas.data.Constants
import com.raceatlas.data.SeriesId
import com.raceatlas.services.GeminiService
import com.raceatlas.ui.components.SimpleBarChart
import java.time.LocalDate
import java.time.Period

@Composable
fun ProfileScreen(driverId: String?, onNavigate: (String) -> Unit = {}) {
    // Default to Norris if null, also update when driverId changes
    val driverIdResolved = driverId ?: Constants.ALL_DRIVERS.first().id
    val driver = Constants.ALL_DRIVERS.find { it.id == driverIdResolved } ?: Constants.ALL_DRIVERS.first()
    
    val geminiService = remember { GeminiService() }
    var insight by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showAllRaces by remember { mutableStateOf(false) }

    // Use current year for calculated stats (2025 is the "current" season in data)
    val currentYear = 2025 
    val currentStats = remember(driver.id, currentYear) {
        Constants.getCalculatedDriverStats(driver.id, currentYear, driver.series)
    }

    val teamColor = if (driver.team == "Retired") Color.Gray else Constants.getTeamColor(driver.team)
    val flagUrl = when(driver.nationality) {
        "GBR" -> "https://flagcdn.com/w320/gb.png"
        "NED" -> "https://flagcdn.com/w320/nl.png"
        "MON" -> "https://flagcdn.com/w320/mc.png"
        "ESP" -> "https://flagcdn.com/w320/es.png"
        "AUS" -> "https://flagcdn.com/w320/au.png"
        "FRA" -> "https://flagcdn.com/w320/fr.png"
        "ITA" -> "https://flagcdn.com/w320/it.png"
        "CAN" -> "https://flagcdn.com/w320/ca.png"
        "ARG" -> "https://flagcdn.com/w320/ar.png"
        "THA" -> "https://flagcdn.com/w320/th.png"
        "GER" -> "https://flagcdn.com/w320/de.png"
        "BRA" -> "https://flagcdn.com/w320/br.png"
        "NZL" -> "https://flagcdn.com/w320/nz.png"
        "MEX" -> "https://flagcdn.com/w320/mx.png"
        "FIN" -> "https://flagcdn.com/w320/fi.png"
        "JPN" -> "https://flagcdn.com/w320/jp.png"
        "PRY" -> "https://flagcdn.com/w320/py.png"
        "CZE" -> "https://flagcdn.com/w320/cz.png"
        "IND" -> "https://flagcdn.com/w320/in.png"
        "BGR" -> "https://flagcdn.com/w320/bg.png"
        "BEL" -> "https://flagcdn.com/w320/be.png"
        "NOR" -> "https://flagcdn.com/w320/no.png"
        "SWE" -> "https://flagcdn.com/w320/se.png"
        else -> ""
    }

    val displayAge = if (driver.age > 0) driver.age else {
        if (driver.birthDate.isNotEmpty()) {
            try {
                val birthDate = LocalDate.parse(driver.birthDate)
                Period.between(birthDate, LocalDate.now()).years
            } catch (_: Exception) {
                0
            }
        } else 0
    }

    // Reset insight when driver changes
    LaunchedEffect(driver.id) {
        insight = ""
    }
    
    // Auto-fetch for demo purposes
    LaunchedEffect(driver.id) {
        if (insight.isEmpty()) {
            isLoading = true
            insight = geminiService.generateDriverInsight(driver.name)
            isLoading = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(teamColor.copy(alpha = 0.5f), Color.Black)))
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                // Symmetrical Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Column: Team Logo & Series
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.width(80.dp)
                        ) {
                            if (driver.teamLogo.isNotEmpty()) {
                                AsyncImage(
                                    model = driver.teamLogo,
                                    contentDescription = null,
                                    modifier = Modifier.size(60.dp).clickable { if(driver.team != "Retired") onNavigate("team/${driver.team}") },
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Text(
                                    text = if (driver.team == "Retired") "R" else driver.team.take(1), 
                                    color = Color.White.copy(alpha = 0.5f), 
                                    fontSize = 32.sp, 
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.clickable { if(driver.team != "Retired") onNavigate("team/${driver.team}") }
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            StatsBadge("Series", driver.series.name)
                        }

                        // Center Column: Driver Picture & Stacked Name
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(CircleShape)
                                    .border(4.dp, Color(0xFF343434), CircleShape)
                            ) {
                                if (flagUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = flagUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        alpha = 0.72f
                                    )
                                }
                                AsyncImage(
                                    model = driver.image,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.FillBounds
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val nameParts = driver.name.split(" ")
                                nameParts.forEach { part ->
                                    Text(
                                        text = part,
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 24.sp
                                    )
                                }
                            }
                        }

                        // Right Column: Driver Number & Age
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.width(80.dp)
                        ) {
                            Text(
                                text = driver.number,
                                color = Color.White.copy(alpha = 0.86f),
                                fontSize = 52.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            StatsBadge("Age", if (displayAge > 0) displayAge.toString() else "N/A")
                        }
                    }
                }
            }

            // Team and Nationality Sub-header
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = driver.team, 
                            color = Color.LightGray, 
                            fontSize = 16.sp,
                            modifier = Modifier.clickable { if(driver.team != "Retired") onNavigate("team/${driver.team}") }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            when(driver.nationality) {
                                "GBR" -> "🇬🇧"
                                "NED" -> "🇳🇱"
                                "MON" -> "🇲🇨"
                                "ESP" -> "🇪🇸"
                                "AUS" -> "🇦🇺"
                                "FRA" -> "🇫🇷"
                                "ITA" -> "🇮🇹"
                                "CAN" -> "🇨🇦"
                                "ARG" -> "🇦🇷"
                                "THA" -> "🇹🇭"
                                "GER" -> "🇩🇪"
                                "BRA" -> "🇧🇷"
                                "NZL" -> "🇳🇿"
                                "MEX" -> "🇲🇽"
                                "FIN" -> "🇫🇮"
                                "JPN" -> "🇯🇵"
                                "PRY" -> "🇵🇾"
                                "CZE" -> "🇨🇿"
                                "IND" -> "🇮🇳"
                                "BGR" -> "🇧🇬"
                                "BEL" -> "🇧🇪"
                                "NOR" -> "🇳🇴"
                                "SWE" -> "🇸🇪"
                                else -> "🏳️"
                            },
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Current Season Stats (Dynamic)
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("$currentYear Season Standing", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Position", color = Color.Gray, fontSize = 10.sp)
                                Text("P${currentStats["position"]}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Points", color = Color.Gray, fontSize = 10.sp)
                                Text("${currentStats["points"]}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Career Stats Section
            item {
                Text("Career Statistics", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max) 
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CareerStatCard(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        label = "WDC",
                        value = driver.totalChampionships.toString(),
                        icon = Icons.Default.EmojiEvents,
                        iconColor = Color(0xFFEAB308)
                    )
                    CareerStatCard(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        label = "Wins",
                        value = driver.totalWins.toString(),
                        icon = Icons.Default.MilitaryTech,
                        iconColor = teamColor
                    )
                    CareerStatCard(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        label = "Podiums",
                        value = driver.totalPodiums.toString(),
                        icon = Icons.Default.Star,
                        iconColor = Color.White
                    )
                    CareerStatCard(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        label = "Poles",
                        value = driver.polePositions.toString(),
                        icon = Icons.Default.WorkspacePremium,
                        iconColor = Color(0xFF60A5FA)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                // Chart Card
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BarChart, null, tint = teamColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Performance History", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        if (driver.history.size > 1) {
                            SimpleBarChart(
                                data = driver.history,
                                currentPoints = currentStats["points"] as Double,
                                series = driver.series,
                                showCurrentSeason = driver.team != "Retired"
                            )
                        } else {
                            Text("No extensive racing history available yet.", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // AI Report
                Card(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 100.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFA855F7))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI SCOUT REPORT", color = Color(0xFFA855F7), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp)).padding(16.dp)) {
                            if (isLoading) {
                                Text("Consulting pit wall data...", color = Color.Gray, fontStyle = FontStyle.Italic)
                            } else {
                                if (insight.isNotEmpty()) {
                                    Text(insight, color = Color.White, lineHeight = 22.sp)
                                } else {
                                    Text("No report generated.", color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Recent Races Section
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Recent Races", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        val allRacesForDriver = Constants.PAST_RACES
                            .filter { race -> race.results.any { it.driverId == driver.id } }
                            .reversed()
                        
                        val racesToShow = if (showAllRaces) allRacesForDriver else allRacesForDriver.takeLast(5)

                        if (racesToShow.isEmpty()) {
                            Text("No recent race data available.", color = Color.Gray, fontSize = 14.sp)
                        } else {
                            racesToShow.forEachIndexed { index, race ->
                                val result = race.results.first { it.driverId == driver.id }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(race.raceName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("${race.year}", color = Color.Gray, fontSize = 12.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Grid: P${result.gridPosition}", color = Color.Gray, fontSize = 12.sp)
                                            Text("Finish: P${result.position}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                if (index < racesToShow.size - 1) {
                                    Divider(color = Color.White.copy(alpha = 0.1f), thickness = 0.5.dp)
                                }
                            }
                        }

                        if (allRacesForDriver.size > 5) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { showAllRaces = !showAllRaces },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = teamColor.copy(alpha = 0.8f))
                            ) {
                                Text(
                                    text = if (showAllRaces) "Show Less" else "Show All ${allRacesForDriver.size} Races",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun CareerStatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize() 
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = label,
                color = Color.Gray,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StatsBadge(label: String, value: String, color: Color = Color.White) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
    }
}
