package com.raceatlas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.raceatlas.data.Driver
import com.raceatlas.data.SeriesId

@Composable
fun TeamProfileScreen(teamName: String, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val teamColor = Constants.getTeamColor(teamName)
    val currentYear = 2025 // Using 2025 as the "active" year for data calculations
    
    // Use calculated standings to show team position and points
    val f1Standings = remember(teamName) {
        Constants.getCalculatedTeamStandings(currentYear, SeriesId.F1)
    }
    val teamStanding = remember(f1Standings, teamName) {
        f1Standings.find { it.name == teamName }
    }

    // Find all drivers currently associated with this team across all series
    val teamDrivers = remember(teamName) {
        Constants.ALL_DRIVERS.filter { driver ->
            driver.history.any { it.year == "2026" && it.team == teamName }
        }
    }

    // Find the team logo from the driver data
    val teamLogoUrl = remember(teamName) {
        Constants.ALL_DRIVERS.firstOrNull { it.team == teamName && it.teamLogo.isNotEmpty() }?.teamLogo ?: ""
    }

    // Find team info for car details
    val teamInfo = remember(teamName) {
        Constants.TEAM_DATA.find { it.name == teamName }
    }

    // Group drivers by series
    val groupedDrivers = remember(teamDrivers) {
        teamDrivers.groupBy { driver ->
            driver.history.find { it.year == "2026" && it.team == teamName }?.series ?: SeriesId.F1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(teamColor.copy(alpha = 0.4f), Color.Black)))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                // Team Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 24.dp)
                    ) {
                        Text(
                            text = teamName.uppercase(),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        
                        if (teamLogoUrl.isNotEmpty()) {
                            AsyncImage(
                                model = teamLogoUrl,
                                contentDescription = "$teamName Logo",
                                modifier = Modifier
                                    .height(90.dp)
                                    .padding(vertical = 12.dp),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .height(4.dp)
                                .background(teamColor, CircleShape)
                        )

                        if (teamStanding != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("P${teamStanding.position}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Divider(modifier = Modifier.width(1.dp).height(16.dp), color = Color.Gray)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("${teamStanding.points} PTS", color = Color.White, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                    
                    // Back Button
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            }

            groupedDrivers.forEach { (series, drivers) ->
                item {
                    CategoryHeader(series.name)
                }

                val mainDrivers = drivers.filter { d -> 
                    d.history.find { it.year == "2026" && it.team == teamName }?.isReserve == false 
                }
                val reserveDrivers = drivers.filter { d -> 
                    d.history.find { it.year == "2026" && it.team == teamName }?.isReserve == true 
                }

                if (mainDrivers.isNotEmpty()) {
                    item {
                        SubHeader("Main Drivers")
                    }
                    items(mainDrivers) { driver ->
                        TeamDriverCard(driver) { onNavigate("profile/${driver.id}") }
                    }
                }

                if (reserveDrivers.isNotEmpty()) {
                    item {
                        SubHeader("Reserve Drivers")
                    }
                    items(reserveDrivers) { driver ->
                        TeamDriverCard(driver, isReserve = true) { onNavigate("profile/${driver.id}") }
                    }
                }
            }
            
            // Car Section - Placed under the drivers list
            if (teamInfo != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp)
                    ) {
                        CategoryHeader("Car & Livery")
                        
                        Text(
                            text = teamInfo.carName,
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        AsyncImage(
                            model = teamInfo.carImage,
                            contentDescription = "${teamInfo.carName} Full View",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.02f)),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }
            }
            
            if (groupedDrivers.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(64.dp), contentAlignment = Alignment.Center) {
                        Text("No active 2026 roster found for this team.", color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryHeader(title: String) {
    Text(
        text = title,
        color = Color.White,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
    )
}

@Composable
fun SubHeader(title: String) {
    Text(
        text = title.uppercase(),
        color = Color.Gray,
        fontSize = 12.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
    )
}

@Composable
fun TeamDriverCard(driver: Driver, isReserve: Boolean = false, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151515)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = driver.image,
                contentDescription = null,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF222222)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(driver.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                Text(if (isReserve) "Reserve Driver" else "Driver #${driver.number}", color = Color.Gray, fontSize = 13.sp)
            }
            Text(
                text = driver.nationality,
                color = Color.White.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}
