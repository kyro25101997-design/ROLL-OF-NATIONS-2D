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

@Composable private fun CommandScreen(
    state:GameState,onAdvance:()->Unit,onTurnLength:(Int)->Unit,
    onLanguage:(String)->Unit,onSelectCountry:(String)->Unit,onSave:()->Unit
) {
    val my=state.language=="my"
    fun t(key:String)=CoreStrings.text(state.language,key)
    val player=state.playerCountry ?: state.countries.firstOrNull() ?: CountryCatalog.starterCountries().first()
    var countryMenu by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()) {
            Column {
                Text("ROLL OF NATIONS",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                Text("2D WORLD STRATEGY  •  CORE FOUNDATION",color=Accent,fontSize=10.sp,fontWeight=FontWeight.Bold)
            }
            TextButton(onClick={onLanguage(if(my) "en" else "my")}) {
                Text(if(my) "မြန်မာ" else "EN / MY",color=Accent,fontWeight=FontWeight.Bold)
            }
        }
        PanelCard {
            Text(t("world_status"),color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
            Text("${state.year}  •  ${state.month.toString().padStart(2,'0')}  •  TURN ${state.turn}",
                color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)
            Text(t("turn_length"),color=Muted,fontSize=10.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                listOf(1,3,6,12).forEach { m ->
                    FilterChip(selected=state.turnMonths==m,onClick={onTurnLength(m)},
                        label={Text(if(m==12) "1Y" else "${m}M")})
                }
            }
            Button(onClick=onAdvance,modifier=Modifier.fillMaxWidth(),
                colors=ButtonDefaults.buttonColors(containerColor=Accent)) {
                Text(t("end_turn"),color=Color(0xFF101510),fontWeight=FontWeight.Black)
            }
            Text(t("auto_save"),color=Muted,fontSize=10.sp)
        }
        PanelCard {
            Text(t("player_nation"),color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
            Box {
                TextButton(onClick={countryMenu=true}) {
                    Text("${player.flag}  ${player.displayName(state.language)}  ▾",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
                }
                DropdownMenu(expanded=countryMenu,onDismissRequest={countryMenu=false}) {
                    state.countries.forEach { c ->
                        DropdownMenuItem(text={Text("${c.flag}  ${c.displayName(state.language)}")},onClick={
                            countryMenu=false
                            onSelectCountry(c.id)
                        })
                    }
                }
            }
            Text("${t("capital")}: ${player.capital}  •  ${t("population")}: ${player.population}",
                color=Muted,fontSize=11.sp)
            Text("${t("government")}: ${player.government}  •  ${t("leader")}: ${player.leader}",
                color=Muted,fontSize=10.sp)
            Text("${t("head_of_state")}: ${player.headOfState.ifBlank { "Data pending" }}",
                color=Muted,fontSize=10.sp)
            Text("${t("head_of_government")}: ${player.headOfGovernment.ifBlank { "Data pending" }}",
                color=Muted,fontSize=10.sp)
            Text("${t("political_parties")}: ${player.politicalParties.ifBlank { "Data pending" }.take(220)}",
                color=Muted,fontSize=9.sp)
            Text("${t("military_data")}: ${player.militaryBranches.ifBlank { "Data pending" }.take(180)}",
                color=Muted,fontSize=9.sp)
            Text("${t("gdp")}: $ ${player.gdpBillions}B  •  ${t("area")}: ${player.areaKm2} km²",
                color=Muted,fontSize=11.sp)
            Text("${t("sample_data")}: ${player.dataStatus.uppercase()}  •  POP/GDP: ${player.populationDataYear}/${if(player.gdpDataYear>0) player.gdpDataYear else "N/A"}",
                color=Accent,fontSize=9.sp)
            Text("${t("population_source")}: UN WPP 2024 • 2026 medium projection",
                color=Muted,fontSize=9.sp)
            Text("${t("gdp_source")}: World Bank WDI • ${if(player.gdpDataYear>0) player.gdpDataYear else "Unavailable"}",
                color=Muted,fontSize=9.sp)
            Text("${t("forecast_source")}: IMF WEO • ${if(player.forecastDataYear>0) player.forecastDataYear else "Unavailable"}",
                color=Muted,fontSize=9.sp)
            Text("${t("political_source")}: ${player.politicalDataStatus.uppercase()} • ${player.politicalDataYear}",
                color=Accent,fontSize=9.sp)
            Text(player.politicalDataSource.ifBlank { "Political data not verified" },
                color=Muted,fontSize=9.sp)
        }
        Text(t("modules"),color=Accent,fontSize=12.sp,fontWeight=FontWeight.Bold)
        ModuleCard("WORLD MAP","Country dataset and interactive map integration pending")
        ModuleCard("MILITARY","Army / Navy / Air Force • readiness • operations")
        ModuleCard("FINANCE & ECONOMY","Treasury • revenue • expenses • debt • trade")
        ModuleCard("DIPLOMACY","Alliances • treaties • relations • organizations")
        ModuleCard("SOCIETY","Population • education • healthcare • citizenship")
        ModuleCard("PRODUCTION & ENERGY","Food • resources • electricity • environment")
        PanelCard {
            Text(t("finance"),color=Accent,fontWeight=FontWeight.Bold)
            Text("${t("treasury")}: $ ${player.treasuryBillions}B",color=Color.White,fontSize=13.sp)
            Text("${t("gdp")}: $ ${player.gdpBillions}B  •  ${t("stability")}: ${player.stability}/100",
                color=Muted,fontSize=11.sp)
            Text("${t("population")}: ${player.population}",color=Muted,fontSize=11.sp)
        }
        ModuleCard("POLITICS & NEWS","Elections • stability • world events • headlines")
        PanelCard {
            Text(t("news"),color=Accent,fontWeight=FontWeight.Bold)
            if(state.events.isEmpty()) Text(t("no_news"),color=Muted,fontSize=11.sp)
            state.events.takeLast(5).reversed().forEach {
                Text("${it.title} — ${it.detail}",color=Color(0xFFD7DED3),fontSize=10.sp)
            }
        }
        PanelCard {
            Text(t("data_status"),color=Accent,fontWeight=FontWeight.Bold)
            Text("${state.worldDataYear} • ${state.worldDataStatus.uppercase()}",color=Color.White,fontSize=12.sp)
            Text(state.worldDataSource,color=Muted,fontSize=10.sp)
            Text(t("data_incomplete"),color=Accent,fontSize=10.sp)
        }
        PanelCard {
            Text(t("requirements"),color=Accent,fontWeight=FontWeight.Bold)
            Text(t("requirements_desc"),color=Muted,fontSize=11.sp)
            RuleCatalog.all.forEach { rule ->
                Text("${rule.number.toString().padStart(2,'0')}. ${rule.title}",
                    color=Color(0xFFD7DED3),fontSize=10.sp)
            }
        }
        OutlinedButton(onClick=onSave,modifier=Modifier.fillMaxWidth()) {
            Text(t("save"),color=Accent)
        }
        Text("${t("systems")}  •  ${state.countries.size} ${t("countries_loaded")}",color=Muted,fontSize=9.sp)
    }
}

@Composable private fun PanelCard(content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(15.dp)).padding(15.dp),
        verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
}
@Composable private fun ModuleCard(title:String,description:String) {
    Row(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(11.dp)).padding(14.dp),
        verticalAlignment=Alignment.CenterVertically) {
        Column {
            Text(title,color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold)
            Text(description,color=Muted,fontSize=10.sp)
        }
    }
}
