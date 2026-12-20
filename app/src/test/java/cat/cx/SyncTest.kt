package cat.cx

import java.io.File
import org.junit.Test
import org.junit.Assert.*

class SyncTest {
 @Test fun publicGitHub(){
  val repo=System.getenv("CX_TEST_REPO")
  org.junit.Assume.assumeTrue(!repo.isNullOrBlank())
  val expected=Season(bundle())
  val files=mutableListOf<String>()
  val fetch={file:String->files.add(file);download(repo!!,file)}
  var active:Season?=null
  assertTrue(sync(expected.version-1,fetch){active=it})
  assertEquals(expected.version,active!!.version)
  assertEquals(expected.news.map{it.id},active!!.news.map{it.id})
  assertEquals(1+keys.size+extraKeys.size,files.size)
  files.clear()
  assertFalse(sync(active!!.version,fetch){fail()})
  assertEquals(listOf("manifest.json"),files)
 }
 @Test fun v2Feeds(){
  val s=Season(bundle())
  assertTrue(s.news.isNotEmpty())
  assertTrue(s.tv.keys.all{it in s.races})
  assertTrue(s.teams.isNotEmpty())
  assertTrue(s.news.all{n->n.strings("people").all{it in s.riders}})
  assertTrue(runCatching{Season(bundle().apply{getJSONArray("news").getJSONObject(0).put("race","invalid")})}.isFailure)
 }
 @Test fun backwardCompatibility(){
  val legacy=bundle()
  extraKeys.forEach{legacy.remove(it)}
  assertTrue(Season(legacy).news.isEmpty())
 }
 @Test fun calendarAndAlarms(){
  // Reprodueix l'estat anterior a la publicació dels resultats del cap de setmana.
  val snapshot=bundle()
  val results=snapshot.getJSONArray("results")
  for(i in results.length()-1 downTo 0){
   if(results.getJSONObject(i).s("race") in setOf("cup1219M","cup1220M"))results.remove(i)
  }
  val s=Season(snapshot)
  val now=java.time.ZonedDateTime.parse("2026-12-18T12:00:00+01:00[Europe/Madrid]")
  val rows=s.races.values.filter{it.cat=="M"}.sortedBy{it.start()}
  val next=rows[calendarIndex(rows,s,now)]
  assertEquals("cup1219M",next.id)
  val alerts=reminders(s,"M",15,now.toInstant().toEpochMilli())
  assertEquals(next.id,alerts.first().first.id)
  assertEquals(next.start().minusMinutes(15).toInstant().toEpochMilli(),alerts.first().second)
  assertTrue(alerts.all{it.first.cat=="M"})
  assertEquals("cup1220M",rows[calendarIndex(rows,s,next.start().plusMinutes(1))].id)
 }
 @Test fun distances(){
  assertEquals("10 pt",gap(Row().put("value","90 punts"),Row().put("value","80 punts")))
  assertEquals("+0:48",gap(Row().put("value","+0:15"),Row().put("value","+1:03")))
  assertNull(Row().put("time","DNF").seconds())
  assertEquals(2,listOf(1,1,2,1).map{Row().put("pos",it)}.streak())
 }
 @Test fun age(){
  val day=java.time.LocalDate.of(2026,11,29)
  val row=Row().put("birth","1999-11-29")
  assertEquals("26 anys",row.ageAt(day.minusDays(1)))
  assertEquals("27 anys",row.ageAt(day))
  assertEquals("Any 1999",row.put("birth","1999").ageAt(day))
  assertEquals("Edat pendent",Row().ageAt(day))
 }
 @Test fun profiles(){
  val s=Season(bundle())
  for(person in s.riders.values){
   val p=RiderSeason(s,person)
   assertTrue(p.runs.all{s.rider(it).id==person.id})
   assertTrue(p.runs.zipWithNext().all{(a,b)->p.race(a).date>=p.race(b).date})
   assertEquals(p.runs.filter{it.getInt("pos") in 1..3}.size,p.podiums)
   assertTrue(p.boards.values.all{it.cat==person.cat})
  }
 }
 private val root=File("../data")
 private fun read(file:String)=File(root,file).readBytes()
 private fun bundle()=Row(File("../import.json").readText())
 @Test fun history(){
  val s=Season(bundle())
  for(c in listOf("F","M")) for(l in listOf("sp","cup","x")){
   val rows=s.standings.filter{it.cat==c&&it.s("league")==l}
   val stages=rows.flatMap{r->val h=r.getJSONArray("history");List(h.length()){h.getJSONObject(it).s("after")}+r.s("after")}.distinct()
   assertTrue(stages.size>=2)
   for(id in stages){
    val table=s.ranking(l,c,id)
    assertEquals(1,table.first().getInt("pos"))
    assertTrue(table.all{s.rider(it).cat==c})
    assertEquals(table.size,table.map{s.rider(it).id}.distinct().size)
    assertTrue(s.results.any{it.s("race")==id})
   }
  }
 }
 private fun next(file:String):ByteArray {
  val b=read(file)
  return if(file=="manifest.json")Row(b.decodeToString()).put("version",bundle().getInt("version")+1).toString().toByteArray() else b
 }
 @Test fun initialAndOffline(){
  var local=""
  assertTrue(sync(0,::read){local=it.json.toString()})
  val restored=Season(Row(local))
  assertEquals(Season(bundle()).version,restored.version)
  assertTrue(restored.races.isNotEmpty())
 }
 @Test fun unchanged(){
  val calls=mutableListOf<String>()
  assertFalse(sync(Season(bundle()).version,{calls.add(it);read(it)}){fail()})
  assertEquals(listOf("manifest.json"),calls)
 }
 @Test fun newVersion(){
  val old=Season(bundle())
  var active=old
  assertTrue(sync(old.version,::next){active=it})
  assertEquals(old.version+1,active.version)
 }
 @Test fun rollback(){
  val old=Season(bundle())
  for(fault in 0..2){
   var active=old
   val result=runCatching {
    sync(old.version,{if(it!="results.json")next(it) else when(fault){
     0->throw java.io.IOException()
     1->"[]".toByteArray()
     else->next(it)
    }}){if(fault==2)error("disk");active=it}
   }
   assertTrue(result.isFailure)
   assertSame(old,active)
  }
 }
 @Test fun invalid(){
  fun reject(edit:(Row)->Unit){assertTrue(runCatching{Season(bundle().apply(edit))}.isFailure)}
  reject{it.put("schema",2)}
  reject{it.getJSONArray("races").apply{put(get(0))}}
  reject{it.getJSONArray("races").getJSONObject(0).put("event","absent")}
  reject{it.getJSONArray("races").getJSONObject(0).put("time","24:60")}
  reject{it.getJSONArray("calendar").getJSONObject(0).put("url","file:///tmp")}
 }
}
