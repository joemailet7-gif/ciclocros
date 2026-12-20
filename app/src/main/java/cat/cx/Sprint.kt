package cat.cx

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.*

val lime=Color(0xFFC6FD64)
val petrol=Color(0xFF092C33)
val deep=Color(0xFF06242A)
val sprintDark=darkColorScheme(
 background=petrol,onBackground=Color.White,surface=Color(0xFF10383E),onSurface=Color.White,
 surfaceContainer=deep,surfaceVariant=Color(0xFF19474B),onSurfaceVariant=Color(0xFFB5CFCD),
 primary=lime,onPrimary=deep,secondary=lime,secondaryContainer=lime,onSecondaryContainer=deep,
 outline=Color(0xFF6C9996),outlineVariant=Color(0xFF295157))
val sprintLight=lightColorScheme(
 background=Color(0xFFF1F6F4),onBackground=deep,surface=Color.White,onSurface=deep,
 surfaceContainer=Color.White,surfaceVariant=Color(0xFFE0EEEA),onSurfaceVariant=Color(0xFF435F60),
 primary=Color(0xFF006453),onPrimary=Color.White,secondary=petrol,secondaryContainer=lime,
 onSecondaryContainer=deep,outline=Color(0xFF688986),outlineVariant=Color(0xFFC9DAD7))

@Composable fun SprintHero(event:Row,starts:List<Row>,now:ZonedDateTime,stars:Set<String>,toggle:(String)->Unit,open:(String)->Unit){
 val first=starts.first()
 val remaining=Duration.between(now,first.start()).seconds.coerceAtLeast(0)
 Surface(shape=RoundedCornerShape(22.dp),color=lime,contentColor=petrol,modifier=Modifier.fillMaxWidth()){
  Box{
   Canvas(Modifier.matchParentSize()){
    val stride=18.dp.toPx()
    var x=-size.height
    while(x<size.width){drawLine(petrol.copy(.045f),Offset(x,size.height),Offset(x+size.height*.58f,0f),4.dp.toPx());x+=stride}
   }
   Column(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=13.dp)){
    Text(first.date.format(fmt).uppercase()+"   /   "+leagues.getValue(event.s("league")).uppercase(),fontWeight=FontWeight.Bold,fontSize=11.sp,lineHeight=15.sp,letterSpacing=.6.sp)
    Text(event.s("place"),Modifier.clickable{open(first.id)},fontSize=34.sp,lineHeight=38.sp,letterSpacing=(-1).sp,fontWeight=FontWeight.Black)
    Row(verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){
      Text(event.s("country")+"   /   CX",fontWeight=FontWeight.Bold,fontSize=12.sp)
      if(first.has("time")&&now>=first.start()){
       Text("Sortida prevista superada",fontSize=13.sp,fontWeight=FontWeight.Bold)
      }else if(first.has("time")){
       if(remaining>=86400)Text("${remaining/86400} d",fontSize=17.sp,fontWeight=FontWeight.Black)
       Text("%02d:%02d:%02d".format(remaining/3600%24,remaining/60%60,remaining%60),fontSize=19.sp,fontWeight=FontWeight.Black)
      }else Text("Hora pendent",fontSize=13.sp)
     }
     Image(
      painter=painterResource(R.drawable.ciclista_sprint),
      contentDescription="Obre la cursa de "+event.s("place"),
      contentScale=ContentScale.Fit,
      alignment=Alignment.CenterEnd,
      modifier=Modifier.weight(1.7f).height(120.dp).clickable{open(first.id)}.padding(vertical=4.dp)
     )
    }
    HorizontalDivider(color=petrol.copy(.2f))
    Row(Modifier.fillMaxWidth().padding(top=6.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
     starts.forEach{r->
      Row(Modifier.weight(1f).clickable{open(r.id)},verticalAlignment=Alignment.CenterVertically){
       Column(Modifier.weight(1f)){
        Text(r.category(),fontSize=12.sp,lineHeight=15.sp,fontWeight=FontWeight.Medium)
        Text(r.optString("time","—"),fontSize=21.sp,fontWeight=FontWeight.Black)
        if(r.s("status")!="confirmed")Text(r.statusText(),fontSize=11.sp)
       }
       val key="r"+r.id
       val active=key in stars
       IconButton({toggle(key)},Modifier.size(40.dp)){Icon(if(active)Icons.Default.Star else Icons.Default.StarBorder,r.category()+" · Favorits",tint=petrol)}
      }
     }
    }
   }
  }
 }
}
@Composable fun SprintPerson(p:Row,res:Row?,star:Boolean,open:()->Unit,toggle:()->Unit){
 val colors=MaterialTheme.colorScheme
 Column(Modifier.fillMaxWidth().clickable(onClick=open)){
  Row(Modifier.padding(vertical=3.dp),verticalAlignment=Alignment.CenterVertically){
   if(res!=null){
    Text(res.mark(),Modifier.widthIn(min=36.dp),fontWeight=FontWeight.Black,fontSize=19.sp,color=if(res.optInt("pos") in 1..3)colors.primary else colors.onSurfaceVariant)
   }else{
    Box(Modifier.size(38.dp).background(colors.surfaceVariant,CircleShape),contentAlignment=Alignment.Center){
     Text(p.s("name").take(1)+p.s("name").substringAfterLast(" ").take(1),color=colors.primary,fontWeight=FontWeight.Bold,fontSize=13.sp)
    }
    Spacer(Modifier.width(10.dp))
   }
   Column(Modifier.weight(1f)){
    Text(p.s("name"),fontWeight=FontWeight.Bold,fontSize=15.sp,lineHeight=19.sp)
    Text(p.s("nation")+"  ·  "+if(res==null)p.category() else p.optString("team",p.category()),fontSize=11.sp,lineHeight=15.sp,maxLines=1,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis,color=colors.onSurfaceVariant)
   }
   if(res!=null){
    Column(Modifier.padding(start=5.dp),horizontalAlignment=Alignment.End){
     Text(res.optString("value",res.optString("time","—")),fontWeight=FontWeight.Bold,fontSize=14.sp)
     if(res.s("gap").startsWith("+"))Text(res.s("gap"),fontSize=12.sp,lineHeight=14.sp,color=colors.onSurfaceVariant)
    }
   }
   Star(star,toggle)
  }
  HorizontalDivider(color=colors.outlineVariant)
 }
}
