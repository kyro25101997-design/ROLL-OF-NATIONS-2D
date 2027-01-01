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
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); val engine=GameEngine(this); setContent {
  var state by remember { mutableStateOf(engine.load()) }
  MaterialTheme { Surface(Modifier.fillMaxSize(),color=Background) {
   CommandScreen(state,{state=engine.advanceTurn(state)},{state=engine.setTurnLength(state,it)},{state=engine.setLanguage(state,it)},{state=engine.selectCountry(state,it)},{engine.save(state)})
  } }
 } }
}
@Composable private fun CommandScreen(state:GameState,onAdvance:()->Unit,onTurnLength:(Int)->Unit,onLanguage:(String)->Unit,onSelectCountry:(String)->Unit,onSave:()->Unit) {
 val my=state.language=="my"
 val player=state.countries.firstOrNull { it.id==state.playerCountryId } ?: state.countries.first()
 var countryMenu by remember { mutableStateOf(false) }
 Column(Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()) {
   Column { Text("ROLL OF NATIONS",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp); Text("2D WORLD STRATEGY  •  BUILD 0.2.0",color=Accent,fontSize=10.sp,fontWeight=FontWeight.Bold) }
   TextButton(onClick={onLanguage(if(my) "en" else "my")}) { Text(if(my) "မြန်မာ" else "EN / MY",color=Accent,fontWeight=FontWeight.Bold) }
  }
  PanelCard {
   Text(if(my) "ကမ္ဘာ့အခြေအနေ" else "WORLD STATUS",color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
   Text("${state.year}  •  ${state.month.toString().padStart(2,'0')}  •  TURN ${state.turn}",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)
   Text(if(my) "အလှည့်ကာလ" else "TURN LENGTH",color=Muted,fontSize=10.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) { listOf(1,3,6,12).forEach { m -> FilterChip(selected=state.turnMonths==m,onClick={onTurnLength(m)},label={Text(if(m==12) "1Y" else "${m}M")}) } }
   Button(onClick=onAdvance,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Accent)) { Text(if(my) "နောက်တစ်လှည့် ဆက်ကစားမယ်" else "END TURN  •  RUN AI",color=Color(0xFF101510),fontWeight=FontWeight.Black) }
   Text(if(my) "အလှည့်တိုင်း အလိုအလျောက် သိမ်းဆည်းမည်" else "Game state is saved automatically each turn",color=Muted,fontSize=10.sp)
  }
  PanelCard {
   Text(if(my) "ကစားမည့်နိုင်ငံ" else "PLAYER NATION",color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
   Box {
    TextButton(onClick={countryMenu=true}) { Text("${player.flag}  ${player.name}  ▾",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold) }
    DropdownMenu(expanded=countryMenu,onDismissRequest={countryMenu=false}) { state.countries.forEach { country -> DropdownMenuItem(text={Text("${country.flag}  ${country.name}")},onClick={countryMenu=false;onSelectCountry(country.id)}) } }
   }
   Text("Capital: ${player.capital}  •  Population: ${player.population}",color=Muted,fontSize=11.sp)
   Text("Government: ${player.government}  •  Leader: ${player.leader}",color=Muted,fontSize=10.sp)
   Text("GDP: $${player.gdpBillions}B  •  Area: ${player.areaKm2} km²",color=Muted,fontSize=11.sp)
  }
  Text(if(my) "အဓိကစနစ်များ" else "COMMAND MODULES",color=Accent,fontSize=12.sp,fontWeight=FontWeight.Bold)
  ModuleCard("WORLD MAP","Country data foundation • interactive map planned")
  ModuleCard("MILITARY","Army / Navy / Air Force • readiness • operations")
  ModuleCard("FINANCE & ECONOMY","Treasury • revenue • expenses • debt • trade")
  ModuleCard("DIPLOMACY","Alliances • treaties • relations • organizations")
  ModuleCard("SOCIETY","Population • education • healthcare • citizenship")
  ModuleCard("PRODUCTION & ENERGY","Food • resources • electricity • environment")
  PanelCard {
   Text(if(my) "ဘဏ္ဍာရေး အခြေအနေ" else "NATIONAL FINANCE",color=Accent,fontWeight=FontWeight.Bold)
   Text("Treasury: $ ${player.treasuryBillions}B",color=Color.White,fontSize=13.sp)
   Text("GDP: $ ${player.gdpBillions}B  •  Stability: ${player.stability}/100",color=Muted,fontSize=11.sp)
   Text("Population: ${player.population}",color=Muted,fontSize=11.sp)
  }
  ModuleCard("POLITICS & NEWS","Elections • stability • world events • headlines")
  PanelCard {
   Text(if(my) "ကမ္ဘာ့သတင်း" else "WORLD NEWS",color=Accent,fontWeight=FontWeight.Bold)
   if(state.events.isEmpty()) Text(if(my) "သတင်းအသစ် မရှိသေးပါ။" else "No events recorded yet.",color=Muted,fontSize=11.sp)
   state.events.takeLast(5).reversed().forEach { Text("${it.title} — ${it.detail}",color=Color(0xFFD7DED3),fontSize=10.sp) }
  }
  PanelCard {
   Text(if(my) "ဒီဇိုင်းစည်းမျဉ်း ၅၉ ခု" else "59 DESIGN REQUIREMENTS",color=Accent,fontWeight=FontWeight.Bold)
   Text(if(my) "သတ်မှတ်ထားသော စည်းမျဉ်းအားလုံးကို Project Checklist ထဲ ထည့်ထားသည်။" else "All 59 agreed requirements are registered in the project checklist.",color=Muted,fontSize=11.sp)
   RuleCatalog.all.forEach { rule -> Text("${rule.number.toString().padStart(2,'0')}. ${rule.title}",color=Color(0xFFD7DED3),fontSize=10.sp) }
  }
  OutlinedButton(onClick=onSave,modifier=Modifier.fillMaxWidth()) { Text(if(my) "ဂိမ်းသိမ်းမယ်" else "SAVE GAME",color=Accent) }
  Text("OFFLINE SINGLE PLAYER  •  PROTOTYPE SYSTEMS",color=Muted,fontSize=9.sp)
 }
}
@Composable private fun PanelCard(content:@Composable ColumnScope.()->Unit) {
 Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(15.dp)).padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
}
@Composable private fun ModuleCard(title:String,description:String) {
 Row(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(11.dp)).padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
  Column { Text(title,color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold); Text(description,color=Muted,fontSize=10.sp) }
 }
}