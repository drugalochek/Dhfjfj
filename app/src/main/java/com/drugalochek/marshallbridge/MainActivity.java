package com.drugalochek.marshallbridge;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView view = new TextView(this);
        view.setText("Marshall Yandex Bridge\\n\\nPrototype installed. Set this app as the digital assistant in Android settings to test assistant handoff.");
        view.setTextSize(18);
        view.setPadding(32, 48, 32, 32);
        setContentView(view);
    }
}
