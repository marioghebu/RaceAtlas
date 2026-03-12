package com.raceatlas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.raceatlas.data.DriverHistory
import com.raceatlas.data.SeriesId

@Composable
fun SimpleBarChart(data: List<DriverHistory>, currentPoints: Double, series: SeriesId, showCurrentSeason: Boolean = true) {
    // Merge history with current season for display if not retired
    val fullHistory = data.toMutableList()

    val maxPoints = fullHistory.maxOfOrNull { it.points } ?: 100.0
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp) // Increased height to accommodate logo images
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        fullHistory.forEach { history ->
            val points = history.points
            val year = history.year
            val position = history.position
            val historySeries = history.series
            
            val heightFraction = (points / maxPoints).toFloat().coerceIn(0.01f, 1f)
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Top spacer to push the bar and text down proportionally
                val remainingFraction = 1f - heightFraction
                
                Spacer(modifier = Modifier.weight(remainingFraction.coerceAtLeast(0.01f)))

                if (position > 0) {
                    Text(
                        text = "P$position",
                        color = when(position) {
                            1 -> Color(0xFFEAB308)
                            2 -> Color(0xFF94A3B8)
                            3 -> Color(0xFFB45309)
                            else -> Color.Gray
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Text(
                    text = points.toInt().toString(),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                // Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .weight(heightFraction)
                        .background(
                            if (year == "2026") Color(0xFFC90300) else Color(0xFF860601),
                            RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        )
                )

                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = year,
                    color = Color.Gray,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
                
                // Series Logo Image
                val logoUrl = when(historySeries) {
                    SeriesId.F1 -> "https://1000logos.net/wp-content/uploads/2021/06/F1-logo.png"
                    SeriesId.F2 -> "https://r2.thesportsdb.com/images/media/league/badgearchive/nvyo761767705355.png" // Placeholder URL
                    SeriesId.F3 -> "https://r2.thesportsdb.com/images/media/league/badge/lg5c6e1565708517.png" // Placeholder URL
                    else -> ""
                }

                if (logoUrl.isNotEmpty()) {
                    AsyncImage(
                        model = logoUrl,
                        contentDescription = historySeries.name,
                        modifier = Modifier
                            .size(44.dp)
                            .padding(top = 2.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text(
                        text = historySeries.name,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}
