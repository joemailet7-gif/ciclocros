package cat.cx

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.*

val alertLabels=linkedMapOf("60" to "Una hora abans","15" to "Quinze minuts abans","results" to "Resultats nous","standings" to "Canvis de la general","news" to "Notícies dels favorits","entries" to "Inscripcions dels favorits")
fun enabled(p:SharedPreferences,k:String)=p.getBoolean("alert$k",false)
fun Context.sendCx(key:String,title:String,body:String){
 val nm=getSystemService(NotificationManager::class.java)
 if(!nm.areNotificationsEnabled())return
 nm.createNotificationChannel(NotificationChannel("cx","Ciclocròs",NotificationManager.IMPORTANCE_DEFAULT))
 val pending=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)
 val n=Notification.Builder(this,"cx").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(body).setStyle(Notification.BigTextStyle().bigText(body)).setContentIntent(pending).setAutoCancel(true).build()
 nm.notify(key.hashCode(),n)
}
fun reminders(s:Season,gender:String,minutes:Int,now:Long)=s.races.values.filter{
 it.cat==gender&&it.has("time")&&it.s("status")=="confirmed"&&s.results.none{row->row.s("race")==it.id}
}.map{it to it.start().toInstant().toEpochMilli()-minutes*60000L}.filter{it.second>now}.sortedBy{it.second}
fun Store.scheduleAlerts(){
 val s=data.value?:return
 val am=app.getSystemService(AlarmManager::class.java)
 val gender=prefs.getString("gender","M")!!
 fun intent(k:String)=PendingIntent.getBroadcast(app,0,Intent(app,RaceAlarm::class.java).setAction(k),PendingIntent.FLAG_IMMUTABLE)
 for(minutes in listOf(60,15)){
  if(enabled(prefs,"$minutes"))for((r,time) in reminders(s,gender,minutes,System.currentTimeMillis())){
   val k="${r.id}:$minutes"
   val original=prefs.getLong(k,0)
   if(original==time&&k in prefs.getStringSet("scheduled",emptySet())!!)continue
   prefs.edit().putLong(k,time).putString("body$k",s.event(r).s("place")+" · "+r.category()+" · "+r.s("time")+" h (Madrid)").apply()
   am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,intent(k))
  }
 }
 val saved=prefs.getStringSet("scheduled",emptySet())!!
 val desired=listOf(60,15).filter{enabled(prefs,"$it")}.flatMap{m->reminders(s,gender,m,System.currentTimeMillis()).map{it.first.id+":"+m}}.toSet()
 for(k in saved-desired){am.cancel(intent(k));prefs.edit().remove(k).remove("body$k").apply()}
 prefs.edit().putStringSet("scheduled",desired).apply()
}
class RaceAlarm:BroadcastReceiver(){
 override fun onReceive(context:Context,intent:Intent){
  val store=Store.get(context.applicationContext as Application)
  val k=intent.action?:return
  if(k==Intent.ACTION_BOOT_COMPLETED){
   store.prefs.edit().remove("scheduled").apply()
   val pending=goAsync()
   store.refresh{pending.finish()}
   return
  }
  val m=k.substringAfter(":").toIntOrNull()?:return
  val t=store.prefs.getLong(k,0)
  if(enabled(store.prefs,"$m")&&System.currentTimeMillis() in t until (t+m*60000L)){
   context.sendCx(k,"Pròxima sortida",store.prefs.getString("body$k","")!!)
  }
 }
}
fun Store.alertChanges(old:Season?,fresh:Season){
 if(old==null)return
 val stars=prefs.getStringSet("stars",emptySet())!!
 val gender=prefs.getString("gender","M")
 fun post(k:String,body:String?){if(enabled(prefs,k)&&body!=null)app.sendCx(k,alertLabels.getValue(k),body)}
 val known=old.results.map{it.s("race")+":"+it.s("rider")}.toSet()
 val added=fresh.results.mapNotNull{row->fresh.races[row.s("race")]?.takeIf{it.cat==gender&&it.id+":"+row.s("rider") !in known}}.distinctBy{it.id}
 post("results",added.takeIf{it.isNotEmpty()}?.joinToString{fresh.event(it).s("place")})
 fun summary(s:Season)=s.standings.filter{it.cat==gender}.map{listOf(it.s("league"),it.s("rider"),it.s("pos"),it.s("value"))}.toSet()
 if(summary(old)!=summary(fresh))post("standings","Nova classificació disponible · v${fresh.version}")
 post("news",fresh.news.firstOrNull{n->old.news.none{it.id==n.id}&&(n.strings("people").any{"p"+it in stars}||"r"+n.s("race") in stars)}?.s("title"))
 post("entries",fresh.races.values.firstNotNullOfOrNull{r->(r.entries-old.races[r.id]?.entries.orEmpty().toSet()).firstOrNull{"p"+it in stars}?.let{fresh.riders.getValue(it).s("name")+" · "+fresh.event(r).s("place")}})
}
@Composable fun Alerts(store:Store){
 val ctx=store.app
 var blocked by remember{mutableStateOf(!ctx.getSystemService(NotificationManager::class.java).areNotificationsEnabled())}
 val request=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){blocked=!it}
 Heading("Avisos")
 Text("Els recordatoris segueixen la categoria predeterminada. Android pot retardar-los. Les novetats arriben quan se sincronitzen les dades.")
 alertLabels.forEach{(k,title)->
  var active by remember{mutableStateOf(enabled(store.prefs,k))}
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
   Text(title,Modifier.weight(1f))
   Switch(active,{on->
    active=on;store.prefs.edit().putBoolean("alert$k",on).apply()
    if(on&&blocked&&Build.VERSION.SDK_INT>=33)request.launch(android.Manifest.permission.POST_NOTIFICATIONS)
    store.queue.execute{store.scheduleAlerts()}
   })
  }
 }
 if(blocked)TextButton({ctx.startActivity(Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,ctx.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}){Text("Permet les notificacions a Android")}
}
