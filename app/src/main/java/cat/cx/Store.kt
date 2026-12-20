package cat.cx

import android.app.Application
import android.app.job.*
import android.content.ComponentName
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.room.*
import java.io.InputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Entity data class Chunk(@PrimaryKey val number:Int,val body:String)
@Dao abstract class Cache {
 @Query("SELECT * FROM Chunk ORDER BY number") abstract fun read():List<Chunk>
 @Query("DELETE FROM Chunk") abstract fun clear()
 @Insert abstract fun insert(parts:List<Chunk>)
 @Transaction open fun replace(parts:List<Chunk>){clear();insert(parts)}
}
@Database(entities=[Chunk::class],version=1,exportSchema=false)
abstract class Db:RoomDatabase(){abstract fun cache():Cache}

fun InputStream.limited():ByteArray=use {
 val out=java.io.ByteArrayOutputStream()
 val buf=ByteArray(8192)
 while(true){
  val n=read(buf)
  if(n<0)break
  require(out.size()+n<=12_000_000)
  out.write(buf,0,n)
 }
 out.toByteArray()
}
fun valid(repo:String)=repo.matches(Regex("[A-Za-z0-9][A-Za-z0-9-]{0,38}/[A-Za-z0-9_.-]{1,100}")) && !repo.contains("..")
fun download(repo:String,file:String):ByteArray {
 require(valid(repo))
 val c=URL("https://raw.githubusercontent.com/$repo/main/data/$file").openConnection() as HttpsURLConnection
 return try {
  c.instanceFollowRedirects=false
  c.connectTimeout=9000
  c.readTimeout=12000
  c.useCaches=false
  if(c.responseCode==404)throw java.io.FileNotFoundException()
  check(c.responseCode==200)
  c.inputStream.limited()
 } finally { c.disconnect() }
}
class Store private constructor(val app:Application){
 companion object {
  private var shared:Store?=null
  @Synchronized fun get(app:Application)=shared ?: Store(app).also{shared=it}
 }
 val prefs=app.getSharedPreferences("private",0)
 val repo get()=prefs.getString("repo",BuildConfig.REPO)!!
 val data=MutableStateFlow<Season?>(null)
 val message=MutableStateFlow("Carregant…")
 val queue=Executors.newSingleThreadExecutor()
 private val cache by lazy { Room.databaseBuilder(app,Db::class.java,"season.db").build().cache() }
 private fun commit(d:Season){
  val raw=d.json.toString()
  require(raw.toByteArray().size<=12_000_000)
  cache.replace(raw.chunked(64000).mapIndexed{i,s->Chunk(i,s)})
  val old=data.value
  data.value=d
  runCatching{alertChanges(old,d)}
  val now=ZonedDateTime.now(madrid).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
  prefs.edit().putString("last",now).putString("log",("v"+d.version+" · "+now+"\n"+d.json.s("changes")+"\n"+prefs.getString("log","")).take(4000)).apply()
 }
 fun refresh(uri:Uri?=null,done:()->Unit={}) {queue.execute {
  try {
   if(data.value==null){
    val raw=cache.read().joinToString(""){it.body}
    if(raw.isNotEmpty())data.value=runCatching{Season(Row(raw))}.getOrNull()
    sync(data.value?.version?:0,{app.assets.open(it).limited()},::commit)
   }
   val v=data.value!!.version
   val origin=repo
   message.value="Comprovant dades…"
   message.value=when {
    uri!=null->{
     val next=Season(Row(app.contentResolver.openInputStream(uri)!!.limited().decodeToString()))
     require(next.version>v)
     commit(next)
     "Importació completada"
    }
    origin.isEmpty()->"Dades locals · Configura GitHub"
    sync(v,{download(origin,it)},::commit)->"Dades actualitzades"
    else->"Sense novetats"
   }
  } catch(e:Exception){
   message.value=when {
    data.value==null->"No s’han pogut obrir les dades"
    uri!=null->"Cal un JSON vàlid d’una versió superior"
    e is java.io.FileNotFoundException->"GitHub pendent de publicació · Dades locals"
    e is java.io.IOException->"Sense connexió o origen inaccessible · Dades locals"
    else->"Actualització rebutjada · Es conserva la versió anterior"
   }
  } finally { runCatching{scheduleAlerts()};done() }
 }}
}
class Model(app:Application):AndroidViewModel(app){
 val store=Store.get(app)
 val prefs=store.prefs
 val stars=MutableStateFlow(prefs.getStringSet("stars",emptySet())!!.toSet())
 val mode=MutableStateFlow(prefs.getInt("mode",2))
 fun toggle(id:String){
  stars.value=if(id in stars.value)stars.value-id else stars.value+id
  prefs.edit().putStringSet("stars",stars.value).apply()
 }
 init {
  runCatching {
   val scheduler=app.getSystemService(JobScheduler::class.java)
   if(scheduler.getPendingJob(71)==null) scheduler.schedule(JobInfo.Builder(71,ComponentName(app,SyncJob::class.java))
    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(21600000L).setPersisted(true).build())
  }.onFailure { android.util.Log.w("CX","No s’ha pogut programar la sincronització",it) }
 }
}
class SyncJob:JobService(){
 override fun onStartJob(p:JobParameters):Boolean{
  Store.get(application).refresh{jobFinished(p,false)}
  return true
 }
 override fun onStopJob(p:JobParameters)=true
}
