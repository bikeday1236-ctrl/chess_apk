package app.knight;
import android.accessibilityservice.*;
import android.view.*;
import android.view.accessibility.*;
import android.graphics.*;
import android.os.*;
import android.widget.TextView;

public class Pilot extends AccessibilityService implements View.OnClickListener,Runnable {
 Handler main;
 WindowManager wm;
 TextView pill;
 volatile Session game;
 final java.util.concurrent.ExecutorService frames=java.util.concurrent.Executors.newSingleThreadExecutor();
 Chess engine;
 Vision last;
 int pending,fails,waits;
 boolean active;
 public void onServiceConnected(){
  main=new Handler(Looper.getMainLooper());wm=(WindowManager)getSystemService("window");
  if(roblox())show();
 }
 boolean roblox(){
  AccessibilityNodeInfo root=getRootInActiveWindow();
  if(root==null)return false;
  boolean result="com.roblox.client".equals(root.getPackageName());
  root.recycle();return result;
 }
 void show(){
  if(pill!=null||wm==null)return;
  TextView p=new TextView(this);
  p.setTextSize(14);p.setGravity(17);
  int pad=Home.dp(this,12);p.setPadding(pad,pad/2,pad,pad/2);
  p.setOnClickListener(this);
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-2,-2,2032,8|32,-3);
  lp.gravity=51;lp.x=Home.dp(this,14);lp.y=Home.dp(this,72);
  wm.addView(p,lp);pill=p;idle("ON");
 }
 void idle(String msg){
  active=false;if(engine!=null)engine.cancel=true;
  if(main!=null)main.removeCallbacksAndMessages(null);
  game=null;pending=0;fails=0;waits=0;last=null;
  if(pill!=null){
   pill.setBackground(Home.bg(0xf16de0bd,Home.dp(this,14)));
   pill.setTextColor(0xff0e2730);pill.setText("♞  "+msg);
  }
 }
 void hide(){
  idle("ON");if(pill!=null){wm.removeView(pill);pill=null;}
 }
 public void onInterrupt(){hide();}
 public void onDestroy(){hide();frames.shutdown();super.onDestroy();}
 public void onAccessibilityEvent(AccessibilityEvent e){
  if(main==null||e.getEventType()!=32)return;
  if("com.roblox.client".equals(e.getPackageName()))show();
  else if(!getPackageName().equals(e.getPackageName())||!roblox())hide();
 }
 public void onClick(View v){
  if(active){idle("ON");return;}
  if(!roblox()){hide();return;}
  game=new Session();active=true;pending=0;last=null;
  pill.setBackground(Home.bg(0xf51b293b,Home.dp(this,14)));pill.setTextColor(0xffe9fcff);
  later("Ищу доску",300);
 }
 void later(String note,int delay){
  if(!active)return;
  pill.setText("■  STOP  ·  "+note);
  main.postDelayed(this,delay);
 }
 public void run(){
  if(!active)return;
  if(!roblox()){hide();return;}
  try { takeScreenshot(0,frames,new Frame(this,game)); }
  catch(RuntimeException error){idle("ON  ·  Нет доступа к экрану");}
 }
 static final class Frame implements TakeScreenshotCallback {
  Pilot p;Session g;
  Frame(Pilot parent,Session s){p=parent;g=s;}
  void complete(Vision v,String message){
   p.main.post(new Runnable(){
    public void run(){
     if(p.game!=g)return;
     if(!p.roblox()){p.hide();return;}
     if(v==null)p.miss(message);else p.process(v);
    }
   });
  }
  public void onFailure(int error){complete(null,"Нет снимка");}
  public void onSuccess(ScreenshotResult shot){
   Bitmap source=null,b=null;
   try(android.hardware.HardwareBuffer hb=shot.getHardwareBuffer()){
    if(p.game!=g)return;
    source=Bitmap.wrapHardwareBuffer(hb,shot.getColorSpace());
    if(source==null){complete(null,"Нет снимка");return;}
    b=source.copy(Bitmap.Config.ARGB_8888,false);
    if(b==null){complete(null,"Нет снимка");return;}
    int w=b.getWidth(),h=b.getHeight();
    if(w<h||w*(long)h>12000000L){complete(null,"Поверни экран");return;}
    int[] pixels=new int[w*h];b.getPixels(pixels,0,w,0,0,w,h);
    Vision v=new Vision();
    if(!v.read(pixels,w,h)){complete(null,"Ищу доску");return;}
    complete(v,null);
   }catch(RuntimeException error){complete(null,"Нет снимка");}
   finally{if(source!=null)source.recycle();if(b!=null)b.recycle();}
  }
 }
 void miss(String s){
  last=null;pending=0;
  if(++fails>=12)idle("ON  ·  "+s);else later(s,850);
 }
 void process(Vision v){
  if(!active)return;
  fails=0;
  if(!game.update(v)){
   pending=0;last=null;
   if(game.expected==null&&game.position==null){idle("ON  ·  "+game.msg);return;}
   if(Chess.eq(game.expected,v.board))waits=0;
   else if(++waits>14){idle("ON  ·  Проверь доску");return;}
   later(game.msg,710);return;
  }
  waits=0;
  if(pending!=0&&last!=null&&Chess.eq(last.board,v.board)&&last.x==v.x&&last.y==v.y&&last.size==v.size){
   if(!roblox()){hide();return;}
   int mv=pending;pending=0;last=null;
   if(!tap(v,mv&63)){idle("ON  ·  Нет нажатия");return;}
   main.postDelayed(new Second(this,game,v,mv),230);
   return;
  }
  pending=0;last=v;engine=new Chess();pill.setText("■  STOP  ·  Считаю ход");
  new Thread(new Think(this,game,engine)).start();
 }
 static final class Think implements Runnable {
  Pilot p;Session g;Chess c;int move;boolean done;
  Think(Pilot a,Session b,Chess engine){p=a;g=b;c=engine;}
  public void run(){
   if(!done){move=c.best(g.position,g.side);done=true;p.main.post(this);return;}
   if(g!=p.game||c.cancel)return;
   if(move==0){p.idle("ON  ·  Конец партии");return;}
   p.pending=move;
   p.later(Chess.name(move&63)+" → "+Chess.name(move>>6&63),520);
  }
 }
 boolean tap(Vision v,int sq){
  Path path=new Path();path.moveTo(v.px(sq,game.side),v.py(sq,game.side));
  GestureDescription.Builder builder=new GestureDescription.Builder();
  builder.addStroke(new GestureDescription.StrokeDescription(path,0L,84L));
  try{return dispatchGesture(builder.build(),null,null);}
  catch(RuntimeException error){return false;}
 }
 static final class Second implements Runnable {
  Pilot p;Session g;Vision v;int m;
  Second(Pilot a,Session s,Vision b,int move){p=a;g=s;v=b;m=move;}
  public void run(){
   if(g!=p.game)return;
   if(!p.roblox()){p.hide();return;}
   if(!p.tap(v,m>>6&63)){p.idle("ON  ·  Нет нажатия");return;}
   g.sent(m);
   if(g.ended){p.idle("ON  ·  Последний ход");return;}
   p.later(m>=4096?"Выбери "+new String[]{"","","коня","слона","ладью","ферзя"}[m>>12]:"Жду ответ",820);
  }
 }
}
