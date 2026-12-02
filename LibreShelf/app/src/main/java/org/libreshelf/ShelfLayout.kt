package org.libreshelf

/** Pure layout calculation shared by widget and appearance preview. Dimensions in dp. */
object ShelfLayout {
 data class Plan(val cols:Int,val rows:Int,val w:Int,val h:Int,val footer:Int,val tiled:Boolean){val capacity get()=cols*rows}
 fun plan(width:Int,height:Int,count:Int,size:String,layout:String,total:Int,customWidth:Int=110,customRatio:Int=125):Plan {
  val tiled=layout=="Tiles"
  val target=when(size){"Medium"->105;"Large"->140;"Extra large"->190;"Custom"->customWidth.coerceIn(40,240);else->80}
  val footer=if(tiled)4 else 10
  val usable=(width-12).coerceAtLeast(30)
  val cols=if(size=="Small")count.coerceIn(2,8).coerceAtMost((width/40).coerceAtLeast(2)) else minOf(count.coerceIn(2,8),(usable/target).coerceAtLeast(1))
  val w=(usable/cols).coerceIn(30,target)
  fun fit(nav:Boolean):Plan {
   val available=(height-8-if(nav)28 else 0).coerceAtLeast(25+footer)
   val h=(w*(if(size=="Custom")customRatio.coerceIn(80,180)/100.0 else 1.25)).toInt().coerceAtMost(available-footer)
   val rows=(available/(h+footer)).coerceIn(1,if(tiled)6 else 3)
   return Plan(cols,rows,w,h,footer,tiled)
  }
  val full=fit(false)
  return if(total>full.capacity)fit(true) else full
 }
}
