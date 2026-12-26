package com.abkushu.sonoradbchecker;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView report;
    private TextView keyLog;
    private final StringBuilder keyEvents = new StringBuilder();

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private String valueOrUnknown(String value) {
        return value == null || value.trim().isEmpty() ? "(пусто / недоступно)" : value.trim();
    }

    private String readProperty(String key) {
        Process process = null;
        try {
            process = new ProcessBuilder("getprop", key).redirectErrorStream(true).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String value = reader.readLine();
            reader.close();
            process.waitFor();
            return value == null ? "" : value.trim();
        } catch (Exception e) {
            if (process != null) process.destroy();
            return "";
        }
    }

    private String runPs() {
        Process process = null;
        try {
            process = new ProcessBuilder("ps", "-A").redirectErrorStream(true).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.toLowerCase(Locale.ROOT).contains("adbd")) {
                    output.append(line).append('\n');
                }
            }
            reader.close();
            process.waitFor();
            return output.toString().trim();
        } catch (Exception e) {
            if (process != null) process.destroy();
            return "";
        }
    }

    private boolean packageExists(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean activityResolves(String action) {
        try {
            Intent intent = new Intent(action);
            ResolveInfo info = getPackageManager().resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            return info != null;
        } catch (Exception e) {
            return false;
        }
    }

    private String findAdbdBinaries() {
        String[] paths = {
                "/system/bin/adbd",
                "/system_ext/bin/adbd",
                "/vendor/bin/adbd",
                "/vendor/bin/hw/adbd",
                "/apex/com.android.adbd/bin/adbd"
        };
        List<String> found = new ArrayList<>();
        for (String path : paths) {
            try {
                File file = new File(path);
                if (file.exists()) {
                    found.add(path + (file.canExecute() ? " [executable]" : " [exists]"));
                }
            } catch (Exception ignored) { }
        }
        return found.isEmpty() ? "Не обнаружен доступными проверками (это не доказывает отсутствие)" :
                android.text.TextUtils.join("\n", found);
    }

    private String makeReport() {
        StringBuilder s = new StringBuilder();
        s.append("SONOR ADB INSPECTOR 2.0\n");
        s.append("================================\n\n");
        s.append("УСТРОЙСТВО\n");
        s.append("Модель: ").append(valueOrUnknown(Build.MODEL)).append('\n');
        s.append("Производитель: ").append(valueOrUnknown(Build.MANUFACTURER)).append('\n');
        s.append("Бренд: ").append(valueOrUnknown(Build.BRAND)).append('\n');
        s.append("Device: ").append(valueOrUnknown(Build.DEVICE)).append('\n');
        s.append("Android: ").append(Build.VERSION.RELEASE).append(" / API ").append(Build.VERSION.SDK_INT).append('\n');
        s.append("Build display: ").append(valueOrUnknown(Build.DISPLAY)).append('\n');
        s.append("Fingerprint: ").append(valueOrUnknown(Build.FINGERPRINT)).append('\n');
        s.append("Build type: ").append(valueOrUnknown(Build.TYPE)).append('\n');
        s.append("Build tags: ").append(valueOrUnknown(Build.TAGS)).append('\n');
        s.append("ABI: ").append(Build.CPU_ABI);
        if (Build.VERSION.SDK_INT >= 21) s.append(", ").append(Build.CPU_ABI2);
        s.append("\n\nADB / СИСТЕМНЫЕ СВОЙСТВА\n");
        s.append("init.svc.adbd: ").append(valueOrUnknown(readProperty("init.svc.adbd"))).append('\n');
        s.append("persist.adb.tcp.port: ").append(valueOrUnknown(readProperty("persist.adb.tcp.port"))).append('\n');
        s.append("service.adb.tcp.port: ").append(valueOrUnknown(readProperty("service.adb.tcp.port"))).append('\n');
        s.append("ro.adb.secure: ").append(valueOrUnknown(readProperty("ro.adb.secure"))).append('\n');
        s.append("ro.debuggable: ").append(valueOrUnknown(readProperty("ro.debuggable"))).append('\n');
        s.append("ro.build.type: ").append(valueOrUnknown(readProperty("ro.build.type"))).append('\n');
        s.append("ro.CVT_EN_ADB: ").append(valueOrUnknown(readProperty("ro.CVT_EN_ADB"))).append('\n');
        s.append("ro.CVT_DEF_ADB_DEFAULT_VALUE: ").append(valueOrUnknown(readProperty("ro.CVT_DEF_ADB_DEFAULT_VALUE"))).append('\n');
        s.append("sys.usb.config: ").append(valueOrUnknown(readProperty("sys.usb.config"))).append('\n');
        s.append("persist.sys.usb.config: ").append(valueOrUnknown(readProperty("persist.sys.usb.config"))).append('\n');
        s.append("ro.hardware: ").append(valueOrUnknown(readProperty("ro.hardware"))).append('\n');
        s.append("ro.board.platform: ").append(valueOrUnknown(readProperty("ro.board.platform"))).append('\n');
        s.append("ro.product.board: ").append(valueOrUnknown(readProperty("ro.product.board"))).append('\n');
        s.append("ro.product.device: ").append(valueOrUnknown(readProperty("ro.product.device"))).append('\n');
        s.append("\nadbd binary:\n").append(findAdbdBinaries()).append('\n');
        String ps = runPs();
        s.append("Процесс adbd: ").append(ps.isEmpty() ? "не найден / список процессов ограничен" : "НАЙДЕН").append('\n');
        if (!ps.isEmpty()) s.append(ps).append('\n');

        s.append("\nCVTE COMPONENTS\n");
        String[] packages = {
                "com.cvte.settings",
                "com.cvte.tv.setting",
                "com.cvte.tv.globalui",
                "com.cvte.fac.menu",
                "com.cvte.tv.launcher.space"
        };
        for (String name : packages) {
            s.append(name).append(": ").append(packageExists(name) ? "установлен" : "не виден / не установлен").append('\n');
        }

        s.append("\nДОСТУПНЫЕ ЭКРАНЫ\n");
        s.append("Android Settings: ").append(activityResolves("android.settings.SETTINGS") ? "есть" : "не найден").append('\n');
        s.append("Developer Settings: ").append(activityResolves("android.settings.APPLICATION_DEVELOPMENT_SETTINGS") ? "есть" : "не найден").append('\n');

        try {
            int adb = Settings.Secure.getInt(getContentResolver(), "adb_enabled", -1);
            s.append("Settings.Secure adb_enabled: ").append(adb).append('\n');
        } catch (Exception e) {
            s.append("Settings.Secure adb_enabled: чтение недоступно\n");
        }
        s.append("\nВАЖНО: флаг adb_enabled, прочитанный обычным приложением, не является окончательным доказательством состояния ADB.");
        return s.toString();
    }

    private void appendToReport(String extra) {
        if (report != null) report.setText(report.getText().toString() + extra);
    }

    private void refreshReport() {
        report.setText(makeReport());
    }

    private void addButton(LinearLayout parent, String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(18);
        button.setAllCaps(false);
        button.setMinHeight(dp(54));
        button.setOnClickListener(listener);
        parent.addView(button, new LinearLayout.LayoutParams(-1, -2));
    }

    private void launchSourcePicker() {
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(
                    "com.cvte.tv.globalui",
                    "com.cvte.tv.globalui.InputSourceActivity"
            ));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            appendToReport("\n\nНе удалось открыть CVTE Source Picker: "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void launchSettings(String action, String label) {
        try {
            startActivity(new Intent(action));
        } catch (Exception e) {
            appendToReport("\n\n" + label + ": экран недоступен ("
                    + e.getClass().getSimpleName() + ")");
        }
    }

    private void recordKey(KeyEvent event) {
        String keyName = KeyEvent.keyCodeToString(event.getKeyCode());
        int unicode = event.getUnicodeChar();
        String character = unicode > 0 ? new String(Character.toChars(unicode)) : "-";
        String deviceName = event.getDevice() == null ? "unknown" : event.getDevice().getName();
        keyEvents.append(keyName)
                .append(" | keyCode=").append(event.getKeyCode())
                .append(" | scanCode=").append(event.getScanCode())
                .append(" | char=").append(character)
                .append(" | device=").append(deviceName)
                .append('\n');
        if (keyEvents.length() > 1800) {
            keyEvents.delete(0, keyEvents.length() - 1200);
        }
        if (keyLog != null) keyLog.setText(keyEvents.toString());
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            recordKey(event);
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        int padding = dp(18);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padding, padding, padding, padding);
        root.setBackgroundColor(0xFF101820);
        root.setFocusableInTouchMode(true);

        TextView title = new TextView(this);
        title.setText("SONOR ADB INSPECTOR 2.0");
        title.setTextSize(25);
        title.setTextColor(0xFFFFFFFF);
        title.setPadding(0, 0, 0, dp(10));
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("Диагностика ADB / CVTE. Ничего не меняет в системе.");
        note.setTextSize(16);
        note.setTextColor(0xFFB9CAD8);
        root.addView(note);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(10), 0, dp(10));

        report = new TextView(this);
        report.setTextSize(15);
        report.setTextColor(0xFFFFFFFF);
        report.setTextIsSelectable(true);
        report.setText(makeReport());
        content.addView(report);

        TextView keyTitle = new TextView(this);
        keyTitle.setText("\nТЕСТ КЛАВИАТУРЫ\nНажми сюда, затем кнопки клавиатуры. Особо проверь клавишу Menu / Application.");
        keyTitle.setTextSize(17);
        keyTitle.setTextColor(0xFFFFD166);
        content.addView(keyTitle);

        EditText keyInput = new EditText(this);
        keyInput.setSingleLine(true);
        keyInput.setTextColor(0xFFFFFFFF);
        keyInput.setHintTextColor(0xFF9EACB8);
        keyInput.setHint("Поле для проверки ввода: Menu, затем 1147");
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT);
        content.addView(keyInput);

        keyLog = new TextView(this);
        keyLog.setTextSize(14);
        keyLog.setTextColor(0xFFB9CAD8);
        keyLog.setText("Нажатия клавиш появятся здесь.");
        content.addView(keyLog);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        addButton(root, "ОТКРЫТЬ ВЫБОР ВХОДА (CVTE)", new View.OnClickListener() {
            @Override public void onClick(View v) { launchSourcePicker(); }
        });
        addButton(root, "ОБНОВИТЬ ДИАГНОСТИКУ", new View.OnClickListener() {
            @Override public void onClick(View v) { refreshReport(); }
        });
        addButton(root, "ОТКРЫТЬ ОБЫЧНЫЕ НАСТРОЙКИ", new View.OnClickListener() {
            @Override public void onClick(View v) { launchSettings("android.settings.SETTINGS", "Настройки"); }
        });
        addButton(root, "ОТКРЫТЬ НАСТРОЙКИ РАЗРАБОТЧИКА", new View.OnClickListener() {
            @Override public void onClick(View v) { launchSettings("android.settings.APPLICATION_DEVELOPMENT_SETTINGS", "Developer settings"); }
        });

        setContentView(root);
        root.requestFocus();
    }
}
