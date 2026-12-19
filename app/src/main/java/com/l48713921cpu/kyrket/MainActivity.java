package com.l48713921cpu.kyrket;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.TextToSpeech.EngineInfo;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private EditText input;
    private TextView status;
    private boolean ready = false;
    private String enginePackage = null;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
        enginePackage = findAvaCoreEngine();
        if (enginePackage == null) {
            status.setText("موتور AvaCore پیدا نشد. ابتدا برنامهٔ موتور فارسی را نصب کن و در تنظیمات تبدیل متن به گفتار گوشی انتخابش کن.");
            return;
        }
        status.setText("موتور پیدا شد؛ در حال آماده‌سازی...");
        tts = new TextToSpeech(this, result -> {
            if (result != TextToSpeech.SUCCESS) {
                status.setText("موتور نصب است، اما راه‌اندازی آن ناموفق بود.");
                return;
            }
            int language = tts.setLanguage(new Locale("fa", "IR"));
            ready = language != TextToSpeech.LANG_MISSING_DATA
                    && language != TextToSpeech.LANG_NOT_SUPPORTED;
            status.setText(ready
                    ? "موتور AvaCore آماده است."
                    : "موتور پیدا شد، اما صدای فارسی را در دسترس اعلام نکرد. تنظیمات موتور را بررسی کن.");
        }, enginePackage);
    }

    private String findAvaCoreEngine() {
        try {
            TextToSpeech probe = new TextToSpeech(this, null);
            List<EngineInfo> engines = probe.getEngines();
            probe.shutdown();
            for (EngineInfo engine : engines) {
                if (engine.name != null && engine.name.startsWith("com.github.opscalehub.avacore")) {
                    return engine.name;
                }
            }
        } catch (Exception ignored) { }
        return null;
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        root.setLayoutDirection(ViewGroup.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(0xFFF5F7FB);

        TextView title = new TextView(this);
        title.setText("متن‌خوان فارسی");
        title.setTextSize(26);
        title.setTextColor(0xFF17324D);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = new TextView(this);
        hint.setText("متن را وارد کن و دکمهٔ خواندن را بزن.");
        hint.setTextSize(16);
        hint.setTextColor(0xFF425466);
        hint.setPadding(0, 20, 0, 12);
        root.addView(hint);

        input = new EditText(this);
        input.setGravity(Gravity.TOP | Gravity.RIGHT);
        input.setTextDirection(android.view.View.TEXT_DIRECTION_RTL);
        input.setHint("متن فارسی...");
        input.setTextSize(18);
        input.setMinLines(7);
        input.setPadding(16, 16, 16, 16);
        input.setBackgroundColor(0xFFFFFFFF);
        root.addView(input, new LinearLayout.LayoutParams(-1, 0, 1));

        Button speak = new Button(this);
        speak.setText("▶ خواندن متن");
        speak.setOnClickListener(v -> {
            String value = input.getText().toString().trim();
            if (value.isEmpty()) {
                Toast.makeText(this, "اول متن را وارد کن.", Toast.LENGTH_SHORT).show();
            } else if (ready && tts != null) {
                tts.speak(value, TextToSpeech.QUEUE_FLUSH, null, "persian_text");
            } else {
                Toast.makeText(this, "موتور فارسی هنوز آماده نیست.", Toast.LENGTH_LONG).show();
            }
        });
        root.addView(speak, new LinearLayout.LayoutParams(-1, -2));

        Button stop = new Button(this);
        stop.setText("■ توقف");
        stop.setOnClickListener(v -> { if (tts != null) tts.stop(); });
        root.addView(stop, new LinearLayout.LayoutParams(-1, -2));

        status = new TextView(this);
        status.setTextSize(14);
        status.setTextColor(0xFF425466);
        status.setPadding(4, 12, 4, 4);
        root.addView(status);
        setContentView(root);
    }

    @Override protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}