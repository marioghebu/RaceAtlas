package com.raceatlas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raceatlas.data.Constants

data class SessionResult(
    val position: Int,
    val driverId: String,
    val gap: String
)

@Composable
fun LatestSessionWidget(
    sessionName: String,
    results: List<SessionResult>
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .background(Color(0xFF1C1C1C))
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    sessionName.uppercase(),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = Color(0xFF2E7D32),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "FINISHED",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // Results
            results.take(5).forEachIndexed { index, result ->
                val driver = Constants.ALL_DRIVERS.find { it.id == result.driverId }
                Row(
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = result.position.toString(),
                        color = Color.White,
                        modifier = Modifier.width(24.dp),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(24.dp)
                            .background(Constants.getTeamColor(driver?.team ?: ""), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = driver?.name ?: "Unknown Driver",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = driver?.team ?: "",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                    
                    Text(
                        text = result.gap,
                        color = if (index == 0) Color.Yellow else Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
                if (index < results.take(5).size - 1) {
                    Divider(color = Color(0xFF262626), thickness = 0.5.dp)
                }
            }
        }
    }
}
