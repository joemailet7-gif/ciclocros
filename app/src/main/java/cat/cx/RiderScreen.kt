package cat.cx

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Row.ageAt(day:LocalDate):String = when(val b=s("birth")){
 "" -> "Edat pendent"
 else -> if(b.length==4)"Any $b" else "${Period.between(LocalDate.parse(b),day).years} anys"
}
class RiderSeason(val season:Season,val person:Row){
 val runs=season.results.filter{it.s("rider")==person.id}.sortedByDescending{race(it).date}
 val wins=runs.count{it.optInt("pos")==1}
 val podiums=runs.count{it.optInt("pos") in 1..3}
 val boards=season.standings.filter{it.s("rider")==person.id}.associateBy{it.s("league")}
 fun race(row:Row)=season.races.getValue(row.s("race"))
 fun event(row:Row)=season.event(race(row))
}
private val captions=listOf("Sprint","Revista","Ritme","Club")
private val shortNames=mapOf("cup" to "Copa del Món","sp" to "Superprestige","x" to "X²O Trofee","eu" to "Europeu","world" to "Mundial")
private val shortDate=DateTimeFormatter.ofPattern("d MMM",Locale.forLanguageTag("ca"))
private fun place(n:Int,f:Boolean)=when{
 n==0->"DNF"
 f->"${n}a"
 else->n.toString()+when(n){1,3->"r";2->"n";4->"t";else->"è"}
}
@Composable private fun Jersey(ink:Color,detail:Color){
 Canvas(Modifier.size(88.dp,98.dp)){
  fun polygon(c:Color,vararg pts:Int){
   val path=Path()
   for(i in pts.indices step 2){
    val x=size.width*pts[i]/100f
    val y=size.height*pts[i+1]/100f
    if(i==0)path.moveTo(x,y) else path.lineTo(x,y)
   }
   path.close();drawPath(path,c)
  }
  polygon(ink,36,6,43,9,57,9,64,6,84,14,100,40,82,50,75,39,77,92,50,96,23,92,25,39,18,50,0,40,16,14)
  polygon(detail,36,6,64,6,57,16,43,16)
  polygon(detail,24,48,75,27,76,45,24,66)
  polygon(detail,24,70,76,49,76,53,24,74)
  polygon(detail,3,35,20,44,18,50,0,40)
  polygon(detail,97,35,80,44,82,50,100,40)
  drawLine(detail.copy(alpha=.45f),Offset(size.width/2,0.12f*size.height),Offset(size.width/2,0.95f*size.height),2f)
 }
}

@Composable fun RiderScreen(s:Season,p:Row,style:Int,now:ZonedDateTime,star:Boolean,back:()->Unit,toggle:()->Unit,change:()->Unit,open:(String)->Unit,ranking:(String)->Unit){
 val profile=remember(s,p){RiderSeason(s,p)}
 val dark=MaterialTheme.colorScheme.background.luminance()<.4
 val sprint=style==0
 val editorial=style==1
 val chart=style==2
 val club=style==3
 val bg=if(sprint)MaterialTheme.colorScheme.background else if(dark)Color(0xFF10191E) else Color(listOf(0xFFF2F5F5,0xFFFAF5EA,0xFFF0F1FB,0xFFF2F7F2)[style])
 val paper=if(sprint)MaterialTheme.colorScheme.surface else if(dark)Color(0xFF1D2B31) else if(editorial)bg else Color.White
 val ink=if(dark)Color.White else Color(0xFF14232D)
 val muted=if(dark)Color(0xFFBBC9CD) else Color(0xFF52616B)
 val accent=Color((if(dark)listOf(0xFFB8F862,0xFFFFAA84,0xFFBCB4FF,0xFF87DEB6) else listOf(0xFF006552,0xFFAF401C,0xFF5341BF,0xFF146346))[style])
 val hero=when(style){0->if(dark)deep else petrol;2->Color(0xFF24204E);else->bg}
 val fg=if(sprint||chart)Color.White else ink
 val glow=when(style){0->Color(0xFFC6FD64);2->Color(0xFFBDB9FF);else->accent}
 val font=if(editorial)FontFamily.Serif else FontFamily.SansSerif
 val f=p.cat=="F"
 val key=p.id
 val name=p.s("name")
 val initials=name.take(1)+name.substringAfterLast(' ').take(1)
 val bio=flag(p.s("nation"))+" "+p.s("nation")+"   ·   "+p.ageAt(now.toLocalDate())+"   ·   "+p.category()
 val team=p.optString("team","Equip per confirmar")
 val inset=Modifier.fillMaxWidth().padding(horizontal=18.dp)
 val state=rememberLazyListState()
 var filter by rememberSaveable(key){mutableStateOf("")}
 val runs=profile.runs.filter{filter.isEmpty()||profile.event(it).s("league")==filter}
 @Composable fun label(t:String){Text(t,color=muted,fontSize=12.sp,lineHeight=16.sp)}
 @Composable fun heading(t:String){Text(t,fontFamily=font,fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=inset.padding(top=16.dp,bottom=9.dp))}
 @Composable fun divider(){HorizontalDivider(color=muted.copy(alpha=.18f))}
 @Composable fun stats(color:Color){
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
   listOf("Curses" to profile.runs.size,"Victòries" to profile.wins,"Podis" to profile.podiums).forEachIndexed{i,(title,v)->
    if(i>0)Box(Modifier.height(40.dp).width(1.dp).background(color.copy(alpha=.22f)))
    Column(horizontalAlignment=Alignment.CenterHorizontally){
     Text("$v",fontSize=26.sp,lineHeight=29.sp,fontWeight=FontWeight.Black,color=color,fontFamily=font)
     Text(title,fontSize=12.sp,lineHeight=17.sp,color=color)
    }
   }
  }
 }
 Surface(Modifier.fillMaxSize(),color=bg,contentColor=ink){
  Column(Modifier.safeDrawingPadding()){
   Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically){
    IconButton(back){Icon(Icons.AutoMirrored.Filled.ArrowBack,"Torna")}
    TextButton(onClick={change();state.requestScrollToItem(0)}){
     Icon(Icons.Default.Palette,"Canvia el disseny",Modifier.size(18.dp),tint=accent)
     Text("  "+captions[style]+"   "+(style+1)+"/4",color=accent,fontWeight=FontWeight.Bold)
    }
    Spacer(Modifier.weight(1f))
    Star(star,toggle)
   }
   LazyColumn(state=state,contentPadding=PaddingValues(bottom=32.dp)){
    item{
     Box(Modifier.fillMaxWidth().padding(horizontal=if(sprint||chart)12.dp else 0.dp).clip(RoundedCornerShape(if(club)0.dp else 22.dp)).background(hero)){
      if(sprint)Canvas(Modifier.matchParentSize()){
       repeat(15){i->val x=size.width-i*11.dp.toPx()
        drawLine(glow.copy(alpha=.08f),Offset(x,0f),Offset(x+size.height*.58f,size.height),5.dp.toPx())}
      }
      Column(Modifier.padding(horizontal=18.dp,vertical=if(club)8.dp else 16.dp)){
       if(editorial){
        divider()
        Row(Modifier.fillMaxWidth().padding(vertical=6.dp),horizontalArrangement=Arrangement.SpaceBetween){
         Text("CICLOCRÒS",color=accent,fontWeight=FontWeight.Black,letterSpacing=2.sp,fontSize=12.sp)
         Text("TEMPORADA   26 / 27",fontSize=11.sp,letterSpacing=1.sp)
        }
        divider()
       }
       Row(verticalAlignment=Alignment.CenterVertically){
        if(club){
         Box(Modifier.size(68.dp).background(accent,CircleShape),contentAlignment=Alignment.Center){
          Text(initials,fontSize=25.sp,fontWeight=FontWeight.Bold,color=bg)
         }
         Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)){
         if(sprint||chart)Text("CX    /    2026–27",letterSpacing=2.sp,color=glow,fontSize=11.sp,fontWeight=FontWeight.Bold)
         Text(if(sprint||editorial)name.replaceFirst(" ","\n") else name,color=fg,fontFamily=font,fontSize=when(style){1->40.sp;3->24.sp;else->30.sp},lineHeight=if(editorial)41.sp else 32.sp,fontStyle=if(editorial)FontStyle.Italic else FontStyle.Normal,fontWeight=if(editorial)FontWeight.Normal else FontWeight.Black)
         if(!sprint)Text(team,color=glow,fontSize=12.sp,lineHeight=16.sp,fontWeight=FontWeight.Bold)
        }
        if(sprint||editorial)Jersey(glow,hero)
       }
       if(sprint)Text(team,color=glow,fontSize=12.sp,lineHeight=16.sp,fontWeight=FontWeight.Bold)
       Text(bio,color=fg,fontSize=13.sp,modifier=Modifier.padding(top=5.dp))
       if(chart&&profile.runs.isNotEmpty()){
        val recent=profile.runs.take(8).reversed()
        val worst=recent.maxOf{it.optInt("pos")}.coerceAtLeast(2)
        Text("Últimes posicions   →",color=glow,fontSize=12.sp,modifier=Modifier.padding(top=10.dp))
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.Bottom,horizontalArrangement=Arrangement.spacedBy(5.dp)){
         recent.forEach{r->
          val n=r.optInt("pos")
          Column(Modifier.weight(1f).clickable{open(r.s("race"))},horizontalAlignment=Alignment.CenterHorizontally){
           Text(if(n==0)"—" else n.toString(),color=fg,fontSize=12.sp)
           Box(Modifier.fillMaxWidth().height(if(n==0)2.dp else (6+34*(worst-n)/(worst-1)).dp).background(if(n==1)Color(0xFF66F0D8) else glow,RoundedCornerShape(4.dp)))
          }
         }
        }
       }
       if(sprint||editorial){
        Spacer(Modifier.height(12.dp));HorizontalDivider(color=fg.copy(alpha=.2f));Spacer(Modifier.height(10.dp));stats(if(sprint)glow else ink)
       }
      }
     }
     if(club||chart)Box(inset.background(paper,RoundedCornerShape(16.dp)).padding(horizontal=20.dp,vertical=12.dp)){stats(accent)}
    }
    item{Column(inset){DataPhoto(p)}}
    item{heading("Classificacions generals")}
    item{
     Column(inset.background(paper,RoundedCornerShape(16.dp)).padding(horizontal=12.dp)){
      for(code in listOf("cup","sp","x")){
       val row=profile.boards[code]
       val stage=s.races[row?.s("after")]
       if(code!="cup"||editorial)divider()
       Row(Modifier.fillMaxWidth().clickable{ranking(code)}.padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically){
        Text(if(row==null)"—" else place(row.optInt("pos"),f),fontWeight=FontWeight.Black,color=accent,fontSize=19.sp,modifier=Modifier.widthIn(min=41.dp))
        Column(Modifier.weight(1f)){
         Text(shortNames.getValue(code),fontWeight=FontWeight.SemiBold,fontSize=14.sp,lineHeight=18.sp)
         if(stage!=null)label(s.event(stage).s("place")+(if(row?.s("status")=="provisional")" · Provisional" else ""))
        }
        Text(row?.s("value")?:"Sense dades",fontWeight=FontWeight.Bold,fontSize=13.sp)
        Icon(Icons.Default.ChevronRight,null,Modifier.size(18.dp),tint=muted)
       }
      }
     }
    }
    item{heading("Curses disputades")}
    val codes=listOf("")+profile.runs.map{profile.event(it).s("league")}.distinct()
    if(codes.size>2)item{
     Row(inset.horizontalScroll(rememberScrollState()).padding(bottom=6.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)){
      codes.forEach{code->
       val on=filter==code
       Text(shortNames[code]?:"Totes",color=if(on)bg else ink,fontSize=13.sp,fontWeight=FontWeight.Bold,modifier=Modifier.clip(CircleShape).background(if(on)accent else paper).clickable{filter=code}.padding(horizontal=13.dp,vertical=9.dp))
      }
     }
    }
    if(runs.isEmpty())item{Box(inset){label("Encara no tenim resultats verificats.")}}
    items(runs,key={it.s("race")}){result->
     val event=profile.event(result)
     val race=profile.race(result)
     val n=result.optInt("pos")
     val medal=n in 1..3
     Row(inset.padding(vertical=3.dp).background(paper,RoundedCornerShape(14.dp)).clickable{open(race.id)}.padding(10.dp),verticalAlignment=Alignment.CenterVertically){
      Box(Modifier.size(42.dp).background(if(medal)accent else muted.copy(alpha=.1f),if(club)CircleShape else RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){
       Text(place(n,f),fontWeight=FontWeight.Bold,color=if(medal)bg else ink,fontSize=16.sp)
      }
      Spacer(Modifier.width(10.dp))
      Column(Modifier.weight(1f)){
       Text(event.s("place"),fontWeight=FontWeight.Bold,fontSize=16.sp)
       label(race.date.format(shortDate)+" · "+shortNames[event.s("league")])
       if(result.s("status")!="confirmed")label(result.statusText())
      }
      Column(horizontalAlignment=Alignment.End){
       Text(if(n==0)"Abandó" else result.s("time"),fontWeight=FontWeight.SemiBold,fontSize=14.sp)
       label(if(n==1)"Victòria" else result.s("gap").removeSuffix("-"))
      }
     }
    }
    item{Box(inset.padding(top=5.dp)){label("Estadístiques dels resultats disponibles. Les llistes poden ser parcials.")}}
    item{heading("Pròximes curses")}
    val upcoming=s.races.values.filter{it.start()>now && key in it.entries && s.results.none{r->r.s("race")==it.id}}.sortedBy{it.start()}
    if(upcoming.isEmpty())item{Box(inset){label("Cap inscripció publicada per ara.")}}
    items(upcoming){r->TextButton({open(r.id)}){Text(s.event(r).s("place")+" · "+r.schedule()+" · "+r.statusText())}}
    item{
     heading("Fonts de la fitxa")
     Column(inset){
      label("Equip o club segons l’acta disponible · "+p.s("checked"))
      Source(p)
      if(p.has("birth")){
       val uri=androidx.compose.ui.platform.LocalUriHandler.current
       val date=p.s("birth").split("-").reversed().joinToString("/")
       TextButton({runCatching{uri.openUri(p.s("birthUrl"))}}){Text("Naixement · $date ↗")}
      }
     }
    }
   }
  }
 }
}
