package com.kyro.rollofnations2d

/**
 * Core simulation models. Country statistics carry provenance so estimated or stale
 * values are never silently presented as verified 2026 facts.
 */
data class Country(
    val id: String,
    val name: String,
    val capital: String,
    val leader: String = "Data pending",
    val government: String = "Data pending",
    val population: Long = 0,
    val gdpBillions: Double = 0.0,
    val areaKm2: Long = 0,
    val treasuryBillions: Double = 0.0,
    val stability: Int = 50,
    val happiness: Int = 50,
    val flag: String = "🏳️",
    val ownerId: String = id,
    val isPlayer: Boolean = false,
    val iso3: String = id,
    val region: String = "Unknown",
    val currency: String = "USD",
    val populationDataYear: Int = 0,
    val gdpDataYear: Int = 0,
    val dataStatus: String = "sample",
    val iso2: String = "",
    val officialName: String = name,
    val nameMy: String = name,
    val subregion: String = "",
    val currencyName: String = "",
    val languages: List<String> = emptyList(),
    val callingCode: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val landlocked: Boolean = false,
    val borders: List<String> = emptyList(),
    val births2026: Long = 0,
    val deaths2026: Long = 0,
    val netMigration2026: Long = 0,
    val fertilityRate2026: Double? = null,
    val lifeExpectancy2026: Double? = null,
    val medianAge2026: Double? = null,
    val gdpGrowthForecast2026: Double? = null,
    val inflationForecast2026: Double? = null,
    val governmentDebtPercent2026: Double? = null,
    val governmentBalancePercent2026: Double? = null,
    val unemploymentForecast2026: Double? = null,
    val forecastDataYear: Int = 0,
    val politicalDataStatus: String = "unverified",
    val headOfState: String = "",
    val headOfGovernment: String = "",
    val politicalDataYear: Int = 0,
    val politicalDataSource: String = "",
    val politicalParties: String = "",
    val administrativeDivisions: String = "",
    val legislature: String = "",
    val mostRecentElectionDate: String = "",
    val militaryBranches: String = "",
    val militaryPersonnel: String = "",
    val militaryExpenditures: String = "",
    val militaryEquipment: String = "",
    val militaryServiceAge: String = "",
    val militaryDeployments: String = ""
)

fun Country.displayName(language: String): String =
    if (language == "my" && nameMy.isNotBlank()) nameMy else name

data class MilitaryForces(
    val army: Long = 0, val navy: Long = 0, val airForce: Long = 0,
    val defenseBudgetBillions: Double = 0.0, val readiness: Int = 50, val morale: Int = 50
)
data class Economy(
    val taxRate: Double = 15.0, val revenueBillions: Double = 0.0,
    val expensesBillions: Double = 0.0, val debtBillions: Double = 0.0,
    val tradeBalanceBillions: Double = 0.0, val unemploymentPercent: Double = 5.0
)
data class Diplomacy(
    val allies: Set<String> = emptySet(), val enemies: Set<String> = emptySet(),
    val treaties: Set<String> = emptySet(), val organizations: Set<String> = emptySet()
)
data class PopulationData(
    val birthsPerYear: Long = 0, val deathsPerYear: Long = 0, val migrationNet: Long = 0,
    val refugees: Long = 0, val citizenshipPolicy: String = "Current law"
)
data class PublicServices(
    val educationBudget: Double = 0.0, val healthcareBudget: Double = 0.0,
    val schools: Int = 0, val universities: Int = 0, val hospitals: Int = 0,
    val doctors: Int = 0, val lifeExpectancy: Double = 70.0
)
data class Production(
    val foodIndex: Int = 50, val energyCapacityGw: Double = 0.0,
    val energyDemandGw: Double = 0.0, val oilReserves: Double = 0.0,
    val gasReserves: Double = 0.0, val mineralOutput: Double = 0.0,
    val emissions: Double = 0.0, val forestPercent: Double = 30.0
)
data class City(
    val name: String, val population: Long = 0, val isCapital: Boolean = false,
    val buildings: Set<String> = emptySet(), val infrastructureLevel: Int = 1
)
data class WorldEvent(val title: String, val detail: String, val month: Int, val year: Int)

data class GameState(
    val year: Int = 2026,
    val month: Int = 1,
    val turn: Int = 1,
    val turnMonths: Int = 1,
    val playerCountryId: String = "MMR",
    val countries: List<Country> = CountryCatalog.starterCountries(),
    val military: MilitaryForces = MilitaryForces(),
    val economy: Economy = Economy(),
    val diplomacy: Diplomacy = Diplomacy(),
    val population: PopulationData = PopulationData(),
    val publicServices: PublicServices = PublicServices(),
    val production: Production = Production(),
    val cities: List<City> = listOf(City("Naypyidaw", 1_200_000, true)),
    val events: List<WorldEvent> = emptyList(),
    val difficulty: String = "Normal",
    val language: String = "en",
    val schemaVersion: Int = 2,
    val worldDataYear: Int = 2026,
    val worldDataSource: String = "UN WPP 2024; World Bank WDI; IMF WEO Oct 2026; CIA Factbook 2026-01-22; CLDR; ODbL country metadata",
    val worldDataStatus: String = "195_COUNTRIES_CORE_DATA_PARTIAL_POLITICS_194_FACTBOOK_SNAPSHOT"
) {
    val playerCountry: Country? get() = countries.firstOrNull { it.id == playerCountryId }
}

/** Complete 195-country baseline. */
object CountryCatalog {
    fun starterCountries(): List<Country> = WorldPoliticalData.applyAll(WorldCountryData.countries)
}

data class RuleInfo(val number: Int, val title: String, val detail: String)
object RuleCatalog {
    val all = listOf(
        "Turn-based nation and AI turn order","World map, borders, country selection and zoom",
        "2026 political, economic and military baseline data","Play as any country",
        "Country-specific starting statistics","Current 2026 national leaders","Leader-centred national governance",
        "Preserve each country's current government system","Direct or AI-managed military command",
        "Formal declaration of war","Contextual international responses","Diplomacy, treaties, alliances and peace",
        "National economy, taxes, budgets and trade","Population, employment and living standards",
        "Technology, industry, energy and transport","Domestic politics, stability and unrest",
        "Turn lengths: 1, 3, 6 or 12 months","World-conquest victory condition",
        "Annexation or dependent territories","City construction and management","Transport, trade routes and logistics",
        "Intelligence and covert operations","Disasters and global events","Automatic turn-by-turn save and resume",
        "Offline single-player with AI nations","2D map, zoom, pan and detail levels",
        "Administrative regions, districts and townships","Army, navy, air force, units and bases",
        "Recruitment and military production","Training, morale, experience and readiness",
        "Current national flags and symbols","International organizations and memberships",
        "English and Burmese language switching","Music, environmental sounds and separate volumes",
        "Premium detailed 2D military map","Custom difficulty and AI settings",
        "Country selection by tapping the map","Country profile with leader, capital and statistics",
        "Newspaper-style world news","Current flags displayed on the map","Separate military dashboard",
        "Separate financial dashboard","Separate diplomatic dashboard","Capital capture and headquarters relocation",
        "National institutions and headquarters construction","Conquered-territory ownership display",
        "Negotiated peace terms and war outcomes","Elections and leadership transitions",
        "Elections for player and AI nations","Current political parties and party counts",
        "Births, deaths, migration and displacement","Citizenship, naturalization and civil rights",
        "Schools, universities and research institutes","Hospitals, health systems and epidemic response",
        "Agriculture, food production and supply","Natural resources, mining and exports",
        "Environment, forests and climate policy","Electricity generation, grid and energy security"
    ).mapIndexed { index, title -> RuleInfo(index + 1, title, "Design requirement ${index + 1}") }
}

/** Centralized strings for the Core Foundation screens. */
object CoreStrings {
    fun text(language: String, key: String): String {
        val my = language == "my"
        val values = mapOf(
            "world_status" to ("ကမ္ဘာ့အခြေအနေ" to "WORLD STATUS"),
            "turn_length" to ("အလှည့်ကာလ" to "TURN LENGTH"),
            "end_turn" to ("နောက်တစ်လှည့် ဆက်ကစားမယ်" to "END TURN  •  RUN AI"),
            "auto_save" to ("အလှည့်တိုင်း အလိုအလျောက် သိမ်းဆည်းမည်" to "Game state is saved automatically each turn"),
            "player_nation" to ("ကစားမည့်နိုင်ငံ" to "PLAYER NATION"),
            "capital" to ("မြို့တော်" to "Capital"),
            "population" to ("လူဦးရေ" to "Population"),
            "government" to ("အစိုးရစနစ်" to "Government"),
            "leader" to ("ခေါင်းဆောင်" to "Leader"),
            "gdp" to ("GDP" to "GDP"),
            "area" to ("ဧရိယာ" to "Area"),
            "modules" to ("အဓိကစနစ်များ" to "COMMAND MODULES"),
            "finance" to ("ဘဏ္ဍာရေး အခြေအနေ" to "NATIONAL FINANCE"),
            "treasury" to ("ဘဏ္ဍာငွေ" to "Treasury"),
            "stability" to ("တည်ငြိမ်မှု" to "Stability"),
            "news" to ("ကမ္ဘာ့သတင်း" to "WORLD NEWS"),
            "no_news" to ("သတင်းအသစ် မရှိသေးပါ။" to "No events recorded yet."),
            "requirements" to ("ဒီဇိုင်းစည်းမျဉ်း ၅၉ ခု" to "59 DESIGN REQUIREMENTS"),
            "requirements_desc" to ("သတ်မှတ်ထားသော စည်းမျဉ်းအားလုံးကို စစ်ဆေးရန် စာရင်းထဲ ထည့်ထားသည်။" to "All 59 agreed requirements are registered in the project checklist."),
            "save" to ("ဂိမ်းသိမ်းမယ်" to "SAVE GAME"),
            "systems" to ("အော့ဖ်လိုင်း တစ်ဦးတည်းကစားမှု" to "OFFLINE SINGLE PLAYER"),
            "sample_data" to ("ဒေတာလွှမ်းခြုံမှု" to "DATA COVERAGE"),
            "data_status" to ("ကမ္ဘာ့ဒေတာအခြေအနေ" to "WORLD DATA STATUS"),
            "data_incomplete" to ("၁၉၄ နိုင်ငံအတွက် ၂၀၂၆-၀၁-၂၂ Factbook ဒေတာပါဝင်သည်။ ပါလက်စတိုင်းနှင့် ၂၀၂၆ နောက်ပိုင်း အပြောင်းအလဲများကို ထပ်မံစစ်ဆေးရန် လိုသည်။" to "Factbook snapshot covers 194 countries as of 2026-01-22; Palestine and later 2026 changes still need verification."),
            "countries_loaded" to ("နိုင်ငံများ ထည့်သွင်းပြီး" to "COUNTRIES LOADED"),
            "population_source" to ("လူဦးရေဒေတာ" to "POPULATION DATA"),
            "gdp_source" to ("GDP ဒေတာ" to "GDP DATA"),
            "forecast_source" to ("စီးပွားရေးခန့်မှန်းချက်" to "ECONOMIC FORECAST"),
            "political_source" to ("နိုင်ငံရေးဒေတာ" to "POLITICAL DATA"),
            "head_of_state" to ("နိုင်ငံ့အကြီးအကဲ" to "HEAD OF STATE"),
            "head_of_government" to ("အစိုးရအကြီးအကဲ" to "HEAD OF GOVERNMENT"),
            "political_parties" to ("နိုင်ငံရေးပါတီများ" to "POLITICAL PARTIES"),
            "military_data" to ("စစ်ရေးအချက်အလက်" to "MILITARY DATA")
        )
        val pair = values[key] ?: return key
        return if (my) pair.first else pair.second
    }
}
