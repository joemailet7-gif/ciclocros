package cat.cx

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.*

val countryFlags=mapOf("BEL" to "BE","NED" to "NL","ESP" to "ES","FRA" to "FR","ITA" to "IT","GBR" to "GB","CZE" to "CZ","USA" to "US","GER" to "DE","LUX" to "LU","SUI" to "CH","DEN" to "DK","IRL" to "IE","POL" to "PL","AUT" to "AT","CAN" to "CA","NOR" to "NO","SWE" to "SE","POR" to "PT","AUS" to "AU","JPN" to "JP","EST" to "EE","HUN" to "HU","SVK" to "SK","LAT" to "LV","LTU" to "LT","NZL" to "NZ")
fun flag(code:String)=countryFlags[code]?.map{String(Character.toChars(127397+it.code))}?.joinToString("")?:""
@Composable fun Link(label:String,url:String){
 val handler=androidx.compose.ui.platform.LocalUriHandler.current
 val ctx=androidx.compose.ui.platform.LocalContext.current
 TextButton({runCatching{handler.openUri(url)}.onFailure{android.widget.Toast.makeText(ctx,"No es pot obrir l’enllaç",0).show()}}){Text("$label ↗")}
}
@Composable fun Photo(id:String){
 val (asset,author,url)=when(id){
  "MvdP","duel"->Triple(R.drawable.poel,"Mathieu van der Poel · Flowizm · CC BY 2.0","Mathieu_van_der_Poel_(24397231172).jpg")
  "WvA","tele"->Triple(R.drawable.aert,"Wout van Aert · Flowizm · CC BY 2.0","Wout_Van_Aert_(24505479255).jpg")
  "10065004835","x","eu"->Triple(R.drawable.nys,"Thibau Nys · Andrés DPascuas · CC BY 2.0","Thibau_Nys_D%C3%BCbendorf_2020.jpg")
  "10006605680","hulst"->Triple(R.drawable.brand,"Lucinda Brand · Joost Pauwels · CC0","Lucinda_Brand_(2020).jpg")
  "cup1220","dunes"->Triple(R.drawable.dunes,"Dunes de Koksijde · Marc Ryckaert · CC BY 2.5","Koksijde_Schipgatduinen.jpg")
  else->return
 }
 Image(painterResource(asset),author,Modifier.fillMaxWidth().height(if(asset==R.drawable.dunes)155.dp else 235.dp),contentScale=if(asset==R.drawable.dunes)ContentScale.Crop else ContentScale.Fit)
 Link(author,"https://commons.wikimedia.org/wiki/File:"+url)
}
@Composable fun NewsCard(n:Row,onClick:()->Unit){
 Card(onClick=onClick,modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){
  Column(Modifier.padding(15.dp)){
   Text(n.s("tag").uppercase()+"    /    "+n.date.format(fmt),color=MaterialTheme.colorScheme.primary,fontSize=12.sp,fontWeight=FontWeight.Bold)
   Text(n.s("title"),fontWeight=FontWeight.Black,fontSize=19.sp,lineHeight=23.sp)
   if(n.imageCredit()!=null)DataPhoto(n,preview=true)
   Text(n.s("body"),maxLines=2,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis,fontSize=14.sp,lineHeight=19.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
  }
 }
}
@Composable fun NewsFeed(s:Season,stars:Set<String>,open:(String)->Unit){
 var choice by rememberSaveable{mutableStateOf("Totes")}
 val labels=listOf("Totes","Favorits","Mundial","Copa del Món")+s.news.map{it.s("tag")}.distinct().filter{it!="Mundial"}
 val filtered=s.news.filter{n->when(choice){
  "Totes"->true
  "Favorits"->"r"+n.s("race") in stars||n.strings("people").any{"p"+it in stars}
  "Copa del Món"->n.s("race").startsWith("cup")
  else->n.s("tag")==choice
 }}
 Chips(labels,labels.indexOf(choice)){choice=labels[it]}
 if(filtered.isEmpty())Text("Sense notícies en aquest filtre.")
 key(choice){LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){
  items(filtered){n->NewsCard(n){open("n"+n.id)}}
  item{Link("Actualitat de la Copa del Món","https://www.ucicyclocrossworldcup.com/en/news")}
  item{Link("Vídeos de la UCI","https://www.youtube.com/@ucichannel")}
 }}
}
@Composable fun TV(t:Row?){
 if(t==null){Text("Retransmissió per confirmar");return}
 Text(t.s("platform")+"  ·  "+t.s("time")+" h",fontWeight=FontWeight.Bold)
 Text(t.s("region"),fontSize=13.sp)
 Row{Link("Plataforma",t.s("watch"));Link("Programació",t.s("url"))}
}
@Composable fun Venue(s:Season,r:Row){
 val event=s.event(r)
 val c=s.circuits[event.id]
 val uri=android.net.Uri.encode(event.s("place")+" "+event.s("country")+" cyclocross")
 var expand by rememberSaveable(r.id){mutableStateOf(false)}
 OutlinedButton({expand=!expand},Modifier.fillMaxWidth()){Text(if(expand)"Amaga el circuit" else "Circuit, mapa i meteorologia")}
 if(expand){
  Photo(event.id)
  Text(c?.s("terrain")?:r.optString("circuit","Traçat pendent de confirmar"))
  Text("Volta · "+(c?.optString("lap","pendent")?:"pendent")+"    Desnivell · "+(c?.optString("climb","pendent")?:"pendent"))
  if(c?.has("previous")==true)Text("Guanyadors · "+c.s("previous"))
  if(c!=null)Link("Informació del circuit",c.s("url"))
  Link("Ubicació a Google Maps","https://www.google.com/maps/search/?api=1&query="+uri)
  if(c?.has("map")==true)Link("Plànol",c.s("map"))
  else Text("Plànol de la volta pendent de verificació",fontSize=13.sp)
  Weather(event,r.date)
 }
}
@Composable fun Weather(e:Row,date:LocalDate){
 val days=date.toEpochDay()-LocalDate.now(madrid).toEpochDay()
 if(days !in 0L..15L){Text(if(days<0)"Prova finalitzada" else "Previsió disponible dins dels 16 dies previs");return}
 var message by remember(e.id){mutableStateOf("")}
 val scope=rememberCoroutineScope()
 TextButton({
  message="Consultant…"
  scope.launch{
   message=withContext(Dispatchers.IO){runCatching{
    fun fetch(url:String):Row{
     val c=java.net.URL(url).openConnection() as javax.net.ssl.HttpsURLConnection
     c.connectTimeout=6000;c.readTimeout=8000;c.instanceFollowRedirects=false
     return try{Row(c.inputStream.limited().decodeToString())}finally{c.disconnect()}
    }
    val city=android.net.Uri.encode(e.s("place").replace("Hamme-Zogge","Hamme"))
    val country=countryFlags.getValue(e.s("country"))
    val geo=fetch("https://geocoding-api.open-meteo.com/v1/search?name=$city&countryCode=$country&count=1").getJSONArray("results").getJSONObject(0)
    val data=fetch("https://api.open-meteo.com/v1/forecast?latitude=${geo.getDouble("latitude")}&longitude=${geo.getDouble("longitude")}&daily=temperature_2m_min,temperature_2m_max,precipitation_probability_max,wind_speed_10m_max&timezone=Europe%2FMadrid&start_date=$date&end_date=$date").getJSONObject("daily")
    fun num(k:String)=data.getJSONArray(k).getDouble(0)
    geo.s("name")+" · "+date.format(fmt)+"\n"+num("temperature_2m_min")+" – "+num("temperature_2m_max")+" °C · Precipitació "+num("precipitation_probability_max").toInt()+"% · Vent màxim "+num("wind_speed_10m_max")+" km/h"
   }.getOrDefault("No hi ha previsió disponible. Torna-ho a provar.") }
  }
 },enabled=message!="Consultant…"){Text("Consulta la previsió local")}
 if(message.isNotEmpty()){Text(message);Link("Open-Meteo · CC BY 4.0","https://open-meteo.com/")}
}
fun calendarIndex(rows:List<Row>,s:Season,now:ZonedDateTime):Int{
 val done=s.results.map{it.s("race")}.toSet()
 return rows.indexOfFirst{it.id !in done && it.start()>now}.let{if(it<0)rows.lastIndex.coerceAtLeast(0) else it}
}
@Composable fun CalendarView(s:Season,rows:List<Row>,now:ZonedDateTime,gender:String,setGender:(String)->Unit,league:Int,setLeague:(Int)->Unit,card:@Composable (Row)->Unit){
 var monthly by rememberSaveable{mutableStateOf(false)}
 val next=remember(rows,now.toEpochSecond()/60){calendarIndex(rows,s,now)}
 val months=rows.map{YearMonth.from(it.date)}.distinct()
 val list=rememberLazyListState(initialFirstVisibleItemIndex=next)
 var month by remember(rows,next){mutableStateOf(rows.getOrNull(next)?.let{YearMonth.from(it.date)})}
 val scope=rememberCoroutineScope()
 fun jump(){month=rows.getOrNull(next)?.let{YearMonth.from(it.date)};if(rows.isNotEmpty())scope.launch{list.scrollToItem(next)}}
 LaunchedEffect(rows,next){jump()}
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
  Box(Modifier.weight(1f)){Gender(gender,setGender)}
  IconButton({monthly=!monthly}){Icon(if(monthly)Icons.Default.List else Icons.Default.CalendarMonth,"Canvia la vista")}
 }
 Chips(listOf("Totes")+leagues.values,league,setLeague)
 if(rows.isEmpty()){Text("Sense curses");return}
 if(monthly){
  Chips(months.map{it.atDay(1).format(DateTimeFormatter.ofPattern("LLL yy",Locale.forLanguageTag("ca")))},months.indexOf(month)){month=months[it];scope.launch{list.scrollToItem(rows.indexOfFirst{r->YearMonth.from(r.date)==month})}}
  month?.let{m->
   val offset=m.atDay(1).dayOfWeek.value-1
   Row{for(day in listOf("Dl","Dt","Dc","Dj","Dv","Ds","Dg"))Text(day,Modifier.weight(1f),textAlign=androidx.compose.ui.text.style.TextAlign.Center,fontSize=12.sp)}
   repeat((offset+m.lengthOfMonth()+6)/7){w->Row{
    repeat(7){d->
     val day=w*7+d+1-offset
     val date=if(day in 1..m.lengthOfMonth())m.atDay(day) else null
     val index=rows.indexOfFirst{it.date==date}
     Box(Modifier.weight(1f).height(29.dp).padding(1.dp).background(if(date==now.toLocalDate())MaterialTheme.colorScheme.surfaceVariant else if(index>=0)lime else Color.Transparent,CircleShape).clickable(enabled=index>=0){scope.launch{list.scrollToItem(index)}},contentAlignment=Alignment.Center){
      if(date!=null)Text("$day",fontSize=13.sp,color=if(index>=0&&date!=now.toLocalDate())petrol else MaterialTheme.colorScheme.onSurface)
     }
    }
   }}
  }
 }
 Box(Modifier.fillMaxSize()){
  LazyColumn(state=list,verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=250.dp)){
   itemsIndexed(rows,key={_,r->r.id}){i,r->
    if(i==0||r.date.month!=rows[i-1].date.month||i==next)Text(r.date.format(DateTimeFormatter.ofPattern("LLLL yyyy",Locale.forLanguageTag("ca"))).uppercase()+"   /   MADRID",fontSize=12.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
    if(r.date==now.toLocalDate())Text("AVUI",fontWeight=FontWeight.Black)
    card(r)
   }
  }
  SmallFloatingActionButton({jump()},Modifier.align(Alignment.BottomEnd).padding(10.dp),containerColor=lime,contentColor=petrol){Icon(Icons.Default.MyLocation,"Ves a la pròxima cursa")}
 }
}
@Composable fun Gender(g:String,change:(String)->Unit)=Chips(listOf("Masculina","Femenina"),if(g=="M")0 else 1){change(if(it==0)"M" else "F")}
