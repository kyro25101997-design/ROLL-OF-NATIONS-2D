package com.kyro.rollofnations2d

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

class GameEngine(context: Context) {
    private val prefs = context.getSharedPreferences("roll_of_nations_save", Context.MODE_PRIVATE)

    fun load(): GameState {
        val raw = prefs.getString("state", null) ?: return GameState()
        return try {
            val json = JSONObject(raw)
            val countriesJson = json.optJSONArray("countries")
            val countries = if (countriesJson == null) GameState().countries else {
                (0 until countriesJson.length()).mapNotNull { index ->
                    val item = countriesJson.optJSONObject(index) ?: return@mapNotNull null
                    Country(
                        id = item.optString("id"),
                        name = item.optString("name"),
                        capital = item.optString("capital"),
                        leader = item.optString("leader", "Data pending"),
                        government = item.optString("government", "Current system"),
                        population = item.optLong("population"),
                        gdpBillions = item.optDouble("gdp"),
                        areaKm2 = item.optLong("area"),
                        treasuryBillions = item.optDouble("treasury"),
                        stability = item.optInt("stability", 50),
                        happiness = item.optInt("happiness", 50),
                        flag = item.optString("flag", "🏳️"),
                        ownerId = item.optString("ownerId", item.optString("id")),
                        isPlayer = item.optBoolean("isPlayer")
                    )
                }.ifEmpty { GameState().countries }
            }
            val eventsJson = json.optJSONArray("events") ?: JSONArray()
            val events = (0 until eventsJson.length()).mapNotNull { i ->
                eventsJson.optJSONObject(i)?.let {
                    WorldEvent(it.optString("title"), it.optString("detail"), it.optInt("month"), it.optInt("year"))
                }
            }
            GameState(
                year = json.optInt("year", 2026),
                month = json.optInt("month", 1),
                turn = json.optInt("turn", 1),
                turnMonths = json.optInt("turnMonths", 1),
                playerCountryId = json.optString("playerCountryId", "MMR"),
                countries = countries,
                events = events,
                language = json.optString("language", "en")
            )
        } catch (_: Exception) {
            GameState()
        }
    }

    fun save(state: GameState) {
        val countries = JSONArray()
        state.countries.forEach { country ->
            countries.put(JSONObject()
                .put("id", country.id).put("name", country.name).put("capital", country.capital)
                .put("leader", country.leader).put("government", country.government)
                .put("population", country.population).put("gdp", country.gdpBillions)
                .put("area", country.areaKm2).put("treasury", country.treasuryBillions)
                .put("stability", country.stability).put("happiness", country.happiness)
                .put("flag", country.flag).put("ownerId", country.ownerId).put("isPlayer", country.isPlayer))
        }
        val events = JSONArray()
        state.events.forEach { event ->
            events.put(JSONObject().put("title", event.title).put("detail", event.detail)
                .put("month", event.month).put("year", event.year))
        }
        val json = JSONObject()
            .put("year", state.year).put("month", state.month).put("turn", state.turn)
            .put("turnMonths", state.turnMonths).put("playerCountryId", state.playerCountryId)
            .put("language", state.language).put("countries", countries).put("events", events)
        prefs.edit().putString("state", json.toString()).apply()
    }

    fun advanceTurn(state: GameState): GameState {
        val totalMonth = state.month + state.turnMonths
        val nextYear = state.year + (totalMonth - 1) / 12
        val nextMonth = (totalMonth - 1) % 12 + 1
        val yearsElapsed = state.turnMonths / 12.0
        val updatedCountries = state.countries.map { country ->
            val annualGrowth = when (country.id) {
                "CHN" -> 0.002
                "IND" -> 0.008
                "RUS" -> 0.001
                "USA" -> 0.005
                else -> 0.004
            }
            val stabilityFactor = (country.stability.coerceIn(0, 100) - 50) / 5000.0
            val growth = (annualGrowth + stabilityFactor).coerceIn(-0.02, 0.03) * yearsElapsed
            val population = max(0L, country.population + (country.population * growth).toLong())
            val gdpGrowth = (0.02 + stabilityFactor).coerceIn(-0.05, 0.06) * yearsElapsed
            val gdp = max(0.0, country.gdpBillions * (1.0 + gdpGrowth))
            val revenue = gdp * 0.015 * yearsElapsed
            val expenses = gdp * 0.012 * yearsElapsed
            country.copy(
                population = population,
                gdpBillions = gdp,
                treasuryBillions = max(0.0, country.treasuryBillions + revenue - expenses),
                stability = (country.stability + if (gdpGrowth >= 0) 1 else -1).coerceIn(0, 100),
                happiness = (country.happiness + if (gdpGrowth >= 0) 1 else -1).coerceIn(0, 100)
            )
        }
        val event = WorldEvent(
            title = "Turn ${state.turn + 1}: Economic update",
            detail = "AI nations updated population, GDP, treasury and stability.",
            month = nextMonth,
            year = nextYear
        )
        val next = state.copy(
            year = nextYear,
            month = nextMonth,
            turn = state.turn + 1,
            countries = updatedCountries,
            events = (state.events + event).takeLast(30)
        )
        save(next)
        return next
    }

    fun setTurnLength(state: GameState, months: Int): GameState {
        val next = state.copy(turnMonths = months.coerceIn(1, 12))
        save(next)
        return next
    }

    fun setLanguage(state: GameState, language: String): GameState {
        val next = state.copy(language = if (language == "my") "my" else "en")
        save(next)
        return next
    }

    fun selectCountry(state: GameState, id: String): GameState {
        val next = state.copy(
            playerCountryId = id,
            countries = state.countries.map { it.copy(isPlayer = it.id == id) }
        )
        save(next)
        return next
    }
}
