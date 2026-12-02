package com.drugalochek.marshallbridge;

import android.content.Context;
import android.content.SharedPreferences;
import android.service.voice.VoiceInteractionSession;
import android.widget.Toast;

public class BridgeVoiceInteractionSession extends VoiceInteractionSession {
    public BridgeVoiceInteractionSession(Context context) {
        super(context);
    }

    @Override
    public void onShow(android.os.Bundle args, int showFlags) {
        SharedPreferences prefs = getContext().getSharedPreferences("bridge_state", Context.MODE_PRIVATE);
        int count = prefs.getInt("assist_invocations", 0) + 1;
        prefs.edit()
                .putInt("assist_invocations", count)
                .putLong("last_assist_invocation", System.currentTimeMillis())
                .apply();

        Toast.makeText(getContext(), "Marshall Bridge: нажатие M получено", Toast.LENGTH_SHORT).show();
        hide();
    }
}
