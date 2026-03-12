package com.raceatlas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.raceatlas.data.Constants
import com.raceatlas.data.Driver
import com.raceatlas.data.SeriesInfo

@Composable
fun ExploreScreen(onNavigate: (String) -> Unit) {
    var searchText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    
    // Logic to identify unique teams for searching
    val uniqueTeams = remember {
        Constants.ALL_DRIVERS
            .map { it.team }
            .filter { it != "Retired" }
            .distinct()
    }

    val filteredSeries = remember(searchText, selectedFilter) {
        Constants.SERIES_DATA.filter { series ->
            val matchesSearch = if (searchText.isBlank()) true
            else {
                series.fullName.split(" ").any { it.startsWith(searchText, ignoreCase = true) } || 
                series.name.split(" ").any { it.startsWith(searchText, ignoreCase = true) }
            }

            val matchesFilter = when (selectedFilter) {
                "All" -> true
                "Open Wheel" -> series.fullName.contains("Formula", ignoreCase = true) || series.name.contains("Indy", ignoreCase = true)
                "Endurance" -> series.fullName.contains("Endurance", ignoreCase = true) || series.name.contains("WEC", ignoreCase = true)
                "Bikes" -> series.fullName.contains("MotoGP", ignoreCase = true) || series.name.contains("MotoGP", ignoreCase = true)
                "Rally" -> series.name == "Rally" // Placeholder for Rally category
                else -> true
            }
            
            matchesSearch && matchesFilter
        }
    }

    val filteredDrivers = remember(searchText) {
        if (searchText.isBlank()) emptyList() 
        else Constants.ALL_DRIVERS.filter { driver ->
            driver.name.split(" ").any { it.startsWith(searchText, ignoreCase = true) } || 
            driver.team.split(" ").any { it.startsWith(searchText, ignoreCase = true) }
        }
    }

    val filteredTeams = remember(searchText) {
        if (searchText.isBlank()) emptyList()
        else uniqueTeams.filter { team ->
            team.split(" ").any { it.startsWith(searchText, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Explore Racing", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1F1F1F), CircleShape)
                .border(1.dp, Color(0xFF919191), CircleShape)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                    cursorBrush = SolidColor(Color.Red),
                    decorationBox = { innerTextField ->
                        if (searchText.isEmpty()) Text("Find series, driver, or team...", color = Color.Gray)
                        innerTextField()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Filters
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedFilter == "All", label = "All", onClick = { selectedFilter = "All" })
            FilterChip(selected = selectedFilter == "Open Wheel", label = "Open Wheel", onClick = { selectedFilter = "Open Wheel" })
            FilterChip(selected = selectedFilter == "Endurance", label = "Endurance", onClick = { selectedFilter = "Endurance" })
            FilterChip(selected = selectedFilter == "Bikes", label = "Bikes", onClick = { selectedFilter = "Bikes" })
            FilterChip(selected = selectedFilter == "Rally", label = "Rally", onClick = { selectedFilter = "Rally" })
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Results Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(1),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (filteredTeams.isNotEmpty()) {
                item {
                    Text("Teams", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                items(filteredTeams) { team ->
                    TeamExploreCard(team, onNavigate)
                }
            }

            if (filteredDrivers.isNotEmpty()) {
                item {
                    Text("Drivers", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                }
                items(filteredDrivers) { driver ->
                    DriverExploreCard(driver, onNavigate)
                }
            }

            if (filteredSeries.isNotEmpty()) {
                item {
                    Text("Racing Series", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                }
                items(filteredSeries) { series ->
                    SeriesExploreCard(series, onNavigate) {
                        onNavigate("standings/${series.id.name}") // Use enum name for reliable navigation
                    }
                }
            }
            
            if (filteredSeries.isEmpty() && filteredDrivers.isEmpty() && filteredTeams.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(
                                0xFF2F2F2F
                            ), modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No results for \"$searchText\"", color = Color.Gray)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun TeamExploreCard(teamName: String, onNavigate: (String) -> Unit) {
    val teamColor = Constants.getTeamColor(teamName)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigate("team/$teamName") },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2F2F2F))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(teamColor)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(teamName, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                Text("Racing Team", color = Color.Gray, fontSize = 14.sp)
            }
            Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun DriverExploreCard(driver: Driver, onNavigate: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigate("profile/${driver.id}") },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2F2F2F))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = driver.image,
                contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Constants.getTeamColor(driver.team).copy(alpha = 0.2f)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(driver.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                Text(driver.team, color = Color.Gray, fontSize = 14.sp)
            }
            Box(
                modifier = Modifier
                    .background(Constants.getTeamColor(driver.team), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(driver.nationality, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SeriesExploreCard(series: SeriesInfo, onNavigate: (String) -> Unit, onStandingsClick: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2F2F2F))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color(series.colorHex).copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = series.name,
                    color = Color.White.copy(alpha = 0.2f),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(series.fullName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Premier Class", color = Color.Gray, fontSize = 12.sp)
                    }
                    Box(modifier = Modifier.size(12.dp).background(Color(series.colorHex), CircleShape))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onStandingsClick(series.id.name) }, // Fixed to use enum name
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF000000))
                    ) {
                        Text("Standings", color = Color.White)
                    }
                    Button(
                        onClick = { onNavigate("calendar") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF000000))
                    ) {
                        Text("Calendar", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChip(selected: Boolean, label: String, onClick: () -> Unit) {
    Surface(
        color = if (selected) Color.White else Color(0xFF2F2F2F),
        shape = CircleShape,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (selected) Color.Black else Color.Gray,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}
