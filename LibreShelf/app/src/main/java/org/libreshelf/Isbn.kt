package org.libreshelf

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.widget.*

object Isbn {
 fun normalize(raw:String):String? {
  val s=raw.trim().replace(Regex("(?i)^(urn:isbn:|isbn(?:-1[03])?:?\\s*)"),"").replace(Regex("[\\s-]"),"").uppercase()
  if(s.matches(Regex("97[89][0-9]{10}")) && s.mapIndexed{i,c->(c-'0')*if(i%2==0)1 else 3}.sum()%10==0)return s
  if(s.matches(Regex("[0-9]{9}[0-9X]")) && s.mapIndexed{i,c->(if(c=='X')10 else c-'0')*(10-i)}.sum()%11==0)return s
  return null
 }
 fun dialog(a:Activity,b:Book,onSaved:()->Unit={}) {
  val lib=Library(a);val current=lib.books().find{it.uri==b.uri}?:b
  val layout=LinearLayout(a).apply{orientation=LinearLayout.VERTICAL;setPadding(32,12,32,16)}
  val input=EditText(a).apply{hint="ISBN-10 or ISBN-13";setSingleLine();setText(current.isbn)};layout.addView(input)
  val note=TextView(a).apply{text="Enter an ISBN or leave blank to search title and author. Only a search term is sent to the selected external website."};layout.addView(note)
  val providers=listOf("Open Library","Google Books","WorldCat");val spinner=Spinner(a).apply{adapter=ArrayAdapter(a,android.R.layout.simple_spinner_dropdown_item,providers);setSelection(lib.p.getInt("isbnProvider",0).coerceIn(0,2))};layout.addView(spinner)
  fun save():Boolean {val raw=input.text.toString();val isbn=normalize(raw);if(raw.isNotBlank()&&isbn==null){input.error="Invalid ISBN checksum or format";return false};lib.save(lib.books().map{if(it.uri==b.uri)it.copy(isbn=isbn.orEmpty())else it});lib.p.edit().putInt("isbnProvider",spinner.selectedItemPosition).apply();onSaved();return true}
  val d=AlertDialog.Builder(a).setTitle("ISBN catalogue · ${b.title}").setView(layout).setPositiveButton("Look up",null).setNeutralButton("Save ISBN",null).setNegativeButton("Cancel",null).create();d.setOnShowListener{
   d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener{if(save())d.dismiss()}
   d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener{if(save()){val isbn=normalize(input.text.toString());val term=isbn?:listOf(b.title,b.author).filter{it.isNotBlank()}.joinToString(" ");val uri=when(spinner.selectedItemPosition){0->if(isbn!=null)Uri.parse("https://openlibrary.org/isbn/$isbn")else Uri.parse("https://openlibrary.org/search").buildUpon().appendQueryParameter("q",term).build();1->Uri.parse("https://books.google.com/books").buildUpon().appendQueryParameter("q",if(isbn!=null)"isbn:$isbn" else term).build();else->Uri.parse("https://search.worldcat.org/search").buildUpon().appendQueryParameter("q",term).build()};try{a.startActivity(Intent(Intent.ACTION_VIEW,uri));d.dismiss()}catch(e:Exception){Toast.makeText(a,"No browser available",Toast.LENGTH_LONG).show()}}}
  };d.show()
 }
}
