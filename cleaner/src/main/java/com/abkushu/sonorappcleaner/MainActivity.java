package com.abkushu.sonorappcleaner3;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String CHECKER = "com.abkushu.sonoradbchecker";
    private static final String INSPECTOR = "com.abkushu.sonoradbinspector";
    private static final String CLEANER_10 = "com.abkushu.sonorappcleaner";
    private static final String CLEANER_11 = "com.abkushu.sonorappcleaner2";
    private static final String CLEANER_12 = "com.abkushu.sonorappcleaner3";

    private static final String CVTE_STORE = "com.stark.store";
    private static final String CVTE_GRID = "com.stark.store.ui.select.AppSelectActivity";

    private TextView status;
    private TextView message;
    private TextView logView;
    private Button removeButton;
    private final StringBuilder logText = new StringBuilder();

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void log(String value) {
        logText.append(value).append('\n');
        if (logText.length() > 5000) logText.delete(0, logText.length() - 3500);
        if (logView != null) logView.setText(logText.toString());
        if (message != null) message.setText(value);
    }

    private boolean installed(String pkg) {
        try {
            getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        } catch (Throwable e) {
            log("Проверка пакета " + pkg + " не удалась: " + e);
            return false;
        }
    }

    private String state(String pkg) {
        return installed(pkg) ? "УСТАНОВЛЕНО" : "не найдено";
    }

    private String nextPackage() {
        if (installed(CHECKER)) return CHECKER;
        if (installed(INSPECTOR)) return INSPECTOR;
        if (installed(CLEANER_10)) return CLEANER_10;
        if (installed(CLEANER_11)) return CLEANER_11;
        if (installed(CLEANER_12)) return CLEANER_12;
        return null;
    }

    private String label(String pkg) {
        if (CHECKER.equals(pkg)) return "SONOR ADB Checker";
        if (INSPECTOR.equals(pkg)) return "SONOR ADB Inspector";
        if (CLEANER_10.equals(pkg)) return "SONOR App Cleaner 1.0";
        if (CLEANER_11.equals(pkg)) return "SONOR App Cleaner 1.1";
        if (CLEANER_12.equals(pkg)) return "SONOR App Cleaner 1.2 (самый новый)";
        return pkg;
    }

    private void refreshStatus() {
        try {
            String report =
                "УСТАНОВЛЕННЫЕ ПРИЛОЖЕНИЯ\n\n"
                + "Checker: " + state(CHECKER) + "\n"
                + "Inspector: " + state(INSPECTOR) + "\n"
                + "Cleaner 1.0: " + state(CLEANER_10) + "\n"
                + "Cleaner 1.1: " + state(CLEANER_11) + "\n"
                + "Cleaner 1.2: " + state(CLEANER_12) + "\n\n"
                + "CVTE Store: " + state(CVTE_STORE) + " (НЕ УДАЛЯТЬ)";
            status.setText(report);

            String next = nextPackage();
            if (next == null) {
                message.setText("Все наши приложения удалены.");
                removeButton.setEnabled(false);
                removeButton.setText("ГОТОВО");
            } else {
                message.setText("Следующее: " + label(next));
                removeButton.setEnabled(true);
                removeButton.setText("ОТКРЫТЬ УДАЛЕНИЕ СЛЕДУЮЩЕГО");
            }
        } catch (Throwable e) {
            log("Ошибка обновления статуса: " + e.getClass().getName() + ": " + e.getMessage());
        }
    }

    private void openCvteGrid() {
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.setComponent(new ComponentName(CVTE_STORE, CVTE_GRID));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            log("Открылся родной список приложений CVTE. Найди SONOR-приложение и выбери штатное удаление. Не удаляй com.stark.store.");
        } catch (Throwable e) {
            log("Не удалось открыть CVTE Apps: " + e.getClass().getName() + ": " + e.getMessage());
        }
    }

    private void onRemoveNext() {
        try {
            String pkg = nextPackage();
            if (pkg == null) {
                refreshStatus();
                return;
            }
            log("Очередь удаления: " + label(pkg) + ". На этой прошивке открываю список приложений CVTE вместо проблемного системного диалога.");
            openCvteGrid();
        } catch (Throwable e) {
            log("Ошибка кнопки удаления: " + e.getClass().getName() + ": " + e.getMessage());
        }
    }

    private void addButton(LinearLayout parent, String title, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setMinHeight(dp(52));
        b.setOnClickListener(action);
        parent.addView(b, new LinearLayout.LayoutParams(-1, -2));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            int pad = dp(16);
            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(pad, pad, pad, pad);
            root.setBackgroundColor(0xFF101820);

            TextView title = new TextView(this);
            title.setText("SONOR APP CLEANER 1.2");
            title.setTextSize(23);
            title.setTextColor(0xFFFFFFFF);
            root.addView(title);

            TextView info = new TextView(this);
            info.setText("Упрощённая версия без автоматического вызова системного удаления. Кнопка открывает родной список приложений CVTE.");
            info.setTextSize(14);
            info.setTextColor(0xFFFFD166);
            info.setPadding(0, dp(8), 0, dp(8));
            root.addView(info);

            ScrollView scroll = new ScrollView(this);
            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);

            status = new TextView(this);
            status.setTextSize(16);
            status.setTextColor(0xFFFFFFFF);
            status.setTextIsSelectable(true);
            content.addView(status);

            message = new TextView(this);
            message.setTextSize(16);
            message.setTextColor(0xFF80D8FF);
            message.setPadding(0, dp(12), 0, dp(8));
            content.addView(message);

            logView = new TextView(this);
            logView.setTextSize(13);
            logView.setTextColor(0xFFB9CAD8);
            content.addView(logView);

            scroll.addView(content);
            root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

            removeButton = new Button(this);
            removeButton.setAllCaps(false);
            removeButton.setTextSize(16);
            removeButton.setMinHeight(dp(54));
            removeButton.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { onRemoveNext(); }
            });
            root.addView(removeButton);

            addButton(root, "ОТКРЫТЬ СПИСОК APPS CVTE", new View.OnClickListener() {
                @Override public void onClick(View v) { openCvteGrid(); }
            });
            addButton(root, "ОБНОВИТЬ СТАТУС", new View.OnClickListener() {
                @Override public void onClick(View v) { refreshStatus(); }
            });

            setContentView(root);
            log("Приложение запущено. Cleaner 1.2.");
            refreshStatus();
        } catch (Throwable e) {
            android.widget.TextView error = new TextView(this);
            error.setText("SONOR App Cleaner не смог запуститься:\n"
                    + e.getClass().getName() + "\n" + e.getMessage());
            error.setTextSize(18);
            error.setPadding(dp(16), dp(16), dp(16), dp(16));
            setContentView(error);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (status != null) refreshStatus();
    }
}
