package com.kyro.rollofnations2d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background=Color(0xFF101511)
private val Panel=Color(0xFF1B241D)
private val Accent=Color(0xFF9BAF75)
private val Muted=Color(0xFF9AA69A)

class MainActivity:ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val engine=GameEngine(this)
        setContent {
            var state by remember { mutableStateOf(engine.load()) }
            MaterialTheme {
                AppLanguageProvider(state.language) {
                    Surface(Modifier.fillMaxSize(),color=Background) {
                        CommandScreen(state,
                            onAdvance={state=engine.advanceTurn(state)},
                            onTurnLength={state=engine.setTurnLength(state,it)},
                            onLanguage={state=engine.setLanguage(state,it)},
                            onSelectCountry={state=engine.selectCountry(state,it)},
                            onSave={engine.save(state)})
                    }
                }
            }
        }
    }
}

@Composable private fun CommandScreen(
    state:GameState,onAdvance:()->Unit,onTurnLength:(Int)->Unit,
    onLanguage:(String)->Unit,onSelectCountry:(String)->Unit,onSave:()->Unit
) {
    val my=state.language=="my"
    fun t(key:String)=CoreStrings.text(state.language,key)
    val context = LocalContext.current
    val translations = remember(context) { PoliticalTranslationStore.load(context) }
    val player=state.playerCountry ?: state.countries.firstOrNull() ?: CountryCatalog.starterCountries().first()
    var countryMenu by remember { mutableStateOf(false) }
    fun political(field: String, value: String): String =
        PoliticalTranslationStore.text(translations, player.id, field, value, state.language)

    Column(Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()) {
            Column {
                LocalizedText("ROLL OF NATIONS",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                LocalizedText(if(my) "၂D ကမ္ဘာ့မဟာဗျူဟာ  •  အခြေခံစနစ်" else "2D WORLD STRATEGY  •  CORE FOUNDATION",color=Accent,fontSize=10.sp,fontWeight=FontWeight.Bold)
            }
            TextButton(onClick={onLanguage(if(my) "en" else "my")}) {
                LocalizedText(if(my) "မြန်မာ" else "EN / MY",color=Accent,fontWeight=FontWeight.Bold)
            }
        }
        PanelCard {
            LocalizedText(t("world_status"),color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
            LocalizedText("${state.year}  •  ${state.month.toString().padStart(2,'0')}  •  ${t("turn_label")} ${state.turn}",
                color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)
            LocalizedText(t("turn_length"),color=Muted,fontSize=10.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                listOf(1,3,6,12).forEach { m ->
                    FilterChip(selected=state.turnMonths==m,onClick={onTurnLength(m)},
                        label={LocalizedText(if(m==12) "1Y" else "${m}M")})
                }
            }
            Button(onClick=onAdvance,modifier=Modifier.fillMaxWidth(),
                colors=ButtonDefaults.buttonColors(containerColor=Accent)) {
                LocalizedText(t("end_turn"),color=Color(0xFF101510),fontWeight=FontWeight.Black)
            }
            LocalizedText(t("auto_save"),color=Muted,fontSize=10.sp)
        }
        PanelCard {
            LocalizedText(t("player_nation"),color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
            Box {
                TextButton(onClick={countryMenu=true}) {
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                        CountryFlag(player,Modifier.size(34.dp,24.dp))
                        LocalizedText("${player.displayName(state.language)}  ▾",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
                    }
                }
                DropdownMenu(expanded=countryMenu,onDismissRequest={countryMenu=false}) {
                    state.countries.forEach { c ->
                        DropdownMenuItem(text={
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                CountryFlag(c,Modifier.size(28.dp,21.dp))
                                LocalizedText(c.displayName(state.language))
                            }
                        },onClick={
                            countryMenu=false
                            onSelectCountry(c.id)
                        })
                    }
                }
            }
            LocalizedText("တရားဝင်အမည်: ${player.officialName}  •  ဒေသ: ${player.region} / ${player.subregion}",
                color=Muted,fontSize=10.sp)
            LocalizedText("${t("capital")}: ${player.capital}  •  ${t("population")}: ${player.population}",
                color=Muted,fontSize=11.sp)
            LocalizedText("ငွေကြေး: ${player.currencyName} (${player.currency})  •  ဘာသာစကား: ${player.languages.joinToString(", ")}",
                color=Muted,fontSize=10.sp)
            LocalizedText("ဖုန်းကုဒ်: ${player.callingCode}  •  တည်နေရာ: ${player.latitude ?: "—"}, ${player.longitude ?: "—"}  •  ကုန်းတွင်းပိတ်: ${if(player.landlocked) "ဟုတ်" else "မဟုတ်"}",
                color=Muted,fontSize=10.sp)
            LocalizedText("နယ်နိမိတ်ချင်း ထိစပ်သောနိုင်ငံများ: ${player.borders.joinToString(", ").ifBlank { t("not_available") }}",
                color=Muted,fontSize=10.sp)
            LocalizedText("${t("government")}: ${political("governmentType", player.government)}  •  ${t("leader")}: ${political("headOfGovernment", player.leader)}",
                color=Muted,fontSize=10.sp)
            LocalizedText("${t("head_of_state")}: ${political("headOfState", player.headOfState).ifBlank { t("data_pending") }}",
                color=Muted,fontSize=10.sp)
            LocalizedText("${t("head_of_government")}: ${political("headOfGovernment", player.headOfGovernment).ifBlank { t("data_pending") }}",
                color=Muted,fontSize=10.sp)
            LocalizedText("${t("political_parties")}: ${political("politicalParties", player.politicalParties).ifBlank { t("data_pending") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("${t("administrative")}: ${political("administrativeDivisions", player.administrativeDivisions).ifBlank { t("data_pending") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("${t("legislature")}: ${political("legislature", player.legislature).ifBlank { t("data_pending") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("ရွေးကောက်ပွဲနောက်ဆုံးကျင်းပသည့်ရက်: ${political("mostRecentElectionDate", player.mostRecentElectionDate).ifBlank { t("not_available") }}",
                color=Muted,fontSize=9.sp)
            if(player.nextElectionDate.isNotBlank()) LocalizedText("${t("next_election")}: ${player.nextElectionDate}",
                color=Accent,fontSize=9.sp)
            LocalizedText("${t("military_data")}: ${political("militaryBranches", player.militaryBranches).ifBlank { t("data_pending") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("${t("military_personnel")}: ${political("militaryPersonnel", player.militaryPersonnel).ifBlank { t("not_available") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("${t("military_spending")}: ${political("militaryExpenditures", player.militaryExpenditures).ifBlank { t("not_available") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("${t("military_equipment")}: ${political("militaryEquipment", player.militaryEquipment).ifBlank { t("not_available") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("စစ်မှုထမ်းအသက်နှင့် စည်းမျဉ်း: ${political("militaryServiceAge", player.militaryServiceAge).ifBlank { t("not_available") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("ပြည်ပတပ်ဖြန့်ချထားမှု: ${political("militaryDeployments", player.militaryDeployments).ifBlank { t("not_available") }}",
                color=Muted,fontSize=9.sp)
            LocalizedText("မွေးဖွားမှု: ${player.births2026}  •  သေဆုံးမှု: ${player.deaths2026}  •  အသားတင်ရွှေ့ပြောင်းမှု: ${player.netMigration2026}",
                color=Muted,fontSize=10.sp)
            LocalizedText("မွေးဖွားနှုန်း: ${player.fertilityRate2026 ?: "—"}  •  ပျမ်းမျှသက်တမ်း: ${player.lifeExpectancy2026 ?: "—"}  •  အလယ်အသက်: ${player.medianAge2026 ?: "—"}",
                color=Muted,fontSize=10.sp)
            LocalizedText("စီးပွားရေးတိုးတက်မှုခန့်မှန်းချက်: ${player.gdpGrowthForecast2026 ?: "—"}%  •  ငွေဖောင်းပွမှု: ${player.inflationForecast2026 ?: "—"}%",
                color=Muted,fontSize=10.sp)
            LocalizedText("${t("gdp")}: ${if(player.gdpDataYear>0) "$ ${player.gdpBillions}B" else t("not_available")}  •  ${t("area")}: ${player.areaKm2} km²",
                color=Muted,fontSize=11.sp)
            LocalizedText("${t("sample_data")}: POP/GDP ${player.populationDataYear}/${if(player.gdpDataYear>0) player.gdpDataYear else t("not_available")}",
                color=Accent,fontSize=9.sp)
            LocalizedText("${t("population_source")}: UN WPP 2024 • 2026 medium projection",
                color=Muted,fontSize=9.sp)
            LocalizedText("${t("gdp_source")}: World Bank WDI • ${if(player.gdpDataYear>0) player.gdpDataYear else t("not_available")}",
                color=Muted,fontSize=9.sp)
            LocalizedText("${t("forecast_source")}: IMF WEO • ${if(player.forecastDataYear>0) player.forecastDataYear else t("not_available")}",
                color=Muted,fontSize=9.sp)
            LocalizedText("${t("political_source")}: ${if(player.politicalDataStatus=="unverified") t("data_pending") else "Factbook • 2026-01-22"} • ${player.politicalDataYear}",
                color=Accent,fontSize=9.sp)
            LocalizedText(player.politicalDataSource.ifBlank { t("data_pending") },
                color=Muted,fontSize=9.sp)
        }
        WorldMapPanel(
            language = state.language,
            selectedCountryId = player.id,
            onCountrySelected = onSelectCountry
        )
        LocalizedText(t("modules"),color=Accent,fontSize=12.sp,fontWeight=FontWeight.Bold)
        ModuleCard(t("module_world_map"),t("module_world_map_desc"))
        ModuleCard(t("module_military"),t("module_military_desc"))
        ModuleCard(t("module_finance"),t("module_finance_desc"))
        ModuleCard(t("module_diplomacy"),t("module_diplomacy_desc"))
        ModuleCard(t("module_society"),t("module_society_desc"))
        ModuleCard(t("module_production"),t("module_production_desc"))
        PanelCard {
            LocalizedText(t("finance"),color=Accent,fontWeight=FontWeight.Bold)
            LocalizedText("${t("treasury")}: $ ${player.treasuryBillions}B",color=Color.White,fontSize=13.sp)
            LocalizedText("${t("gdp")}: ${if(player.gdpDataYear>0) "$ ${player.gdpBillions}B" else t("not_available")}  •  ${t("stability")}: ${player.stability}/100",
                color=Muted,fontSize=11.sp)
            LocalizedText("${t("population")}: ${player.population}",color=Muted,fontSize=11.sp)
        }
        ModuleCard(t("module_politics"),t("module_politics_desc"))
        PanelCard {
            LocalizedText(t("news"),color=Accent,fontWeight=FontWeight.Bold)
            if(state.events.isEmpty()) LocalizedText(t("no_news"),color=Muted,fontSize=11.sp)
            state.events.takeLast(5).reversed().forEach {
                LocalizedText("${it.title} — ${it.detail}",color=Color(0xFFD7DED3),fontSize=10.sp)
            }
        }
        PanelCard {
            LocalizedText(t("data_status"),color=Accent,fontWeight=FontWeight.Bold)
            LocalizedText("${state.worldDataYear} • ${if(state.worldDataStatus.contains("PARTIAL")) t("world_data_partial") else t("data_pending")}",color=Color.White,fontSize=12.sp)
            LocalizedText(state.worldDataSource,color=Muted,fontSize=10.sp)
            LocalizedText(t("data_incomplete"),color=Accent,fontSize=10.sp)
        }
        PanelCard {
            LocalizedText(t("requirements"),color=Accent,fontWeight=FontWeight.Bold)
            LocalizedText(t("requirements_desc"),color=Muted,fontSize=11.sp)
            RuleCatalog.all.forEach { rule ->
                LocalizedText("${rule.number.toString().padStart(2,'0')}. ${RuleCatalog.displayTitle(rule,state.language)}",
                    color=Color(0xFFD7DED3),fontSize=10.sp)
            }
        }
        OutlinedButton(onClick=onSave,modifier=Modifier.fillMaxWidth()) {
            LocalizedText(t("save"),color=Accent)
        }
        LocalizedText("${t("systems")}  •  ${state.countries.size} ${t("countries_loaded")}",color=Muted,fontSize=9.sp)
    }
}

@Composable private fun CountryFlag(country:Country,modifier:Modifier=Modifier) {
    SubcomposeAsyncImage(
        model=country.flagImageUrl,
        contentDescription="${country.name} flag",
        modifier=modifier,
        contentScale=ContentScale.Fit,
        loading={ LocalizedText(country.flag) },
        error={ LocalizedText(country.flag) },
        success={ SubcomposeAsyncImageContent() }
    )
}

@Composable private fun PanelCard(content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(15.dp)).padding(15.dp),
        verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
}
@Composable private fun ModuleCard(title:String,description:String) {
    Row(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(11.dp)).padding(14.dp),
        verticalAlignment=Alignment.CenterVertically) {
        Column {
            LocalizedText(title,color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold)
            LocalizedText(description,color=Muted,fontSize=10.sp)
        }
    }
}
