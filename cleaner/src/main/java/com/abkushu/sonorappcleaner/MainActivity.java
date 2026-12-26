package com.abkushu.sonorappcleaner;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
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
    private static final String CLEANER = "com.abkushu.sonorappcleaner";

    private TextView status;
    private TextView nextStep;
    private Button removeButton;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private boolean isInstalled(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private String state(String packageName) {
        return isInstalled(packageName) ? "УСТАНОВЛЕНО" : "УДАЛЕНО";
    }

    private String makeStatus() {
        StringBuilder s = new StringBuilder();
        s.append("СОСТОЯНИЕ ПРИЛОЖЕНИЙ\n\n");
        s.append("1. SONOR ADB Checker\n")
                .append(CHECKER).append("\n")
                .append(state(CHECKER)).append("\n\n");
        s.append("2. SONOR ADB Inspector\n")
                .append(INSPECTOR).append("\n")
                .append(state(INSPECTOR)).append("\n\n");
        s.append("3. SONOR App Cleaner (это приложение)\n")
                .append(CLEANER).append("\n")
                .append(state(CLEANER)).append("\n");
        return s.toString();
    }

    private String nextPackage() {
        if (isInstalled(CHECKER)) return CHECKER;
        if (isInstalled(INSPECTOR)) return INSPECTOR;
        if (isInstalled(CLEANER)) return CLEANER;
        return null;
    }

    private String packageLabel(String packageName) {
        if (CHECKER.equals(packageName)) return "SONOR ADB Checker";
        if (INSPECTOR.equals(packageName)) return "SONOR ADB Inspector";
        if (CLEANER.equals(packageName)) return "SONOR App Cleaner — последнее приложение";
        return packageName;
    }

    private void refresh() {
        if (status != null) status.setText(makeStatus());

        String next = nextPackage();
        if (next == null) {
            nextStep.setText("Все три приложения удалены.");
            removeButton.setEnabled(false);
            removeButton.setText("ГОТОВО");
        } else {
            nextStep.setText("Следующий шаг: " + packageLabel(next));
            removeButton.setEnabled(true);
            if (CLEANER.equals(next)) {
                removeButton.setText("УДАЛИТЬ CLEANER (ПОСЛЕДНИМ)");
            } else {
                removeButton.setText("УДАЛИТЬ СЛЕДУЮЩЕЕ ПРИЛОЖЕНИЕ");
            }
        }
    }

    private void requestUninstallNext() {
        String packageName = nextPackage();
        if (packageName == null) {
            refresh();
            return;
        }

        try {
            Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
            intent.setData(Uri.parse("package:" + packageName));
            intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
            startActivityForResult(intent, 100);
        } catch (Exception e) {
            nextStep.setText("Не удалось открыть системное удаление: "
                    + e.getClass().getSimpleName() + ": " + e.getMessage()
                    + "\nПопробуй удалить это приложение через настройки Android.");
        }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        int padding = dp(20);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padding, padding, padding, padding);
        root.setBackgroundColor(0xFF101820);

        TextView title = new TextView(this);
        title.setText("SONOR APP CLEANER");
        title.setTextSize(25);
        title.setTextColor(0xFFFFFFFF);
        title.setPadding(0, 0, 0, dp(12));
        root.addView(title);

        TextView warning = new TextView(this);
        warning.setText("Удаляет только два наших приложения и себя. "
                + "Для каждого удаления Android покажет системное подтверждение. "
                + "Нажми «Удалить» в системном окне; при отмене приложение останется.");
        warning.setTextSize(16);
        warning.setTextColor(0xFFFFD166);
        warning.setPadding(0, 0, 0, dp(14));
        root.addView(warning);

        ScrollView scroll = new ScrollView(this);
        status = new TextView(this);
        status.setTextSize(17);
        status.setTextColor(0xFFFFFFFF);
        status.setTextIsSelectable(true);
        scroll.addView(status);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        nextStep = new TextView(this);
        nextStep.setTextSize(17);
        nextStep.setTextColor(0xFF80D8FF);
        nextStep.setPadding(0, dp(14), 0, dp(8));
        root.addView(nextStep);

        removeButton = new Button(this);
        removeButton.setTextSize(18);
        removeButton.setAllCaps(false);
        removeButton.setMinHeight(dp(58));
        removeButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                requestUninstallNext();
            }
        });
        root.addView(removeButton, new LinearLayout.LayoutParams(-1, -2));

        Button refreshButton = new Button(this);
        refreshButton.setText("ОБНОВИТЬ СТАТУС");
        refreshButton.setAllCaps(false);
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                refresh();
            }
        });
        root.addView(refreshButton, new LinearLayout.LayoutParams(-1, -2));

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
    }
}
