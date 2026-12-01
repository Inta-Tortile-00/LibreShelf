package org.libreshelf
import android.app.*
import android.appwidget.*
import android.content.*
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.widget.RemoteViews

object Art {
 fun star(bitmap:Bitmap){val c=Canvas(bitmap);val p=Paint(3);val r=bitmap.width*.12f;val x=bitmap.width*.82f;val y=bitmap.height*.13f;p.color=0xff34291b.toInt();c.drawCircle(x,y,r*1.15f,p);val path=Path();for(i in 0..9){val a=-Math.PI/2+i*Math.PI/5;val d=if(i%2==0)r else r*.43f;val px=x+(kotlin.math.cos(a)*d).toFloat();val py=y+(kotlin.math.sin(a)*d).toFloat();if(i==0)path.moveTo(px,py)else path.lineTo(px,py)};path.close();p.color=0xffffd477.toInt();c.drawPath(path,p)}

 private val cache=object:android.util.LruCache<String,Bitmap>(8*1024*1024){override fun sizeOf(key:String,value:Bitmap)=value.allocationByteCount}
 fun book(lib:Library,b:Book,w:Int,h:Int):Bitmap {
  val file=lib.cover(b);val key=listOf(b.uri,b.title,b.format,file.lastModified(),file.length(),w,h,"radius","shadow","light","spine","softness","cloth","clothStyle","scale").joinToString("|")+listOf("radius","shadow","light","spine","softness","cloth","clothStyle","scale").joinToString("|"){lib.p.all[it].toString()}
  cache.get(key)?.let{return it.copy(Bitmap.Config.ARGB_8888,false)}
  val out=renderBook(lib,b,w,h);cache.put(key,out.copy(Bitmap.Config.ARGB_8888,false));return out
 }

 private fun renderBook(lib:Library,b:Book,w:Int,h:Int):Bitmap { val out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);val c=Canvas(out);val p=Paint(3);val r=RectF(w*.10f,h*.035f,w*.90f,h*.99f);val cover=BitmapFactory.decodeFile(lib.cover(b).path);if(cover!=null&&lib.p.getString("scale","Uniform")=="Original ratio"){val ratio=cover.width.toFloat()/cover.height;val rw=minOf(r.width(),r.height()*ratio);val rh=rw/ratio;val cx=r.centerX();r.set(cx-rw/2,r.bottom-rh,cx+rw/2,r.bottom)};val radius=lib.p.getInt("radius",2).toFloat()*w/100; val shadow=lib.p.getInt("shadow",65);val light=lib.p.getInt("light",75);val spine=lib.p.getInt("spine",55);p.color=Color.argb(shadow*2,0,0,0);p.maskFilter=BlurMaskFilter((w*(.005f+lib.p.getInt("softness",50)/1000f)).coerceAtLeast(1f),BlurMaskFilter.Blur.NORMAL);val s=RectF(r);s.offset(w*.025f,0f);c.drawRoundRect(s,radius,radius,p);p.maskFilter=null;p.color=Color.rgb(60+Math.floorMod(b.title.hashCode(),75),75,69);c.drawRoundRect(r,radius,radius,p);val path=Path().apply{addRoundRect(r,radius,radius,Path.Direction.CW)};c.save();c.clipPath(path);if(cover!=null){c.drawBitmap(cover,null,r,p);cover.recycle()}else{p.color=Color.rgb(239,222,184);p.style=Paint.Style.STROKE;p.strokeWidth=1f;c.drawRect(r.left+6,r.top+7,r.right-6,r.bottom-7,p);p.style=Paint.Style.FILL;p.textAlign=Paint.Align.CENTER;p.typeface=Typeface.create("serif",Typeface.BOLD);p.textSize=w*.105f;val lines=mutableListOf<String>();var line="";for(word in b.title.split(' ')){if(p.measureText("$line $word")>r.width()-12&&line.isNotBlank()){lines.add(line);line=word}else line=("$line $word").trim()};if(line.isNotBlank())lines.add(line);lines.take(5).forEachIndexed{i,t->c.drawText(t,r.centerX(),h*.26f+i*w*.13f,p)};p.textSize=w*.075f;c.drawText(b.format.uppercase(),r.centerX(),h*.88f,p)};p.shader=LinearGradient(r.left,0f,r.right,0f,intArrayOf(Color.argb(spine*2,0,0,0),Color.argb(light,255,255,255),Color.argb(spine,0,0,0),Color.TRANSPARENT,Color.TRANSPARENT,Color.argb(35,0,0,0)),floatArrayOf(0f,.035f,.065f,.13f,.95f,1f),Shader.TileMode.CLAMP);c.drawRect(r,p);p.shader=null
 val cloth=lib.p.getInt("cloth",0).coerceIn(0,100);val style=lib.p.getString("clothStyle","Wool")
 if(cloth>0){c.save();val edge=r.left+r.width()*.16f;c.clipRect(r.left,r.top,edge,r.bottom);val rng=java.util.Random(b.title.hashCode().toLong());p.strokeWidth=.55f
 for(i in 0 until (r.height()*r.width()*.35f).toInt().coerceIn(40,3500)){val x=r.left+rng.nextFloat()*(edge-r.left);val y=r.top+rng.nextFloat()*r.height();p.color=Color.argb(cloth*(12+rng.nextInt(65))/100,if(i%2==0)255 else 15,if(i%2==0)244 else 12,if(i%2==0)218 else 10);val len=.7f+rng.nextFloat()*2.2f;if(style=="Linen") {if(i%2==0)c.drawLine(x,y,x+len,y,p)else c.drawLine(x,y,x,y+len,p)} else {val fiber=Path();fiber.moveTo(x,y);fiber.quadTo(x+len,y-len,x+len*.3f,y+len);c.drawPath(fiber,p)}};c.restore()};c.restore();return out }
 fun plank(lib:Library):Bitmap {
  val b=Bitmap.createBitmap(480,24,Bitmap.Config.ARGB_8888);val c=Canvas(b);val p=Paint(3)
  val theme=lib.p.getString("theme","Oak");if(theme=="Invisible")return b
  p.color=Color.argb(lib.p.getInt("shadow",65)*2,0,0,0);p.maskFilter=BlurMaskFilter(1f+lib.p.getInt("softness",50)*.06f,BlurMaskFilter.Blur.NORMAL);c.drawRect(5f,9f,475f,18f,p);p.maskFilter=null
  val colors=when(theme){"Walnut"->intArrayOf(0xffb78b60.toInt(),0xff725034.toInt(),0xff352218.toInt());"Mahogany"->intArrayOf(0xffc18462.toInt(),0xff8b4935.toInt(),0xff432019.toInt());"Birch"->intArrayOf(0xffffe9bc.toInt(),0xffd7b982.toInt(),0xff987449.toInt());"Graphite"->intArrayOf(0xffaaaaaa.toInt(),0xff666666.toInt(),0xff303030.toInt());"Glass"->intArrayOf(0xaaddffff.toInt(),0x888eb8c0.toInt(),0x66507880);else->intArrayOf(0xfff0d49d.toInt(),0xffc8a46d.toInt(),0xff755130.toInt())}
  val rect=RectF(2f,1f,478f,15f);p.shader=LinearGradient(0f,1f,0f,15f,colors,floatArrayOf(0f,.35f,1f),Shader.TileMode.CLAMP);c.drawRoundRect(rect,2f,2f,p);p.shader=null
  if(theme in listOf("Oak","Walnut","Mahogany","Birch")){
   c.save();c.clipPath(Path().apply{addRoundRect(rect,2f,2f,Path.Direction.CW)});val rng=java.util.Random(73);p.style=Paint.Style.STROKE
   val grain=lib.p.getInt("grain",65);for(i in 0 until 65){val y=1f+rng.nextFloat()*14f;p.color=Color.argb(grain*(15+rng.nextInt(45))/100,if(i%4==0)255 else 45,if(i%4==0)235 else 22,if(i%4==0)190 else 10);p.strokeWidth=.25f+rng.nextFloat()*.55f;val path=Path();path.moveTo(0f,y);for(x in 12..480 step 12)path.lineTo(x.toFloat(),y+kotlin.math.sin(x*.026f+i)*.65f+rng.nextFloat()*.3f);c.drawPath(path,p)};p.style=Paint.Style.FILL;c.restore()
  }
  p.color=Color.argb(lib.p.getInt("light",75)*2,255,255,255);c.drawRect(4f,1f,476f,1.8f,p);return b
 }
}

class ShelfWidget:AppWidgetProvider(){
 override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){ids.forEach{render(c,m,it)};schedule(c)}
 override fun onAppWidgetOptionsChanged(c:Context,m:AppWidgetManager,id:Int,o:Bundle){render(c,m,id)}
 override fun onDeleted(c:Context,ids:IntArray){val e=Library(c).p.edit();ids.forEach{e.remove("page:$it").remove("due:$it");c.getSharedPreferences("widget:$it",0).edit().clear().apply()};e.apply();schedule(c)}
 override fun onDisabled(c:Context){alarm(c).cancel(tick(c))}
 fun handleRotation(c:Context,i:Intent){val m=AppWidgetManager.getInstance(c);val ids=m.getAppWidgetIds(ComponentName(c,ShelfWidget::class.java));when(i.action){
  NEXT,PREV->{val id=i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);if(id in ids)render(c,m,id,if(i.action==NEXT)1 else -1)}
  TICK->{val prefs=Library(c).p;val now=android.os.SystemClock.elapsedRealtime();ids.forEach{id->val due=prefs.getLong("due:$id",Long.MAX_VALUE);if(due<=now&&interval(c,id)!=null){render(c,m,id,1);prefs.edit().remove("due:$id").apply()}};schedule(c)}
 }}
 companion object {
 const val NEXT="org.libreshelf.NEXT";const val PREV="org.libreshelf.PREV";const val TICK="org.libreshelf.TICK"
 private fun alarm(c:Context)=c.getSystemService(AlarmManager::class.java)
 private fun tick(c:Context)=PendingIntent.getBroadcast(c,0,Intent(c,RotationReceiver::class.java).setAction(TICK),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
 private fun interval(c:Context,id:Int)=widgetStyle(c,id).p.getString("rotation","Off")?.toLongOrNull()?.coerceIn(15,120)?.times(60000L)
 fun schedule(c:Context,reset:Boolean=false){val a=alarm(c);val pi=tick(c);a.cancel(pi);val m=AppWidgetManager.getInstance(c);val prefs=Library(c).p;val now=android.os.SystemClock.elapsedRealtime();var earliest=Long.MAX_VALUE;val edit=prefs.edit();for(id in m.getAppWidgetIds(ComponentName(c,ShelfWidget::class.java))){val interval=interval(c,id);if(interval==null){edit.remove("due:$id");continue};val old=prefs.getLong("due:$id",0);val due=if(reset||old<=0||old>now+interval)now+interval else old;edit.putLong("due:$id",due);earliest=minOf(earliest,due)};edit.apply();if(earliest!=Long.MAX_VALUE)a.set(AlarmManager.ELAPSED_REALTIME,maxOf(now+1000,earliest),pi)}
 fun refresh(c:Context){val m=AppWidgetManager.getInstance(c);m.getAppWidgetIds(ComponentName(c,ShelfWidget::class.java)).forEach{render(c,m,it)};schedule(c,true)}
 fun render(c:Context,m:AppWidgetManager,id:Int,delta:Int=0){
 val global=Library(c);val lib=widgetStyle(c,id);val opt=m.getAppWidgetOptions(id);val width=opt.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,300).coerceAtLeast(100);val height=opt.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,110).coerceAtLeast(75)
 val cols=lib.p.getInt("count",5).coerceIn(2,8).coerceAtMost((width/40).coerceAtLeast(2));val wd=((width-12)/cols).coerceIn(30,80);val all=global.visible(lib);val nav=all.size>cols;val available=(height-if(nav)32 else 0).coerceAtLeast(43);val hd=(wd*1.25).toInt().coerceAtMost((available-12).coerceAtLeast(25));val rows=(available/(hd+10)).coerceIn(1,3);val capacity=rows*cols
 val pins=if(lib.p.getString("pinRotation","Rotate all")=="Keep pins visible")all.filter{it.pinned}.take((capacity-1).coerceAtLeast(0)) else emptyList();val pool=all.filterNot{it in pins};val slots=capacity-pins.size;val pages=((pool.size+slots-1)/slots).coerceAtLeast(1);val page=Math.floorMod(global.p.getInt("page:$id",0)+delta,pages);global.p.edit().putInt("page:$id",page).apply();val books=pins+pool.drop(page*slots).take(slots)
 val rv=RemoteViews(c.packageName,R.layout.shelf);rv.removeAllViews(R.id.rows);val settings=PendingIntent.getActivity(c,id,Intent(c,MainActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
 rv.setViewVisibility(R.id.navigation,if(pages>1)android.view.View.VISIBLE else android.view.View.GONE);rv.setTextViewText(R.id.page,"${page+1} / $pages")
 fun navIntent(action:String)=PendingIntent.getBroadcast(c,id,Intent(c,RotationReceiver::class.java).setAction(action).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
 rv.setOnClickPendingIntent(R.id.previous,navIntent(PREV));rv.setOnClickPendingIntent(R.id.next,navIntent(NEXT));rv.setOnClickPendingIntent(R.id.page,PendingIntent.getActivity(c,id,Intent(c,GalleryActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
 for(row in 0 until rows){val r=RemoteViews(c.packageName,R.layout.row);r.setImageViewBitmap(R.id.plank,Art.plank(lib));r.setOnClickPendingIntent(R.id.plank,settings);for(col in 0 until cols){val b=books.getOrNull(row*cols+col)?:continue;val item=RemoteViews(c.packageName,R.layout.book);val bmp=Art.book(lib,b,wd,hd);bmp.density=160;if(global.isFavorite(b)&&lib.p.getString("favoriteBadge","Show")=="Show"){val marked=bmp.copy(Bitmap.Config.ARGB_8888,true);bmp.recycle();Art.star(marked);item.setImageViewBitmap(R.id.cover,marked)}else item.setImageViewBitmap(R.id.cover,bmp);item.setContentDescription(R.id.cover,b.title+if(global.isFavorite(b))" · Favorite" else "");val i=Intent(c,OpenBook::class.java).setData(Uri.parse(b.uri));item.setOnClickPendingIntent(R.id.cover,PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT));r.addView(R.id.books,item)};rv.addView(R.id.rows,r);if(books.size<=(row+1)*cols)break};m.updateAppWidget(id,rv)
 }
 }
}
class RotationReceiver:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){if(i.action==Intent.ACTION_BOOT_COMPLETED)ShelfWidget.refresh(c) else ShelfWidget().handleRotation(c,i)}}
class OpenBook:Activity(){override fun onCreate(s:Bundle?){super.onCreate(s);val lib=Library(this);val b=lib.books().find{it.uri==intent.dataString};if(b==null){finish();return};val i=Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(b.uri),b.mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);val pkg=lib.p.getString("reader:${b.uri}",null)?:lib.p.getString("reader:${b.format}",null)?:lib.p.getString("reader",null);if(!pkg.isNullOrBlank())i.setPackage(pkg);try{startActivity(if(pkg.isNullOrBlank())Intent.createChooser(i,"Open ${b.title}") else i);finish()}catch(e:ActivityNotFoundException){i.setPackage(null);try{startActivity(Intent.createChooser(i,"Choose another reader"));finish()}catch(e:Exception){AlertDialog.Builder(this).setMessage("No compatible reader found.").setPositiveButton("OK"){_,_->finish()}.setOnCancelListener{finish()}.show()}}catch(e:SecurityException){AlertDialog.Builder(this).setMessage("Book access was revoked. Select it again in LibreShelf.").setPositiveButton("OK"){_,_->finish()}.setOnCancelListener{finish()}.show()}}}
