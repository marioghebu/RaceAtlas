package com.raceatlas.services

import com.google.ai.client.generativeai.GenerativeModel
import com.raceatlas.BuildConfig

class GeminiService {
    // API Key from BuildConfig (local.properties)
    private val apiKey = BuildConfig.API_KEY

    // Using 1.5-flash as it is stable for Android SDK use
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    suspend fun generateRaceAnalysis(raceName: String, context: String): String {
        if (apiKey.isEmpty()) return "API Key not configured."

        val prompt = """
          You are a world-class motorsport analyst for RaceAtlas.
          Provide a concise, exciting, and data-driven analysis for the upcoming or ongoing event: "$raceName".
          
          Current Season Context (CRITICAL):
          - It is the 2026 Formula 1 Season.
          - Mercedes are the clear championship favorites with their W17 car showing dominance.
          - Red Bull and McLaren are the main challengers trying to close the gap.
          - Specific Event Context: $context.
          
          Focus on:
          1. Mercedes' form coming into this specific track.
          2. Key rivalries (e.g. Antonelli vs Russell, or the chasing pack).
          3. Track characteristics and historic significance.
          
          Keep it under 150 words. Format with simple markdown if needed (bolding key terms).
        """.trimIndent()

        return try {
            val response = model.generateContent(prompt)
            response.text ?: "No analysis available."
        } catch (e: Exception) {
            "Unable to retrieve AI analysis. ${e.localizedMessage}"
        }
    }

    suspend fun generateDriverInsight(driverName: String): String {
        if (apiKey.isEmpty()) return "API Key not configured."
        
        val prompt = """
        Provide a very short "Season Outlook" for racing driver $driverName for the 2026 season. 
        Mention their driving style, current team form, and championship prospects.
        Max 50 words.
        """.trimIndent()

        return try {
            val response = model.generateContent(prompt)
            response.text ?: "No insight available."
        } catch (e: Exception) {
            "Unable to retrieve driver insight."
        }
    }
}