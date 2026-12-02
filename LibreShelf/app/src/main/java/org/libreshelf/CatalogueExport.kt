package org.libreshelf

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.Writer
import java.net.URLEncoder

object CatalogueExport {
 fun escape(s:String)=s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;")
 fun write(lib:Library,out:Writer,kind:Int,includeCovers:Boolean){
  val favorites=lib.favorites()
  val books=lib.books().filter{kind!=0||it.uri in favorites}.sortedBy{it.title.lowercase()}
  if(kind!=2){
   out.write("{\"schemaVersion\":1,\"scope\":\"${if(kind==0) "favorites" else "library"}\",\"books\":[")
   books.forEachIndexed{i,b->if(i>0)out.write(",");out.write(JSONObject().put("title",b.title).put("author",b.author).put("format",b.format).put("isbn",b.isbn).put("favorite",b.uri in favorites).put("pinned",b.pinned).toString())}
   out.write("]}");return
  }
  out.write("""<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="referrer" content="no-referrer"><title>LibreShelf catalogue</title><style>
  :root{color-scheme:light dark}body{font:16px system-ui;margin:2rem auto;padding:0 1rem;max-width:1200px}h1{font-family:Georgia,serif}header{position:sticky;top:0;background:Canvas;padding:1rem 0;z-index:1}input,select{font:inherit;padding:.5rem;max-width:95%}.grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(180px,1fr));gap:1rem}article{border:1px solid #8886;border-radius:10px;padding:1rem;overflow-wrap:anywhere}article[hidden]{display:none}img{width:100%;height:200px;object-fit:contain}h2{font-size:1rem}p{font-size:.9rem}.star{color:#b58325}.fallback{height:200px;background:#40564a;color:#fff;display:grid;place-items:center;text-align:center;border-radius:4px}a{color:LinkText}</style><header><h1>LibreShelf · Personal catalogue</h1><p>${books.size} books · ${books.count{it.uri in favorites}} favorites</p><input id="q" type="search" placeholder="Search titles, authors, ISBNs" aria-label="Search catalogue"> <label><input type="checkbox" id="fav"> Favorites only</label> <label><input type="checkbox" id="pin"> Pinned only</label> <span id="count" aria-live="polite"></span></header><main class="grid">""")
  for(b in books){
   val star=b.uri in favorites;val title=escape(b.title);val author=escape(b.author)
   out.write("<article data-fav=\"$star\" data-pin=\"${b.pinned}\">")
   val file=lib.cover(b)
   if(includeCovers&&file.isFile&&file.length() in 1L..2_000_000L){
    val encoded=runCatching{Base64.encodeToString(file.readBytes(),Base64.NO_WRAP)}.getOrNull()
    if(encoded!=null)out.write("<img loading=\"lazy\" alt=\"Cover of $title\" src=\"data:image/png;base64,$encoded\">") else out.write("<div class=\"fallback\">$title</div>")
   }else out.write("<div class=\"fallback\">$title</div>")
   out.write("<h2>$title</h2><p>$author</p><p>${escape(b.format.uppercase())}${if(star) " · <span class=\"star\">★ Favorite</span>" else ""}${if(b.pinned) " · Pinned" else ""}</p>")
   if(b.isbn.isNotBlank())out.write("<p>ISBN ${escape(b.isbn)}</p>")
   val term=URLEncoder.encode(b.isbn.ifBlank{listOf(b.title,b.author).joinToString(" ")},"UTF-8")
   out.write("<a href=\"https://openlibrary.org/search?q=$term\" rel=\"noreferrer\">Open Library</a> · <a href=\"https://books.google.com/books?q=$term\" rel=\"noreferrer\">Google Books</a></article>")
  }
  out.write("""</main><script>const q=document.getElementById('q'),f=document.getElementById('fav'),p=document.getElementById('pin'),cards=[...document.querySelectorAll('article')];function filter(){let n=0;for(const c of cards){c.hidden=!(c.textContent.toLowerCase().includes(q.value.toLowerCase().trim())&&(!f.checked||c.dataset.fav==='true')&&(!p.checked||c.dataset.pin==='true'));if(!c.hidden)n++}document.getElementById('count').textContent=n+' shown'}q.addEventListener('input',filter);f.addEventListener('change',filter);p.addEventListener('change',filter);filter()</script></html>""")
 }
}
