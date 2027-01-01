package com.kyro.rollofnations2d

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

/** Versioned offline save engine. Every GameState field is serialized and validated. */
class GameEngine(context: Context) {
    private val prefs = context.getSharedPreferences("roll_of_nations_save", Context.MODE_PRIVATE)
    private val saveKey = "state"
    private val saveVersion = 3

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
        val parsedCountries = array?.let { a ->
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
                    gdpDataYear=v.optInt("gdpDataYear").coerceAtLeast(0), dataStatus=v.optString("dataStatus","sample"),
                    iso2=v.optString("iso2",""), officialName=v.optString("officialName",v.optString("name",id)),
                    nameMy=v.optString("nameMy",v.optString("name",id)), subregion=v.optString("subregion",""),
                    currencyName=v.optString("currencyName",""), languages=v.optJSONArray("languages").asList(),
                    callingCode=v.optString("callingCode",""), latitude=v.optNullableDouble("latitude"),
                    longitude=v.optNullableDouble("longitude"), landlocked=v.optBoolean("landlocked"),
                    borders=v.optJSONArray("borders").asList(), births2026=v.optLong("births2026").coerceAtLeast(0),
                    deaths2026=v.optLong("deaths2026").coerceAtLeast(0), netMigration2026=v.optLong("netMigration2026"),
                    fertilityRate2026=v.optNullableDouble("fertilityRate2026"),
                    lifeExpectancy2026=v.optNullableDouble("lifeExpectancy2026"),
                    medianAge2026=v.optNullableDouble("medianAge2026"),
                    gdpGrowthForecast2026=v.optNullableDouble("gdpGrowthForecast2026"),
                    inflationForecast2026=v.optNullableDouble("inflationForecast2026"),
                    governmentDebtPercent2026=v.optNullableDouble("governmentDebtPercent2026"),
                    governmentBalancePercent2026=v.optNullableDouble("governmentBalancePercent2026"),
                    unemploymentForecast2026=v.optNullableDouble("unemploymentForecast2026"),
                    forecastDataYear=v.optInt("forecastDataYear").coerceAtLeast(0),
                    politicalDataStatus=v.optString("politicalDataStatus","unverified"),
                    headOfState=v.optString("headOfState",""), headOfGovernment=v.optString("headOfGovernment",""),
                    politicalDataYear=v.optInt("politicalDataYear").coerceAtLeast(0),
                    politicalDataSource=v.optString("politicalDataSource",""),
                    politicalParties=v.optString("politicalParties",""),
                    administrativeDivisions=v.optString("administrativeDivisions",""),
                    legislature=v.optString("legislature",""),
                    mostRecentElectionDate=v.optString("mostRecentElectionDate",""),
                    militaryBranches=v.optString("militaryBranches",""),
                    militaryPersonnel=v.optString("militaryPersonnel",""),
                    militaryExpenditures=v.optString("militaryExpenditures",""),
                    militaryEquipment=v.optString("militaryEquipment",""),
                    militaryServiceAge=v.optString("militaryServiceAge",""),
                    militaryDeployments=v.optString("militaryDeployments","")
                )
            }.distinctBy { it.id }
        }.orEmpty()
        // Upgrade older saves that only contained the five starter nations.
        // Preserve mutable gameplay state, but refresh the static 2026 baseline.
        val countries = when {
            parsedCountries.isEmpty() -> defaults.countries
            parsedCountries.size < defaults.countries.size -> {
                val savedById = parsedCountries.associateBy { it.id }
                defaults.countries.map { base ->
                    savedById[base.id]?.let { old ->
                        base.copy(treasuryBillions=old.treasuryBillions,
                            stability=old.stability.coerceIn(0,100),
                            happiness=old.happiness.coerceIn(0,100), ownerId=old.ownerId)
                    } ?: base
                }
            }
            else -> parsedCountries
        }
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
            year=json.optInt("year",defaults.year).coerceIn(1,9999),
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
            worldDataSource=if(parsedCountries.size < defaults.countries.size) defaults.worldDataSource else json.optString("worldDataSource",defaults.worldDataSource),
            worldDataStatus=if(parsedCountries.size < defaults.countries.size) defaults.worldDataStatus else json.optString("worldDataStatus",defaults.worldDataStatus)
        )
    }

    private fun encode(s: GameState): JSONObject {
        val countries=JSONArray()
        s.countries.forEach { c -> countries.put(JSONObject().put("id",c.id).put("name",c.name).put("capital",c.capital)
            .put("leader",c.leader).put("government",c.government).put("population",c.population).put("gdp",c.gdpBillions)
            .put("area",c.areaKm2).put("treasury",c.treasuryBillions).put("stability",c.stability).put("happiness",c.happiness)
            .put("flag",c.flag).put("ownerId",c.ownerId).put("isPlayer",c.isPlayer).put("iso3",c.iso3).put("region",c.region)
            .put("currency",c.currency).put("populationDataYear",c.populationDataYear).put("gdpDataYear",c.gdpDataYear)
            .put("dataStatus",c.dataStatus).put("iso2",c.iso2).put("officialName",c.officialName)
            .put("nameMy",c.nameMy).put("subregion",c.subregion).put("currencyName",c.currencyName)
            .put("languages",c.languages.toJson()).put("callingCode",c.callingCode)
            .put("latitude",c.latitude ?: JSONObject.NULL).put("longitude",c.longitude ?: JSONObject.NULL)
            .put("landlocked",c.landlocked).put("borders",c.borders.toJson())
            .put("births2026",c.births2026).put("deaths2026",c.deaths2026).put("netMigration2026",c.netMigration2026)
            .put("fertilityRate2026",c.fertilityRate2026 ?: JSONObject.NULL)
            .put("lifeExpectancy2026",c.lifeExpectancy2026 ?: JSONObject.NULL)
            .put("medianAge2026",c.medianAge2026 ?: JSONObject.NULL)
            .put("gdpGrowthForecast2026",c.gdpGrowthForecast2026 ?: JSONObject.NULL)
            .put("inflationForecast2026",c.inflationForecast2026 ?: JSONObject.NULL)
            .put("governmentDebtPercent2026",c.governmentDebtPercent2026 ?: JSONObject.NULL)
            .put("governmentBalancePercent2026",c.governmentBalancePercent2026 ?: JSONObject.NULL)
            .put("unemploymentForecast2026",c.unemploymentForecast2026 ?: JSONObject.NULL)
            .put("forecastDataYear",c.forecastDataYear).put("politicalDataStatus",c.politicalDataStatus)
            .put("headOfState",c.headOfState).put("headOfGovernment",c.headOfGovernment)
            .put("politicalDataYear",c.politicalDataYear).put("politicalDataSource",c.politicalDataSource)
            .put("politicalParties",c.politicalParties).put("administrativeDivisions",c.administrativeDivisions)
            .put("legislature",c.legislature).put("mostRecentElectionDate",c.mostRecentElectionDate)
            .put("militaryBranches",c.militaryBranches).put("militaryPersonnel",c.militaryPersonnel)
            .put("militaryExpenditures",c.militaryExpenditures).put("militaryEquipment",c.militaryEquipment)
            .put("militaryServiceAge",c.militaryServiceAge).put("militaryDeployments",c.militaryDeployments)) }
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
            val hasDemographicData = c.births2026 > 0 || c.deaths2026 > 0
            val annualPopulationChange = if (hasDemographicData) {
                c.births2026 - c.deaths2026 + c.netMigration2026
            } else 0L
            val popRate = if (c.population > 0 && hasDemographicData) {
                (annualPopulationChange.toDouble() / c.population.toDouble()).coerceIn(-0.03,0.04)
            } else 0.004
            val gdpRate = ((c.gdpGrowthForecast2026 ?: 2.0) / 100.0).coerceIn(-0.20,0.20)
            val gdp=(c.gdpBillions*(1.0+gdpRate*years)).coerceAtLeast(0.0)
            c.copy(population=max(0L,c.population+(c.population*popRate*years).toLong()),gdpBillions=gdp,
                treasuryBillions=(c.treasuryBillions+gdp*0.003*years).coerceAtLeast(0.0),
                stability=(c.stability+if(gdpRate>=0) 1 else -1).coerceIn(0,100),
                happiness=(c.happiness+if(gdpRate>=0) 1 else -1).coerceIn(0,100))
        }
        val eventTitle = if(state.language=="my") "အလှည့် ${state.turn+1}: ကမ္ဘာ့အခြေအနေ" else "Turn ${state.turn+1}: World simulation"
        val eventDetail = if(state.language=="my")
            "Player နိုင်ငံနှင့် AI နိုင်ငံ ${(updated.size-1).coerceAtLeast(0)} နိုင်ငံတို့သည် ၂၀၂၆ လူဦးရေနှင့် စီးပွားရေးအခြေခံဒေတာအပေါ် မူတည်၍ အလှည့်ပြီးဆုံးခဲ့သည်။"
        else "The player nation and ${(updated.size-1).coerceAtLeast(0)} AI nations completed the turn using the loaded 2026 demographic and macroeconomic baseline."
        val event=WorldEvent(eventTitle,eventDetail,month,year)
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
    private fun JSONObject.optNullableDouble(key:String):Double? =
        if(!has(key) || isNull(key)) null else optDouble(key).takeIf { it.isFinite() }
    private fun JSONArray?.asSet():Set<String> = if(this==null) emptySet() else
        (0 until length()).mapNotNull { optString(it).takeIf { value -> value.isNotBlank() } }.toSet()
    private fun JSONArray?.asList():List<String> = if(this==null) emptyList() else
        (0 until length()).mapNotNull { optString(it).takeIf { value -> value.isNotBlank() } }
    private fun Set<String>.toJson()=JSONArray().also { a -> forEach { a.put(it) } }
    private fun List<String>.toJson()=JSONArray().also { a -> forEach { a.put(it) } }
}
