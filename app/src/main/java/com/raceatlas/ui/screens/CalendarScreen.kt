package com.raceatlas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.raceatlas.data.Constants
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen() {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    var selectedMonthIndex by remember { mutableIntStateOf(2) } // March

    val filteredRaces = Constants.UPCOMING_RACES.filter {
        val instant = Instant.parse(it.date)
        val date = instant.atZone(ZoneId.systemDefault()).toLocalDate()
        date.monthValue - 1 == selectedMonthIndex
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Race Calendar 2026", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)

        Spacer(modifier = Modifier.height(16.dp))

        // Month Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp)
        ) {
            months.forEachIndexed { index, month ->
                Column(
                    modifier = Modifier
                        .clickable { selectedMonthIndex = index }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = month,
                        color = if (selectedMonthIndex == index) Color.Red else Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    if (selectedMonthIndex == index) {
                        Box(modifier = Modifier.size(4.dp).background(Color.Red, CircleShape))
                    }
                }
            }
        }

        HorizontalDivider(color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (filteredRaces.isEmpty()) {
                item {
                    Text(
                        "No races scheduled for ${months[selectedMonthIndex]}.",
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            items(filteredRaces) { race ->
                val instant = Instant.parse(race.date)
                val zonedDateTime = instant.atZone(ZoneId.systemDefault())
                val day = zonedDateTime.dayOfMonth
                val time = zonedDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                val series = Constants.SERIES_DATA.find { it.id == race.series }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                        // Date Box
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(80.dp)
                                .background(Color(0xFF334155)),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(months[selectedMonthIndex].uppercase(), color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(day.toString(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                            Text(time, color = Color.LightGray, fontSize = 12.sp)
                        }

                        // Info
                        Column(modifier = Modifier.weight(1f).padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).background(Color(series?.colorHex ?: 0xFFFFFFFF), CircleShape))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(series?.name ?: "", color = Color(series?.textColorHex ?: 0xFFFFFFFF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(race.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            
                            Column {
                                Text(race.country, color = Color.Gray, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                AsyncImage(
                                    model = race.flagImage,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp, 16.dp).clip(RoundedCornerShape(2.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(race.circuit, color = Color.DarkGray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
