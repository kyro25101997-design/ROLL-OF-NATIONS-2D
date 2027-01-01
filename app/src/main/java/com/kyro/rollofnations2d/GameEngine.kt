package com.kyro.rollofnations2d
import android.content.Context
import org.json.JSONObject
class GameEngine(context:Context) {
 private val prefs=context.getSharedPreferences("roll_of_nations_save",Context.MODE_PRIVATE)
 fun load():GameState {
  val raw=prefs.getString("state",null) ?: return GameState()
  return try { val j=JSONObject(raw); GameState(year=j.optInt("year",2026),month=j.optInt("month",1),turn=j.optInt("turn",1),turnMonths=j.optInt("turnMonths",1),playerCountryId=j.optString("playerCountryId","MMR"),language=j.optString("language","en")) } catch(_:Exception) { GameState() }
 }
 fun save(s:GameState) { val j=JSONObject().put("year",s.year).put("month",s.month).put("turn",s.turn).put("turnMonths",s.turnMonths).put("playerCountryId",s.playerCountryId).put("language",s.language); prefs.edit().putString("state",j.toString()).apply() }
 fun advanceTurn(s:GameState):GameState { val total=s.month+s.turnMonths; val n=s.copy(year=s.year+(total-1)/12,month=(total-1)%12+1,turn=s.turn+1,events=(s.events+WorldEvent("New turn","AI nations completed their turn.",s.month,s.year)).takeLast(20)); save(n); return n }
 fun setTurnLength(s:GameState,m:Int):GameState { val n=s.copy(turnMonths=m.coerceIn(1,12)); save(n); return n }
 fun setLanguage(s:GameState,l:String):GameState { val n=s.copy(language=if(l=="my") "my" else "en"); save(n); return n }
 fun selectCountry(s:GameState,id:String):GameState { val n=s.copy(playerCountryId=id,countries=s.countries.map { it.copy(isPlayer=it.id==id) }); save(n); return n }
}