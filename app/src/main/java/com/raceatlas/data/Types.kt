package com.raceatlas.data

import androidx.compose.ui.graphics.Color

enum class SeriesId { F1, F2, F3, WEC, MOTOGP, INDY, FE, FREC }

data class DriverHistory(
    val year: String,
    val points: Double,
    val team: String,
    val series: SeriesId,
    val position: Int = 0,
    val wins: Int = 0,
    val podiums: Int = 0,
    val isReserve: Boolean = false
)

data class Driver(
    val id: String,
    val name: String,
    val team: String,
    val nationality: String,
    val points: Double,
    val image: String,
    val number: String = "0",
    val teamLogo: String = "",
    val birthDate: String = "", // Format: "YYYY-MM-DD"
    val series: SeriesId = SeriesId.F1,
    val totalWins: Int = 0,
    val totalPodiums: Int = 0,
    val totalChampionships: Int = 0,
    val age: Int = 0,
    val polePositions: Int = 0,
    val history: List<DriverHistory> = emptyList()
)

data class RaceSession(
    val type: String,
    val startTime: String,
    val status: String // UPCOMING, LIVE, FINISHED
)

data class RaceResult(
    val driverId: String,
    val position: Int,
    val gridPosition: Int = 0,
    val points: Double,
    val note: String = "", // e.g., "DNF", "FL" (Fastest Lap)
    val isDnf: Boolean = false,
)

data class HistoricalRace(
    val id: String,
    val year: Int,
    val raceName: String,
    val results: List<RaceResult>, // The finishing order
    val series: SeriesId,
    val isLatestSession: Boolean = false
)

data class RaceEvent(
    val id: String,
    val series: SeriesId,
    val name: String,
    val circuit: String,
    val country: String,
    val date: String,
    val sessions: List<RaceSession>,
    val flagImage: String,
    val results: List<RaceResult> = emptyList(),
    val year: Int = 2026,
    val abbreviation: String = "" // e.g. "BHR"
)

data class TeamInfo(
    val name: String,
    val carName: String = "",
    val carImage: String = ""
)

data class SeriesInfo(
    val id: SeriesId,
    val name: String,
    val fullName: String,
    val colorHex: Long, // Hex Color for UI
    val textColorHex: Long
)

data class LiveTimingData(
    val position: Int,
    val driverId: String,
    val gapToLeader: String,
    val interval: String,
    val lastLap: String,
    val sector1: String, // "purple", "green", "yellow"
    val sector2: String,
    val sector3: String,
    val tyre: String
)

// --- Helper Data Classes for UI ---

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
