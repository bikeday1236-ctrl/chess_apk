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
 TextView pill,white,black;
 android.widget.LinearLayout bar;
 Vision previous;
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
 TextView choice(String text,int bg,int fg){
  TextView t=new TextView(this);t.setText(text);t.setTextSize(14);t.setTextColor(fg);
  int pad=Home.dp(this,10);t.setPadding(pad,pad,pad,pad);
  t.setBackground(Home.bg(bg,pad));t.setOnClickListener(this);bar.addView(t,-2,-2);return t;
 }
 void show(){
  if(pill!=null||wm==null)return;
  TextView p=new TextView(this);
  p.setTextSize(14);p.setGravity(17);
  int pad=Home.dp(this,12);p.setPadding(pad,pad/2,pad,pad/2);
  p.setOnClickListener(this);
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-2,-2,2032,8|32,-3);
  lp.gravity=51;lp.x=Home.dp(this,14);lp.y=Home.dp(this,72);
  bar=new android.widget.LinearLayout(this);
  bar.setOrientation(1);bar.addView(p,-2,-2);
  white=choice("▶ Белые",0xffedf4fc,0xff0d1825);
  black=choice("▶ Чёрные",0xff1b293b,0xffffffff);
  wm.addView(bar,lp);pill=p;idle("Твой ход?");
 }
 void idle(String msg){
  active=false;if(engine!=null)engine.cancel=true;
  if(main!=null)main.removeCallbacksAndMessages(null);
  previous=null;game=null;pending=0;fails=0;waits=0;last=null;
  if(pill!=null){
   white.setVisibility(0);black.setVisibility(0);
   pill.setBackground(Home.bg(0xf16de0bd,Home.dp(this,14)));
   pill.setTextColor(0xff0e2730);pill.setText("♞  "+msg);
  }
 }
 void hide(){
  idle("ON");if(pill!=null){wm.removeView(bar);pill=null;bar=null;white=null;black=null;}
 }
 public void onInterrupt(){hide();}
 public void onDestroy(){hide();frames.shutdown();super.onDestroy();}
 public void onAccessibilityEvent(AccessibilityEvent e){
  if(main==null||e.getEventType()!=32)return;
  if("com.roblox.client".equals(e.getPackageName()))show();
  else if(!getPackageName().equals(e.getPackageName())||!roblox())hide();
 }
 public void onClick(View v){
  if(active){idle("Твой ход?");return;}
  if(v==pill)return;
  if(!roblox()){hide();return;}
  white.setVisibility(8);black.setVisibility(8);
  game=new Session(v==white?1:-1);active=true;pending=0;last=null;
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
  catch(RuntimeException error){idle("Нет доступа к экрану");}
 }
 static final class Frame implements TakeScreenshotCallback {
  Pilot p;Session g;boolean tracking;
  Frame(Pilot parent,Session s){p=parent;g=s;tracking=s.position!=null;}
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
    if(!v.read(pixels,w,h,tracking)){complete(null,"Ищу доску");return;}
    complete(v,null);
   }catch(RuntimeException error){complete(null,"Нет снимка");}
   finally{if(source!=null)source.recycle();if(b!=null)b.recycle();}
  }
 }
 void miss(String s){
  last=null;pending=0;
  previous=null;
  if(++fails>=60)idle("Проверь доску");else later(s,850);
 }
 void process(Vision v){
  if(!active)return;
  fails=0;
  if(game.position==null){
   if(previous==null||!Chess.eq(previous.board,v.board)){
    previous=v;later("Сверяю доску",520);return;
   }
   previous=null;
  }
  if(!game.update(v)){
   pending=0;last=null;
   if(game.expected==null&&game.position==null){idle(game.msg);return;}
   if(Session.agrees(v.board,game.expected))waits=0;
   else if(++waits>10){idle("В свой ход выбери цвет");return;}
   later(game.msg,710);return;
  }
  waits=0;
  if(pending!=0&&last!=null&&Math.abs(last.x-v.x)<=4&&Math.abs(last.y-v.y)<=4&&Math.abs(last.size-v.size)<=6){
   if(!roblox()){hide();return;}
   if(v.board[pending&63]==99||v.board[pending>>6&63]==99){
    miss("Сверяю клетки");return;
   }
   int mv=pending;pending=0;last=null;
   if(!tap(v,mv&63)){idle("Нет нажатия");return;}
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
   if(move==0){p.idle("Конец партии");return;}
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
   if(!p.tap(v,m>>6&63)){p.idle("Нет нажатия");return;}
   g.sent(m);
   if(g.ended){p.idle("Последний ход");return;}
   p.later(m>=4096?"Выбери "+new String[]{"","","коня","слона","ладью","ферзя"}[m>>12]:"Жду ответ",820);
  }
 }
}
