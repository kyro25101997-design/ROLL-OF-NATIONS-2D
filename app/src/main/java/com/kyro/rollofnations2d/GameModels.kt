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
    val nextElectionDate: String = "",
    val militaryBranches: String = "",
    val militaryPersonnel: String = "",
    val militaryExpenditures: String = "",
    val militaryEquipment: String = "",
    val militaryServiceAge: String = "",
    val militaryDeployments: String = ""
) {
    /** FlagCDN image URL derived from ISO alpha-2; emoji remains the offline fallback. */
    val flagImageUrl: String? get() = FlagCdn.url(iso2)
}

fun Country.displayName(language: String): String =
    if (language == "my" && nameMy.isNotBlank()) nameMy else name

fun Country.displayGovernment(language: String): String {
    if (language != "my") return government
    if (id == "PSE") return "ကုလသမဂ္ဂအဖွဲ့ဝင်မဟုတ်သော လေ့လာသူနိုင်ငံ၊ ပါလက်စတိုင်းအာဏာပိုင်အဖွဲ့က အနောက်ဘက်ကမ်းဒေသအချို့ကို ကိုယ်ပိုင်အုပ်ချုပ်သည်"
    val g = government.lowercase()
    return when {
        "military regime" in g -> "စစ်အုပ်ချုပ်ရေးစနစ်"
        "communist party-led" in g -> "ကွန်မြူနစ်ပါတီဦးဆောင်သည့်စနစ်"
        "federal presidential republic" in g -> "ဖက်ဒရယ်သမ္မတစနစ်"
        "presidential republic" in g -> "သမ္မတစနစ်သမ္မတနိုင်ငံ"
        "federal parliamentary republic" in g -> "ဖက်ဒရယ်ပါလီမန်သမ္မတနိုင်ငံ"
        "parliamentary republic" in g -> "ပါလီမန်သမ္မတနိုင်ငံ"
        "semi-presidential" in g -> "တစ်ဝက်သမ္မတစနစ်"
        "constitutional monarchy" in g -> "ဖွဲ့စည်းပုံအခြေခံဥပဒေပါ ဘုရင်စနစ်"
        "absolute monarchy" in g -> "အကြွင်းမဲ့ဘုရင်စနစ်"
        "federation of monarchies" in g -> "ဘုရင်နိုင်ငံများ ဖက်ဒရေးရှင်း"
        "one-party" in g -> "တစ်ပါတီစနစ်"
        "parliamentary democracy" in g -> "ပါလီမန်ဒီမိုကရေစီစနစ်"
        "federal republic" in g -> "ဖက်ဒရယ်သမ္မတနိုင်ငံ"
        "republic" in g -> "သမ္မတနိုင်ငံ"
        "monarchy" in g -> "ဘုရင်စနစ်"
        else -> government
    }
}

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
    val schemaVersion: Int = 4,
    val worldDataYear: Int = 2026,
    val worldDataSource: String = "UN WPP 2024; World Bank WDI; IMF WEO Oct 2026; CIA Factbook 2026-01-22; Palestine Presidency/PMO 2026; CLDR; ODbL country metadata",
    val worldDataStatus: String = "195_COUNTRIES_CORE_DATA_195_LEADERS_PARTIAL_POLITICS"
) {
    val playerCountry: Country? get() = countries.firstOrNull { it.id == playerCountryId }
}

/** Complete 195-country baseline. */
object CountryCatalog {
    fun starterCountries(): List<Country> = WorldPoliticalData.applyAll(WorldCountryData.countries)
}

data class TurnDate(val year:Int,val month:Int,val turn:Int)

object TurnCalendar {
    private val supportedLengths = setOf(1,3,6,12)
    fun advance(year:Int,month:Int,turn:Int,months:Int):TurnDate {
        val step=if(months in supportedLengths) months else 1
        val total=(month.coerceIn(1,12)-1)+step
        return TurnDate((year.coerceIn(1,9999)+total/12).coerceAtMost(9999),total%12+1,turn+1)
    }
}

object CountrySaveMigration {
    fun merge(defaults:List<Country>,saved:List<Country>):List<Country> {
        if(saved.isEmpty()) return defaults
        val savedById=saved.associateBy { it.id }
        val defaultIds=defaults.map { it.id }.toSet()
        val hasFullCountrySet=defaultIds.all { savedById.containsKey(it) }
        val merged=defaults.map { base ->
            savedById[base.id]?.let { old ->
                base.copy(
                    population=if(hasFullCountrySet) old.population.coerceAtLeast(0L) else base.population,
                    gdpBillions=if(hasFullCountrySet) old.gdpBillions.coerceAtLeast(0.0) else base.gdpBillions,
                    treasuryBillions=old.treasuryBillions.coerceAtLeast(0.0),
                    stability=old.stability.coerceIn(0,100),
                    happiness=old.happiness.coerceIn(0,100),
                    ownerId=old.ownerId.ifBlank { base.ownerId }
                )
            } ?: base
        }
        return merged + saved.filter { it.id !in defaultIds }
    }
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
        "Separate financial dashboard","Separate diplomatic dashboard","Capital marker and capture effects on politics and economy","Headquarters relocation",
        "National institutions and headquarters construction","Conquered-territory ownership display",
        "Negotiated peace terms and war outcomes","Elections and leadership transitions",
        "Elections for player and AI nations","Current political parties and party counts",
        "Births, deaths, migration and displacement","Citizenship, naturalization and civil rights",
        "Schools, universities and research institutes","Hospitals, health systems and epidemic response",
        "Agriculture, food production and supply","Natural resources, mining and exports",
        "Environment, forests and climate policy","Electricity generation, grid and energy security"
    ).mapIndexed { index, title -> RuleInfo(index + 1, title, "Design requirement ${index + 1}") }
    private val titlesMy = listOf(
        "အလှည့်စနစ်နှင့် AI အလှည့်အစီအစဉ်",
        "ကမ္ဘာ့မြေပုံ၊ နယ်နိမိတ်၊ နိုင်ငံရွေးချယ်မှုနှင့် ချဲ့/ချုံ့",
        "၂၀၂၆ နိုင်ငံရေး၊ စီးပွားရေးနှင့် စစ်ရေးအခြေခံဒေတာ",
        "မည်သည့်နိုင်ငံကိုမဆို ရွေးချယ်ကစားနိုင်ခြင်း",
        "နိုင်ငံအလိုက် စတင်အခြေအနေစာရင်း",
        "၂၀၂၆ နိုင်ငံ့ခေါင်းဆောင်များ",
        "ခေါင်းဆောင်ဗဟိုပြု အုပ်ချုပ်ရေး",
        "လက်ရှိအစိုးရစနစ်ကို ထိန်းသိမ်းခြင်း",
        "စစ်တပ်ကို ကိုယ်တိုင် သို့မဟုတ် AI ဖြင့် ကွပ်ကဲခြင်း",
        "စစ်ကြေညာမှုကို တရားဝင်လုပ်ဆောင်ခြင်း",
        "နိုင်ငံတကာ၏ အခြေအနေအလိုက် တုံ့ပြန်မှု",
        "သံတမန်ရေး၊ စာချုပ်၊ မဟာမိတ်နှင့် ငြိမ်းချမ်းရေး",
        "နိုင်ငံ့စီးပွားရေး၊ အခွန်၊ ဘတ်ဂျက်နှင့် ကုန်သွယ်ရေး",
        "လူဦးရေ၊ အလုပ်အကိုင်နှင့် လူနေမှုအဆင့်",
        "နည်းပညာ၊ စက်မှု၊ စွမ်းအင်နှင့် သယ်ယူပို့ဆောင်ရေး",
        "ပြည်တွင်းနိုင်ငံရေး၊ တည်ငြိမ်မှုနှင့် မငြိမ်သက်မှု",
        "အလှည့်ကြာချိန် ၁၊ ၃၊ ၆၊ ၁၂ လ",
        "ကမ္ဘာ့နိုင်ငံအားလုံးကို အုပ်စိုးနိုင်ရေး အနိုင်ရစည်းမျဉ်း",
        "သိမ်းပိုက်နယ်မြေ ပေါင်းစည်းခြင်း သို့မဟုတ် လက်အောက်ခံနိုင်ငံထားခြင်း",
        "မြို့တည်ဆောက်ရေးနှင့် စီမံခန့်ခွဲမှု",
        "သယ်ယူပို့ဆောင်ရေး၊ ကုန်သွယ်ရေးလမ်းကြောင်းနှင့် ထောက်ပံ့ရေး",
        "ထောက်လှမ်းရေးနှင့် လျှို့ဝှက်စစ်ဆင်ရေး",
        "သဘာဝဘေးအန္တရာယ်နှင့် ကမ္ဘာ့ဖြစ်ရပ်များ",
        "အလှည့်တိုင်း အလိုအလျောက်သိမ်းဆည်းပြီး ပြန်လည်စတင်နိုင်ခြင်း",
        "အင်တာနက်မလိုသော တစ်ဦးတည်းကစားမှုနှင့် AI နိုင်ငံများ",
        "2D မြေပုံ၊ ချဲ့/ချုံ့၊ ရွှေ့ခြင်းနှင့် အသေးစိတ်မြင်ကွင်း",
        "အုပ်ချုပ်ရေးဒေသ၊ ခရိုင်နှင့် မြို့နယ်များ",
        "ကြည်းတပ်၊ ရေတပ်၊ လေတပ်၊ တပ်ဖွဲ့နှင့် အခြေစိုက်စခန်း",
        "တပ်သားစုဆောင်းခြင်းနှင့် စစ်လက်နက်ထုတ်လုပ်ခြင်း",
        "လေ့ကျင့်ရေး၊ စိတ်ဓာတ်၊ အတွေ့အကြုံနှင့် အသင့်အနေအထား",
        "လက်ရှိနိုင်ငံတော်အလံနှင့် သင်္ကေတများ",
        "နိုင်ငံတကာအဖွဲ့အစည်းနှင့် အဖွဲ့ဝင်နိုင်ငံများ",
        "မြန်မာ/အင်္ဂလိပ် ဘာသာပြောင်းနိုင်ခြင်း",
        "တေးဂီတ၊ ပတ်ဝန်းကျင်အသံနှင့် အသံအတိုးအကျယ်ထိန်းချုပ်မှု",
        "အသေးစိတ် 2D စစ်ရေးမြေပုံ",
        "စိတ်ကြိုက်ခက်ခဲမှုနှင့် AI ဆက်တင်များ",
        "မြေပုံပေါ်ထိပြီး နိုင်ငံရွေးချယ်ခြင်း",
        "နိုင်ငံအချက်အလက်၊ ခေါင်းဆောင်၊ မြို့တော်နှင့် စာရင်းများ",
        "သတင်းစာပုံစံ ကမ္ဘာ့သတင်း",
        "မြေပုံပေါ်တွင် နိုင်ငံအလံများပြသခြင်း",
        "သီးခြား စစ်ရေးထိန်းချုပ်ခန်း",
        "သီးခြား ဘဏ္ဍာရေးထိန်းချုပ်ခန်း",
        "သီးခြား သံတမန်ရေးထိန်းချုပ်ခန်း",
        "မြို့တော်အမှတ်အသားနှင့် သိမ်းပိုက်မှု၏ နိုင်ငံရေး/စီးပွားရေးသက်ရောက်မှု","ဌာနချုပ်နေရာပြောင်းရွှေ့နိုင်ခြင်း",
        "နိုင်ငံ့အဖွဲ့အစည်းနှင့် ဌာနချုပ် တည်ဆောက်ခြင်း",
        "သိမ်းပိုက်နယ်မြေပိုင်ဆိုင်မှု ပြသခြင်း",
        "ငြိမ်းချမ်းရေးသဘောတူညီချက်နှင့် စစ်ပွဲရလဒ်",
        "ရွေးကောက်ပွဲနှင့် ခေါင်းဆောင်အပြောင်းအလဲ",
        "Player နှင့် AI နိုင်ငံများ၏ ရွေးကောက်ပွဲ",
        "လက်ရှိနိုင်ငံရေးပါတီများနှင့် ပါတီအရေအတွက်",
        "မွေးဖွား၊ သေဆုံး၊ ရွှေ့ပြောင်းနှင့် ဒုက္ခသည်",
        "နိုင်ငံသားဖြစ်မှု၊ သဘာဝခံယူမှုနှင့် အခွင့်အရေး",
        "ကျောင်း၊ တက္ကသိုလ်နှင့် သုတေသနဌာန",
        "ဆေးရုံ၊ ကျန်းမာရေးနှင့် ကပ်ရောဂါတုံ့ပြန်မှု",
        "စိုက်ပျိုးရေး၊ အစားအစာထုတ်လုပ်မှုနှင့် ထောက်ပံ့ရေး",
        "သဘာဝသယံဇာတ၊ သတ္တုတူးဖော်ရေးနှင့် တင်ပို့မှု",
        "ပတ်ဝန်းကျင်၊ သစ်တောနှင့် ရာသီဥတုမူဝါဒ",
        "လျှပ်စစ်ထုတ်လုပ်မှု၊ မဟာဓာတ်အားလိုင်းနှင့် စွမ်းအင်လုံခြုံရေး"
    )
    fun displayTitle(rule: RuleInfo, language: String): String =
        if (language == "my") titlesMy.getOrElse(rule.number - 1) { rule.title } else rule.title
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
            "data_incomplete" to ("နိုင်ငံ ၁၉၅ ခု၏ အခြေခံဒေတာပါဝင်သည်။ ပါလက်စတိုင်းအချက်အလက်အချို့ကို သီးခြားရင်းမြစ်ဖြင့် ဖြည့်ထားပြီး ၂၀၂၆ နောက်ပိုင်း အပြောင်းအလဲများကို ထပ်စစ်ရန်လိုသည်။" to "Core data covers all 195 countries; Palestine uses a partial separate source and later 2026 changes still need review."),
            "countries_loaded" to ("နိုင်ငံများ ထည့်သွင်းပြီး" to "COUNTRIES LOADED"),
            "population_source" to ("လူဦးရေဒေတာ" to "POPULATION DATA"),
            "gdp_source" to ("GDP ဒေတာ" to "GDP DATA"),
            "forecast_source" to ("စီးပွားရေးခန့်မှန်းချက်" to "ECONOMIC FORECAST"),
            "political_source" to ("နိုင်ငံရေးဒေတာ" to "POLITICAL DATA"),
            "head_of_state" to ("နိုင်ငံ့အကြီးအကဲ" to "HEAD OF STATE"),
            "head_of_government" to ("အစိုးရအကြီးအကဲ" to "HEAD OF GOVERNMENT"),
            "political_parties" to ("နိုင်ငံရေးပါတီများ" to "POLITICAL PARTIES"),
            "military_data" to ("စစ်ရေးအချက်အလက်" to "MILITARY DATA"),
            "data_pending" to ("ဒေတာ မရရှိသေးပါ" to "Data pending"),
            "not_available" to ("မရရှိသေးပါ" to "Unavailable"),
            "module_world_map" to ("ကမ္ဘာ့မြေပုံ" to "WORLD MAP"),
            "module_world_map_desc" to ("နိုင်ငံအားလုံး၊ နယ်နိမိတ်နှင့် အပြန်အလှန်မြေပုံ" to "All countries, borders and interactive map"),
            "module_military" to ("စစ်ရေး" to "MILITARY"),
            "module_military_desc" to ("ကြည်း၊ ရေ၊ လေတပ်၊ အသင့်အနေအထားနှင့် စစ်ဆင်ရေး" to "Army, Navy, Air Force, readiness and operations"),
            "module_finance" to ("ဘဏ္ဍာရေးနှင့် စီးပွားရေး" to "FINANCE & ECONOMY"),
            "module_finance_desc" to ("ဘဏ္ဍာငွေ၊ ဝင်ငွေ၊ အသုံးစရိတ်၊ ကြွေးမြီနှင့် ကုန်သွယ်ရေး" to "Treasury, revenue, expenses, debt and trade"),
            "module_diplomacy" to ("သံတမန်ရေး" to "DIPLOMACY"),
            "module_diplomacy_desc" to ("မဟာမိတ်၊ စာချုပ်၊ ဆက်ဆံရေးနှင့် အဖွဲ့အစည်းများ" to "Alliances, treaties, relations and organizations"),
            "module_society" to ("လူမှုရေး" to "SOCIETY"),
            "module_society_desc" to ("လူဦးရေ၊ ပညာရေး၊ ကျန်းမာရေးနှင့် နိုင်ငံသားဖြစ်မှု" to "Population, education, healthcare and citizenship"),
            "module_production" to ("ထုတ်လုပ်ရေးနှင့် စွမ်းအင်" to "PRODUCTION & ENERGY"),
            "module_production_desc" to ("စားနပ်ရိက္ခာ၊ သယံဇာတ၊ လျှပ်စစ်နှင့် ပတ်ဝန်းကျင်" to "Food, resources, electricity and environment"),
            "module_politics" to ("နိုင်ငံရေးနှင့် သတင်း" to "POLITICS & NEWS"),
            "module_politics_desc" to ("ရွေးကောက်ပွဲ၊ တည်ငြိမ်မှု၊ ကမ္ဘာ့ဖြစ်ရပ်နှင့် သတင်းခေါင်းစဉ်" to "Elections, stability, world events and headlines"),
            "administrative" to ("အုပ်ချုပ်ရေးနယ်မြေ" to "ADMINISTRATIVE DIVISIONS"),
            "legislature" to ("လွှတ်တော်" to "LEGISLATURE"),
            "next_election" to ("နောက်လာမည့် ရွေးကောက်ပွဲ" to "NEXT ELECTION"),
            "military_personnel" to ("စစ်မှုထမ်းအင်အား" to "MILITARY PERSONNEL"),
            "military_spending" to ("စစ်ရေးအသုံးစရိတ်" to "MILITARY EXPENDITURE"),
            "military_equipment" to ("စစ်လက်နက်ပစ္စည်း" to "MILITARY EQUIPMENT"),
            "turn_label" to ("အလှည့်" to "TURN"),
            "world_data_partial" to ("ကမ္ဘာ့ဒေတာ ၁၉၅ နိုင်ငံ ထည့်သွင်းပြီး၊ အချို့အချက်အလက်များ အတည်ပြုရန်ကျန်ရှိသည်" to "195-country baseline loaded; some fields remain unverified")
        )
        val pair = values[key] ?: return key
        return if (my) pair.first else pair.second
    }
}
