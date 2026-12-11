package com.example.deepbluefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class IntroActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean loggedIn = getSharedPreferences("auth", MODE_PRIVATE)
                .getBoolean("logged_in", false);

        if (loggedIn) {
            startActivity(new Intent(this, ChatbotActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_intro);

        findViewById(R.id.btnGetStarted).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class))
        );
    }
}
