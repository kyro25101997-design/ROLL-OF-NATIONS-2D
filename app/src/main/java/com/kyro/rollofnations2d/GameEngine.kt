package com.kyro.rollofnations2d

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

/** Versioned offline save engine. Every GameState field is serialized and validated. */
class GameEngine(context: Context) {
    private val prefs = context.getSharedPreferences("roll_of_nations_save", Context.MODE_PRIVATE)
    private val saveKey = "state"
    private val saveVersion = 2

    fun load(): GameState {
        val raw = prefs.getString(saveKey, null) ?: return GameState()
        return try { decode(JSONObject(raw)) } catch (_: Exception) {
            prefs.edit().putString("state_corrupt_backup", raw).commit()
            GameState()
        }
    }

    fun save(state: GameState): Boolean = try {
        prefs.edit().putString(saveKey, encode(state).toString()).commit()
    } catch (_: Exception) { false }

    private fun decode(json: JSONObject): GameState {
        val defaults = GameState()
        val array = json.optJSONArray("countries")
        val countries = array?.let { a ->
            (0 until a.length()).mapNotNull { i ->
                val v = a.optJSONObject(i) ?: return@mapNotNull null
                val id = v.optString("id").trim()
                if (id.isEmpty()) return@mapNotNull null
                Country(
                    id=id, name=v.optString("name",id), capital=v.optString("capital","Unknown"),
                    leader=v.optString("leader","Data pending"), government=v.optString("government","Data pending"),
                    population=v.optLong("population").coerceAtLeast(0), gdpBillions=v.optDouble("gdp").nonNegative(),
                    areaKm2=v.optLong("area").coerceAtLeast(0), treasuryBillions=v.optDouble("treasury").nonNegative(),
                    stability=v.optInt("stability",50).coerceIn(0,100), happiness=v.optInt("happiness",50).coerceIn(0,100),
                    flag=v.optString("flag","🏳️"), ownerId=v.optString("ownerId",id), isPlayer=v.optBoolean("isPlayer"),
                    iso3=v.optString("iso3",id), region=v.optString("region","Unknown"),
                    currency=v.optString("currency","USD"), populationDataYear=v.optInt("populationDataYear").coerceAtLeast(0),
                    gdpDataYear=v.optInt("gdpDataYear").coerceAtLeast(0), dataStatus=v.optString("dataStatus","sample")
                )
            }.distinctBy { it.id }
        }?.takeIf { it.isNotEmpty() } ?: defaults.countries
        val playerId = json.optString("playerCountryId",defaults.playerCountryId)
            .takeIf { id -> countries.any { it.id==id } } ?: countries.first().id
        val normalized = countries.map { it.copy(isPlayer=it.id==playerId) }
        val ev = json.optJSONArray("events") ?: JSONArray()
        val events = (0 until ev.length()).mapNotNull { ev.optJSONObject(it)?.let { e ->
            WorldEvent(e.optString("title"),e.optString("detail"),e.optInt("month",1).coerceIn(1,12),e.optInt("year",2026).coerceAtLeast(1))
        } }.takeLast(100)
        val m=json.optJSONObject("military") ?: JSONObject()
        val ec=json.optJSONObject("economy") ?: JSONObject()
        val d=json.optJSONObject("diplomacy") ?: JSONObject()
        val p=json.optJSONObject("population") ?: JSONObject()
        val ps=json.optJSONObject("publicServices") ?: JSONObject()
        val pr=json.optJSONObject("production") ?: JSONObject()
        val ca=json.optJSONArray("cities") ?: JSONArray()
        val cities=(0 until ca.length()).mapNotNull { ca.optJSONObject(it)?.let { c ->
            City(c.optString("name","Unknown"),c.optLong("population").coerceAtLeast(0),c.optBoolean("isCapital"),
                c.optJSONArray("buildings").asSet(),c.optInt("infrastructureLevel",1).coerceIn(1,100))
        } }
        return GameState(
            year=json.optInt("year,2026").let { json.optInt("year",defaults.year) }.coerceIn(1,9999),
            month=json.optInt("month",1).coerceIn(1,12), turn=json.optInt("turn",1).coerceAtLeast(1),
            turnMonths=json.optInt("turnMonths",1).validMonths(), playerCountryId=playerId,countries=normalized,
            military=MilitaryForces(m.optLong("army").coerceAtLeast(0),m.optLong("navy").coerceAtLeast(0),
                m.optLong("airForce").coerceAtLeast(0),m.optDouble("defenseBudgetBillions").nonNegative(),
                m.optInt("readiness",50).coerceIn(0,100),m.optInt("morale",50).coerceIn(0,100)),
            economy=Economy(ec.optDouble("taxRate",15.0).coerceIn(0.0,100.0),
                ec.optDouble("revenueBillions").nonNegative(),ec.optDouble("expensesBillions").nonNegative(),
                ec.optDouble("debtBillions").nonNegative(),ec.optDouble("tradeBalanceBillions").finiteOrZero(),
                ec.optDouble("unemploymentPercent",5.0).coerceIn(0.0,100.0)),
            diplomacy=Diplomacy(d.optJSONArray("allies").asSet(),d.optJSONArray("enemies").asSet(),
                d.optJSONArray("treaties").asSet(),d.optJSONArray("organizations").asSet()),
            population=PopulationData(p.optLong("birthsPerYear").coerceAtLeast(0),p.optLong("deathsPerYear").coerceAtLeast(0),
                p.optLong("migrationNet"),p.optLong("refugees").coerceAtLeast(0),p.optString("citizenshipPolicy","Current law")),
            publicServices=PublicServices(ps.optDouble("educationBudget").nonNegative(),ps.optDouble("healthcareBudget").nonNegative(),
                ps.optInt("schools").coerceAtLeast(0),ps.optInt("universities").coerceAtLeast(0),ps.optInt("hospitals").coerceAtLeast(0),
                ps.optInt("doctors").coerceAtLeast(0),ps.optDouble("lifeExpectancy",70.0).coerceIn(0.0,120.0)),
            production=Production(pr.optInt("foodIndex",50).coerceIn(0,100),pr.optDouble("energyCapacityGw").nonNegative(),
                pr.optDouble("energyDemandGw").nonNegative(),pr.optDouble("oilReserves").nonNegative(),
                pr.optDouble("gasReserves").nonNegative(),pr.optDouble("mineralOutput").nonNegative(),
                pr.optDouble("emissions").nonNegative(),pr.optDouble("forestPercent",30.0).coerceIn(0.0,100.0)),
            cities=cities.ifEmpty { defaults.cities },events=events,difficulty=json.optString("difficulty","Normal"),
            language=json.optString("language","en").languageCode(),schemaVersion=saveVersion,
            worldDataYear=json.optInt("worldDataYear",2026).coerceAtLeast(1900),
            worldDataSource=json.optString("worldDataSource",defaults.worldDataSource),
            worldDataStatus=json.optString("worldDataStatus","incomplete")
        )
    }

    private fun encode(s: GameState): JSONObject {
        val countries=JSONArray()
        s.countries.forEach { c -> countries.put(JSONObject().put("id",c.id).put("name",c.name).put("capital",c.capital)
            .put("leader",c.leader).put("government",c.government).put("population",c.population).put("gdp",c.gdpBillions)
            .put("area",c.areaKm2).put("treasury",c.treasuryBillions).put("stability",c.stability).put("happiness",c.happiness)
            .put("flag",c.flag).put("ownerId",c.ownerId).put("isPlayer",c.isPlayer).put("iso3",c.iso3).put("region",c.region)
            .put("currency",c.currency).put("populationDataYear",c.populationDataYear).put("gdpDataYear",c.gdpDataYear)
            .put("dataStatus",c.dataStatus)) }
        val events=JSONArray()
        s.events.takeLast(100).forEach { e -> events.put(JSONObject().put("title",e.title).put("detail",e.detail).put("month",e.month).put("year",e.year)) }
        val cities=JSONArray()
        s.cities.forEach { c -> cities.put(JSONObject().put("name",c.name).put("population",c.population).put("isCapital",c.isCapital)
            .put("buildings",c.buildings.toJson()).put("infrastructureLevel",c.infrastructureLevel)) }
        return JSONObject().put("schemaVersion",saveVersion).put("year",s.year).put("month",s.month).put("turn",s.turn)
            .put("turnMonths",s.turnMonths.validMonths()).put("playerCountryId",s.playerCountryId).put("language",s.language.languageCode())
            .put("difficulty",s.difficulty).put("worldDataYear",s.worldDataYear).put("worldDataSource",s.worldDataSource)
            .put("worldDataStatus",s.worldDataStatus).put("countries",countries).put("events",events).put("cities",cities)
            .put("military",JSONObject().put("army",s.military.army).put("navy",s.military.navy).put("airForce",s.military.airForce)
                .put("defenseBudgetBillions",s.military.defenseBudgetBillions).put("readiness",s.military.readiness).put("morale",s.military.morale))
            .put("economy",JSONObject().put("taxRate",s.economy.taxRate).put("revenueBillions",s.economy.revenueBillions)
                .put("expensesBillions",s.economy.expensesBillions).put("debtBillions",s.economy.debtBillions)
                .put("tradeBalanceBillions",s.economy.tradeBalanceBillions).put("unemploymentPercent",s.economy.unemploymentPercent))
            .put("diplomacy",JSONObject().put("allies",s.diplomacy.allies.toJson()).put("enemies",s.diplomacy.enemies.toJson())
                .put("treaties",s.diplomacy.treaties.toJson()).put("organizations",s.diplomacy.organizations.toJson()))
            .put("population",JSONObject().put("birthsPerYear",s.population.birthsPerYear).put("deathsPerYear",s.population.deathsPerYear)
                .put("migrationNet",s.population.migrationNet).put("refugees",s.population.refugees).put("citizenshipPolicy",s.population.citizenshipPolicy))
            .put("publicServices",JSONObject().put("educationBudget",s.publicServices.educationBudget)
                .put("healthcareBudget",s.publicServices.healthcareBudget).put("schools",s.publicServices.schools)
                .put("universities",s.publicServices.universities).put("hospitals",s.publicServices.hospitals)
                .put("doctors",s.publicServices.doctors).put("lifeExpectancy",s.publicServices.lifeExpectancy))
            .put("production",JSONObject().put("foodIndex",s.production.foodIndex).put("energyCapacityGw",s.production.energyCapacityGw)
                .put("energyDemandGw",s.production.energyDemandGw).put("oilReserves",s.production.oilReserves)
                .put("gasReserves",s.production.gasReserves).put("mineralOutput",s.production.mineralOutput)
                .put("emissions",s.production.emissions).put("forestPercent",s.production.forestPercent))
    }

    /** Prototype turn resolver: update the player and AI countries, then persist the resulting state. */
    fun advanceTurn(state: GameState): GameState {
        val months=state.turnMonths.validMonths()
        val total=state.month+months
        val year=state.year+(total-1)/12
        val month=(total-1)%12+1
        val years=months/12.0
        val updated=state.countries.map { c ->
            val baseGrowth=when(c.id) { "CHN"->0.002; "IND"->0.008; "RUS"->0.001; "USA"->0.005; else->0.004 }
            val stability=((c.stability.coerceIn(0,100)-50)/5000.0)
            val popRate=(baseGrowth+stability).coerceIn(-0.02,0.03)
            val gdpRate=(0.02+stability).coerceIn(-0.05,0.06)
            val gdp=(c.gdpBillions*(1.0+gdpRate*years)).coerceAtLeast(0.0)
            c.copy(population=max(0L,c.population+(c.population*popRate*years).toLong()),gdpBillions=gdp,
                treasuryBillions=(c.treasuryBillions+gdp*0.003*years).coerceAtLeast(0.0),
                stability=(c.stability+if(gdpRate>=0) 1 else -1).coerceIn(0,100),
                happiness=(c.happiness+if(gdpRate>=0) 1 else -1).coerceIn(0,100))
        }
        val event=WorldEvent("Turn ${state.turn+1}: Economic simulation",
            "Player and AI nations completed the prototype population and economy update.",month,year)
        return state.copy(year=year,month=month,turn=state.turn+1,countries=updated,
            events=(state.events+event).takeLast(100),schemaVersion=saveVersion).also { save(it) }
    }

    fun setTurnLength(state:GameState,months:Int):GameState =
        state.copy(turnMonths=if(months in listOf(1,3,6,12)) months else state.turnMonths).also { save(it) }

    fun setLanguage(state:GameState,language:String):GameState =
        state.copy(language=language.languageCode()).also { save(it) }

    fun selectCountry(state:GameState,id:String):GameState {
        if(state.countries.none { it.id==id }) return state
        return state.copy(playerCountryId=id,countries=state.countries.map { it.copy(isPlayer=it.id==id) }).also { save(it) }
    }

    private fun Int.validMonths()=if(this in listOf(1,3,6,12)) this else 1
    private fun String.languageCode()=if(this=="my") "my" else "en"
    private fun Double.nonNegative()=if(isFinite()) coerceAtLeast(0.0) else 0.0
    private fun Double.finiteOrZero()=if(isFinite()) this else 0.0
    private fun JSONArray?.asSet():Set<String> = if(this==null) emptySet() else
        (0 until length()).mapNotNull { optString(it).takeIf { value -> value.isNotBlank() } }.toSet()
    private fun Set<String>.toJson()=JSONArray().also { a -> forEach { a.put(it) } }
}
