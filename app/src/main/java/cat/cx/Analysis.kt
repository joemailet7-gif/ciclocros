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

fun Row.seconds():Int?{
 val raw=s("time")
 if(!raw.matches(Regex("[0-9]+(:[0-9]{2}){1,2}")))return null
 return raw.split(":").fold(0){acc,v->acc*60+v.toInt()}
}
fun margin(sec:Int)="+%d:%02d".format(sec/60,sec%60)
fun gap(a:Row,b:Row):String{
 fun value(r:Row)=r.s("value")
 if(value(a).endsWith("punts")) {
  val v=value(a).substringBefore(' ').toIntOrNull()?:return "—"
  val w=value(b).substringBefore(' ').toIntOrNull()?:return "—"
  return "${v-w} pt"
 }
 fun seconds(r:Row)=if(r.optInt("pos")==1)0 else Row().put("time",value(r).removePrefix("+")).seconds()
 val diff=(seconds(b)?:return "—")-(seconds(a)?:return "—")
 return if(diff>=0)margin(diff) else "—"
}
@Composable fun ProgressRow(s:Season,r:Row,first:Row,before:Row?,prior:List<Row>,selected:Row?){
 var more by rememberSaveable(r.s("rider"),selected?.id){mutableStateOf(false)}
 val old=prior.find{it.s("rider")==r.s("rider")}?.optInt("pos")
 val diff=old?.minus(r.optInt("pos"))
 val label=when{diff==null->"Sense referència";diff>0->"↑ $diff";diff<0->"↓ ${-diff}";else->"= "}
 val original=s.standings.first{it.s("rider")==r.s("rider")&&it.s("league")==selected?.let{s.event(it).s("league")}.orEmpty().ifEmpty{r.s("league")}}
 val h=original.optJSONArray("history")
 val rows=(List(h?.length()?:0){h!!.getJSONObject(it)}+original).filter{row->selected==null||s.races.getValue(row.s("after")).date<=selected.date}
 Column(Modifier.fillMaxWidth().clickable{more=!more}.padding(bottom=6.dp)){
  Text(label+"  ·  "+if(before==null)"Líder" else "Líder "+gap(first,r)+"   /   Anterior "+gap(before,r),color=MaterialTheme.colorScheme.primary,fontSize=12.sp,fontWeight=FontWeight.Bold)
  if(more){
   Text("Posició anterior · "+(old?.toString()?:"Sense dades"))
   val points=original.optJSONArray("points")
   val all=s.races.values.filter{it.cat==original.cat&&s.event(it).s("league")==original.s("league")}.sortedBy{it.date}
   val limit=all.indexOfFirst{it.id==selected?.id}
   val series=if(points!=null)all.take(minOf(points.length(),if(limit<0)points.length() else limit+1)) else all.filter{race->rows.any{it.s("after")==race.id}}
   val worst=rows.maxOfOrNull{it.optInt("pos")}?.coerceAtLeast(2)?:2
   Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical=10.dp),horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.Bottom){
    series.forEachIndexed{i,race->
     val it=rows.find{a->a.s("after")==race.id}
     val n=it?.optInt("pos")?:0
     Column(horizontalAlignment=Alignment.CenterHorizontally){
      Text(if(n>0)"$n." else "—",fontWeight=FontWeight.Bold)
      Box(Modifier.width(32.dp).height(if(n==0)2.dp else (6+40*(worst-n)/(worst-1)).dp).background(MaterialTheme.colorScheme.primary,RoundedCornerShape(4.dp)))
      Text(s.event(race).s("place"),fontSize=12.sp)
      Text(if(points!=null)"+"+points.optInt(i)+" pt" else it?.s("value").orEmpty(),fontSize=12.sp)
     }
    }
   }
  }
 }
}
fun List<Row>.streak():Int{
 var best=0;var run=0
 for(r in this){run=if(r.optInt("pos")==1)run+1 else 0;best=maxOf(best,run)}
 return best
}
fun List<Row>.averagePosition():String{
 val finished=map{it.optInt("pos")}.filter{it>0}
 return if(finished.isEmpty())"—" else "%.1f".format(finished.average())
}
@Composable fun Metrics(s:Season,gender:String,open:(String)->Unit){
 val data=remember(s,gender){s.results.filter{s.rider(it).cat==gender}.sortedBy{s.races.getValue(it.s("race")).date}}
 val by=data.groupBy{s.rider(it).s("name")}
 val winners=data.filter{it.optInt("pos")==1}
 val cards=listOf(
  "Victòries" to winners.groupingBy{s.rider(it).s("name")}.eachCount(),
  "Podis" to data.filter{it.optInt("pos") in 1..3}.groupingBy{s.rider(it).s("name")}.eachCount(),
  "Victòries per país" to winners.groupingBy{s.rider(it).s("nation")}.eachCount(),
  "Victòries per equip conegut" to winners.filter{s.rider(it).has("team")}.groupingBy{s.rider(it).s("team")}.eachCount(),
  "Ratxa de victòries" to by.mapValues{it.value.streak()}
 )
 Text("Temporada 2026–27 · Mostra parcial. Les ratxes compten les participacions registrades i els equips són els de la fitxa.",fontSize=13.sp)
 cards.forEach{(title,counts)->
  Heading(title)
  counts.entries.sortedByDescending{it.value}.take(5).forEach{(name,v)->
   Row(Modifier.fillMaxWidth().clickable(enabled=name in by){by[name]?.firstOrNull()?.let{open("p"+it.s("rider"))}}.padding(vertical=6.dp)){
    Text(name,Modifier.weight(1f));Text("$v",fontWeight=FontWeight.Black,color=MaterialTheme.colorScheme.primary)
   }
  }
 }
 Heading("Regularitat · mínim 4 arribades")
 Text("Menor dispersió de posicions entre les arribades registrades.",fontSize=13.sp)
 by.mapNotNull{(name,rs)->
  val nums=rs.map{it.optInt("pos")}.filter{it>0}
  if(nums.size<4)null else name to kotlin.math.sqrt(nums.map{val d=it-nums.average();d*d}.average())
 }.sortedBy{it.second}.take(5).forEach{Text(it.first+" · σ "+"%.2f".format(it.second))}
 val best=data.filter{it.optInt("pos")==2}.mapNotNull{second->
  val first=winners.find{it.s("race")==second.s("race")}
  if(second.seconds()==null||first?.seconds()==null)null else first to second.seconds()!!-first.seconds()!!
 }.maxByOrNull{it.second}
 if(best!=null){
  Heading("Victòria amb més marge")
  val r=s.races.getValue(best.first.s("race"))
  TextButton({open("r"+r.id)}){Text(s.rider(best.first).s("name")+" · "+s.event(r).s("place")+" · "+margin(best.second))}
 }
}
@Composable fun Compare(s:Season,g:String,open:(String)->Unit){
 val people=remember(s,g){s.riders.values.filter{it.cat==g}.sortedByDescending{p->s.results.count{it.s("rider")==p.id}}}
 if(people.size<2){Text("No hi ha prou ciclistes");return}
 var a by rememberSaveable(g){mutableStateOf(people.first().id)}
 var b by rememberSaveable(g){mutableStateOf(people[1].id)}
 var edit by rememberSaveable{mutableIntStateOf(0)}
 var term by rememberSaveable{mutableStateOf("")}
 val left=RiderSeason(s,s.riders[a]?:people.first())
 val right=RiderSeason(s,s.riders[b]?:people[1])
 Text("Toca un nom per canviar de ciclista.",fontSize=13.sp)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
  listOf(left,right).forEachIndexed{i,p->OutlinedButton({edit=i+1;term=""},Modifier.weight(1f)){Text(p.person.s("name"))}}
 }
 if(edit!=0){
  AlertDialog(onDismissRequest={edit=0},confirmButton={TextButton({edit=0}){Text("Tanca")}},text={
   Column{
    OutlinedTextField(term,{term=it},singleLine=true,label={Text("Cerca pel nom")})
    LazyColumn(Modifier.heightIn(max=320.dp)){
     items(people.filter{it.id!=(if(edit==1)b else a)&&it.s("name").contains(term,true)}){p->
      TextButton({if(edit==1)a=p.id else b=p.id;edit=0}){Text(p.s("name"))}
     }
    }
   }
  })
 }
 fun rate(p:RiderSeason)=if(p.runs.isEmpty())"—" else "%.0f %%".format(p.wins*100.0/p.runs.size)
 val paired=left.runs.mapNotNull{l->right.runs.find{it.s("race")==l.s("race")}?.let{l to it}}
 val both=paired.filter{it.first.optInt("pos")>0&&it.second.optInt("pos")>0}
 val won=both.count{it.first.optInt("pos")<it.second.optInt("pos")}
 @Composable fun line(t:String,l:Any,r:Any){
  Row(Modifier.fillMaxWidth().padding(vertical=7.dp),horizontalArrangement=Arrangement.SpaceBetween){
   Text(l.toString(),fontWeight=FontWeight.Black,color=MaterialTheme.colorScheme.primary)
   Text(t,fontSize=13.sp)
   Text(r.toString(),fontWeight=FontWeight.Black,color=MaterialTheme.colorScheme.primary)
  }
  HorizontalDivider()
 }
 line("Curses",left.runs.size,right.runs.size);line("Victòries",left.wins,right.wins);line("Podis",left.podiums,right.podiums)
 line("Posició mitjana",left.runs.averagePosition(),right.runs.averagePosition());line("Èxit",rate(left),rate(right))
 line("Cara a cara",won,both.size-won)
 Heading("Últimes cinc · més recent primer")
 for(p in listOf(left,right))Text(p.person.s("name")+"   "+p.runs.take(5).joinToString("  "){it.mark()})
 Heading("Coincidències · "+paired.size)
 Text("Només compten al cara a cara les curses amb dues arribades registrades.",fontSize=12.sp)
 for((l,r) in paired){
  val race=left.race(l)
  val diff=if(l.seconds()!=null&&r.seconds()!=null)margin(kotlin.math.abs(l.seconds()!!-r.seconds()!!)) else "—"
  TextButton({open("r"+race.id)}){Text(l.mark()+"   "+s.event(race).s("place")+"   "+r.mark()+"   ·   "+diff)}
 }
}
