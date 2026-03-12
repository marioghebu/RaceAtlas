package com.raceatlas.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.raceatlas.data.Constants
import com.raceatlas.data.RaceResult
import com.raceatlas.data.SeriesId
import com.raceatlas.ui.theme.RaceBackground
import com.raceatlas.ui.theme.RaceCard

// --- Helper Data Classes ---

data class DisplayDriverStanding(
    val position: Int,
    val driverId: String,
    val name: String,
    val team: String,
    val points: Double,
    val wins: Int,
    val image: String,
    val number: String
)

data class DisplayTeamStanding(
    val position: Int,
    val name: String,
    val points: Double,
    val color: Color
)

val FLAG_MAP = mapOf(
    "BHR" to "bh", "SAU" to "sa", "AUS" to "au", "JAP" to "jp", "CHI" to "cn",
    "MIA" to "us", "EMI" to "it", "MON" to "mc", "CAN" to "ca", "ESP" to "es",
    "AUT" to "at", "GBR" to "gb", "HUN" to "hu", "BEL" to "be", "NED" to "nl",
    "ITA" to "it", "AZE" to "az", "SIN" to "sg", "USA" to "us", "MEX" to "mx",
    "BRA" to "br", "LVG" to "us", "QAT" to "qa", "ABD" to "ae"
)

@Composable
fun StandingsScreen(onNavigate: (String) -> Unit, initialSeriesId: String? = null) {
    var selectedSeriesId by rememberSaveable {
        mutableStateOf(initialSeriesId?.let { seriesName ->
            try {
                SeriesId.valueOf(seriesName)
            } catch (e: IllegalArgumentException) {
                SeriesId.F1
            }
        } ?: SeriesId.F1)
    }
    var selectedYear by rememberSaveable { mutableStateOf(2025) }
    var viewType by rememberSaveable { mutableStateOf("drivers") } // "drivers" or "teams"
    var isGridView by rememberSaveable { mutableStateOf(false) }
    var yearDropdownExpanded by remember { mutableStateOf(false) }
    
    val availableYears = remember { (2021..2026).toList().sortedDescending() }
    val horizontalScrollState = rememberScrollState()

    val backgroundColor = remember(selectedSeriesId) {
        when(selectedSeriesId) {
            SeriesId.F1, SeriesId.MOTOGP, SeriesId.INDY, SeriesId.F3 -> Color(0xFFDC2626)
            SeriesId.F2, SeriesId.WEC, SeriesId.FE -> Color(0xFF2563EB)
            else -> Color.Black
        }
    }

    val driverStandings = remember(selectedYear, selectedSeriesId) {
        Constants.ALL_DRIVERS
            .mapNotNull { driver ->
                val history = driver.history.find { it.year == selectedYear.toString() && it.series == selectedSeriesId }
                if (history != null && history.team != "Retired" && !history.isReserve) { 
                    DisplayDriverStanding(0, driver.id, driver.name, history.team, history.points, history.wins, driver.image, driver.number)
                } else null
            }
            .sortedByDescending { it.points }
            .mapIndexed { index, d -> d.copy(position = index + 1) }
    }

    val teamStandings = remember(driverStandings) {
        val teamMap = mutableMapOf<String, Double>()
        driverStandings.forEach { teamMap[it.team] = (teamMap[it.team] ?: 0.0) + it.points }
        teamMap.entries.sortedByDescending { it.value }
            .mapIndexed { index, entry -> DisplayTeamStanding(index + 1, entry.key, entry.value, Constants.getTeamColor(entry.key)) }
    }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(backgroundColor.copy(alpha = 0.4f), RaceBackground)))) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Top Bar with View Toggles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFEAB308), modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Standings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                }
                
                Row {
                    IconButton(onClick = { isGridView = false }) {
                        Icon(Icons.Default.List, "Summary", tint = if (!isGridView) Color.White else Color.Gray)
                    }
                    IconButton(onClick = { isGridView = true }) {
                        Icon(Icons.Default.GridView, "Grid", tint = if (isGridView) Color.White else Color.Gray)
                    }
                }
            }

            // Year Selector
            Box(modifier = Modifier.padding(vertical = 8.dp)) {
                Button(
                    onClick = { yearDropdownExpanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RaceCard.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("$selectedYear Season", color = Color.White)
                }
                DropdownMenu(expanded = yearDropdownExpanded, onDismissRequest = { yearDropdownExpanded = false }, modifier = Modifier.background(RaceCard)) {
                    availableYears.forEach { year ->
                        DropdownMenuItem(
                            text = { Text("$year Season", color = Color.White) },
                            onClick = { selectedYear = year; yearDropdownExpanded = false }
                        )
                    }
                }
            }

            // Series Selector
            ScrollableTabRow(
                selectedTabIndex = Constants.SERIES_DATA.indexOfFirst { it.id == selectedSeriesId },
                containerColor = Color.Transparent,
                edgePadding = 0.dp,
                divider = {},
                indicator = {}
            ) {
                Constants.SERIES_DATA.forEach { series ->
                    Tab(
                        selected = selectedSeriesId == series.id,
                        onClick = { selectedSeriesId = series.id },
                        modifier = Modifier.padding(bottom = 8.dp).clip(RoundedCornerShape(8.dp)).background(if (selectedSeriesId == series.id) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                    ) {
                        Text(series.name, modifier = Modifier.padding(12.dp), color = if (selectedSeriesId == series.id) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isGridView) {
                RaceGridView(driverStandings, selectedYear, selectedSeriesId, horizontalScrollState, onNavigate)
            } else {
                SummaryView(viewType, driverStandings, teamStandings, onNavigate, { viewType = it })
            }
        }
    }
}

@Composable
fun SummaryView(
    viewType: String,
    driverStandings: List<DisplayDriverStanding>,
    teamStandings: List<DisplayTeamStanding>,
    onNavigate: (String) -> Unit,
    onViewToggle: (String) -> Unit
) {
    Column {
        // Driver/Team Toggle
        TabRow(
            selectedTabIndex = if (viewType == "drivers") 0 else 1,
            containerColor = RaceCard.copy(alpha = 0.5f),
            modifier = Modifier.clip(RoundedCornerShape(50)).height(40.dp),
            indicator = {},
            divider = {}
        ) {
            Tab(selected = viewType == "drivers", onClick = { onViewToggle("drivers") }) {
                Text("Drivers", color = if (viewType == "drivers") Color.White else Color.Gray, fontSize = 14.sp)
            }
            Tab(selected = viewType == "teams", onClick = { onViewToggle("teams") }) {
                Text("Teams", color = if (viewType == "teams") Color.White else Color.Gray, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))) {
            if (viewType == "drivers") {
                items(driverStandings) { item ->
                    DriverRow(item) { onNavigate("profile/${item.driverId}") }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                }
            } else {
                items(teamStandings) { item ->
                    TeamRow(item) { onNavigate("team/${item.name}") }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                }
            }
        }
    }
}

@Composable
fun RaceGridView(
    drivers: List<DisplayDriverStanding>,
    year: Int,
    seriesId: SeriesId,
    horizontalScrollState: ScrollState,
    onNavigate: (String) -> Unit
) {
    val racesForSeriesAndYear = remember(year, seriesId) {
        val past = Constants.PAST_RACES.filter { it.year == year && it.series == seriesId }
        val upcoming = Constants.UPCOMING_RACES.filter { it.series == seriesId && it.year == year }
        
        // Combine and sort by date if possible, here we just use what we have
        (past.map { p -> p.id to (Constants.UPCOMING_RACES.find { it.id == p.id }?.abbreviation ?: p.raceName.take(3).uppercase()) } +
         upcoming.map { it.id to it.abbreviation })
            .distinctBy { it.first }
    }

    Column(modifier = Modifier.fillMaxSize().background(RaceCard.copy(alpha = 0.3f)).clip(RoundedCornerShape(12.dp))) {
        // Sticky Header Row
        Row(modifier = Modifier.fillMaxWidth().background(RaceCard)) {
            // Top Left Corner (Empty)
            Box(modifier = Modifier.width(130.dp).height(50.dp).border(0.5.dp, Color.White.copy(0.1f)), contentAlignment = Alignment.Center) {
                Text("DRIVER", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            // Race Abbreviations
            Row(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                racesForSeriesAndYear.forEach { (_, abbr) ->
                    Column(
                        modifier = Modifier.width(45.dp).height(50.dp).border(0.5.dp, Color.White.copy(0.1f)),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(abbr, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        val countryCode = FLAG_MAP[abbr]
                        if (countryCode != null) {
                            AsyncImage(
                                model = "https://flagcdn.com/w40/$countryCode.png",
                                contentDescription = null,
                                modifier = Modifier.size(16.dp, 12.dp).clip(RoundedCornerShape(2.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(drivers) { driver ->
                Row(modifier = Modifier.fillMaxWidth().height(45.dp)) {
                    // Sticky First Column
                    val teamColor = Constants.getTeamColor(driver.team)
                    Row(
                        modifier = Modifier.width(130.dp).fillMaxHeight().background(RaceCard).clickable { onNavigate("profile/${driver.driverId}") }.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = driver.position.toString(),
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(24.dp),
                            textAlign = TextAlign.Center
                        )
                        Box(modifier = Modifier.width(3.dp).height(24.dp).background(teamColor, CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(driver.name.split(" ").last(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    // Scrollable Results
                    Row(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                        racesForSeriesAndYear.forEach { (raceId, _) ->
                            val race = Constants.PAST_RACES.find { it.id == raceId }
                            val result = race?.results?.find { it.driverId == driver.driverId }
                            ResultBox(result)
                        }
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
            }
        }
    }
}

@Composable
fun ResultBox(result: RaceResult?) {
    val position = result?.position ?: 0
    val isDnf = result?.isDnf ?: false

    val bgColor = when {
        isDnf -> Color(0xFFC55FD7)
        position == 1 -> Color(0xFFD4AF37) // Gold
        position == 2 -> Color(0xFF8F8F8F) // Silver
        position == 3 -> Color(0xFFCD7F32) // Bronze
        position in 4..10 -> Color(0xFF87A2CB) // Points paying
        position > 10 -> Color(0xFF40495E) // Finished, no points
        else -> Color.Transparent // Not raced yet
    }

    Box(
        modifier = Modifier
            .width(45.dp)
            .fillMaxHeight()
            .background(bgColor)
            .border(0.5.dp, Color.Black.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        if (position > 0 || isDnf) {
            Text(
                text = if (isDnf) "Ret" else position.toString(),
                color = if (position in 1..3) Color.Black else Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun DriverRow(item: DisplayDriverStanding, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(RaceCard).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(item.position.toString(), modifier = Modifier.width(30.dp), color = if (item.position <= 1) Color(0xFFEAB308) else Color.White, fontWeight = FontWeight.Bold)
        AsyncImage(item.image, null, modifier = Modifier.size(40.dp).background(Constants.getTeamColor(item.team), CircleShape).clip(CircleShape), contentScale = ContentScale.Crop)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("${item.position}. ${item.name}", fontWeight = FontWeight.Bold, color = Color.White)
            Text(item.team, fontSize = 12.sp, color = Color(0xFFCBD5E1))
        }
        Text("${item.points}", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.background(Color(0xFF131313), RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
    }
}

@Composable
fun TeamRow(item: DisplayTeamStanding, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(RaceCard).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(item.position.toString(), modifier = Modifier.width(30.dp), color = if (item.position <= 1) Color(0xFFEAB308) else Color(0xFFCBD5E1), fontWeight = FontWeight.Bold)
        Box(modifier = Modifier.width(4.dp).height(24.dp).background(item.color, CircleShape))
        Spacer(modifier = Modifier.width(12.dp))
        Text("${item.position}. ${item.name}", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
        Text("${item.points}", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.background(Color(0xFF131313), RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
    }
}
