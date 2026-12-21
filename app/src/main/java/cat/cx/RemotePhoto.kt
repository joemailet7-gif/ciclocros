package cat.cx

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.io.ByteArrayOutputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

private const val maxPhotoBytes=4*1024*1024
private val photoCache=object:LruCache<String,Bitmap>(16*1024*1024){
 override fun sizeOf(key:String,value:Bitmap)=value.byteCount
}
private val photoSlots=Semaphore(3)

private fun loadPhoto(url:String):Bitmap? {
 val c=URL(url).openConnection() as HttpsURLConnection
 return try {
  c.instanceFollowRedirects=false
  c.connectTimeout=6000
  c.readTimeout=8000
  c.setRequestProperty("User-Agent","Ciclocros/2.2 (https://github.com/joemailet7-gif/ciclocros)")
  c.setRequestProperty("Accept","image/*")
  if(c.responseCode!=200||c.contentType?.startsWith("image/")!=true||c.contentLength>maxPhotoBytes)return null
  val raw=c.inputStream.use{input->
   val out=ByteArrayOutputStream()
   val buffer=ByteArray(8192)
   while(true){
    val n=input.read(buffer)
    if(n<0)break
    if(out.size()+n>maxPhotoBytes)return null
    out.write(buffer,0,n)
   }
   out.toByteArray()
  }
  val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true}
  BitmapFactory.decodeByteArray(raw,0,raw.size,bounds)
  if(bounds.outWidth<=0||bounds.outHeight<=0||bounds.outWidth>20000||bounds.outHeight>20000)return null
  var scale=1
  while(maxOf(bounds.outWidth,bounds.outHeight)/scale>1024)scale*=2
  BitmapFactory.decodeByteArray(raw,0,raw.size,BitmapFactory.Options().apply{inSampleSize=scale})
 } finally {c.disconnect()}
}

@Composable private fun remoteBitmap(credit:ImageCredit?):Bitmap? {
 val url=credit?.url
 var image by remember(url){mutableStateOf(url?.let{photoCache.get(it)})}
 LaunchedEffect(url){
  if(url!=null&&image==null){
   image=withContext(Dispatchers.IO){
    photoSlots.withPermit{
     photoCache.get(url)?:runCatching{loadPhoto(url)}.getOrNull()?.also{photoCache.put(url,it)}
    }
   }
  }
 }
 return image
}

@Composable fun RiderAvatar(p:Row){
 val credit=p.imageCredit()
 val image=remoteBitmap(credit)
 val colors=MaterialTheme.colorScheme
 Box(Modifier.size(38.dp).clip(CircleShape).background(colors.surfaceVariant),contentAlignment=Alignment.Center){
  if(image!=null&&credit!=null){
   Image(image.asImageBitmap(),p.s("name")+" · "+credit.caption,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
  }else{
   Text(p.s("name").take(1)+p.s("name").substringAfterLast(" ").take(1),color=colors.primary,fontWeight=FontWeight.Bold,fontSize=13.sp)
  }
 }
}

private val bundledPhotoIds=setOf("MvdP","duel","WvA","tele","10065004835","x","eu","10006605680","hulst","cup1220","dunes")

@Composable fun DataPhoto(row:Row,preview:Boolean=false){
 val credit=row.imageCredit()
 if(credit==null){
  if(!preview)Photo(row.id)
  return
 }
 val image=remoteBitmap(credit)
 if(image==null){
  if(!preview&&row.id in bundledPhotoIds){Photo(row.id);return}
  Box(Modifier.fillMaxWidth().height(if(preview)115.dp else 155.dp).background(MaterialTheme.colorScheme.surfaceVariant),contentAlignment=Alignment.Center){
   Icon(Icons.Default.Image,"Imatge no disponible",tint=MaterialTheme.colorScheme.onSurfaceVariant)
  }
 }else{
  Image(image.asImageBitmap(),credit.caption,Modifier.fillMaxWidth().height(if(preview)145.dp else 235.dp),contentScale=if(preview)ContentScale.Crop else ContentScale.Fit)
  if(preview)Text(credit.caption,fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
  else {
   Link(credit.caption,credit.source)
   credit.licenseUrl?.let{Link("Llicència",it)}
  }
 }
}
