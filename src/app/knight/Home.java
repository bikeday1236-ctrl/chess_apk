package app.knight;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
public class Home extends Activity implements View.OnClickListener {
 public static int dp(android.content.Context c,int n){return (int)(c.getResources().getDisplayMetrics().density*n);}
 static GradientDrawable bg(int color,int r){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(r);return d;
 }
 TextView label(LinearLayout box,String s,int size,int color,int gap){
  TextView a=new TextView(this);a.setText(s);a.setTextSize(size);a.setTextColor(color);
  a.setPadding(0,dp(this,gap),0,0);box.addView(a,-1,-2);return a;
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xff101922);
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);int pad=dp(this,26);
  box.setPadding(pad,dp(this,54),pad,dp(this,56));scroll.addView(box,-1,-2);
  label(box,"♞   KNIGHT    /    02",15,0xff6de0bd,0);
  label(box,"Автоход",35,0xfff5f8fc,16);
  label(box,"Для тренировок, где разрешены подсказки и автоматические ходы.",16,0xffb8cadb,6);
  label(box,"1    Включи службу Knight",20,0xfff5f8fc,28);
  label(box,"В специальных возможностях открой установленные приложения и выбери Knight. Служба проверяет активное окно, делает снимки экрана и выполняет нажатия. Снимки обрабатываются в памяти и никуда не отправляются.",15,0xffb8cadb,8);
  label(box,"2    Открой шахматы в Roblox",20,0xfff5f8fc,22);
  label(box,"В любой момент партии дождись своего хода и нажми «Белые» или «Чёрные» по цвету своих фигур. Они должны быть снизу. Если сделал ход вручную, нажми STOP и снова выбери цвет в свой ход. При запуске с середины партии история рокировки и взятия на проходе неизвестна.",15,0xffb8cadb,8);
  label(box,"3    Останови одним нажатием",20,0xfff5f8fc,22);
  label(box,"Нажми STOP в любой момент. Если откроется выбор фигуры, выбери предложенную вручную. Для полного отключения выключи службу в настройках.",15,0xffb8cadb,8);
  label(box,"",12,0xffffffff,14);
  TextView go=label(box,"Специальные возможности   →",17,0xff0d2530,0);
  go.setGravity(17);go.setPadding(8,pad/2,8,pad/2);go.setBackground(bg(0xff6de0bd,pad/2));go.setOnClickListener(this);
  setContentView(scroll);
 }
 public void onClick(View v){startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));}
}
