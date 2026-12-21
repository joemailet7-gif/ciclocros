package cat.cx

import android.os.Bundle
import androidx.activity.*
import androidx.activity.compose.*
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity:ComponentActivity(){
 val vm by viewModels<Model>()
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  enableEdgeToEdge()
  setContent {
   val mode by vm.mode.collectAsState()
   val dark=mode==2 || mode==0 && isSystemInDarkTheme()
   SideEffect {
    val bars=androidx.core.view.WindowCompat.getInsetsController(window,window.decorView)
    bars.isAppearanceLightStatusBars=!dark
    bars.isAppearanceLightNavigationBars=!dark
   }
   MaterialTheme(colorScheme=if(dark)sprintDark else sprintLight){
    Screen(vm)
   }
  }
 }
 override fun onStart(){super.onStart();vm.store.refresh()}
}
val titles=listOf("Inici","Calendari","Resultats","Notícies","Corredors","Configuració","Favorits")
val icons=listOf(Icons.Default.Home,Icons.Default.CalendarMonth,Icons.Default.EmojiEvents,Icons.Default.Newspaper,Icons.Default.Groups)
val colors=listOf(0xFF00786C,0xFF633EC0,0xFFB3430D,0xFF285DA9,0xFF96225D)
val fmt=DateTimeFormatter.ofPattern("EEE d MMM",Locale.forLanguageTag("ca"))
fun Row.category()=if(cat=="F")"Elit femenina" else "Elit masculina"
fun Row.schedule()=date.format(fmt)+(if(has("end"))" – "+s("end").takeLast(2) else "")+" · "+optString("time","Hora pendent")
fun Row.statusText()=when(s("status")){"confirmed"->"Confirmat";"provisional"->"Provisional";else->"Sense confirmar"}
fun Row.mark()=if(optInt("pos")==0)"DNF" else s("pos")+"."
@Composable fun Heading(text:String)=Text(text,fontSize=20.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=10.dp))
@Composable fun Star(active:Boolean,click:()->Unit){
 IconButton(onClick=click){Icon(if(active)Icons.Default.Star else Icons.Default.StarBorder,if(active)"Treu dels favorits" else "Afegeix als favorits",tint=if(active)Color(0xFFFFAC25) else LocalContentColor.current)}
}
@Composable fun Source(r:Row){
 val uri=androidx.compose.ui.platform.LocalUriHandler.current
 TextButton(onClick={runCatching{uri.openUri(r.s("url"))}}){Text("Font ↗  ·  "+r.s("checked")+"  ·  "+r.statusText())}
}
@Composable fun Chips(labels:List<String>,selected:Int,set:(Int)->Unit){
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){
  labels.forEachIndexed{i,t->FilterChip(selected==i,{set(i)},{Text(t,fontWeight=FontWeight.Bold)},shape=CircleShape,border=null,colors=FilterChipDefaults.filterChipColors(containerColor=MaterialTheme.colorScheme.surface,selectedContainerColor=lime,selectedLabelColor=deep))}
 }
}
@Composable fun Screen(vm:Model){
 val store=vm.store
 val d by store.data.collectAsState()
 val msg by store.message.collectAsState()
 val stars by vm.stars.collectAsState()
 var tab by rememberSaveable{mutableIntStateOf(0)}
 var history by rememberSaveable{mutableStateOf("")}
 var league by rememberSaveable{mutableIntStateOf(0)}
 var preferred by remember{mutableStateOf(vm.prefs.getString("gender","M")!!)}
 var search by rememberSaveable{mutableStateOf("")}
 var general by rememberSaveable{mutableIntStateOf(0)}
 var circuit by rememberSaveable{mutableStateOf("cup")}
 var gender by rememberSaveable{mutableStateOf(preferred)}
 var personPage by rememberSaveable{mutableIntStateOf(0)}
 var teamName by rememberSaveable{mutableStateOf("")}
 var inRace by rememberSaveable{mutableStateOf("")}
 var pastSeason by rememberSaveable{mutableIntStateOf(0)}
 var round by rememberSaveable{mutableStateOf("")}
 fun choose(c:String){gender=c;round="";teamName=""}
 fun showRanking(code:String,c:String,stage:String=""){
  circuit=code;gender=c;round=stage;tab=2;general=0;history=""
 }
 fun open(id:String){inRace="";history+="|"+id}
 fun back(){if(history.isNotEmpty())history=history.substringBeforeLast("|") else tab=0}
 val id=history.substringAfterLast("|")
 val detail=id.isNotEmpty()
 BackHandler(detail||tab!=0){back()}
 var style by rememberSaveable{mutableIntStateOf(vm.prefs.getInt("sprintProfile",0).coerceIn(0,3))}
 val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){if(it!=null)store.refresh(it)}
 var now by remember{mutableStateOf(ZonedDateTime.now(madrid))}
 LaunchedEffect(detail,tab){while(true){now=ZonedDateTime.now(madrid);delay(if(!detail&&tab==0)1000L else 60000L)}}
 val loaded=d
 val athlete=if(id.startsWith("p"))loaded?.riders?.get(id.drop(1)) else null
 if(loaded!=null && athlete!=null){
  RiderScreen(loaded,athlete,style,now, id in stars,::back,{vm.toggle(id)},{
   style=(style+1)%4
   vm.prefs.edit().putInt("sprintProfile",style).apply()
  },{open("r"+it)},{showRanking(it,athlete.cat)})
  return
 }
 Scaffold(bottomBar={
  NavigationBar(containerColor=MaterialTheme.colorScheme.surfaceContainer) {
   icons.forEachIndexed{i,ic->NavigationBarItem(tab==i,{tab=i;history="";if(i==1)league=0},{Icon(ic,titles[i])},label={Text(titles[i],fontSize=10.sp,maxLines=1)})}
  }
 }){padding->
 Column(Modifier.padding(padding).fillMaxSize().padding(horizontal=14.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){
   if(detail||tab>=5)IconButton(::back){Icon(Icons.Default.ArrowBack,"Torna")}
   else Icon(Icons.Default.DirectionsBike,null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(32.dp))
   Text(when{detail->if(id.startsWith("n"))"Notícia" else "Cursa";tab==0->"Ciclocròs";else->titles[tab]},color=MaterialTheme.colorScheme.primary,letterSpacing=(-.8).sp,fontSize=25.sp,fontWeight=FontWeight.Black,modifier=Modifier.weight(1f).padding(8.dp))
   if(tab!=6)IconButton({tab=6;history=""}){Icon(Icons.Default.Star,"Favorits",tint=MaterialTheme.colorScheme.primary)}
   if(tab!=5)IconButton({tab=5;history=""}){Icon(Icons.Default.Settings,"Configuració")}
  }
  val s=d
  if(s==null){
   Text(msg)
   Button({store.refresh()}){Text("Torna-ho a provar")}
   return@Column
  }
  val races=remember(s){s.races.values.sortedBy{it.start()}}
  val people=remember(s){s.riders.values.sortedBy{it.s("name")}}
  val records=remember(s){s.results.groupBy{it.s("race")}.mapValues{e->e.value.sortedBy{if(it.optInt("pos")==0)99999 else it.optInt("pos")}}}
  fun upcoming(r:Row)=r.id !in records && r.start()>now
  fun linked(r:Row)=r.entries.any{"p"+it in stars}
  fun filter(r:Row)=(league==0||s.event(r).s("league")==leagues.keys.elementAt(league-1)) && r.cat==gender
  val future=races.filter(::upcoming)
  val agenda=future.filter{it.cat==gender}
  val last=store.prefs.getString("last","—")
  @Composable fun race(r:Row){
   val e=s.event(r)
   val code=e.s("league")
   val key="r"+r.id
   val accent=Color(colors[leagues.keys.indexOf(code)])
   Card(onClick={if(id!=key)open(key)},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface,contentColor=MaterialTheme.colorScheme.onSurface)){
    Column(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=8.dp)){
     Row(verticalAlignment=Alignment.CenterVertically){
      Text(leagues.getValue(code),color=Color.White,fontWeight=FontWeight.Bold,fontSize=12.sp,modifier=Modifier.background(accent,RoundedCornerShape(6.dp)).padding(6.dp))
      Spacer(Modifier.weight(1f))
      Star(key in stars){vm.toggle(key)}
     }
     Text(flag(e.s("country"))+" "+e.s("place")+" · "+e.s("country"),fontSize=22.sp,fontWeight=FontWeight.Black)
     Text(r.category()+" · "+when{r.id in records->"Disputada";upcoming(r)->"Pendent";else->"Sense resultats"})
     Text(if(r.id in records&&!r.has("time"))r.date.format(fmt) else r.schedule(),fontWeight=FontWeight.Bold)
     if(r.s("status")!="confirmed")Text(r.statusText())
     if(linked(r)) Text(r.entries.filter{"p"+it in stars}.joinToString{ s.riders.getValue(it).s("name") })
     records[r.id]?.let{rows->
      val winner=rows.firstOrNull{it.optInt("pos")==1}
      if(winner!=null)Text("1. "+s.rider(winner).s("name")+" · "+winner.s("time"),color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
      Text("${rows.size} resultats disponibles",fontSize=13.sp)
     }
    }
   }
  }
  @Composable fun person(p:Row,res:Row?=null){
   val key="p"+p.id
   SprintPerson(p,res,key in stars,{if(id!=key)open(key)},{vm.toggle(key)})
  }
  val list=rememberLazyListState()
  val stages=remember(s,circuit,gender){
   val ids=s.standings.filter{it.s("league")==circuit && it.cat==gender}.flatMap{r->
    val h=r.optJSONArray("history")
    listOf(r.s("after"))+List(h?.length()?:0){h!!.getJSONObject(it).s("after")}
   }.toSet()
   races.reversed().filter{it.id in ids}
  }
  val selected=stages.firstOrNull{it.id==round}?:stages.firstOrNull()
  val ranking=remember(s,circuit,gender,selected){s.ranking(circuit,gender,selected?.id?:"")}
  val previous=remember(s,selected){stages.getOrNull(stages.indexOf(selected)+1)?.let{s.ranking(circuit,gender,it.id)}.orEmpty()}
  if(!detail&&tab==1){
   CalendarView(s,races.filter(::filter),now,gender,::choose,league,{league=it}){race(it)}
   return@Column
  }
  if(!detail&&tab==3){NewsFeed(s,stars,::open);return@Column}
  LaunchedEffect(history,tab,league,personPage,teamName,general,search,circuit,gender,round,pastSeason){list.scrollToItem(0)}
  LazyColumn(state=list,verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=32.dp)){
   fun title(t:String){item{Heading(t)}}
   fun note(t:String){item{Text(t)}}
   fun cards(rs:List<Row>){if(rs.isEmpty())note("Cap cursa disponible") else items(rs){race(it)}}
   fun cyclists(ps:List<Row>){if(ps.isEmpty())note("Cap corredor disponible") else items(ps){person(it)}}
   fun table(rows:List<Row>){
    if(rows.isEmpty())note("Resultats pendents de verificació")
    else {
     item{Source(rows.first())}
     items(rows){person(s.rider(it),it)}
    }
   }
   if(detail){
    val r=s.races[id.drop(1)]
    val article=s.news.firstOrNull{"n"+it.id==id}
    if(article!=null){
     note(article.s("tag")+" · "+article.date.format(fmt))
     title(article.s("title"))
     item{Column{DataPhoto(article)}}
     note(article.s("body"))
     item{Source(article)}
     val related=s.races[article.s("race")]
     if(related!=null){title("Cursa relacionada");item{race(related)}}
     if(article.strings("people").isNotEmpty()){
      title("Protagonistes")
      cyclists(article.strings("people").map{s.riders.getValue(it)})
     }
    }else if(id.startsWith("r")&&r!=null){
     item{race(r)}
     note("Hora de Madrid · "+r.optString("circuit",s.circuits[r.s("event")]?.s("terrain")?:"Circuit per confirmar"))
     item{Column{Venue(s,r);if(r.has("tv")&&r.id !in s.tv)Text(r.s("tv"))else TV(s.tv[r.id])}}
     if(r.date==now.toLocalDate())item{Link("Seguiment oficial",r.s("url"))}
     item{Source(r)}
     val rows=records[r.id].orEmpty()
     if(rows.isEmpty()){
      title("Participants · "+r.statusText())
      if(r.entries.isEmpty())note("Llista pendent") else {
       note(if(r.has("total"))"Inscripcions amb fitxa · "+r.entries.size+" de "+r.s("total")+". La inscripció no garanteix la sortida." else "Participants anunciats per l’organització · Llista parcial subjecta a canvis.")
       if(r.has("entryUrl"))item{Link("Font de les inscripcions",r.s("entryUrl"))}
       val entrants=r.entries.map{s.riders.getValue(it)}.sortedByDescending{"p"+it.id in stars}
       cyclists(entrants)
      }
     }
     if(rows.isNotEmpty() && s.standings.any{it.s("after")==r.id || it.optJSONArray("history")?.toString()?.contains("\"${r.id}\"")==true})
      item{Button({showRanking(s.event(r).s("league"),r.cat,r.id)}){Text("General després de la cursa")}}
     if(rows.isNotEmpty())title("Resultats disponibles")
     if(rows.any{it.s("status")=="provisional"})note("Dades parcials de font secundària")
     if(rows.isNotEmpty()){
      val followed=rows.filter{"p"+it.s("rider") in stars}
      if(followed.isNotEmpty()){title("Els teus favorits");items(followed){person(s.rider(it),it)}}
      item{OutlinedTextField(inRace,{inRace=it},label={Text("Cerca a la classificació")},singleLine=true,modifier=Modifier.fillMaxWidth())}
      val matches=rows.filter{s.rider(it).s("name").contains(inRace,true)}
      if(matches.isEmpty())note("Cap coincidència") else table(matches)
     }
    }else note("Fitxa no disponible")
   }else when(tab){
    0->{
     item{Gender(gender,::choose)}
     val today=races.filter{it.cat==gender&&it.date==now.toLocalDate()&&it.id !in records}
     val next=today.firstOrNull()?:agenda.firstOrNull()
     if(today.isNotEmpty())title("Dia de cursa")
     if(next==null)note("Sense noves dates") else {
      val starts=races.filter{it.s("event")==next.s("event")&&it.date==next.date&&it.id !in records}.sortedByDescending{it.cat==gender}
      item{SprintHero(s.event(next),starts,now,stars,vm::toggle,{open("r"+it)})}
      item{Column{
       TV(s.tv[next.id])
       if(today.isNotEmpty()){
        Text("Inscrits amb fitxa · "+next.entries.size)
        Link("Seguiment oficial",next.s("url"))
        Venue(s,next)
       }
      }}
      val fav=next.entries.filter{"p"+it in stars}
      if(fav.isNotEmpty()){title("Favorits inscrits");cyclists(fav.map{s.riders.getValue(it)})}
     }
     item{
      Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
       Text("Hora de Madrid",Modifier.weight(1f),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
       TextButton({showRanking(circuit,gender)}){Text("Classificacions  →",fontWeight=FontWeight.Bold)}
      }
     }
     item{TextButton({tab=3}){Text("Últimes notícies  →")}}
     items(s.news.sortedWith(compareByDescending<Row>{it.date}.thenByDescending{it.s("race").endsWith(gender)}).take(2)){n->NewsCard(n){open("n"+n.id)}}
     val lastRaces=races.filter{it.id in records&&it.cat==gender}.sortedByDescending{it.date}.take(1)
     lastRaces.forEach{r->
      item{
       Row(Modifier.fillMaxWidth().clickable{open("r"+r.id)}.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
        Text(s.event(r).s("place")+" · "+r.category(),Modifier.weight(1f),fontWeight=FontWeight.Black,fontSize=19.sp)
        Icon(Icons.Default.ChevronRight,"Resultats",tint=MaterialTheme.colorScheme.primary)
       }
      }
      items(records.getValue(r.id).take(3)){person(s.rider(it),it)}
     }
     title("Líders dels circuits")
     items(s.standings.filter{it.cat==gender&&it.optInt("pos")==1}){x->
      TextButton({showRanking(x.s("league"),gender)}){Text(leagues[x.s("league")]+" · "+s.rider(x).s("name")+" · "+x.s("value"))}
     }
     title("Pròximes tres cites")
     cards(agenda.take(3))
     item{Text("$msg · $last",Modifier.clickable{tab=5}.padding(vertical=6.dp),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     if(future.any(::linked)){title("Favorits en cursa");cards(future.filter(::linked))}
    }
    2->{
     item{Chips(listOf("Classificacions","Històric","Estadístiques","Palmarès"),general){general=it}}
     item{Gender(gender,::choose)}
     if(tab==2&&general==0){
      val codes=listOf("cup","sp","x")
      item{Chips(listOf("Copa del Món","Superprestige","X²O"),codes.indexOf(circuit)){circuit=codes[it];round=""}}
      note("Cites pendents · "+agenda.count{s.event(it).s("league")==circuit})
      title(leagues.getValue(circuit))
      if(selected!=null){
       note("General després de · "+selected.date.format(fmt))
       item{Chips(stages.map{s.event(it).s("place")},stages.indexOf(selected)){round=stages[it].id}}
       item{TextButton({open("r"+selected.id)}){Text("Resultats de "+s.event(selected).s("place")+" ↗")}}
      }
      if(circuit=="x")note("Primers ${ranking.size} · Diferència respecte al líder")
      else if(selected!=stages.firstOrNull())note(if(circuit=="sp")"Punts acumulats · Ordre reconstruït. Els empats comparteixen posició." else "Punts acumulats · Ordre reconstruït segons els desempats de la Copa del Món.")
      else note("${ranking.size} corredors amb punts · Ordre de la font oficial")
      if(ranking.isEmpty())note("General pendent de verificació") else {
       note("Toca la variació per veure les jornades")
       item{Source(ranking.first())}
       itemsIndexed(ranking){i,x->Column{person(s.rider(x),x);ProgressRow(s,x,ranking.first(),ranking.getOrNull(i-1),previous,selected)}}
      }
     }else if(general==1){
      item{Chips(listOf("Totes")+leagues.values,league){league=it}}
      val past=races.reversed().filter{filter(it)&&it.id in records}
      note("${past.size} curses · ${past.sumOf{records.getValue(it.id).size}} resultats disponibles")
      cards(past)
     }else if(general==2)item{Column{Metrics(s,gender,::open)}}
     else {
      val years=listOf("2026–27")+s.archive.map{it.s("season")}.distinct().sortedDescending()
      item{Chips(years,pastSeason){pastSeason=it}}
      if(pastSeason==0){
       title("Europeu i Mundial")
       cards(races.filter{it.cat==gender&&s.event(it).s("league") in listOf("eu","world")})
      }else s.archive.filter{it.cat==gender&&it.s("season")==years.getOrNull(pastSeason)}.forEach{a->
       title("Mundial · "+a.s("place"))
       a.strings("podium").forEachIndexed{i,name->
        val p=people.find{it.s("name").equals(name,true)}
        item{Text(listOf("🥇","🥈","🥉")[i]+"  "+name,Modifier.fillMaxWidth().clickable(enabled=p!=null){p?.let{open("p"+it.id)}}.padding(12.dp),fontWeight=FontWeight.Bold)}
       }
       item{Source(a)}
      }
     }
    }
    4->{
     item{Chips(listOf("Ciclistes","Comparador","Equips"),personPage){personPage=it;search="";teamName=""}}
     item{Gender(gender,::choose)}
     if(personPage==1)item{key(gender){Column{Compare(s,gender,::open)}}}
     else{
      item{OutlinedTextField(search,{search=it;teamName=""},shape=RoundedCornerShape(20.dp),leadingIcon={Icon(Icons.Default.Search,null)},label={Text(if(personPage==2)"Equip" else "Nom, país o equip")},singleLine=true,modifier=Modifier.fillMaxWidth())}
      if(personPage==0)cyclists(people.filter{it.cat==gender&&(it.s("name")+" "+it.s("nation")+" "+it.s("team")).contains(search,true)})
      else if(teamName.isNotEmpty()){
       item{TextButton({teamName=""}){Text("← Tots els equips")}}
       title(teamName);cyclists(s.teams[teamName].orEmpty().filter{it.cat==gender})
      }else items(s.teams.keys.sorted().filter{it.contains(search,true)&&s.teams.getValue(it).any{p->p.cat==gender}}){t->
       Card({teamName=t},Modifier.fillMaxWidth()){Text(t+"  ·  "+s.teams.getValue(t).count{it.cat==gender},Modifier.padding(15.dp),fontWeight=FontWeight.Bold)}
      }
     }
    }
    6->{title("Agenda");cards(future.filter{"r"+it.id in stars||linked(it)});title("Corredors seguits");cyclists(people.filter{"p"+it.id in stars});title("Curses marcades");cards(races.filter{"r"+it.id in stars})}
    5->{
     title("Ciclocròs "+BuildConfig.VERSION_NAME)
     title("Categoria predeterminada")
     item{Gender(preferred){c->preferred=c;choose(c);vm.prefs.edit().putString("gender",c).apply();store.queue.execute{store.scheduleAlerts()}}}
     title("Aparença")
     item{Chips(listOf("Sistema","Clar","Fosc"),vm.mode.value){vm.mode.value=it;vm.prefs.edit().putInt("mode",it).apply()}}
     note("Dades v${s.version} · $last\n$msg")
     item{
      var repo by rememberSaveable{mutableStateOf(store.repo)}
      if(valid(repo))Text("https://github.com/"+repo)
      OutlinedTextField(repo,{repo=it.trim()},label={Text("GitHub · usuari/repositori")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Button({vm.prefs.edit().putString("repo",repo).apply();store.refresh()},enabled=valid(repo)||repo.isEmpty()){Text("Desa i actualitza")}
      OutlinedButton({picker.launch(arrayOf("application/json","text/plain","application/octet-stream"))}){Text("Importa JSON")}
     }
     note("Utilitza només fonts de confiança. Cal una versió superior a la instal·lada.")
     item{Column{Alerts(store)}}
     title("Registre de canvis")
     note(vm.prefs.getString("log","")!!)
    }
   }
  }
 }
 }
}
