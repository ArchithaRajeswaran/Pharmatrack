package com.example.deepbluefrontend;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.vosk.Model;
import org.vosk.Recognizer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChatbotActivity extends AppCompatActivity {

    private RecyclerView recyclerChat;
    private ChatAdapter adapter;
    private final List<ChatMessage> messages = new ArrayList<>();

    private EditText editMessage;
    private ImageButton btnSend, btnMic, btnDashboard, btnPanic;

    private TextToSpeech tts;
    private String userLanguage;

    private Model voskModel;
    private Recognizer recognizer;
    private AudioRecorder audioRecorder;
    private boolean listening = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // ---------- UI BINDING ----------
        recyclerChat = findViewById(R.id.recyclerChat);
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);
        btnMic = findViewById(R.id.btnMic);
        btnDashboard = findViewById(R.id.btnDashboard);
        btnPanic = findViewById(R.id.btnPanic);

        // ---------- RECYCLER ----------
        adapter = new ChatAdapter(messages);
        recyclerChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerChat.setAdapter(adapter);

        // ---------- BUTTON ACTIONS ----------
        btnSend.setOnClickListener(v -> sendText());
        btnMic.setOnClickListener(v -> toggleMic());

        btnDashboard.setOnClickListener(v -> {
            startActivity(new Intent(ChatbotActivity.this, DashboardActivity.class));
            finish();
        });

        btnPanic.setOnClickListener(v ->
                Toast.makeText(this, "🚨 Emergency Alert Triggered", Toast.LENGTH_LONG).show()
        );

        askLanguageThenInit();
    }

    // ---------------- LANGUAGE ----------------
    private void askLanguageThenInit() {
        SharedPreferences prefs = getSharedPreferences("deepblue_prefs", MODE_PRIVATE);
        userLanguage = prefs.getString("chat_lang", null);

        if (userLanguage != null) {
            initAfterLanguage();
            return;
        }

        String[] labels = {"English", "தமிழ்", "हिन्दी", "తెలుగు"};
        String[] codes = {"en", "ta", "hi", "te"};

        new AlertDialog.Builder(this)
                .setTitle("Select Language")
                .setCancelable(false)
                .setItems(labels, (d, i) -> {
                    userLanguage = codes[i];
                    prefs.edit().putString("chat_lang", userLanguage).apply();
                    initAfterLanguage();
                })
                .show();
    }

    // ---------------- INIT ----------------
    private void initAfterLanguage() {
        setupTextToSpeech();
        setupOfflineSpeech();

        new Handler().postDelayed(() ->
                addBotMessage(getGreeting(userLanguage)), 400);
    }

    // ---------------- TTS ----------------
    private void setupTextToSpeech() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                Locale locale = Locale.ENGLISH;
                if ("ta".equals(userLanguage)) locale = new Locale("ta", "IN");
                if ("hi".equals(userLanguage)) locale = new Locale("hi", "IN");
                if ("te".equals(userLanguage)) locale = new Locale("te", "IN");
                tts.setLanguage(locale);
            }
        });
    }

    // ---------------- OFFLINE SPEECH ----------------
    private void setupOfflineSpeech() {
        try {
            String modelPath = copyModelIfNeeded("en");
            voskModel = new Model(modelPath);
            recognizer = new Recognizer(voskModel, 16000f);

            audioRecorder = new AudioRecorder(
                    this,
                    recognizer,
                    text -> runOnUiThread(() -> {
                        if (!TextUtils.isEmpty(text)) {
                            editMessage.setText(text);
                            sendText();
                        }
                    })
            );

        } catch (Exception e) {
            Toast.makeText(this, "Offline speech model error", Toast.LENGTH_LONG).show();
        }
    }

    // ---------------- COPY MODEL ----------------
    private String copyModelIfNeeded(String lang) throws Exception {
        File modelDir = new File(getFilesDir(), "models/" + lang);
        if (modelDir.exists() && modelDir.list() != null && modelDir.list().length > 0) {
            return modelDir.getAbsolutePath();
        }

        copyAssetsFolder(getAssets(), "models/" + lang, modelDir.getAbsolutePath());
        return modelDir.getAbsolutePath();
    }

    private void copyAssetsFolder(AssetManager am, String from, String to) throws Exception {
        String[] files = am.list(from);
        if (files == null) return;

        new File(to).mkdirs();

        for (String file : files) {
            String src = from + "/" + file;
            String dst = to + "/" + file;

            if (am.list(src) != null && am.list(src).length > 0) {
                copyAssetsFolder(am, src, dst);
            } else {
                InputStream in = am.open(src);
                OutputStream out = new FileOutputStream(dst);

                byte[] buffer = new byte[1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }

                in.close();
                out.close();
            }
        }
    }

    // ---------------- MIC ----------------
    private void toggleMic() {
        if (audioRecorder == null) return;

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO}, 101);
            return;
        }

        listening = !listening;

        if (listening) {
            btnMic.setImageResource(R.drawable.ic_send);
            audioRecorder.start();
        } else {
            btnMic.setImageResource(R.drawable.ic_mic);
            audioRecorder.stop();
        }
    }

    // ---------------- CHAT ----------------
    private void sendText() {
        String text = editMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        messages.add(new ChatMessage(text, ChatMessage.Sender.USER));
        adapter.notifyItemInserted(messages.size() - 1);
        editMessage.setText("");
        recyclerChat.scrollToPosition(messages.size() - 1);

        new Handler().postDelayed(() -> {
            String reply = "Please describe your symptoms clearly.";
            addBotMessage(reply);
            tts.speak(reply, TextToSpeech.QUEUE_ADD, null, "BOT");
        }, 500);
    }

    private void addBotMessage(String msg) {
        messages.add(new ChatMessage(msg, ChatMessage.Sender.BOT));
        adapter.notifyItemInserted(messages.size() - 1);
        recyclerChat.scrollToPosition(messages.size() - 1);
    }

    private String getGreeting(String l) {
        switch (l) {
            case "ta": return "வணக்கம்! எப்படி உதவலாம்?";
            case "hi": return "नमस्ते! मैं आपकी कैसे मदद कर सकता हूँ?";
            case "te": return "నమస్కారం! నేను ఎలా సహాయపడగలను?";
            default: return "Hello! How can I help you today?";
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioRecorder != null) audioRecorder.stop();
        if (voskModel != null) voskModel.close();
        if (tts != null) tts.shutdown();
    }
}
