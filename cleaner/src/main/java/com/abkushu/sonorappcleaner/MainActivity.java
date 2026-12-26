package com.abkushu.sonorappcleaner2;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String CHECKER = "com.abkushu.sonoradbchecker";
    private static final String INSPECTOR = "com.abkushu.sonoradbinspector";
    private static final String OLD_CLEANER = "com.abkushu.sonorappcleaner";
    private static final String THIS_CLEANER = "com.abkushu.sonorappcleaner2";
    private static final String CVTE_STORE = "com.stark.store";
    private static final String CVTE_APP_GRID = "com.stark.store.ui.select.AppSelectActivity";

    private TextView status;
    private TextView message;
    private TextView diagnostics;
    private Button removeButton;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private boolean isInstalled(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String state(String packageName) {
        return isInstalled(packageName) ? "УСТАНОВЛЕНО" : "не установлено";
    }

    private String nextPackage() {
        if (isInstalled(CHECKER)) return CHECKER;
        if (isInstalled(INSPECTOR)) return INSPECTOR;
        if (isInstalled(OLD_CLEANER)) return OLD_CLEANER;
        if (isInstalled(THIS_CLEANER)) return THIS_CLEANER;
        return null;
    }

    private String packageLabel(String packageName) {
        if (CHECKER.equals(packageName)) return "SONOR ADB Checker";
        if (INSPECTOR.equals(packageName)) return "SONOR ADB Inspector";
        if (OLD_CLEANER.equals(packageName)) return "SONOR App Cleaner 1.0";
        if (THIS_CLEANER.equals(packageName)) return "SONOR App Cleaner 1.1 — последнее приложение";
        return packageName;
    }

    private void log(String text) {
        if (message != null) message.setText(text);
        if (diagnostics != null) {
            diagnostics.setText(diagnostics.getText().toString() + "\n" + text);
        }
    }

    private void refresh() {
        if (status != null) {
            status.setText(
                    "СОСТОЯНИЕ ПРИЛОЖЕНИЙ\n\n"
                    + "1. SONOR ADB Checker\n" + state(CHECKER) + "\n\n"
                    + "2. SONOR ADB Inspector\n" + state(INSPECTOR) + "\n\n"
                    + "3. SONOR App Cleaner 1.0\n" + state(OLD_CLEANER) + "\n\n"
                    + "4. SONOR App Cleaner 1.1 (это приложение)\n" + state(THIS_CLEANER) + "\n\n"
                    + "CVTE Store (не удалять): " + state(CVTE_STORE)
            );
        }

        String next = nextPackage();
        if (next == null) {
            if (message != null) message.setText("Все наши приложения удалены.");
            if (removeButton != null) {
                removeButton.setEnabled(false);
                removeButton.setText("ГОТОВО");
            }
        } else {
            if (message != null) message.setText("Следующее по очереди: " + packageLabel(next));
            if (removeButton != null) {
                removeButton.setEnabled(true);
                removeButton.setText("ПОПРОБОВАТЬ УДАЛИТЬ СЛЕДУЮЩЕЕ");
            }
        }
    }

    private void openCvteAppsGrid() {
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.setComponent(new ComponentName(CVTE_STORE, CVTE_APP_GRID));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            log("Запущен штатный список приложений CVTE. Ищи наши SONOR-приложения там и используй штатное удаление. Вернись сюда и нажми «Обновить статус».");
        } catch (Exception e) {
            log("Не удалось открыть штатную сетку CVTE Apps: "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private boolean launchUninstallAction(String action, String packageName) {
        try {
            Intent intent = new Intent(action);
            intent.setData(Uri.parse("package:" + packageName));
            intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            ResolveInfo resolver = getPackageManager().resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (resolver == null) {
                log("Нет системного обработчика " + action + ". Переключаюсь на штатную сетку CVTE Apps.");
                return false;
            }

            startActivityForResult(intent, 100);
            log("Отправлен запрос " + action + " для " + packageLabel(packageName)
                    + ". Проверь, появилось ли системное окно удаления.");
            return true;
        } catch (Exception e) {
            log("Вызов " + action + " завершился ошибкой: "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
            return false;
        }
    }

    private void requestUninstallNext() {
        String packageName = nextPackage();
        if (packageName == null) {
            refresh();
            return;
        }

        log("Нажата кнопка удаления: " + packageLabel(packageName));
        if (launchUninstallAction(Intent.ACTION_UNINSTALL_PACKAGE, packageName)) return;
        if (launchUninstallAction(Intent.ACTION_DELETE, packageName)) return;

        log("Универсальный экран удаления недоступен на этой прошивке. Открываю Apps grid CVTE.");
        openCvteAppsGrid();
    }

    private void addButton(LinearLayout parent, String text, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(17);
        b.setMinHeight(dp(54));
        b.setOnClickListener(listener);
        parent.addView(b, new LinearLayout.LayoutParams(-1, -2));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        int padding = dp(18);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padding, padding, padding, padding);
        root.setBackgroundColor(0xFF101820);

        TextView title = new TextView(this);
        title.setText("SONOR APP CLEANER 1.1");
        title.setTextSize(24);
        title.setTextColor(0xFFFFFFFF);
        root.addView(title);

        TextView warning = new TextView(this);
        warning.setText("Удаляет только наши пакеты. На прошивке CVTE стандартное удаление может не работать — поэтому добавлен запуск родной сетки Apps. Самый новый Cleaner идёт последним.");
        warning.setTextSize(15);
        warning.setTextColor(0xFFFFD166);
        warning.setPadding(0, dp(8), 0, dp(10));
        root.addView(warning);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        status = new TextView(this);
        status.setTextSize(17);
        status.setTextColor(0xFFFFFFFF);
        status.setTextIsSelectable(true);
        content.addView(status);

        message = new TextView(this);
        message.setTextSize(17);
        message.setTextColor(0xFF80D8FF);
        message.setPadding(0, dp(12), 0, dp(8));
        content.addView(message);

        diagnostics = new TextView(this);
        diagnostics.setTextSize(13);
        diagnostics.setTextColor(0xFFB9CAD8);
        diagnostics.setText("Журнал действий появится здесь.");
        diagnostics.setPadding(0, dp(8), 0, dp(8));
        content.addView(diagnostics);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        removeButton = new Button(this);
        removeButton.setAllCaps(false);
        removeButton.setTextSize(17);
        removeButton.setMinHeight(dp(56));
        removeButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                requestUninstallNext();
            }
        });
        root.addView(removeButton);

        addButton(root, "ОТКРЫТЬ РОДНОЙ СПИСОК APPS CVTE", new View.OnClickListener() {
            @Override public void onClick(View view) { openCvteAppsGrid(); }
        });
        addButton(root, "ОБНОВИТЬ СТАТУС", new View.OnClickListener() {
            @Override public void onClick(View view) {
                refresh();
                log("Статус пакетов обновлён.");
            }
        });

        setContentView(root);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        refresh();
        if (resultCode == RESULT_OK) {
            log("Системный экран вернул RESULT_OK. Проверяю фактический статус пакета.");
        } else {
            log("Экран удаления закрыт или отменён. Нажми «Обновить статус», чтобы проверить результат.");
        }
    }
}
