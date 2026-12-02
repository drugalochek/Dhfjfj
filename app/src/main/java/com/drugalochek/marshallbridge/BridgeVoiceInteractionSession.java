package com.drugalochek.marshallbridge;

import android.service.voice.VoiceInteractionSession;
import android.content.Context;

public class BridgeVoiceInteractionSession extends VoiceInteractionSession {
    public BridgeVoiceInteractionSession(Context context) {
        super(context);
    }

    @Override
    public void onShow(android.os.Bundle args, int showFlags) {
        // Intentionally no voice UI: this prototype is for button-event experiments.
        hide();
    }
}
