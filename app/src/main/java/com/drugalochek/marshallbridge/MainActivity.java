package com.drugalochek.marshallbridge;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.ComponentName;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.service.voice.VoiceInteractionService;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView assistantStatus;
    private TextView diagnosticStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(Color.rgb(246, 247, 249));
        window.setNavigationBarColor(Color.rgb(246, 247, 249));
        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        int page = Color.rgb(246, 247, 249);
        int ink = Color.rgb(24, 27, 32);
        int muted = Color.rgb(105, 112, 122);
        int accent = Color.rgb(31, 35, 41);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(page);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(28));
        root.setBackgroundColor(page);
        scroll.addView(root);

        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            int top;
            int bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            root.setPadding(dp(24), dp(20) + top, dp(24), dp(24) + bottom);
            return insets;
        });

        TextView eyebrow = new TextView(this);
        eyebrow.setText("MARSHALL  /  YANDEX MUSIC");
        eyebrow.setTextSize(12);
        eyebrow.setLetterSpacing(0.10f);
        eyebrow.setTextColor(muted);
        root.addView(eyebrow);

        TextView title = new TextView(this);
        title.setText("Marshall Bridge");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(ink);
        LinearLayout.LayoutParams titleParams = params(-1, -2);
        titleParams.topMargin = dp(12);
        root.addView(title, titleParams);

        TextView subtitle = new TextView(this);
        subtitle.setText("Настройка кнопки M для управления музыкой");
        subtitle.setTextSize(15);
        subtitle.setTextColor(muted);
        LinearLayout.LayoutParams subParams = params(-1, -2);
        subParams.topMargin = dp(8);
        root.addView(subtitle, subParams);

        LinearLayout statusCard = new LinearLayout(this);
        statusCard.setOrientation(LinearLayout.VERTICAL);
        statusCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        statusCard.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams cardParams = params(-1, -2);
        cardParams.topMargin = dp(30);
        root.addView(statusCard, cardParams);

        TextView statusCaption = new TextView(this);
        statusCaption.setText("СИСТЕМНЫЙ ПОМОЩНИК");
        statusCaption.setTextSize(11);
        statusCaption.setLetterSpacing(0.08f);
        statusCaption.setTextColor(muted);
        statusCard.addView(statusCaption);

        assistantStatus = new TextView(this);
        assistantStatus.setTextSize(17);
        assistantStatus.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        assistantStatus.setTextColor(ink);
        LinearLayout.LayoutParams statusParams = params(-1, -2);
        statusParams.topMargin = dp(10);
        statusCard.addView(assistantStatus, statusParams);

        diagnosticStatus = new TextView(this);
        diagnosticStatus.setTextSize(12);
        diagnosticStatus.setTextColor(muted);
        LinearLayout.LayoutParams diagnosticParams = params(-1, -2);
        diagnosticParams.topMargin = dp(12);
        statusCard.addView(diagnosticStatus, diagnosticParams);

        Button settingsButton = new Button(this);
        settingsButton.setText("Назначить цифровым помощником");
        settingsButton.setTextColor(Color.WHITE);
        settingsButton.setAllCaps(false);
        settingsButton.setTextSize(15);
        settingsButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        LinearLayout.LayoutParams buttonParams = params(-1, dp(54));
        buttonParams.topMargin = dp(18);
        statusCard.addView(settingsButton, buttonParams);
        settingsButton.setOnClickListener(v -> openAssistantSettings());

        TextView section = new TextView(this);
        section.setText("СОСТОЯНИЕ ПРОЕКТА");
        section.setTextSize(11);
        section.setLetterSpacing(0.08f);
        section.setTextColor(muted);
        LinearLayout.LayoutParams sectionParams = params(-1, -2);
        sectionParams.topMargin = dp(30);
        root.addView(section, sectionParams);

        addInfo(root, "Приложение установлено", "Экран и системная регистрация доступны.");
        addInfo(root, "Вызов помощника", "Приложение принимает системный ACTION_ASSIST и показывает подтверждение.");
        addInfo(root, "Яндекс Музыка", "Действия «лайк», «следующий трек» и «пауза» пока не подключены.");

        TextView footer = new TextView(this);
        footer.setText("Если кнопка M отправляет стандартный системный вызов помощника, Marshall Bridge должен открыть это приложение вместо экрана выбора.");
        footer.setTextSize(13);
        footer.setTextColor(muted);
        LinearLayout.LayoutParams footerParams = params(-1, -2);
        footerParams.topMargin = dp(26);
        root.addView(footer, footerParams);

        setContentView(scroll);
        handleAssistIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleAssistIntent(intent);
    }

    private void handleAssistIntent(Intent intent) {
        if (intent != null && Intent.ACTION_ASSIST.equals(intent.getAction())) {
            int count = getSharedPreferences("bridge_state", MODE_PRIVATE)
                    .getInt("assist_activity_invocations", 0) + 1;
            getSharedPreferences("bridge_state", MODE_PRIVATE).edit()
                    .putInt("assist_activity_invocations", count)
                    .putLong("last_assist_activity_invocation", System.currentTimeMillis())
                    .apply();

            if (assistantStatus != null) {
                assistantStatus.setText("Получен системный вызов ACTION_ASSIST");
                assistantStatus.setTextColor(Color.rgb(35, 125, 76));
            }
            Toast.makeText(this, "Marshall Bridge: системный вызов получен", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 41) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                android.app.role.RoleManager roles =
                        (android.app.role.RoleManager) getSystemService(ROLE_SERVICE);
                if (roles != null && roles.isRoleHeld(android.app.role.RoleManager.ROLE_ASSISTANT)) {
                    Toast.makeText(this, "Marshall Bridge назначен помощником", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this,
                            "Android не назначил приложение помощником. Если окно выбора не появилось, значит приложение не прошло системную проверку.",
                            Toast.LENGTH_LONG).show();
                }
            }
            refreshAssistantStatus();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAssistantStatus();
    }

    private void refreshAssistantStatus() {
        if (assistantStatus == null) return;

        boolean roleHeld = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            android.app.role.RoleManager roles =
                    (android.app.role.RoleManager) getSystemService(ROLE_SERVICE);
            roleHeld = roles != null
                    && roles.isRoleHeld(android.app.role.RoleManager.ROLE_ASSISTANT);
        }

        ComponentName service = new ComponentName(this, BridgeVoiceInteractionService.class);
        boolean activeService = VoiceInteractionService.isActiveService(this, service);

        String selectedService = Settings.Secure.getString(
                getContentResolver(), "voice_interaction_service");
        String selectedAssistant = Settings.Secure.getString(
                getContentResolver(), "assistant");

        if (roleHeld && activeService) {
            assistantStatus.setText("Marshall Bridge активен как системный помощник");
            assistantStatus.setTextColor(Color.rgb(35, 125, 76));
        } else if (roleHeld) {
            assistantStatus.setText("Роль назначена, но Android не активировал VoiceInteractionService");
            assistantStatus.setTextColor(Color.rgb(176, 92, 35));
        } else {
            assistantStatus.setText("Marshall Bridge не назначен системным помощником");
            assistantStatus.setTextColor(Color.rgb(176, 92, 35));
        }

        if (diagnosticStatus != null) {
            diagnosticStatus.setText(
                    "ROLE_ASSISTANT: " + roleHeld
                    + "\nVoiceInteractionService active: " + activeService
                    + "\nvoice_interaction_service: " + valueOrEmpty(selectedService)
                    + "\nassistant: " + valueOrEmpty(selectedAssistant));
        }
    }

    private String valueOrEmpty(String value) {
        return value == null || value.isEmpty() ? "(пусто)" : value;
    }

    private void openAssistantSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            android.app.role.RoleManager roles =
                    (android.app.role.RoleManager) getSystemService(ROLE_SERVICE);
            if (roles != null && roles.isRoleAvailable(android.app.role.RoleManager.ROLE_ASSISTANT)) {
                try {
                    startActivityForResult(
                            roles.createRequestRoleIntent(android.app.role.RoleManager.ROLE_ASSISTANT),
                            41
                    );
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, "Android не смог открыть запрос роли помощника", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
                }
                return;
            }
        }
        try {
            startActivity(new Intent(Settings.ACTION_VOICE_INPUT_SETTINGS));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
        }
    }

    private void addInfo(LinearLayout root, String heading, String detail) {
        TextView item = new TextView(this);
        item.setText(heading + "\n" + detail);
        item.setTextSize(14);
        item.setTextColor(Color.rgb(45, 50, 58));
        item.setPadding(dp(16), dp(14), dp(16), dp(14));
        item.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams p = params(-1, -2);
        p.topMargin = dp(10);
        root.addView(item, p);
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}