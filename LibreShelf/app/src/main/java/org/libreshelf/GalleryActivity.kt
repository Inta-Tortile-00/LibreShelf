package org.libreshelf

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.*
import android.graphics.Color
import android.net.Uri
import android.os.*
import android.view.*
import android.widget.*

// The shared library remains the source of truth; each widget may override its appearance.
fun widgetStyle(c:Context,id:Int):Library {
 val global=Library(c)
 if(id<0)return global
 val local=Library(c,"widget:$id")
 // A local style is a complete snapshot, not a separate book database.
 return if(local.p.contains("theme"))local else global
}

class GalleryActivity:Activity(){
 private lateinit var lib:Library;private lateinit var style:Library;private lateinit var cover:ImageView;private lateinit var title:TextView;private lateinit var detail:TextView;private lateinit var position:TextView
 private lateinit var play:ToggleButton;private lateinit var leftCover:ImageView;private lateinit var rightCover:ImageView;private lateinit var favorite:Button;private lateinit var filter:Button;private var onlyFavorites=false;private var books=listOf<Book>();private var index=0;private var playing=false;private var moving=false
 private val handler=Handler(Looper.getMainLooper());private val tick=object:Runnable{override fun run(){if(playing){advance(1);handler.postDelayed(this,4000)}}}
 private fun dp(x:Int)=(x*resources.displayMetrics.density).toInt()
 override fun onCreate(s:Bundle?){super.onCreate(s);lib=Library(this);style=widgetStyle(this,intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1));onlyFavorites=s?.getBoolean("onlyFavorites")?:false;books=selection();index=(s?.getInt("index")?:0).coerceIn(0,(books.size-1).coerceAtLeast(0))
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL;setPadding(dp(20),dp(48),dp(20),dp(32));setBackgroundColor(0xfff5f1e9.toInt())};setContentView(root)
  fun text(size:Float)=TextView(this).apply{textSize=size;gravity=Gravity.CENTER;setTextColor(0xff263b35.toInt())}
  root.addView(text(24f).apply{text="LibreShelf · Catalogue"});position=text(13f);root.addView(position)
  val flow=android.widget.FrameLayout(this).apply{clipChildren=true;clipToPadding=true};root.addView(flow,LinearLayout.LayoutParams(-1,0,1f))
  fun image()=ImageView(this).apply{scaleType=ImageView.ScaleType.FIT_CENTER;cameraDistance=resources.displayMetrics.density*9000f}
  leftCover=image();rightCover=image();cover=image();flow.addView(leftCover);flow.addView(rightCover);flow.addView(cover)
  flow.addOnLayoutChangeListener{_,l,t,r,b,ol,ot,orr,ob->if(r-l!=orr-ol||b-t!=ob-ot){val w=r-l;val h=b-t;val cw=(w*.57f).toInt();val ch=(h*.94f).toInt();val sideW=(w*.43f).toInt();val sideH=(h*.75f).toInt();cover.layoutParams=android.widget.FrameLayout.LayoutParams(cw,ch,Gravity.CENTER);leftCover.layoutParams=android.widget.FrameLayout.LayoutParams(sideW,sideH,Gravity.CENTER_VERTICAL or Gravity.LEFT);rightCover.layoutParams=android.widget.FrameLayout.LayoutParams(sideW,sideH,Gravity.CENTER_VERTICAL or Gravity.RIGHT)}}
  leftCover.rotationY=38f;rightCover.rotationY=-38f;leftCover.alpha=.67f;rightCover.alpha=.67f;leftCover.setOnClickListener{advance(-1)};rightCover.setOnClickListener{advance(1)};root.addView(ImageView(this).apply{setImageBitmap(Art.plank(style));scaleType=ImageView.ScaleType.FIT_XY},LinearLayout.LayoutParams(-1,dp(14)))
  title=text(22f).apply{maxLines=2};detail=text(14f).apply{maxLines=2};root.addView(title);root.addView(detail)
  val stars=LinearLayout(this);favorite=Button(this).apply{isAllCaps=false;setOnClickListener{if(!moving){pause();books.getOrNull(index)?.let{lib.toggleFavorite(it);ShelfWidget.refresh(this@GalleryActivity);reload()}}}};filter=Button(this).apply{isAllCaps=false;setOnClickListener{if(!moving){pause();onlyFavorites=!onlyFavorites;reload()}}};stars.addView(favorite,LinearLayout.LayoutParams(0,-2,1f));stars.addView(filter,LinearLayout.LayoutParams(0,-2,1f));root.addView(stars)
  fun row(vararg actions:Pair<String,()->Unit>){val r=LinearLayout(this);actions.forEach{(label,action)->r.addView(Button(this).apply{text=label;isAllCaps=false;setOnClickListener{action()}},LinearLayout.LayoutParams(0,-2,1f))};root.addView(r)}
  row("‹ Previous" to {advance(-1)},"Next ›" to {advance(1)})
  row("Open book" to {open()},"ISBN lookup" to {pause();books.getOrNull(index)?.let{Isbn.dialog(this,it){reload()}}})
  play=ToggleButton(this).apply{textOn="Pause rotation";textOff="Play rotation";isChecked=false;setOnCheckedChangeListener{_,checked->playing=checked;handler.removeCallbacks(tick);if(checked)handler.postDelayed(tick,4000)}};root.addView(play)
  val vertical=style.p.getString("swipeDirection","Horizontal")=="Vertical";var start=0f;cover.setOnTouchListener{v,e->when(e.action){MotionEvent.ACTION_DOWN->{start=if(vertical)e.y else e.x;true};MotionEvent.ACTION_UP->{val delta=(if(vertical)e.y else e.x)-start;if(kotlin.math.abs(delta)>dp(40))advance(if(delta<0)1 else -1)else v.performClick();true};else->true}};cover.setOnClickListener{open()};draw()
 }
 private fun pause(){playing=false;handler.removeCallbacks(tick);if(::play.isInitialized)play.isChecked=false}
 private fun selection()=lib.visible(style).filter{!onlyFavorites||lib.isFavorite(it)}
 private fun reload(){val uri=books.getOrNull(index)?.uri;books=selection();index=books.indexOfFirst{it.uri==uri}.coerceAtLeast(0);draw()}
 private fun draw(){val b=books.getOrNull(index);position.text=if(b==null)"0 books" else "${index+1} / ${books.size}";title.text=b?.title?:if(onlyFavorites||style.p.getString("favoriteMode","All books")=="Favorites only")"No starred books on this shelf" else "Add books to your library";detail.text=b?.let{listOf(it.author,it.format.uppercase(),it.isbn.takeIf{v->v.isNotBlank()}?.let{v->"ISBN $v"}.orEmpty()).filter{v->v.isNotBlank()}.joinToString(" · ")}.orEmpty();cover.setImageBitmap(b?.let{Art.book(style,it,320,440)});cover.contentDescription=b?.title?:"Empty shelf";favorite.isEnabled=b!=null;favorite.text=if(b!=null&&lib.isFavorite(b))"★ Favorited" else "☆ Favorite";filter.text=if(onlyFavorites)"Shelf collection" else "★ Favorites";val prev=if(books.size>1)books[Math.floorMod(index-1,books.size)]else null;val next=if(books.size>1)books[(index+1)%books.size]else null;leftCover.setImageBitmap(prev?.let{Art.book(style,it,220,310)});rightCover.setImageBitmap(next?.let{Art.book(style,it,220,310)});leftCover.contentDescription=prev?.let{"Previous: ${it.title}"};rightCover.contentDescription=next?.let{"Next: ${it.title}"};leftCover.isEnabled=prev!=null;rightCover.isEnabled=next!=null}
 private fun open(){pause();books.getOrNull(index)?.let{startActivity(Intent(this,OpenBook::class.java).setData(Uri.parse(it.uri)))}}
 private fun advance(direction:Int){if(books.size<2||moving)return;moving=true;cover.animate().translationX(-direction*dp(75).toFloat()).rotationY(direction*35f).scaleX(.8f).scaleY(.8f).alpha(0f).setDuration(150).withEndAction{index=Math.floorMod(index+direction,books.size);draw();cover.translationX=direction*dp(75).toFloat();cover.rotationY=-direction*35f;cover.animate().translationX(0f).rotationY(0f).scaleX(1f).scaleY(1f).alpha(1f).setDuration(220).withEndAction{moving=false}.start()}.start()}
 override fun onPause(){pause();super.onPause()}
 override fun onSaveInstanceState(out:Bundle){out.putInt("index",index);out.putBoolean("onlyFavorites",onlyFavorites);super.onSaveInstanceState(out)}
 override fun onDestroy(){handler.removeCallbacksAndMessages(null);if(::cover.isInitialized)cover.animate().cancel();super.onDestroy()}
}
