package com.raceatlas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.raceatlas.data.Constants
import com.raceatlas.services.GeminiService
import com.raceatlas.ui.components.LatestSessionWidget
import com.raceatlas.ui.components.SessionResult
import com.raceatlas.ui.theme.parseBoldMarkdown

@Composable
fun DashboardScreen(onNavigate: (String) -> Unit) {
    val geminiService = remember { GeminiService() }
    var aiAnalysis by remember { mutableStateOf("Analyzing historical data and track conditions...") }
    val nextRace = Constants.UPCOMING_RACES.first()

    LaunchedEffect(Unit) {
        val result = geminiService.generateRaceAnalysis(
            nextRace.name,
            "Circuit: ${nextRace.circuit}. Series: ${nextRace.series}."
        )
        aiAnalysis = result
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text("RaceAtlas, the Home of Racing", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
        }

        // Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().height(380.dp),
                shape = RoundedCornerShape(24.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(Color(
                        0xFF212121
                    ), Color(0xFF1F1F1F)
                    ))))
                    
                    Column(modifier = Modifier.padding(20.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Color.Red, shape = RoundedCornerShape(4.dp)) {
                                    Text("F1", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color.White, style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                Text(" ${nextRace.date.substring(0, 10)}", color = Color.Gray, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(nextRace.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text("${nextRace.circuit}, ${nextRace.country}", color = Color.Gray)
                        }

                        // AI Analysis
                        Column(
                            modifier = Modifier
                                .background(Color(0xFF282828), RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SmartDisplay, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI PRE-RACE INSIGHT", color = Color(0xFFA78BFA), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = parseBoldMarkdown(aiAnalysis), fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }
        }

        item {
            Text("Latest Session", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            LatestSessionWidget(
                sessionName = "Pre-Season Test 1 - Day 1",
                results = listOf(
                    SessionResult(1, "norris", "1.34:669"),
                    SessionResult(2, "verstappen", "+0.129"),
                    SessionResult(3, "leclerc", "+0.521"),
                    SessionResult(4, "ocon", "+0.909"),
                    SessionResult(5, "piastri", "+0.933")
                )
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Following", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState())) {
                Constants.ALL_DRIVERS.take(4).forEach { driver ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D)),
                        modifier = Modifier.width(200.dp).clickable { onNavigate("profile/${driver.id}") }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = driver.image,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.Gray),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(driver.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(driver.team, color = Color.Gray, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                        Divider(color = Color(0xFF262626))
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Points", color = Color.Gray, fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EmojiEvents, null, tint = Color.Yellow, modifier = Modifier.size(12.dp))
                                Text("${driver.points}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}