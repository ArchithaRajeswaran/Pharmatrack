package com.example.deepbluefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText emailInput, passwordInput;
    Button loginBtn;
    TextView signupLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginBtn);
        signupLink = findViewById(R.id.signupLink);

        // ✔ Go to Signup page
        signupLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });

        // ✔ LOGIN API CALL
        loginBtn.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter email & password", Toast.LENGTH_SHORT).show();
            return;
        }

        UserModel user = new UserModel();
        user.email = email;
        user.password = password;

        UserApi api = ApiClient.getClient().create(UserApi.class);

        api.loginUser(user).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    String res;

                    if (response.isSuccessful() && response.body() != null) {
                        // SUCCESS JSON
                        res = response.body().string();
                    } else if (response.errorBody() != null) {
                        // ERROR JSON
                        res = response.errorBody().string();
                    } else {
                        Toast.makeText(LoginActivity.this, "Empty server response", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    JSONObject json = new JSONObject(res);
                    String status = json.optString("status", "error");

                    if (status.equals("success")) {

                        getSharedPreferences("auth", MODE_PRIVATE)
                                .edit()
                                .putBoolean("logged_in", true)
                                .apply();

                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                        Intent i = new Intent(LoginActivity.this, ChatbotActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                        finish();
                    }
                    else {
                        String msg = json.optString("message", "Invalid credentials");
                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    Toast.makeText(LoginActivity.this, "JSON Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });



    }
}
