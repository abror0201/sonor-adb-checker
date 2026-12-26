package com.abkushu.sonoradbchecker;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.provider.Settings;
import android.content.Intent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.view.View;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView report;

    private String safe(String value) {
        return (value == null || value.length() == 0) ? "неизвестно" : value;
    }

    private String makeReport() {
        StringBuilder s = new StringBuilder();
        s.append("SONOR ADB CHECKER\n");
        s.append("==============================\n\n");
        s.append("Устройство: ").append(safe(Build.MODEL)).append("\n");
        s.append("Производитель: ").append(safe(Build.MANUFACTURER)).append("\n");
        s.append("Бренд: ").append(safe(Build.BRAND)).append("\n");
        s.append("Устройство ID: ").append(safe(Build.DEVICE)).append("\n");
        s.append("Android: ").append(Build.VERSION.RELEASE).append("\n");
        s.append("SDK API: ").append(Build.VERSION.SDK_INT).append("\n");
        s.append("Build ID: ").append(safe(Build.DISPLAY)).append("\n");
        s.append("Fingerprint: ").append(safe(Build.FINGERPRINT)).append("\n");
        s.append("CPU ABI: ").append(Build.CPU_ABI).append("\n");
        if (Build.VERSION.SDK_INT >= 21) {
            s.append("CPU ABI 2: ").append(Build.CPU_ABI2).append("\n");
        }
        s.append("\nADB / DEBUG\n");
        s.append("==============================\n");
        try {
            int adb = Settings.Secure.getInt(getContentResolver(), "adb_enabled", 0);
            s.append("USB debugging (adb_enabled): ").append(adb == 1 ? "ВКЛ" : "ВЫКЛ").append("\n");
        } catch (Exception e) {
            s.append("USB debugging: не удалось прочитать (").append(e.getClass().getSimpleName()).append(")\n");
        }
        try {
            int dev = Settings.Global.getInt(getContentResolver(), "development_settings_enabled", 0);
            s.append("Developer options: ").append(dev == 1 ? "ВКЛ" : "ВЫКЛ").append("\n");
        } catch (Throwable e) {
            try {
                int dev = Settings.Secure.getInt(getContentResolver(), "development_settings_enabled", 0);
                s.append("Developer options: ").append(dev == 1 ? "ВКЛ" : "ВЫКЛ").append("\n");
            } catch (Throwable ignored) {
                s.append("Developer options: недоступно для чтения\n");
            }
        }
        s.append("\nПримечание: приложение ничего не меняет в системе и не включает ADB.");
        return s.toString();
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        int pad = (int)(16 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("SONOR ADB Checker");
        title.setTextSize(24);
        layout.addView(title);

        report = new TextView(this);
        report.setTextSize(15);
        report.setText(makeReport());
        ScrollView scroll = new ScrollView(this);
        scroll.addView(report);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, 0, 1);
        layout.addView(scroll, rp);

        Button refresh = new Button(this);
        refresh.setText("Обновить диагностику");
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { report.setText(makeReport()); }
        });
        layout.addView(refresh);

        Button settings = new Button(this);
        settings.setText("Открыть настройки разработчика");
        settings.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS"));
                } catch (Exception e) {
                    report.append("\n\nНе удалось открыть стандартные настройки разработчика.");
                }
            }
        });
        layout.addView(settings);
        setContentView(layout);
    }
}
