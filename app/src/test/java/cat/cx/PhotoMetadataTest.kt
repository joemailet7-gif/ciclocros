package cat.cx

import org.junit.Test
import org.junit.Assert.*

class PhotoMetadataTest {
 private fun sample()=Row()
  .put("imageUrl","https://upload.wikimedia.org/example.jpg")
  .put("imageSource","https://commons.wikimedia.org/wiki/File:Example.jpg")
  .put("imageAuthor","Fotògraf")
  .put("imageLicense","CC BY 4.0")
  .put("imageLicenseUrl","https://creativecommons.org/licenses/by/4.0/")

 @Test fun optionalAndBackwardCompatible(){
  assertNull(Row().imageCredit())
  assertNotNull(sample().apply{remove("imageLicenseUrl")}.imageCredit())
 }

 @Test fun verifiesCredit(){
  val credit=sample().imageCredit()!!
  assertEquals("Fotògraf · CC BY 4.0",credit.caption)
  assertEquals("https://upload.wikimedia.org/example.jpg",credit.url)
 }

 @Test fun rejectsIncompleteOrUnsafeMetadata(){
  for(key in listOf("imageUrl","imageSource","imageAuthor","imageLicense")){
   assertNull(sample().apply{remove(key)}.imageCredit())
  }
  for(url in listOf("http://example.org/a.jpg","file:///tmp/a.jpg","https://user@example.org/a.jpg","https://example.org:8080/a.jpg","https://")){
   assertNull(sample().put("imageUrl",url).imageCredit())
  }
  assertNull(sample().put("imageLicenseUrl","javascript:alert(1)").imageCredit())
  assertNull(sample().put("imageAuthor",123).imageCredit())
 }

 @Test fun additiveFieldsDoNotBreakOldOrInvalidSnapshots(){
  val data=Row(java.io.File("../import.json").readText())
  val rider=data.getJSONArray("riders").getJSONObject(0)
  val news=data.getJSONArray("news").getJSONObject(0)
  val fields=sample()
  for(key in fields.keys().asSequence()){
   rider.put(key,fields.get(key));news.put(key,fields.get(key))
  }
  val season=Season(data)
  assertNotNull(season.riders.getValue(rider.id).imageCredit())
  assertNotNull(season.news.first{it.id==news.id}.imageCredit())
  rider.put("imageUrl","file:///tmp/a.jpg")
  assertNull(Season(data).riders.getValue(rider.id).imageCredit())
 }
}
