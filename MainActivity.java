package com.ariyan.ai;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.Manifest;
import android.content.pm.PackageInfo;
import android.speech.tts.TextToSpeech;
import java.util.*;

public class MainActivity extends Activity {
    WebView web;
    SpeechRecognizer recognizer;
    TextToSpeech tts;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(8,12,25));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(8,12,25));
        web = new WebView(this);
        web.setBackgroundColor(android.graphics.Color.rgb(8,12,25));
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        tts = new TextToSpeech(this, status -> {});
    }
    class Bridge {
        @JavascriptInterface public void speak(String text) {
            runOnUiThread(() -> { if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ariyan"); });
        }
        @JavascriptInterface public void listen() {
            runOnUiThread(() -> startListening());
        }
    }
    void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            web.evaluateJavascript("voiceResult('এই ডিভাইসে ভয়েস রিকগনিশন পাওয়া যায়নি।')", null); return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 10); return;
        }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) {}
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) { web.evaluateJavascript("voiceResult('ভয়েস বোঝা যায়নি, আবার চেষ্টা করো।')", null); }
            public void onResults(Bundle r) {
                ArrayList<String> a = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (a != null && !a.isEmpty()) {
                    String s = a.get(0).replace("\\", "\\\\").replace("'", "\\'");
                    web.evaluateJavascript("voiceResult('" + s + "')", null);
                }
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "ARIYAN AI-কে বলুন");
        recognizer.startListening(i);
    }
    @Override public void onRequestPermissionsResult(int q, String[] p, int[] g) {
        super.onRequestPermissionsResult(q,p,g);
        if (q == 10 && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) startListening();
    }
    @Override public void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
