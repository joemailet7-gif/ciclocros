package cat.cx

import java.net.URI

// Optional, additive metadata: old snapshots and invalid photo fields still work.
data class ImageCredit(val url:String,val source:String,val author:String,val license:String,val licenseUrl:String?) {
 val caption get()="$author · $license"
}
private fun Row.photoText(key:String,max:Int):String? =
 (opt(key) as? String)?.takeIf{it.isNotBlank()&&it.length<=max&&it.none{c->c.isISOControl()}}
private fun Row.photoLink(key:String):String? = photoText(key,2000)?.takeIf{v->
 runCatching{URI(v).let{it.scheme=="https"&&it.host!=null&&it.userInfo==null&&(it.port==-1||it.port==443)}}.getOrDefault(false)
}
fun Row.imageCredit():ImageCredit? {
 val image=photoLink("imageUrl")?:return null
 val source=photoLink("imageSource")?:return null
 val author=photoText("imageAuthor",160)?:return null
 val license=photoText("imageLicense",100)?:return null
 val licenseUrl=if(has("imageLicenseUrl"))photoLink("imageLicenseUrl")?:return null else null
 return ImageCredit(image,source,author,license,licenseUrl)
}
