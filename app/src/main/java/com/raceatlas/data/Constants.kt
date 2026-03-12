package com.raceatlas.data

import androidx.compose.ui.graphics.Color

object Constants {
    val SERIES_DATA = listOf(
        SeriesInfo(SeriesId.F1, "F1", "Formula 1", 0xFFDC2626, 0xFFEF4444),
        SeriesInfo(SeriesId.F2, "F2", "Formula 2", 0xFF2563EB, 0xFF3B82F6),
        SeriesInfo(SeriesId.F3, "F3", "Formula 3", 0xFFDC2626, 0xFFEF4444),
        SeriesInfo(SeriesId.FREC, "FREC", "Formula Regional Championship", 0xFF132361, 0xFFEF4444),
        SeriesInfo(SeriesId.WEC, "WEC", "World Endurance", 0xFF2563EB, 0xFF3B82F6),
        SeriesInfo(SeriesId.MOTOGP, "MotoGP", "MotoGP World", 0xFF991B1B, 0xFFB91C1C),
        SeriesInfo(SeriesId.INDY, "IndyCar", "NTT IndyCar", 0xFFF97316, 0xFFF97316),
        SeriesInfo(SeriesId.FE, "Formula E", "ABB Formula E", 0xFF60A5FA, 0xFF60A5FA)
    )

    fun getTeamColor(team: String): Color {
        return when(team) {
            "McLaren" -> Color(0xFFFF8000)
            "Ferrari" -> Color(0xFFE10600)
            "Red Bull Racing" -> Color(0xFF001A30)
            "Mercedes" -> Color(0xFF00D2BE)
            "Aston Martin" -> Color(0xFF11855C)
            "Alpine" -> Color(0xFFFF2BEF)
            "Haas" -> Color(0xFFD1D1D1)
            "Racing Bulls", "RB" -> Color(0xFF1633CC)
            "AlphaTauri" -> Color(0xFF193A54)
            "Williams" -> Color(0xFF005AFF)
            "Audi" -> Color(0xFFFF3B30)
            "Kick Sauber" -> Color(0xFF28CC1E)
            "Cadillac" -> Color(0xFF545454)
            "Invicta Racing" -> Color(0xFFFFEB3B)
            "Campos Racing" -> Color(0xFF969696)
            "MP Motorsport" -> Color(0xFFE88D05)
            "Hitech" -> Color(0xFF9E9E9E)
            "Prema Racing" -> Color(0xFFF61000)
            "DAMS Lucas Oil" -> Color(0xFF03A9F4)
            "ART Grand Prix" -> Color(0xFF850707)
            "Rodin Motorsport" -> Color(0xFF262626)
            "AIX Racing" -> Color(0xFF54FF2C)
            "Trident" -> Color(0xFF85129A)
            "Van Amersfoort Racing" -> Color(0xFFF1500E)
            else -> Color.Gray
        }
    }
    val TEAM_DATA = listOf(
        TeamInfo("McLaren", "MCL40", "https://i.imgur.com/CVVxzH8.png"),
        TeamInfo("Ferrari", "SF-26", "https://i.imgur.com/IKIWkuQ.png"),
        TeamInfo("Red Bull Racing", "RB22", "https://i.imgur.com/o91IoMu.png"),
        TeamInfo("Mercedes", "W17", "https://i.imgur.com/Hj4DJwG.png"),
        TeamInfo("Aston Martin", "AMR26", "https://i.imgur.com/zKjMhAM.png"),
        TeamInfo("Alpine", "A526", "https://i.imgur.com/6xjXSuF.png"),
        TeamInfo("Haas", "VF-26", "https://i.imgur.com/Zx0hF5Y.png"),
        TeamInfo("Racing Bulls", "VCARB 03", "https://i.imgur.com/d73VJzH.png"),
        TeamInfo("Williams", "FW48", "https://i.imgur.com/bjH0LyB.png"),
        TeamInfo("Audi", "R26", "https://i.imgur.com/afnCNzN.png"),
        TeamInfo("Cadillac", "CA01", "https://i.imgur.com/1FZNcCC.png")
    )

    fun getDriversForYear(year: String, series: SeriesId? = null): List<Driver> {
        return ALL_DRIVERS.filter { driver ->
            driver.history.any { history ->
                history.year == year && history.team != "Retired" && (series == null || history.series == series)
            }
        }
    }

    // --- Calculation Helpers ---

    fun getCalculatedDriverStandings(year: Int, seriesId: SeriesId): List<DisplayDriverStanding> {
        val yearStr = year.toString()
        val races = PAST_RACES.filter { it.year == year && it.series == seriesId }
        
        return ALL_DRIVERS.mapNotNull { driver ->
            val history = driver.history.find { it.year == yearStr && it.series == seriesId }
            if (history != null && history.team != "Retired" && !history.isReserve) {
                // Calculate points and wins from PAST_RACES
                var points = 0.0
                var wins = 0
                
                races.forEach { race ->
                    val result = race.results.find { it.driverId == driver.id }
                    if (result != null) {
                        points += result.points
                        if (result.position == 1) wins++
                    }
                }
                
                // If there are no past races for this year/series, use the history points as a fallback (for future years)
                if (races.isEmpty()) {
                   points = history.points
                   wins = history.wins
                }

                DisplayDriverStanding(
                    position = 0, // Assigned later
                    driverId = driver.id,
                    name = driver.name,
                    team = history.team,
                    points = points,
                    wins = wins,
                    image = driver.image,
                    number = driver.number
                )
            } else null
        }
        .sortedWith(compareByDescending<DisplayDriverStanding> { it.points }.thenByDescending { it.wins })
        .mapIndexed { index, d -> d.copy(position = index + 1) }
    }

    fun getCalculatedTeamStandings(year: Int, seriesId: SeriesId): List<DisplayTeamStanding> {
        val driverStandings = getCalculatedDriverStandings(year, seriesId)
        val teamMap = mutableMapOf<String, Double>()
        
        driverStandings.forEach { 
            teamMap[it.team] = (teamMap[it.team] ?: 0.0) + it.points 
        }
        
        return teamMap.entries
            .sortedByDescending { it.value }
            .mapIndexed { index, entry -> 
                DisplayTeamStanding(
                    position = index + 1,
                    name = entry.key,
                    points = entry.value,
                    color = getTeamColor(entry.key)
                ) 
            }
    }

    fun getCalculatedDriverStats(driverId: String, year: Int, seriesId: SeriesId): Map<String, Any> {
        val races = PAST_RACES.filter { it.year == year && it.series == seriesId }
        var points = 0.0
        var wins = 0
        var podiums = 0
        
        races.forEach { race ->
            val result = race.results.find { it.driverId == driverId }
            if (result != null) {
                points += result.points
                if (result.position == 1) wins++
                if (result.position in 1..3) podiums++
            }
        }
        
        val standings = getCalculatedDriverStandings(year, seriesId)
        val position = standings.find { it.driverId == driverId }?.position ?: 0
        
        return mapOf(
            "points" to points,
            "wins" to wins,
            "podiums" to podiums,
            "position" to position
        )
    }

    val ALL_DRIVERS = listOf(
        // --- F1 2026 Grid ---
        Driver(
            id = "norris", name = "Lando Norris", team = "McLaren", nationality = "GBR", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/L/LANNOR01_Lando_Norris/lannor01.png", 
            number = "4", teamLogo = "https://img.icons8.com/ios_filled/512/FD7E14/mclaren.png", 
            birthDate = "1999-11-13", series = SeriesId.F1, totalWins = 11, totalPodiums = 44, totalChampionships = 1, age = 26, polePositions = 16,
            history = listOf(
                DriverHistory("2021", 160.0, "McLaren", SeriesId.F1, 6, 0, 4),
                DriverHistory("2022", 122.0, "McLaren", SeriesId.F1, 7, 0, 1),
                DriverHistory("2023", 205.0, "McLaren", SeriesId.F1, 6, 0, 7),
                DriverHistory("2024", 374.0, "McLaren", SeriesId.F1, 2, 3, 12),
                DriverHistory("2025", 423.0, "McLaren", SeriesId.F1, 1, 7, 18),
                DriverHistory("2026", 0.0, "McLaren", SeriesId.F1)
            )
        ),
        Driver(
            id = "piastri", name = "Oscar Piastri", team = "McLaren", nationality = "AUS", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/O/OSCPIA01_Oscar_Piastri/oscpia01.png", 
            number = "81", teamLogo = "https://img.icons8.com/ios_filled/512/FD7E14/mclaren.png", 
            birthDate = "2001-04-06", series = SeriesId.F1, totalWins = 9, totalPodiums = 26, totalChampionships = 0, age = 24, polePositions = 6,
            history = listOf(
                DriverHistory("2023", 97.0, "McLaren", SeriesId.F1, 9, 0, 2),
                DriverHistory("2024", 292.0, "McLaren", SeriesId.F1, 4, 2, 8),
                DriverHistory("2025", 410.0, "McLaren", SeriesId.F1, 2, 7, 16),
                DriverHistory("2026", 0.0, "McLaren", SeriesId.F1)
            )
        ),
        Driver(
            id = "verstappen", name = "Max Verstappen", team = "Red Bull Racing", nationality = "NED", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/M/MAXVER01_Max_Verstappen/maxver01.png", 
            number = "1", teamLogo = "https://gayskiweek.com/wp-content/uploads/2022/03/Red-Bull-Logo-1024x576.png", 
            birthDate = "1997-09-30", series = SeriesId.F1, totalWins = 71, totalPodiums = 127, totalChampionships = 4, age = 28, polePositions = 48,
            history = listOf(
                DriverHistory("2021", 395.5, "Red Bull Racing", SeriesId.F1, 1, 10, 18),
                DriverHistory("2022", 454.0, "Red Bull Racing", SeriesId.F1, 1, 15, 17),
                DriverHistory("2023", 575.0, "Red Bull Racing", SeriesId.F1, 1, 19, 21),
                DriverHistory("2024", 437.0, "Red Bull Racing", SeriesId.F1, 1, 9, 14),
                DriverHistory("2025", 421.0, "Red Bull Racing", SeriesId.F1, 3, 8, 15),
                DriverHistory("2026", 0.0, "Red Bull Racing", SeriesId.F1)
            )
        ),
        Driver(
            id = "hadjar", name = "Isack Hadjar", team = "Red Bull Racing", nationality = "FRA", points = 0.0, 
            image = "https://www.formulaonehistory.com/wp-content/uploads/2024/12/Isack-Hadjar-F1-2026-RedBull.webp", 
            number = "6", teamLogo = "https://gayskiweek.com/wp-content/uploads/2022/03/Red-Bull-Logo-1024x576.png", 
            birthDate = "2004-09-28", series = SeriesId.F1, totalWins = 0, totalPodiums = 1, totalChampionships = 0, age = 21, polePositions = 0,
            history = listOf(
                DriverHistory("2025", 51.0, "RB", SeriesId.F1, 12, 0, 1),
                DriverHistory("2026", 0.0, "Red Bull Racing", SeriesId.F1)
            )
        ),
        Driver(
            id = "leclerc", name = "Charles Leclerc", team = "Ferrari", nationality = "MON", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/C/CHALEC01_Charles_Leclerc/chalec01.png", 
            number = "16", teamLogo = "https://www.carlogos.org/car-logos/scuderia-ferrari-logo-download.png", 
            birthDate = "1997-10-16", series = SeriesId.F1, totalWins = 8, totalPodiums = 50, totalChampionships = 0, age = 28, polePositions = 27,
            history = listOf(
                DriverHistory("2021", 159.0, "Ferrari", SeriesId.F1, 7, 0, 1),
                DriverHistory("2022", 308.0, "Ferrari", SeriesId.F1, 2, 3, 11),
                DriverHistory("2023", 206.0, "Ferrari", SeriesId.F1, 5, 0, 6),
                DriverHistory("2024", 368.0, "Ferrari", SeriesId.F1, 3, 3, 12),
                DriverHistory("2025", 242.0, "Ferrari", SeriesId.F1, 4, 0, 5),
                DriverHistory("2026", 0.0, "Ferrari", SeriesId.F1)
            )
        ),
        Driver(
            id = "hamilton", name = "Lewis Hamilton", team = "Ferrari", nationality = "GBR", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/L/LEWHAM01_Lewis_Hamilton/lewham01.png", 
            number = "44", teamLogo = "https://www.carlogos.org/car-logos/scuderia-ferrari-logo-download.png", 
            birthDate = "1985-01-07", series = SeriesId.F1, totalWins = 105, totalPodiums = 202, totalChampionships = 7, age = 41, polePositions = 104,
            history = listOf(
                DriverHistory("2021", 387.5, "Mercedes", SeriesId.F1, 2, 8, 17),
                DriverHistory("2022", 240.0, "Mercedes", SeriesId.F1, 6, 0, 9),
                DriverHistory("2023", 234.0, "Mercedes", SeriesId.F1, 3, 0, 6),
                DriverHistory("2024", 223.0, "Mercedes", SeriesId.F1, 6, 2, 4),
                DriverHistory("2025", 156.0, "Ferrari", SeriesId.F1, 8, 0, 0),
                DriverHistory("2026", 0.0, "Ferrari", SeriesId.F1)
            )
        ),
        Driver(
            id = "russell", name = "George Russell", team = "Mercedes", nationality = "GBR", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/G/GEORUS01_George_Russell/georus01.png", 
            number = "63", teamLogo = "https://autopjesbajrami.com/wp-content/uploads/2025/07/Mercedes-Benz-Logo.png", 
            birthDate = "1998-02-15", series = SeriesId.F1, totalWins = 5, totalPodiums = 24, totalChampionships = 0, age = 27, polePositions = 7,
            history = listOf(
                DriverHistory("2021", 16.0, "Williams", SeriesId.F1, 15, 0, 1),
                DriverHistory("2022", 275.0, "Mercedes", SeriesId.F1, 4, 1, 8),
                DriverHistory("2023", 175.0, "Mercedes", SeriesId.F1, 8, 0, 2),
                DriverHistory("2024", 215.0, "Mercedes", SeriesId.F1, 7, 1, 3),
                DriverHistory("2025", 319.0, "Mercedes", SeriesId.F1, 5, 2, 6),
                DriverHistory("2026", 0.0, "Mercedes", SeriesId.F1)
            )
        ),
        Driver(
            id = "antonelli", name = "Kimi Antonelli", team = "Mercedes", nationality = "ITA", points = 0.0, 
            image = "https://f1mavericks.com/wp-content/uploads/2025/12/andant01.png", 
            number = "12", teamLogo = "https://autopjesbajrami.com/wp-content/uploads/2025/07/Mercedes-Benz-Logo.png", 
            birthDate = "2006-08-25", series = SeriesId.F1, totalWins = 0, totalPodiums = 3, totalChampionships = 0, age = 19, polePositions = 0,
            history = listOf(
                DriverHistory("2025", 150.0, "Mercedes", SeriesId.F1, 9, 0, 3),
                DriverHistory("2026", 0.0, "Mercedes", SeriesId.F1)
            )
        ),
        Driver(
            id = "alonso", name = "Fernando Alonso", team = "Aston Martin", nationality = "ESP", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/F/FERALO01_Fernando_Alonso/feralo01.png", 
            number = "14", teamLogo = "https://royaltechautos.com/abudhabi/wp-content/uploads/2024/10/Aston-Martin-LOGO.png", 
            birthDate = "1981-07-29", series = SeriesId.F1, totalWins = 32, totalPodiums = 106, totalChampionships = 2, age = 44, polePositions = 22,
            history = listOf(
                DriverHistory("2021", 81.0, "Alpine", SeriesId.F1, 10, 0, 1),
                DriverHistory("2022", 81.0, "Alpine", SeriesId.F1, 9, 0, 0),
                DriverHistory("2023", 206.0, "Aston Martin", SeriesId.F1, 4, 0, 8),
                DriverHistory("2024", 62.0, "Aston Martin", SeriesId.F1, 9, 0, 0),
                DriverHistory("2025", 56.0, "Aston Martin", SeriesId.F1, 11, 0, 0),
                DriverHistory("2026", 0.0, "Aston Martin", SeriesId.F1)
            )
        ),
        Driver(
            id = "stroll", name = "Lance Stroll", team = "Aston Martin", nationality = "CAN", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/L/LANSTR01_Lance_Stroll/lanstr01.png", 
            number = "18", teamLogo = "https://royaltechautos.com/abudhabi/wp-content/uploads/2024/10/Aston-Martin-LOGO.png", 
            birthDate = "1998-10-29", series = SeriesId.F1, totalWins = 0, totalPodiums = 3, totalChampionships = 0, age = 27, polePositions = 1,
            history = listOf(
                DriverHistory("2021", 34.0, "Aston Martin", SeriesId.F1, 13, 0, 0),
                DriverHistory("2022", 18.0, "Aston Martin", SeriesId.F1, 15, 0, 0),
                DriverHistory("2023", 74.0, "Aston Martin", SeriesId.F1, 10, 0, 0),
                DriverHistory("2024", 24.0, "Aston Martin", SeriesId.F1, 13, 0, 0),
                DriverHistory("2025", 33.0, "Aston Martin", SeriesId.F1, 15, 0, 0),
                DriverHistory("2026", 0.0, "Aston Martin", SeriesId.F1)
            )
        ),
        Driver(
            id = "gasly", name = "Pierre Gasly", team = "Alpine", nationality = "FRA", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/P/PIEGAS01_Pierre_Gasly/piegas01.png", 
            number = "10", teamLogo = "https://logos-world.net/wp-content/uploads/2021/08/Alpine-Logo-2017-present.png", 
            birthDate = "1996-02-07", series = SeriesId.F1, totalWins = 1, totalPodiums = 5, totalChampionships = 0, age = 30, polePositions = 0,
            history = listOf(
                DriverHistory("2021", 110.0, "AlphaTauri", SeriesId.F1, 9, 0, 1),
                DriverHistory("2022", 23.0, "AlphaTauri", SeriesId.F1, 14, 0, 0),
                DriverHistory("2023", 62.0, "Alpine", SeriesId.F1, 11, 0, 1),
                DriverHistory("2024", 26.0, "Alpine", SeriesId.F1, 13, 0, 0),
                DriverHistory("2025", 22.0, "Alpine", SeriesId.F1, 16, 0, 0),
                DriverHistory("2026", 0.0, "Alpine", SeriesId.F1)
            )
        ),
        Driver(
            id = "colapinto", name = "Franco Colapinto", team = "Alpine", nationality = "ARG", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/F/FRACOL01_Franco_Colapinto/fracol01.png", 
            number = "43", teamLogo = "https://logos-world.net/wp-content/uploads/2021/08/Alpine-Logo-2017-present.png", 
            birthDate = "2003-05-27", series = SeriesId.F1, totalWins = 0, totalPodiums = 0, totalChampionships = 0, age = 23, polePositions = 0,
            history = listOf(
                DriverHistory("2024", 5.0, "Williams", SeriesId.F1, 20, 0, 0),
                DriverHistory("2025", 0.0, "Williams", SeriesId.F1, 22, 0, 0),
                DriverHistory("2026", 0.0, "Alpine", SeriesId.F1)
            )
        ),
        Driver(
            id = "albon", name = "Alex Albon", team = "Williams", nationality = "THA", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/A/ALEALB01_Alexander_Albon/alealb01.png", 
            number = "23", teamLogo = "https://makerworld.bblmw.com/makerworld/model/US9b02041402f8ff/design/2024-11-04_a3dfacd66ce4e.png?x-oss-process=image%2Fresize%2Cw_400%2Fformat%2Cwebp", 
            birthDate = "1996-03-23", series = SeriesId.F1, totalWins = 0, totalPodiums = 2, totalChampionships = 0, age = 29, polePositions = 0,
            history = listOf(
                DriverHistory("2022", 4.0, "Williams", SeriesId.F1, 19, 0, 0),
                DriverHistory("2023", 27.0, "Williams", SeriesId.F1, 13, 0, 0),
                DriverHistory("2024", 17.0, "Williams", SeriesId.F1, 15, 0, 0),
                DriverHistory("2025", 73.0, "Williams", SeriesId.F1, 10, 0, 0),
                DriverHistory("2026", 0.0, "Williams", SeriesId.F1)
            )
        ),
        Driver(
            id = "sainz", name = "Carlos Sainz", team = "Williams", nationality = "ESP", points = 0.0, 
            image = "https://soymotor.com/sites/default/files/2025-03/csainz_2025.png",
            number = "55", teamLogo = "https://makerworld.bblmw.com/makerworld/model/US9b02041402f8ff/design/2024-11-04_a3dfacd66ce4e.png?x-oss-process=image%2Fresize%2Cw_400%2Fformat%2Cwebp", 
            birthDate = "1994-09-01", series = SeriesId.F1, totalWins = 4, totalPodiums = 29, totalChampionships = 0, age = 31, polePositions = 6,
            history = listOf(
                DriverHistory("2021", 164.5, "Ferrari", SeriesId.F1, 5, 0, 4),
                DriverHistory("2022", 246.0, "Ferrari", SeriesId.F1, 5, 1, 9),
                DriverHistory("2023", 200.0, "Ferrari", SeriesId.F1, 7, 1, 3),
                DriverHistory("2024", 290.0, "Ferrari", SeriesId.F1, 5, 2, 8),
                DriverHistory("2025", 64.0, "Williams", SeriesId.F1, 14, 0, 2),
                DriverHistory("2026", 0.0, "Williams", SeriesId.F1)
            )
        ),
        Driver(
            id = "hulkenberg", name = "Nico Hulkenberg", team = "Audi", nationality = "GER", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/N/NICHUL01_Nico_Hulkenberg/nichul01.png", 
            number = "27", teamLogo = "https://www.pngall.com/wp-content/uploads/13/Audi-Logo-PNG-File.png", 
            birthDate = "1987-08-19", series = SeriesId.F1, totalWins = 0, totalPodiums = 1, totalChampionships = 0, age = 38, polePositions = 1,
            history = listOf(
                DriverHistory("2022", 0.0, "Aston Martin", SeriesId.F1, 22, 0, 0),
                DriverHistory("2023", 9.0, "Haas", SeriesId.F1, 16, 0, 0),
                DriverHistory("2024", 31.0, "Haas", SeriesId.F1, 10, 0, 0),
                DriverHistory("2025", 51.0, "Kick Sauber", SeriesId.F1, 13, 0, 1),
                DriverHistory("2026", 0.0, "Audi", SeriesId.F1)
            )
        ),
        Driver(
            id = "bortoleto", name = "Gabriel Bortoleto", team = "Audi", nationality = "BRA", points = 0.0, 
            image = "https://ratings-images-prod.pulse.ea.com/F1-25/portraits/p18.png", 
            number = "32", teamLogo = "https://www.pngall.com/wp-content/uploads/13/Audi-Logo-PNG-File.png", 
            birthDate = "2004-10-14", series = SeriesId.F1, totalWins = 0, totalPodiums = 0, totalChampionships = 0, age = 21, polePositions = 0,
            history = listOf(
                DriverHistory("2025", 19.0, "Kick Sauber", SeriesId.F1, 17, 0, 0),
                DriverHistory("2026", 0.0, "Audi", SeriesId.F1)
            )
        ),
        Driver(
            id = "ocon", name = "Esteban Ocon", team = "Haas", nationality = "FRA", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/E/ESTOCO01_Esteban_Ocon/estoco01.png", 
            number = "31", teamLogo = "https://static.wikia.nocookie.net/formula1point5/images/d/d4/Logo_Haas_F1.png/revision/latest/thumbnail/width/360/height/450?cb=20220731223251", 
            birthDate = "1996-09-17", series = SeriesId.F1, totalWins = 1, totalPodiums = 3, totalChampionships = 0, age = 29, polePositions = 0,
            history = listOf(
                DriverHistory("2021", 74.0, "Alpine", SeriesId.F1, 11, 1, 1),
                DriverHistory("2022", 92.0, "Alpine", SeriesId.F1, 8, 0, 0),
                DriverHistory("2023", 58.0, "Alpine", SeriesId.F1, 12, 0, 1),
                DriverHistory("2024", 23.0, "Alpine", SeriesId.F1, 14, 0, 0),
                DriverHistory("2025", 38.0, "Haas", SeriesId.F1, 15, 0, 0),
                DriverHistory("2026", 0.0, "Haas", SeriesId.F1)
            )
        ),
        Driver(
            id = "bearman", name = "Ollie Bearman", team = "Haas", nationality = "GBR", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/O/OLIBEA01_Oliver_Bearman/olibea01.png", 
            number = "87", teamLogo = "https://static.wikia.nocookie.net/formula1point5/images/d/d4/Logo_Haas_F1.png/revision/latest/thumbnail/width/360/height/450?cb=20220731223251", 
            birthDate = "2005-05-08", series = SeriesId.F1, totalWins = 0, totalPodiums = 0, totalChampionships = 0, age = 20, polePositions = 0,
            history = listOf(
                DriverHistory("2024", 7.0, "Ferrari", SeriesId.F1, 18, 0, 0),
                DriverHistory("2025", 41.0, "Haas", SeriesId.F1, 14, 0, 0),
                DriverHistory("2026", 0.0, "Haas", SeriesId.F1)
            )
        ),
        Driver(
            id = "lawson", name = "Liam Lawson", team = "Racing Bulls", nationality = "NZL", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/L/LIALAW01_Liam_Lawson/lialaw01.png", 
            number = "30", teamLogo = "https://www.formula1points.com/images/constructors/alphatauri.webp",
            birthDate = "2002-02-11", series = SeriesId.F1, totalWins = 0, totalPodiums = 0, totalChampionships = 0, age = 24, polePositions = 0,
            history = listOf(
                DriverHistory("2023", 2.0, "AlphaTauri", SeriesId.F1, 20, 0, 0),
                DriverHistory("2024", 4.0, "RB", SeriesId.F1, 21, 0, 0),
                DriverHistory("2025", 38.0, "RB", SeriesId.F1, 16, 0, 0),
                DriverHistory("2026", 0.0, "Racing Bulls", SeriesId.F1)
            )
        ),
        Driver(
            id = "lindblad", name = "Arvid Lindblad", team = "Racing Bulls", nationality = "GBR", points = 0.0, 
            image = "https://www.formulaonehistory.com/wp-content/uploads/2025/12/Arvid-Lindblad-Racing-Bulls-2026.webp", 
            number = "41", teamLogo = "https://www.formula1points.com/images/constructors/alphatauri.webp",
            birthDate = "2007-08-08", series = SeriesId.F1, totalWins = 0, totalPodiums = 0, totalChampionships = 0, age = 18, polePositions = 0,
            history = listOf(
                DriverHistory("2025", 134.0, "MP Motorsport", SeriesId.F2, 6, 0, 0),
                DriverHistory("2026", 0.0, "Racing Bulls", SeriesId.F1)
            )
        ),
        Driver(
            id = "perez", name = "Sergio Perez", team = "Cadillac", nationality = "MEX", points = 0.0, 
            image = "https://www.formulaonehistory.com/wp-content/uploads/2023/10/Sergio-Perez-Cadillac.webp", 
            number = "11", teamLogo = "https://i.imgur.com/TeQV9Hu.png",
            birthDate = "1990-01-26", series = SeriesId.F1, totalWins = 6, totalPodiums = 39, totalChampionships = 0, age = 36, polePositions = 3,
            history = listOf(
                DriverHistory("2021", 190.0, "Red Bull Racing", SeriesId.F1, 4, 1, 5),
                DriverHistory("2022", 305.0, "Red Bull Racing", SeriesId.F1, 3, 2, 11),
                DriverHistory("2023", 285.0, "Red Bull Racing", SeriesId.F1, 2, 2, 9),
                DriverHistory("2024", 152.0, "Red Bull Racing", SeriesId.F1, 8, 0, 4),
                DriverHistory("2026", 0.0, "Cadillac", SeriesId.F1)
            )
        ),
        Driver(
            id = "bottas", name = "Valtteri Bottas", team = "Cadillac", nationality = "FIN", points = 0.0, 
            image = "https://www.formulaonehistory.com/wp-content/uploads/2023/10/Valtteri-Bottas-Cadillac.webp", 
            number = "77", teamLogo = "https://i.imgur.com/TeQV9Hu.png",
            birthDate = "1989-08-28", series = SeriesId.F1, totalWins = 10, totalPodiums = 67, totalChampionships = 0, age = 37, polePositions = 20,
            history = listOf(
                DriverHistory("2021", 226.0, "Mercedes", SeriesId.F1, 3, 1, 11),
                DriverHistory("2022", 49.0, "Alfa Romeo", SeriesId.F1, 10, 0, 0),
                DriverHistory("2023", 10.0, "Alfa Romeo", SeriesId.F1, 15, 0, 0),
                DriverHistory("2024", 0.0, "Kick Sauber", SeriesId.F1, 22, 0, 0),
                DriverHistory("2025", 0.0, "Retired", SeriesId.F1),
                DriverHistory("2026", 0.0, "Cadillac", SeriesId.F1)
            )
        ),

        // --- F2 2026 Grid ---
        Driver(
            id = "durksen", name = "Joshua Dürksen", team = "Invicta Racing", nationality = "PRY", points = 0.0, 
            image = "https://i.imgur.com/qAlz4Gq.png",
            number = "20", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 107.0, "AIX Racing", SeriesId.F2, 9),
                DriverHistory("2026", 0.0, "Invicta Racing", SeriesId.F2)
            )
        ),
        Driver(
            id = "camara", name = "Rafael Câmara", team = "Invicta Racing", nationality = "BRA", points = 0.0, 
            image = "https://imagizer.imageshack.com/v2/544x544q70/924/qO4Ldb.png",
            number = "1", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 166.0, "Trident", SeriesId.F3, 1),
                DriverHistory("2026", 0.0, "Invicta Racing", SeriesId.F2))
        ),
        Driver(
            id = "herta", name = "Colton Herta", team = "Hitech", nationality = "USA", points = 0.0, 
            image = "https://i.imgur.com/SX2Bild.png",
            number = "4", series = SeriesId.F2,
            history = listOf(DriverHistory("2026", 0.0, "Hitech", SeriesId.F2))
        ),
        Driver(
            id = "miyata", name = "Ritomo Miyata", team = "Hitech", nationality = "JPN", points = 0.0, 
            image = "https://i.imgur.com/MMWiJbh.png",
            number = "15", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 30.0, "ART Grand Prix", SeriesId.F2, 17),
                DriverHistory("2026", 0.0, "Hitech", SeriesId.F2)
            )
        ),
        Driver(
            id = "tsolov", name = "Nikola Tsolov", team = "Campos Racing", nationality = "BGR", points = 0.0, 
            image = "https://i.imgur.com/3Ax9dXh.png",
            number = "5", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 124.0, "Campos Racing", SeriesId.F3, 2),
                DriverHistory("2025", 12.0, "Campos Racing", SeriesId.F2, 18),
                DriverHistory("2026", 0.0, "Campos Racing", SeriesId.F2)
            )
        ),
        Driver(
            id = "leon", name = "Noel León", team = "Campos Racing", nationality = "MEX", points = 0.0, 
            image = "https://i.imgur.com/jFJ9PXr.png",
            number = "6", series = SeriesId.F2,
            history = listOf(DriverHistory("2026", 0.0, "Campos Racing", SeriesId.F2))
        ),
        Driver(
            id = "beganovic", name = "Dino Beganovic", team = "DAMS Lucas Oil", nationality = "SWE", points = 0.0,
            image = "https://i.imgur.com/wdscaBR.png",
            number = "7", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 116.0, "Hitech", SeriesId.F2, 7),
                DriverHistory("2026", 0.0, "DAMS Lucas Oil", SeriesId.F2)
            )
        ),
        Driver(
            id = "bilinski", name = "Roman Bilinski", team = "DAMS Lucas Oil", nationality = "POL", points = 0.0, 
            image = "https://i.imgur.com/lP1VCKo.png",
            number = "8", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 65.0, "Rodin Motorsport", SeriesId.F3, 11),
                DriverHistory("2026", 0.0, "DAMS Lucas Oil", SeriesId.F2))
        ),
        Driver(
            id = "goethe", name = "Oliver Goethe", team = "MP Motorsport", nationality = "GER", points = 0.0, 
            image = "https://i.imgur.com/sSzvp4b.png",
            number = "9", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 37.0, "MP Motorsport", SeriesId.F2, 15),
                DriverHistory("2026", 0.0, "MP Motorsport", SeriesId.F2)
            )
        ),
        Driver(
            id = "mini", name = "Gabriele Minì", team = "MP Motorsport", nationality = "ITA", points = 0.0, 
            image = "https://i.imgur.com/69xwhM7.png",
            number = "10", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 72.0, "Prema Racing", SeriesId.F2, 13),
                DriverHistory("2026", 0.0, "MP Motorsport", SeriesId.F2)
            )
        ),
        Driver(
            id = "stenshorne", name = "Martinius Stenshorne", team = "Rodin Motorsport", nationality = "NOR", points = 0.0, 
            image = "https://i.imgur.com/cGX3weN.png",
            number = "14", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 89.0, "Hitech", SeriesId.F3, 5),
                DriverHistory("2025", 2.0, "Rodin Motorsport", SeriesId.F2, 20),
                DriverHistory("2026", 0.0, "Rodin Motorsport", SeriesId.F2)
            )
        ),
        Driver(
            id = "dunne", name = "Alex Dunne", team = "Rodin Motorsport", nationality = "GBR", points = 0.0, 
            image = "https://i.imgur.com/CllGc9j.png",
            number = "15", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 160.0, "Rodin Motorsport", SeriesId.F2, 5),
                DriverHistory("2026", 0.0, "Rodin Motorsport", SeriesId.F2)
            )
        ),
        Driver(
            id = "boya", name = "Mari Boya", team = "Prema Racing", nationality = "ESP", points = 0.0, 
            image = "https://i.imgur.com/TBBu7Ol.png", teamLogo = "https://i.imgur.com/pPUVnbM.png",
            number = "12", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 116.0, "Campos Racing", SeriesId.F3, 3),
                DriverHistory("2026", 0.0, "Prema Racing", SeriesId.F2))
        ),
        Driver(
            id = "montoya", name = "Sebastián Montoya", team = "Prema Racing", nationality = "USA", points = 0.0, 
            image = "https://i.imgur.com/4rFYr81.png", teamLogo = "https://i.imgur.com/pPUVnbM.png",
            number = "11", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 91.0, "Prema Racing", SeriesId.F2, 12),
                DriverHistory("2026", 0.0, "Prema Racing", SeriesId.F2)
            )
        ),
        Driver(
            id = "inthraphuvasak", name = "Tasanapol Inthraphuvasak", team = "ART Grand Prix", nationality = "THA", points = 0.0, 
            image = "https://i.imgur.com/9QcIpnm.png",
            number = "17", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 74.0, "Campos Racing", SeriesId.F3, 7),
                DriverHistory("2026", 0.0, "ART Grand Prix", SeriesId.F2))
        ),
        Driver(
            id = "maini", name = "Kush Maini", team = "ART Grand Prix", nationality = "IND", points = 0.0, 
            image = "https://i.imgur.com/2m7CWjE.png",
            number = "16", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 32.0, "DAMS Lucas Oil", SeriesId.F2, 16),
                DriverHistory("2026", 0.0, "ART Grand Prix", SeriesId.F2)
            )
        ),
        Driver(
            id = "shields", name = "Cian Shields", team = "AIX Racing", nationality = "GBR", points = 0.0, 
            image = "https://i.imgur.com/pHkTFoS.png",
            number = "21", series = SeriesId.F2,
            history = listOf(DriverHistory("2026", 0.0, "AIX Racing", SeriesId.F2))
        ),
        Driver(
            id = "fittipaldi", name = "Emerson Fittipaldi Jr", team = "AIX Racing", nationality = "BRA", points = 0.0, 
            image = "https://i.imgur.com/yhe93qL.png",
            number = "20", series = SeriesId.F2,
            history = listOf(DriverHistory("2026", 0.0, "AIX Racing", SeriesId.F2))
        ),
        Driver(
            id = "varrone", name = "Nicolás Varrone", team = "Van Amersfoort Racing", nationality = "ARG", points = 0.0, 
            image = "https://i.imgur.com/V25t0nI.png",
            number = "22", series = SeriesId.F2,
            history = listOf(DriverHistory("2026", 0.0, "Van Amersfoort Racing", SeriesId.F2))
        ),
        Driver(
            id = "villagomez", name = "Rafa Villagomez", team = "Van Amersfoort Racing", nationality = "MEX", points = 0.0,
            image = "https://i.imgur.com/y1usgzh.png",
            number = "23", series = SeriesId.F2,
            history = listOf(DriverHistory("2026", 0.0, "Van Amersfoort Racing", SeriesId.F2))
        ),
        Driver(
            id = "vanhoepen", name = "Laurens van Hoeppen", team = "Trident", nationality = "NED", points = 0.0, 
            image = "https://i.imgur.com/lMlXgDi.png", teamLogo = "https://upload.wikimedia.org/wikipedia/en/3/3f/Trident_Motorsport_logo.png",
            number = "24", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 0.0, "ART Grand Prix", SeriesId.F3, 12),
                DriverHistory("2025", 0.0, "Trident", SeriesId.F2, 24),
                DriverHistory("2026", 0.0, "Trident", SeriesId.F2)
            )
        ),
        Driver(
            id = "bennett", name = "John Bennett", team = "Trident", nationality = "GBR", points = 0.0, 
            image = "https://i.imgur.com/I7T1QTc.png",
            number = "25", series = SeriesId.F2,
            history = listOf(DriverHistory("2026", 0.0, "Trident", SeriesId.F2))
        ),

        // --- F3 2026 Grid ---
        Driver(
            id = "nael", name = "Théophile Naël", team = "Campos Racing", nationality = "FRA", points = 0.0, 
            image = "https://i.imgur.com/u8BDvyX.png", number = "1", series = SeriesId.F3,
            history = listOf(
                DriverHistory("2025", 72.0, "Van Amersfoort Racing", SeriesId.F3, 8),
                DriverHistory("2026", 0.0, "Campos Racing", SeriesId.F3))
        ),
        Driver(
            id = "ugochukwu", name = "Ugo Ugochukwu", team = "Campos Racing", nationality = "USA", points = 0.0, 
            image = "https://i.imgur.com/MlfkjaK.png", number = "2", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Campos Racing", SeriesId.F3))
        ),
        Driver(
            id = "rivera", name = "Ernesto Rivera", team = "Campos Racing", nationality = "MEX", points = 0.0, 
            image = "https://i.imgur.com/CQGPYHA.png", number = "3", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Campos Racing", SeriesId.F3))
        ),
        Driver(
            id = "stromsted", name = "Noah Strømsted", team = "Trident", nationality = "DEN", points = 0.0,
            image = "https://picsum.photos/200/200?seed=strom", number = "4", series = SeriesId.F3,
            history = listOf(
                DriverHistory("2025", 84.0, "Trident", SeriesId.F3, 6),
                DriverHistory("2026", 0.0, "Trident", SeriesId.F3))
        ),
        Driver(
            id = "slater", name = "Freddie Slater", team = "Trident", nationality = "GBR", points = 0.0,
            image = "https://i.imgur.com/z7CpOiI.png", number = "5", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Trident", SeriesId.F3))
        ),
        Driver(
            id = "depalo", name = "Matteo De Palo", team = "Trident", nationality = "ITA", points = 0.0,
            image = "https://i.imgur.com/Z3PXjpq.png", number = "6", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Trident", SeriesId.F3))
        ),
        Driver(
            id = "colnaghi", name = "Mattia Colnaghi", team = "MP Motorsport", nationality = "ITA", points = 0.0,
            image = "https://i.imgur.com/3eEy2gk.png", number = "7", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "MP Motorsport", SeriesId.F3))
        ),
        Driver(
            id = "taponen", name = "Tuukka Taponen", team = "MP Motorsport", nationality = "FIN", points = 0.0,
            image = "https://i.imgur.com/Zoyh5hW.png", number = "8", series = SeriesId.F3,
            history = listOf(
                DriverHistory("2025", 67.0, "ART Grand Prix", SeriesId.F3, 9),
                DriverHistory("2026", 0.0, "MP Motorsport", SeriesId.F3))
        ),
        Driver(
            id = "giusti", name = "Alessandro Giusti", team = "MP Motorsport", nationality = "ITA", points = 0.0,
            image = "https://i.imgur.com/3aLtrNP.png", number = "9", series = SeriesId.F3,
            history = listOf(
                DriverHistory("2025", 67.0, "MP Motorsport", SeriesId.F3, 10),
                DriverHistory("2026", 0.0, "MP Motorsport", SeriesId.F3))
        ),
        Driver(
            id = "kato", name = "Taito Kato", team = "ART Grand Prix", nationality = "JPN", points = 0.0,
            image = "https://i.imgur.com/pWGbSP8.png", number = "10", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "ART Grand Prix", SeriesId.F3))
        ),
        Driver(
            id = "gladysz", name = "Maciej Gładysz", team = "ART Grand Prix", nationality = "POL", points = 0.0,
            image = "https://i.imgur.com/XiUUCqz.png", number = "11", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "ART Grand Prix", SeriesId.F3))
        ),
        Driver(
            id = "kanato", name = "Kanato Le", team = "ART Grand Prix", nationality = "JPN", points = 0.0,
            image = "https://i.imgur.com/eHfwIfZ.png", number = "12", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "ART Grand Prix", SeriesId.F3))
        ),
        Driver(
            id = "yamakoshi", name = "Hiyu Yamakoshi", team = "Van Amersfoort Racing", nationality = "JPN", points = 0.0,
            image = "https://i.imgur.com/Wn4nHqd.png", number = "14", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Van Amersfoort Racing", SeriesId.F3))
        ),
        Driver(
            id = "garfias", name = "Jose Garfias", team = "Prema Racing", nationality = "MEX", points = 0.0, teamLogo = "https://i.imgur.com/pPUVnbM.png",
            image = "https://i.imgur.com/Tt5psk6.png", number = "22", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Prema Racing", SeriesId.F3))
        ),
        Driver(
            id = "delpino", name = "Bruno del Pino", team = "Van Amersfoort Racing", nationality = "ESP", points = 0.0,
            image = "https://i.imgur.com/rB4q7mW.png", number = "16", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Van Amersfoort Racing", SeriesId.F3))
        ),
        Driver(
            id = "clerot", name = "Pedro Clerot", team = "Rodin Motorsport", nationality = "BRA", points = 0.0,
            image = "https://i.imgur.com/izA5pK6.png", number = "17", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Rodin Motorsport", SeriesId.F3))
        ),
        Driver(
            id = "badoer", name = "Brando Badoer", team = "Rodin Motorsport", nationality = "ITA", points = 0.0,
            image = "https://i.imgur.com/kPe4qVV.png", number = "18", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Rodin Motorsport", SeriesId.F3))
        ),
        Driver(
            id = "christianho", name = "Christian Ho", team = "Rodin Motorsport", nationality = "SGP", points = 0.0,
            image = "https://i.imgur.com/oYSOVH5.png", number = "19", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Rodin Motorsport", SeriesId.F3))
        ),
        Driver(
            id = "sharp", name = "Louis Sharp", team = "Prema Racing", nationality = "GBR", points = 0.0, teamLogo = "https://i.imgur.com/pPUVnbM.png",
            image = "https://i.imgur.com/JRsUhJO.png", number = "20", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Prema Racing", SeriesId.F3))
        ),
        Driver(
            id = "wharton", name = "James Wharton", team = "Prema Racing", nationality = "AUS", points = 0.0 ,teamLogo = "https://i.imgur.com/pPUVnbM.png",
            image = "https://i.imgur.com/h3TLha6.png", number = "21", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Prema Racing", SeriesId.F3))
        ),
        Driver(
            id = "deligny", name = "Enzo Deligny", team = "Van Amersfoort Racing", nationality = "FRA", points = 0.0,
            image = "https://i.imgur.com/YGjijkq.png", number = "15", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Van Amersfoort Racing", SeriesId.F3))
        ),
        Driver(
            id = "shin", name = "Michael Shin", team = "Hitech", nationality = "KOR", points = 0.0,
            image = "https://picsum.photos/200/200?seed=shin", number = "23", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Hitech", SeriesId.F3))
        ),
        Driver(
            id = "mclaughlin", name = "Fionn McLaughlin", team = "Hitech", nationality = "IRL", points = 0.0,
            image = "https://i.imgur.com/SsSUZuj.png", number = "24", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Hitech", SeriesId.F3))
        ),
        Driver(
            id = "nakamura", name = "Jin Nakamura", team = "Hitech", nationality = "JPN", points = 0.0,
            image = "https://picsum.photos/200/200?seed=jin", number = "25", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "Hitech", SeriesId.F3))
        ),
        Driver(
            id = "benavides", name = "Brad Benavides", team = "AIX Racing", nationality = "USA", points = 0.0,
            image = "https://i.imgur.com/5krwr1U.png", number = "26", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "AIX Racing", SeriesId.F3))
        ),
        Driver(
            id = "ydavid", name = "Yevan David", team = "AIX Racing", nationality = "LKA", points = 0.0,
            image = "https://picsum.photos/200/200?seed=yevan", number = "27", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "AIX Racing", SeriesId.F3))
        ),
        Driver(
            id = "fbarrichello", name = "Fernando Barrichello", team = "AIX Racing", nationality = "BRA", points = 0.0,
            image = "https://picsum.photos/200/200?seed=fernando", number = "28", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "AIX Racing", SeriesId.F3))
        ),
        Driver(
            id = "lacorte", name = "Nicola Lacorte", team = "DAMS Lucas Oil", nationality = "ITA", points = 0.0,
            image = "https://picsum.photos/200/200?seed=nicola", number = "29", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "DAMS Lucas Oil", SeriesId.F3))
        ),
        Driver(
            id = "bhirombhakdi", name = "Nandhavud Bhirombhakdi", team = "DAMS Lucas Oil", nationality = "THA", points = 0.0,
            image = "https://picsum.photos/200/200?seed=nand", number = "30", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "DAMS Lucas Oil", SeriesId.F3))
        ),
        Driver(
            id = "xie", name = "Gerrard Xie", team = "DAMS Lucas Oil", nationality = "CHN", points = 0.0,
            image = "https://picsum.photos/200/200?seed=xie", number = "31", series = SeriesId.F3,
            history = listOf(DriverHistory("2026", 0.0, "DAMS Lucas Oil", SeriesId.F3))
        ),

        // --- F1 Reserve Drivers --
        Driver(
            id = "aron", name = "Paul Aron", team = "Alpine", nationality = "EST", points = 0.0,
            image = "https://e-formula.news/files/e-formel/uploads/drivers/Formel%20E/Saison%2010%20(2023-24)/Paul-Aron-Envision-Formula-E-Portrait.png", series = SeriesId.F1,
            history = listOf(
                DriverHistory("2026", 0.0, "Alpine", SeriesId.F1, isReserve = true),
                DriverHistory("2023", 170.0, "Hitech", SeriesId.F2)
            )

        ),
        Driver(
            id = "vesti", name = "Frederik Vesti", team = "Mercedes", nationality = "DEN", points = 0.0,
            image = "https://images.ctfassets.net/1fvlg6xqnm65/2jYzpzdDyExlDmtLi3WFRk/d5badceadb21ecda5da49e40c3c36708/Fred_Vesti.png",
            number = "", series = SeriesId.F1,
            history = listOf(
                DriverHistory("2023", 179.0, "Prema Racing", SeriesId.F2),
                DriverHistory("2026", 0.0, "Mercedes", SeriesId.F1, isReserve = true),

            )
        ),

        // --- Former F2 Drivers ---
        Driver(
            id = "fornaroli", name = "Leonardo Fornaroli", team = "McLaren", nationality = "ITA", points = 0.0,
            image = "https://i.imgur.com/MJzYeAy.png",
            number = "1", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 211.0, "Invicta Racing", SeriesId.F2, 1),
                DriverHistory("2026", 0.0, "McLaren", SeriesId.F1, isReserve = true),
            )
        ),
        Driver(
            id = "crawford", name = "Jak Crawford", team = "DAMS Lucas Oil", nationality = "USA", points = 0.0,
            image = "https://i.imgur.com/QIGMvhK.png",
            number = "1", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 175.0, "DAMS Lucas Oil", SeriesId.F2,2),
                DriverHistory("2026", 0.0, "Aston Martin", SeriesId.F1, isReserve = true),
                )
        ),

        Driver(
            id = "verschoor", name = "Richard Verschoor", team = "MP Motorsport", nationality = "NED", points = 0.0,
            image = "https://i.imgur.com/oHEL4ns.png",
            number = "4", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 170.0, "MP Motorsport", SeriesId.F2, 15,3),
                DriverHistory("2026", 0.0, "McLaren", SeriesId.F1, isReserve = true),
                )
        ),
        Driver(
            id = "browning", name = "Luke Browning", team = "Hitech", nationality = "GBR", points = 0.0,
            image = "https://i.imgur.com/Mz5xeNZ.png",
            number = "15", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 162.0, "Hitech", SeriesId.F2, 4),
            )
        ),
        Driver(
            id = "marti", name = "Pepe Marti", team = "Campos Racing", nationality = "ESP", points = 0.0,
            image = "https://www.formula2.com/sites/f2/files/styles/image_filter_small/public/2024/nikola-tsolov.png",
            number = "5", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 112.0, "Campos Racing", SeriesId.F2, 8),
            )
        ),
        Driver(
            id = "stanek", name = "Roman Stanek", team = "Invicta Racing", nationality = "CZE", points = 0.0,
            image = "https://picsum.photos/200/200?seed=leon",
            number = "6", series = SeriesId.F2,
            history = listOf(DriverHistory("2025", 105.0, "Invicta Racing", SeriesId.F2,10))
        ),
        Driver(
            id = "maini", name = "Kush Maini", team = "DAMS Lucas Oil", nationality = "IND", points = 0.0,
            image = "https://www.formula2.com/sites/f2/files/styles/image_filter_small/public/2024/ritomo-miyata.png",
            number = "15", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 32.0, "DAMS Lucas Oil", SeriesId.F2, 16),
            )
        ),
        Driver(
            id = "cordeel", name = "Amaury Cordeel", team = "Rodin Motorsport", nationality = "BEL", points = 0.0,
            image = "https://www.formula2.com/sites/f2/files/styles/image_filter_small/public/2024/nikola-tsolov.png",
            number = "5", series = SeriesId.F2,
            history = listOf(
                DriverHistory("2025", 3.0, "Rodin Motorsport", SeriesId.F2, 19),
            )
        ),
        Driver(
            id = "megetounif", name = "Sami Megetounif", team = "Trident", nationality = "FRA", points = 0.0,
            image = "https://picsum.photos/200/200?seed=leon",
            number = "6", series = SeriesId.F2,
            history = listOf(DriverHistory("2025", 1.0, "Trident", SeriesId.F2,21))
        ),
        Driver(
            id = "esterson", name = "Max Esterson", team = "Trident", nationality = "USA", points = 0.0,
            image = "https://picsum.photos/200/200?seed=esterson",
            number = "7", series = SeriesId.F2,
            history = listOf(DriverHistory("2025", 0.0, "Trident", SeriesId.F2,22))
        ),
        // --- Former F3 Drivers ---
        Driver(
            id = "tramnitz", name = "Tim Tramnitz", team = "MP Motorsport", nationality = "GER", points = 0.0,
            image = "https://picsum.photos/200/200?seed=esterson",
            number = "7", series = SeriesId.F2,
            history = listOf(DriverHistory("2025", 94.0, "MP Motorsport", SeriesId.F3, 4))
        ),
        Driver(
            id = "cwurz", name = "Charlie Wurz", team = "Trident", nationality = "GER", points = 0.0,
            image = "https://picsum.photos/200/200?seed=esterson",
            number = "7", series = SeriesId.F2,
            history = listOf(DriverHistory("2025", 53.0, "Trident", SeriesId.F3, 13))
        ),
        Driver(
            id = "voisin", name = "Callum Voisin", team = "Rodin Motorsport", nationality = "GBR", points = 0.0,
            image = "https://picsum.photos/200/200?seed=voisin",
            number = "7", series = SeriesId.F2,
            history = listOf(DriverHistory("2025", 52.0, "Rodin Motorsport", SeriesId.F3, 14))
        ),





        // --- Retired F1 Drivers (2021-2025) ---
        Driver(
            id = "tsunoda", name = "Yuki Tsunoda", team = "Retired", nationality = "JPN", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/Y/YUKTSU01_Yuki_Tsunoda/yuktsu01.png", 
            number = "22", birthDate = "2000-05-11", series = SeriesId.F1, age = 25,
            history = listOf(
                DriverHistory("2021", 32.0, "AlphaTauri", SeriesId.F1, 14, 0, 0),
                DriverHistory("2022", 12.0, "AlphaTauri", SeriesId.F1, 17, 0, 0),
                DriverHistory("2023", 17.0, "AlphaTauri", SeriesId.F1, 14, 0, 0),
                DriverHistory("2024", 28.0, "RB", SeriesId.F1, 12, 0, 0),
                DriverHistory("2025", 33.0, "RB", SeriesId.F1, 18, 0, 0)
            )
        ),
        Driver(
            id = "ricciardo", name = "Daniel Ricciardo", team = "Retired", nationality = "AUS", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/D/DANRIC01_Daniel_Ricciardo/danric01.png", 
            number = "3", birthDate = "1989-07-01", series = SeriesId.F1, totalWins = 8, totalPodiums = 32, age = 36, polePositions = 3,
            history = listOf(
                DriverHistory("2021", 115.0, "McLaren", SeriesId.F1, 8, 1, 1),
                DriverHistory("2022", 37.0, "McLaren", SeriesId.F1, 11, 0, 0),
                DriverHistory("2023", 6.0, "AlphaTauri", SeriesId.F1, 17, 0, 0),
                DriverHistory("2024", 12.0, "RB", SeriesId.F1, 14, 0, 0)
            )
        ),
        Driver(
            id = "magnussen", name = "Kevin Magnussen", team = "Retired", nationality = "DEN", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/K/KEVMAG01_Kevin_Magnussen/kevmag01.png", 
            number = "20", birthDate = "1992-10-05", series = SeriesId.F1, totalPodiums = 1, age = 33, polePositions = 1,
            history = listOf(
                DriverHistory("2022", 25.0, "Haas", SeriesId.F1, 13, 0, 0),
                DriverHistory("2023", 3.0, "Haas", SeriesId.F1, 19, 0, 0),
                DriverHistory("2024", 6.0, "Haas", SeriesId.F1, 15, 0, 0)
            )
        ),
        Driver(
            id = "zhou", name = "Zhou Guanyu", team = "Retired", nationality = "CHN", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/G/GUAZHO01_Guanyu_Zhou/guazho01.png", 
            number = "24", birthDate = "1999-05-30", series = SeriesId.F1, age = 26,
            history = listOf(
                DriverHistory("2022", 6.0, "Alfa Romeo", SeriesId.F1, 18, 0, 0),
                DriverHistory("2023", 6.0, "Alfa Romeo", SeriesId.F1, 18, 0, 0),
                DriverHistory("2024", 0.0, "Kick Sauber", SeriesId.F1, 21, 0, 0)
            )
        ),
        Driver(
            id = "sargeant", name = "Logan Sargeant", team = "Retired", nationality = "USA", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/L/LOGSAR01_Logan_Sargeant/logsar01.png", 
            number = "2", birthDate = "2000-12-31", series = SeriesId.F1, age = 25,
            history = listOf(
                DriverHistory("2023", 1.0, "Williams", SeriesId.F1, 21, 0, 0),
                DriverHistory("2024", 0.0, "Williams", SeriesId.F1, 22, 0, 0)
            )
        ),
        Driver(
            id = "doohan", name = "Jack Doohan", team = "Retired", nationality = "AUS", points = 0.0, 
            image = "https://picsum.photos/100/100?random=11", birthDate = "2003-01-20", series = SeriesId.F1, age = 22,
            history = listOf(
                DriverHistory("2025", 0.0, "Alpine", SeriesId.F1, 22, 0, 0)
            )
        ),
        Driver(
            id = "vettel", name = "Sebastian Vettel", team = "Retired", nationality = "GER", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/S/SEBVET01_Sebastian_Vettel/sebvet01.png", 
            number = "5", birthDate = "1987-07-03", series = SeriesId.F1, totalWins = 53, totalPodiums = 122, totalChampionships = 4, age = 38, polePositions = 57,
            history = listOf(
                DriverHistory("2021", 43.0, "Aston Martin", SeriesId.F1, 12, 0, 1),
                DriverHistory("2022", 37.0, "Aston Martin", SeriesId.F1, 12, 0, 0)
            )
        ),
        Driver(
            id = "latifi", name = "Nicholas Latifi", team = "Retired", nationality = "CAN", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/N/NICLAT01_Nicholas_Latifi/niclat01.png", 
            number = "6", birthDate = "1995-06-29", series = SeriesId.F1, age = 30,
            history = listOf(
                DriverHistory("2021", 7.0, "Williams", SeriesId.F1, 17, 0, 0),
                DriverHistory("2022", 2.0, "Williams", SeriesId.F1, 20, 0, 0)
            )
        ),
        Driver(
            id = "schumacher", name = "Mick Schumacher", team = "Retired", nationality = "GER", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/M/MICSCH02_Mick_Schumacher/micsch02.png", 
            number = "47", birthDate = "1999-03-22", series = SeriesId.F1, age = 26,
            history = listOf(
                DriverHistory("2021", 0.0, "Haas", SeriesId.F1, 19, 0, 0),
                DriverHistory("2022", 12.0, "Haas", SeriesId.F1, 16, 0, 0)
            )
        ),
        Driver(
            id = "mazepin", name = "Nikita Mazepin", team = "Retired", nationality = "RUS", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/N/NIKMAZ01_Nikita_Mazepin/nikmaz01.png", 
            number = "9", birthDate = "1999-03-02", series = SeriesId.F1, age = 26,
            history = listOf(
                DriverHistory("2021", 0.0, "Haas", SeriesId.F1, 21, 0, 0)
            )
        ),
        Driver(
            id = "giovinazzi", name = "Antonio Giovinazzi", team = "Retired", nationality = "ITA", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/A/ANTGIO01_Antonio_Giovinazzi/antgio01.png", 
            number = "99", birthDate = "1993-12-14", series = SeriesId.F1, age = 32,
            history = listOf(
                DriverHistory("2021", 3.0, "Alfa Romeo", SeriesId.F1, 18, 0, 0)
            )
        ),
        Driver(
            id = "raikkonen", name = "Kimi Raikkonen", team = "Retired", nationality = "FIN", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/K/KIMRAI01_Kimi_Räikkönen/kimrai01.png", 
            number = "7", birthDate = "1979-10-17", series = SeriesId.F1, totalWins = 21, totalPodiums = 103, totalChampionships = 1, age = 46, polePositions = 18,
            history = listOf(
                DriverHistory("2021", 10.0, "Alfa Romeo", SeriesId.F1, 16, 0, 0)
            )
        ),
        Driver(
            id = "devries", name = "Nyck de Vries", team = "Retired", nationality = "NED", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/N/NYCDEV01_Nyck_de%20Vries/nycdev01.png", 
            number = "21", birthDate = "1995-02-06", series = SeriesId.F1, age = 30,
            history = listOf(
                DriverHistory("2022", 2.0, "Williams", SeriesId.F1, 21, 0, 0),
                DriverHistory("2023", 0.0, "AlphaTauri", SeriesId.F1, 22, 0, 0)
            )
        ),
        Driver(
            id = "kubica", name = "Robert Kubica", team = "Retired", nationality = "POL", points = 0.0, 
            image = "https://media.formula1.com/d_driver_fallback_image.png/content/dam/fom-website/drivers/R/ROBKUB01_Robert_Kubica/robkub01.png", 
            number = "88", birthDate = "1984-12-07", series = SeriesId.F1, totalWins = 1, totalPodiums = 12, age = 41, polePositions = 1,
            history = listOf(
                DriverHistory("2021", 0.0, "Alfa Romeo", SeriesId.F1, 20, 0, 0)
            )
        )
    )
    val PAST_RACES = listOf(

        HistoricalRace(
            id = "aus-2026",
            year = 2026,
            raceName = "Australian Grand Prix 2026",
            series = SeriesId.F1,
            results = listOf(
                RaceResult("russell", 1,points = 25.0),
                RaceResult("antonelli", 2,points = 18.0),
                RaceResult("leclerc", 3,points = 15.0),
                RaceResult("hamilton", 4,points = 12.0),
                RaceResult("norris", 5,points = 10.0),
                RaceResult("verstappen", 6,points = 8.0),
                RaceResult("bearman", 7,points = 6.0),
                RaceResult("lindblad", 8,points = 4.0),
                RaceResult("bortoleto", 9,points = 2.0),
                RaceResult("gasly", 10,points = 1.0),
                RaceResult("ocon", 11,points = 0.0),
                RaceResult("albon", 12,points = 0.0),
                RaceResult("lawson", 13,points = 0.0),
                RaceResult("colapinto", 14,points = 0.0),
                RaceResult("sainz", 15, points = 0.0),
                RaceResult("perez", 16, points = 0.0),
                RaceResult("stroll", 17, points = 0.0,isDnf = true),
                RaceResult("alonso", 18, points = 0.0,isDnf = true),
                RaceResult("bottas", 19, points = 0.0,isDnf = true),
                RaceResult("hadjar", 20, points = 0.0,isDnf = true),
                RaceResult("piastri", 21, points = 0.0,isDnf = true),
                RaceResult("hulkenberg", 22, points = 0.0,isDnf = true)
            )
        ),
        HistoricalRace(
        id = "aus-2025",
        year = 2025,
        raceName = "Australian Grand Prix 2025",
        series = SeriesId.F1,
        results = listOf(
            RaceResult("norris", 1,points = 25.0),
            RaceResult("verstappen", 2,points = 18.0),
            RaceResult("russell", 3,points = 15.0),
            RaceResult("antonelli", 4,points = 12.0),
            RaceResult("albon", 5,points = 10.0),
            RaceResult("stroll", 6,points = 8.0),
            RaceResult("hulkenberg", 7,points = 6.0),
            RaceResult("leclerc", 8,points = 4.0),
            RaceResult("piastri", 9,points = 2.0),
            RaceResult("hamilton", 10,points = 1.0),
            RaceResult("gasly", 11,points = 0.0),
            RaceResult("tsunoda", 12,points = 0.0),
            RaceResult("ocon", 13,points = 0.0),
            RaceResult("bearman", 14,points = 0.0),
            RaceResult("bortoleto", 15, points = 0.0),
            RaceResult("lawson", 16, points = 0.0,isDnf = true),
            RaceResult("alonso", 17, points = 0.0,isDnf = true),
            RaceResult("sainz", 18, points = 0.0,isDnf = true),
            RaceResult("doohan", 19, points = 0.0,isDnf = true),
            RaceResult("hadjar", 20, points = 0.0,isDnf = true)
        )
    ),
        HistoricalRace(
            id = "aus-2025f2SR",
            year = 2025,
            raceName = "Australian Grand Prix F2 Sprint Race 2025",
            series = SeriesId.F2,
            results = listOf(
                RaceResult("durksen", 1,points = 10.0),
                RaceResult("fornaroli", 2,points = 8.0),
                RaceResult("browning", 3,points = 6.0),
                RaceResult("verschoor", 4,points = 5.0),
                RaceResult("stanek", 5,points = 4.0),
                RaceResult("montoya", 6,points = 3.0),
                RaceResult("mini", 7,points = 2.0),
                RaceResult("marti", 8,points = 1.0),
                RaceResult("dunne", 9,points = 0.0),
                RaceResult("lindblad", 10,points = 0.0),
                RaceResult("goethe", 11,points = 0.0),
                RaceResult("miyata", 12,points = 0.0),
                RaceResult("villagomez", 13,points = 0.0),
                RaceResult("beganovic", 14,points = 0.0),
                RaceResult("cordeel", 15, points = 0.0),
                RaceResult("maini", 16, points = 0.0,),
                RaceResult("shields", 17, points = 0.0),
                RaceResult("bennett", 18, points = 0.0),
                RaceResult("martins", 19, points = 0.0,isDnf = true),
                RaceResult("megetounif", 20, points = 0.0,isDnf = true),
                RaceResult("crawford", 21, points = 0.0,isDnf = true),
                RaceResult("esterson", 22, points = 0.0,isDnf = true),
            )
        ),
        HistoricalRace(
            id = "chn-2025",
            year = 2025,
            raceName = "Chinese Grand Prix 2025",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "piastri", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "norris", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "russell", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "albon", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "doohan", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "tsunoda", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 17, points = 0.0, isDnf = true),
                RaceResult(driverId = "leclerc", position = 18, points = 0.0, isDnf = true),
                RaceResult(driverId = "hamilton", position = 19, points = 0.0, isDnf = true),
                RaceResult(driverId = "gasly", position = 20, points = 0.0, isDnf = true)
            )
        ),
        HistoricalRace(
            id = "jpn-2025",
            year = 2025,
            raceName = "Japanese Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "norris", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "russell", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "albon", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "tsunoda", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "doohan", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 20, points = 0.0, isDnf = false)
            )
        ),
        HistoricalRace(
            id = "mia-2025",
            year = 2025,
            raceName =  "Miami Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "norris", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 19, points = 0.0, isDnf = false), // Mapped from 'bottas' (Cadillac)
                RaceResult(driverId = "bortoleto", position = 20, points = 0.0, isDnf = false)
            )
        ),
        HistoricalRace(
            id = "emi-2025",
            year = 2025,
            raceName = "Emilia Romagna Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "norris", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "russell", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "perez", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "mon-2025",
            year = 2025,
            raceName = "Monaco Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "leclerc", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "norris", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "russell", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "perez", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "esp-2025",
            year = 2025,
            raceName =  "Spanish Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "norris", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "perez", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "russell", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "can-2025",
            year = 2025,
            raceName =  "Canadian Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "norris", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "russell", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "aut-2025",
            year = 2025,
            raceName = "Austrian Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "norris", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "russell", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "gbr-2025",
            year = 2025,
            raceName =  "British Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "leclerc", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "norris", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "perez", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "bel-2025",
            year = 2025,
            raceName =  "Belgian Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "norris", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "hun-2025",
            year = 2025,
            raceName =  "Hungarian Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "leclerc", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "norris", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "perez", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "ned-2025",
            year = 2025,
            raceName =  "Dutch Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "norris", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "russell", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "perez", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "ita-2025",
            year = 2025,
            raceName =  "Italian Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "norris", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "perez", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "aze-2025",
            year = 2025,
            raceName =  "Azerbaijan Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "norris", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "sin-2025",
            year = 2025,
            raceName =  "Singapore Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "norris", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "perez", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "usa-2025",
            year = 2025,
            raceName =  "United States Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "norris", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "mex-2025",
            year = 2025,
            raceName = "Mexico City Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "norris", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "bra-2025",
            year = 2025,
            raceName =  "Brazilian Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "norris", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "lvg-2025",
            year = 2025,
            raceName =  "Las Vegas Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "leclerc", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "norris", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "perez", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "qat-2025",
            year = 2025,
            raceName =  "Qatar Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "norris", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "verstappen", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "perez", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        ),
        HistoricalRace(
            id = "abu-2025",
            year = 2025,
            raceName =  "Abu Dhabi Grand Prix",
            series = SeriesId.F1,
            results = listOf(
                RaceResult(driverId = "verstappen", position = 1, points = 25.0, isDnf = false),
                RaceResult(driverId = "leclerc", position = 2, points = 18.0, isDnf = false),
                RaceResult(driverId = "norris", position = 3, points = 15.0, isDnf = false),
                RaceResult(driverId = "piastri", position = 4, points = 12.0, isDnf = false),
                RaceResult(driverId = "hamilton", position = 5, points = 10.0, isDnf = false),
                RaceResult(driverId = "russell", position = 6, points = 8.0, isDnf = false),
                RaceResult(driverId = "sainz", position = 7, points = 6.0, isDnf = false),
                RaceResult(driverId = "perez", position = 8, points = 4.0, isDnf = false),
                RaceResult(driverId = "alonso", position = 9, points = 2.0, isDnf = false),
                RaceResult(driverId = "stroll", position = 10, points = 1.0, isDnf = false),
                RaceResult(driverId = "antonelli", position = 11, points = 0.0, isDnf = false),
                RaceResult(driverId = "gasly", position = 12, points = 0.0, isDnf = false),
                RaceResult(driverId = "hulkenberg", position = 13, points = 0.0, isDnf = false),
                RaceResult(driverId = "ocon", position = 14, points = 0.0, isDnf = false),
                RaceResult(driverId = "albon", position = 15, points = 0.0, isDnf = false),
                RaceResult(driverId = "hadjar", position = 16, points = 0.0, isDnf = false),
                RaceResult(driverId = "lawson", position = 17, points = 0.0, isDnf = false),
                RaceResult(driverId = "bearman", position = 18, points = 0.0, isDnf = false),
                RaceResult(driverId = "bortoleto", position = 19, points = 0.0, isDnf = false),
                RaceResult(driverId = "bottas", position = 20, points = 0.0, isDnf = false) // Mapped from 'bottas' (Cadillac)
            )
        )
    )



    val UPCOMING_RACES = listOf(
        RaceEvent("race-2", SeriesId.F1, "Chinese Grand Prix", "Shanghai International", "China", "2026-03-15T07:00:00Z",
            listOf(RaceSession("Race", "2026-03-15T07:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/cn.png", abbreviation = "CHN"),
        RaceEvent("race-3", SeriesId.F1, "Japanese Grand Prix", "Suzuka", "Japan", "2026-03-29T05:00:00Z",
            listOf(RaceSession("Race", "2026-03-29T05:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/jp.png", abbreviation = "JPN"),
        RaceEvent("race-4", SeriesId.F1, "Bahrain Grand Prix", "Bahrain International Circuit", "Bahrain", "2026-04-12T15:00:00Z",
            listOf(RaceSession("Race", "2026-04-12T15:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/bh.png", abbreviation = "BHR"),
        RaceEvent("race-5", SeriesId.F1, "Saudi Arabian Grand Prix", "Jeddah Corniche Circuit", "Saudi Arabia", "2026-04-19T17:00:00Z",
            listOf(RaceSession("Race", "2026-04-19T17:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/sa.png", abbreviation = "SAU"),
        RaceEvent("race-6", SeriesId.F1, "Miami Grand Prix", "Miami International Autodrome", "USA", "2026-05-03T19:30:00Z",
            listOf(RaceSession("Race", "2026-05-03T19:30:00Z", "UPCOMING")), "https://flagcdn.com/w80/us.png", abbreviation = "MIA"),
        RaceEvent("race-7", SeriesId.F1, "Canadian Grand Prix", "Circuit Gilles Villeneuve", "Canada", "2026-05-24T18:00:00Z",
            listOf(RaceSession("Race", "2026-05-24T18:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/ca.png", abbreviation = "CAN"),
        RaceEvent("race-8", SeriesId.F1, "Monaco Grand Prix", "Circuit de Monaco", "Monaco", "2026-06-07T13:00:00Z",
            listOf(RaceSession("Race", "2026-06-07T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/mc.png", abbreviation = "MON"),
        RaceEvent("race-9", SeriesId.F1, "Barcelona-Catalunya Grand Prix", "Circuit de Barcelona-Catalunya", "Spain", "2026-06-14T13:00:00Z",
            listOf(RaceSession("Race", "2026-06-14T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/es.png", abbreviation = "ESP"),
        RaceEvent("race-10", SeriesId.F1, "Austrian Grand Prix", "Red Bull Ring", "Austria", "2026-06-28T13:00:00Z",
            listOf(RaceSession("Race", "2026-06-28T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/at.png", abbreviation = "AUT"),
        RaceEvent("race-11", SeriesId.F1, "British Grand Prix", "Silverstone Circuit", "UK", "2026-07-05T14:00:00Z",
            listOf(RaceSession("Race", "2026-07-05T14:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/gb.png", abbreviation = "GBR"),
        RaceEvent("race-12", SeriesId.F1, "Belgian Grand Prix", "Circuit de Spa-Francorchamps", "Belgium", "2026-07-19T13:00:00Z",
            listOf(RaceSession("Race", "2026-07-19T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/be.png", abbreviation = "BEL"),
        RaceEvent("race-13", SeriesId.F1, "Hungarian Grand Prix", "Hungaroring", "Hungary", "2026-07-26T13:00:00Z",
            listOf(RaceSession("Race", "2026-07-26T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/hu.png", abbreviation = "HUN"),
        RaceEvent("race-14", SeriesId.F1, "Dutch Grand Prix", "Circuit Zandvoort", "Netherlands", "2026-08-23T13:00:00Z",
            listOf(RaceSession("Race", "2026-08-23T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/nl.png", abbreviation = "NED"),
        RaceEvent("race-15", SeriesId.F1, "Italian Grand Prix", "Monza Circuit", "Italy", "2026-09-06T13:00:00Z",
            listOf(RaceSession("Race", "2026-09-06T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/it.png", abbreviation = "ITA"),
        RaceEvent("race-16", SeriesId.F1, "Spanish Grand Prix", "Madrid", "Spain", "2026-09-13T13:00:00Z",
            listOf(RaceSession("Race", "2026-09-13T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/es.png", abbreviation = "ESP"),
        RaceEvent("race-17", SeriesId.F1, "Azerbaijan Grand Prix", "Baku City Circuit", "Azerbaijan", "2026-09-26T11:00:00Z",
            listOf(RaceSession("Race", "2026-09-26T11:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/az.png", abbreviation = "AZE"),
        RaceEvent("race-18", SeriesId.F1, "Singapore Grand Prix", "Marina Bay Street Circuit", "Singapore", "2026-10-11T12:00:00Z",
            listOf(RaceSession("Race", "2026-10-11T12:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/sg.png", abbreviation = "SIN"),
        RaceEvent("race-19", SeriesId.F1, "United States Grand Prix", "Circuit of the Americas", "USA", "2026-10-25T19:00:00Z",
            listOf(RaceSession("Race", "2026-10-25T19:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/us.png", abbreviation = "USA"),
        RaceEvent("race-20", SeriesId.F1, "Mexico City Grand Prix", "Autódromo Hermanos Rodríguez", "Mexico", "2026-11-01T20:00:00Z",
            listOf(RaceSession("Race", "2026-11-01T20:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/mx.png", abbreviation = "MEX"),
        RaceEvent("race-21", SeriesId.F1, "São Paulo Grand Prix", "Interlagos Circuit", "Brazil", "2026-11-08T17:00:00Z",
            listOf(RaceSession("Race", "2026-11-08T17:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/br.png", abbreviation = "BRA"),
        RaceEvent("race-22", SeriesId.F1, "Las Vegas Grand Prix", "Las Vegas Strip Circuit", "USA", "2026-11-21T06:00:00Z",
            listOf(RaceSession("Race", "2026-11-21T06:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/us.png", abbreviation = "LVG"),
        RaceEvent("race-23", SeriesId.F1, "Qatar Grand Prix", "Lusail International Circuit", "Qatar", "2026-11-29T15:00:00Z",
            listOf(RaceSession("Race", "2026-11-29T15:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/qa.png", abbreviation = "QAT"),
        RaceEvent("race-24", SeriesId.F1, "Abu Dhabi Grand Prix", "Yas Marina Circuit", "UAE", "2026-12-06T13:00:00Z",
            listOf(RaceSession("Race", "2026-12-06T13:00:00Z", "UPCOMING")), "https://flagcdn.com/w80/ae.png", abbreviation = "ABD")
    )

    val INITIAL_LIVE_TIMING = listOf(
        LiveTimingData(1, "verstappen", "-", "-", "1:32.342", "purple", "green", "yellow", "M"),
        LiveTimingData(2, "norris", "+1.245", "+1.245", "1:32.220", "green", "purple", "green", "H"),
        LiveTimingData(3, "leclerc", "+3.567", "+2.322", "1:32.550", "yellow", "green", "green", "H"),
        LiveTimingData(4, "hamilton", "+5.100", "+1.533", "1:32.600", "green", "yellow", "green", "M"),
        LiveTimingData(5, "piastri", "+12.400", "+7.300", "1:33.100", "yellow", "yellow", "green", "S")
    )
}
