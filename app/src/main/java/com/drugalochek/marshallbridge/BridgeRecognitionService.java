package com.drugalochek.marshallbridge;

import android.content.Intent;
import android.speech.RecognitionService;

// This no-op recognizer exists only because Android requires a recognitionService
// declaration for a VoiceInteractionService. Marshall Bridge does not perform
// speech recognition or request microphone access.
public class BridgeRecognitionService extends RecognitionService {
    @Override
    protected void onStartListening(Intent recognizerIntent, Callback listener) {
        // Voice recognition is intentionally not implemented.
    }

    @Override
    protected void onStopListening(Callback listener) {
        // No active recognition session.
    }

    @Override
    protected void onCancel(Callback listener) {
        // No active recognition session.
    }
}
