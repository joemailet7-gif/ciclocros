package cat.cx

import org.json.JSONObject
import org.json.JSONArray
import java.time.*
import java.security.MessageDigest
import java.net.URI

typealias Row = JSONObject
val leagues = linkedMapOf("cup" to "Copa del Món UCI","sp" to "Superprestige","x" to "X²O Badkamers Trofee","world" to "Campionat del Món UCI","eu" to "Campionat d’Europa UEC")
val keys = listOf("calendar","races","riders","results","standings")
val extraKeys=listOf("news","broadcasts","circuits","teams","archive")
fun Row.strings(field:String):List<String>{
 val array=getJSONArray(field)
 return List(array.length()){array.get(it) as String}.also{require(it.distinct().size==it.size)}
}
fun Row.link(field:String)=required(field).also{v->require(URI(v).let{it.scheme=="https"&&it.host!=null})}
val madrid = ZoneId.of("Europe/Madrid")
fun Row.s(k:String) = optString(k,"")
fun Row.required(k:String) = (get(k) as String).also { require(it.isNotBlank() && it.length<=500) }
val Row.id get() = required("id")
val Row.cat get() = required("cat")
val Row.date get() = LocalDate.parse(required("date"))
val Row.entries get() = if(!has("entries")) emptyList() else getJSONArray("entries").let { a -> List(a.length()){a.get(it) as String} }
fun Row.start() = (if(has("time")) date.atTime(LocalTime.parse(required("time"))) else LocalDate.parse(optString("end",s("date"))).atTime(23,59,59)).atZone(madrid)
fun metadata(o:Row):Int {
 require(o.get("schema")==1)
 o.required("changes")
 return (o.get("version") as Int).also { require(it>0) }
}
class Season(val json:Row){
 val version=metadata(json)
 private fun rows(key:String):List<Row>{
  val a=json.getJSONArray(key)
  return List(a.length()){a.getJSONObject(it).apply {
   require(URI(required("url")).let{it.scheme=="https" && it.host!=null})
   LocalDate.parse(required("checked"))
   require(required("status") in listOf("confirmed","provisional","unknown"))
   if(key in listOf("riders","races","standings","archive")) require(required("cat") in listOf("F","M"))
  }}
 }
 private fun index(key:String)=rows(key).let { list ->
  list.associateBy { it.id.also { id->require(id.matches(Regex("[a-zA-Z0-9_-]{1,60}"))) } }.also {require(it.size==list.size)}
 }
 val events=index("calendar")
 val riders=index("riders")
 val races=index("races")
 val results=rows("results")
 val standings=rows("standings")
 private fun extra(k:String)=if(json.has(k))index(k) else emptyMap()
 val news=extra("news").values.sortedByDescending{it.date}
 val circuits=extra("circuits")
 val tv=extra("broadcasts")
 val archive=extra("archive").values.toList()
 val teams=riders.values.filter{it.has("team")}.groupBy{it.s("team")}
 fun event(r:Row)=events.getValue(r.required("event"))
 fun rider(r:Row)=riders.getValue(r.required("rider"))
 init {
  require(events.isNotEmpty())
  news.forEach{n->
   listOf("title","body","tag").forEach{n.required(it)}
   require(n.s("race").isEmpty()||n.s("race") in races)
   require(n.strings("people").all{it in riders})
  }
  circuits.forEach{(id,c)->require(id in events);c.required("terrain");if(c.has("map"))c.link("map")}
  tv.forEach{(id,t)->require(id in races);t.required("platform");t.required("region");LocalTime.parse(t.required("time"));t.link("watch")}
  archive.forEach{it.required("season");it.required("place");require(it.strings("podium").size==3)}
  if(json.has("teams")){
   val a=json.getJSONArray("teams")
   val names=mutableSetOf<String>()
   val ids=mutableSetOf<String>()
   for(i in 0 until a.length()){
    val t=a.getJSONObject(i)
    val name=t.required("name")
    require(names.add(name)&&ids.add(t.id))
    require(teams.getValue(name).map{it.id}.toSet()==t.strings("members").toSet())
   }
   require(names==teams.keys)
  }
  events.values.forEach { require(it.required("league") in leagues); it.required("place"); it.required("country"); it.date }
  riders.values.forEach {
   it.required("name"); it.required("nation"); if(it.has("team"))it.required("team")
   if(it.has("birth")){
    val b=it.required("birth")
    val date=if(b.matches(Regex("[0-9]{4}")))LocalDate.of(b.toInt(),1,1) else LocalDate.parse(b)
    require(date.year>=1900 && date<=LocalDate.parse(it.required("checked")))
    require(URI(it.required("birthUrl")).let{u->u.scheme=="https"&&u.host!=null})
   }
  }
  val unique=mutableSetOf<String>()
  races.values.forEach { r->
   require(unique.add(r.required("event")+":"+r.cat))
   require(r.date>=event(r).date && r.date<=event(r).date.plusDays(7))
   require(r.start().toLocalDate()>=r.date)
   for(k in listOf("end","circuit","tv")) if(r.has(k))r.required(k)
   if(r.has("end"))require(!r.has("time") && r.start().toLocalDate()<=r.date.plusDays(7))
   require(r.entries.distinct().size==r.entries.size && r.entries.all{riders.getValue(it).cat==r.cat})
   if(r.has("entryUrl"))r.link("entryUrl")
   if(r.has("total"))require((r.get("total") as Int)>=r.entries.size)
  }
  require(events.keys==races.values.map{it.s("event")}.toSet())
  fun checkRow(r:Row,group:String,category:String,minimum:Int){
   val p=r.get("pos") as Int
   require(p>=minimum && rider(r).cat==category && unique.add(group+"/id/"+rider(r).id))
   if(p>0)require(unique.add(group+"/pos/"+p))
  }
  results.forEach {
   val r=races.getValue(it.required("race"))
   checkRow(it,"R/"+r.id,r.cat,0)
   for(k in listOf("time","gap"))if(it.has(k))it.required(k)
  }
  standings.forEach {
   require(it.required("league") in listOf("cup","sp","x"))
   it.required("value")
   if(it.has("after")){
    val r=races.getValue(it.required("after"))
    require(r.cat==it.cat && event(r).s("league")==it.s("league"))
   }
   if(it.has("history")){
    val h=it.getJSONArray("history")
    var previous=LocalDate.MIN
    for(i in 0 until h.length()){
     val snap=h.getJSONObject(i)
     val r=races.getValue(snap.required("after"))
     require(r.cat==it.cat && event(r).s("league")==it.s("league") && r.date>previous && r.date<races.getValue(it.required("after")).date)
     previous=r.date
     require((snap.get("pos") as Int)>0)
     snap.required("value")
     require(URI(snap.required("url")).let{u->u.scheme=="https" && u.host!=null})
    }
   }
   checkRow(it,"S/"+it.s("league")+it.cat,it.cat,1)
  }
 }
 fun ranking(league:String,category:String,after:String):List<Row> =
  standings.filter{it.s("league")==league&&it.cat==category}.mapNotNull{row->
   if(after==row.s("after"))row else {
    val h=row.optJSONArray("history")?:return@mapNotNull null
    (0 until h.length()).map{h.getJSONObject(it)}.firstOrNull{it.s("after")==after}?.let{Row(it.toString())}?.apply{
     put("rider",row.s("rider"));put("checked",row.s("checked"))
    }
   }
  }.sortedBy{it.optInt("pos")}
}
fun sha(bytes:ByteArray)=MessageDigest.getInstance("SHA-256").digest(bytes).joinToString(""){(it.toInt() and 255).toString(16).padStart(2,'0')}
fun sync(current:Int,read:(String)->ByteArray,commit:(Season)->Unit):Boolean{
 val o=Row(read("manifest.json").decodeToString())
 if(metadata(o)<=current)return false
 val files=o.getJSONObject("files")
 for(k in keys+extraKeys.filter{files.has(it)}){
  val bytes=read(k+".json")
  require(sha(bytes)==files.required(k))
  o.put(k,JSONArray(bytes.decodeToString()))
 }
 o.remove("files")
 commit(Season(o))
 return true
}
