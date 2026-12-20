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
import androidx.compose.ui.graphics.drawscope.*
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

@Composable private fun Cyclist(modifier:Modifier){
 Canvas(modifier){
  val k=minOf(size.width/250f,size.height/140f)
  translate(size.width-250*k,(size.height-140*k)/2){
   scale(k,k,Offset.Zero){
    fun line(x:Int,y:Int,u:Int,v:Int,w:Int=5,c:Color=petrol){
     drawLine(c,Offset(x.toFloat(),y.toFloat()),Offset(u.toFloat(),v.toFloat()),w.toFloat(),StrokeCap.Round)
    }
    for(x in listOf(53f,201f)){
     val center=Offset(x,94f)
     drawCircle(petrol,39f,center,style=Stroke(5f))
     drawCircle(petrol,4f,center)
     repeat(8){rotate(45f*it,center){drawLine(petrol.copy(.25f),center,center+Offset(37f,0f),1f)}}
    }
    line(53,94,112,96);line(112,96,164,51);line(164,51,84,54)
    line(84,54,53,94);line(112,96,78,43);line(70,43,90,43)
    line(201,94,155,35);line(155,35,176,35);line(176,35,173,44)
    line(90,41,61,70,10);line(61,70,94,89,9)
    line(95,33,86,46,15);line(86,46,123,61,13);line(123,61,113,99,10);line(113,99,126,99,7)
    drawPath(Path().apply{moveTo(84f,38f);quadraticBezierTo(98f,3f,141f,5f);quadraticBezierTo(158f,12f,140f,25f);lineTo(104f,43f);close()},petrol)
    line(139,15,149,38,8);line(149,38,172,36,8)
    drawCircle(petrol,10f,Offset(160f,16f));line(151,10,170,11,6)
    line(17,26,70,26,3);line(4,37,56,37,3);line(9,48,38,48,3);line(99,133,151,133,3)
   }
  }
 }
}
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
     Cyclist(Modifier.weight(1.7f).height(95.dp).clickable{open(first.id)})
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
