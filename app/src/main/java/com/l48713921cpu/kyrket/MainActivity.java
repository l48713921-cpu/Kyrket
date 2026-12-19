package com.l48713921cpu.kyrket;
import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
 private TextToSpeech tts; private EditText input; private TextView status; private boolean ready=false;
 private static final String ENGINE="com.github.opscalehub.avacore.debug";
 @Override public void onCreate(Bundle b){super.onCreate(b); buildScreen(); status.setText("در حال اتصال به موتور فارسی‌خوان...");
  tts=new TextToSpeech(this,result->{if(result==TextToSpeech.SUCCESS){int l=tts.setLanguage(new Locale("fa","IR"));ready=l!=TextToSpeech.LANG_MISSING_DATA&&l!=TextToSpeech.LANG_NOT_SUPPORTED;status.setText(ready?"موتور فارسی آماده است.":"صدای فارسی در موتور در دسترس نیست.");}else status.setText("موتور پیدا نشد؛ ابتدا APK موتور AvaCore را نصب کن.");},ENGINE);
 }
 private void buildScreen(){
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,28,24,24);root.setLayoutDirection(ViewGroup.LAYOUT_DIRECTION_RTL);root.setBackgroundColor(0xFFF5F7FB);
  TextView title=new TextView(this);title.setText("متن‌خوان فارسی");title.setTextSize(26);title.setTextColor(0xFF17324D);title.setGravity(Gravity.CENTER);root.addView(title,new LinearLayout.LayoutParams(-1,-2));
  TextView hint=new TextView(this);hint.setText("متن خودت را بنویس یا جای‌گذاری کن؛ سپس دکمهٔ خواندن را بزن.");hint.setTextSize(16);hint.setTextColor(0xFF425466);hint.setPadding(0,20,0,12);root.addView(hint);
  input=new EditText(this);input.setGravity(Gravity.TOP|Gravity.RIGHT);input.setTextDirection(android.view.View.TEXT_DIRECTION_RTL);input.setHint("متن فارسی را اینجا وارد کن...");input.setTextSize(18);input.setMinLines(7);input.setPadding(16,16,16,16);input.setBackgroundColor(0xFFFFFFFF);root.addView(input,new LinearLayout.LayoutParams(-1,0,1));
  Button speak=new Button(this);speak.setText("▶ خواندن متن");speak.setOnClickListener(v->{String s=input.getText().toString().trim();if(s.isEmpty())Toast.makeText(this,"اول یک متن وارد کن.",0).show();else if(ready)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"persian_text");else Toast.makeText(this,"موتور فارسی آماده نیست؛ نصب بودن AvaCore را بررسی کن.",1).show();});root.addView(speak,new LinearLayout.LayoutParams(-1,-2));
  Button stop=new Button(this);stop.setText("■ توقف");stop.setOnClickListener(v->{if(tts!=null)tts.stop();});root.addView(stop,new LinearLayout.LayoutParams(-1,-2));
  status=new TextView(this);status.setTextSize(14);status.setTextColor(0xFF425466);status.setPadding(4,12,4,4);root.addView(status);setContentView(root);
 }
 @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}