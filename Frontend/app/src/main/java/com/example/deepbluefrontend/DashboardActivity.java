package com.example.deepbluefrontend;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import okhttp3.*;

import org.json.JSONArray;
import org.json.JSONObject;
import android.util.Log;


import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import android.text.Editable;
import android.text.TextWatcher;
import androidx.core.view.GravityCompat;



public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private LinearLayout textInputLayout, imageInputLayout;
    private EditText userTextInput;
    private Button btnSubmitText;

    private TextView reportOutput, recommendationOutput;
    private ProgressBar progressBar;

    private static final int IMAGE_PICK = 200;
    private String selectedDocType = "";

    private static final String OCR_URL =
            "https://ocr-backend-1jqo.onrender.com/analyze";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        textInputLayout = findViewById(R.id.textInputLayout);
        imageInputLayout = findViewById(R.id.imageInputLayout);
        userTextInput = findViewById(R.id.editHealthText);
        btnSubmitText = findViewById(R.id.btnSubmitText);
        Button btnGenerateReport = findViewById(R.id.btnGenerateReport);
        Button btnSuggest = findViewById(R.id.btnSuggest);
        reportOutput = findViewById(R.id.txtReport);
        recommendationOutput = findViewById(R.id.txtRecommendations);
        progressBar = findViewById(R.id.progressBar);
        Button btnText = findViewById(R.id.btnTextInput);
        Button btnImage = findViewById(R.id.btnImageInput);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(item -> handleMenu(item));

        FloatingActionButton chatbotFab = findViewById(R.id.chatbotFab);
        chatbotFab.setOnClickListener(v ->
                startActivity(new Intent(this, ChatbotActivity.class)));

        btnText.setOnClickListener(v -> {
            textInputLayout.setVisibility(View.VISIBLE);
            imageInputLayout.setVisibility(View.GONE);
        });

        btnImage.setOnClickListener(v -> showDocumentTypeDialog());

        userTextInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 2) {
                    btnSubmitText.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
        btnSubmitText.setOnClickListener(v -> {

            String input = userTextInput.getText().toString().trim();

            if (input.isEmpty()) {
                Toast.makeText(this, "Please enter health details", Toast.LENGTH_SHORT).show();
                return;
            }

            reportOutput.setText(
                    "📝 Text Analysis\n\n" +
                            "Entered Symptoms:\n" + input +
                            "\n\n⚠ This is not a final diagnosis."
            );

            recommendationOutput.setText(
                    "💡 Next Steps\n\n" +
                            "• Review symptoms carefully\n" +
                            "• Monitor condition\n" +
                            "• Consult a doctor if symptoms persist"
            );

            btnSubmitText.setVisibility(View.GONE);
        });
        btnGenerateReport.setOnClickListener(v -> {
            Toast.makeText(this, "Generating medical report...", Toast.LENGTH_SHORT).show();

            reportOutput.append(
                    "\n\n📄 Generated Report\n" +
                            "• Symptoms analyzed\n" +
                            "• Possible conditions identified\n" +
                            "• Follow-up recommended"
            );
        });
        btnSuggest.setOnClickListener(v -> {
            Toast.makeText(this, "Generating recommendations...", Toast.LENGTH_SHORT).show();

            recommendationOutput.append(
                    "\n\n💊 Recommendations\n" +
                            "• Stay hydrated\n" +
                            "• Proper rest\n" +
                            "• Avoid stress\n" +
                            "• Seek medical advice if needed"
            );
        });

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        toolbar.setNavigationOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START)
        );

    }

    // ================= DOCUMENT TYPE DIALOG =================
    private void showDocumentTypeDialog() {
        String[] options = {"Doctor Prescription", "Scan / Lab Report"};

        new AlertDialog.Builder(this)
                .setTitle("Select Document Type")
                .setItems(options, (d, i) -> {
                    selectedDocType = options[i];
                    pickImage();
                })
                .show();
    }

    // ================= IMAGE PICK =================
    private void pickImage() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");   // 🔥 ONLY images
        startActivityForResult(i, IMAGE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == IMAGE_PICK && resultCode == RESULT_OK) {
            uploadToOCR(data.getData());
        }
    }

    // ================= OCR UPLOAD =================
    private byte[] readBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

    private void uploadToOCR(Uri uri) {
        progressBar.setVisibility(View.VISIBLE);

        try {
            InputStream is = getContentResolver().openInputStream(uri);
            byte[] bytes = readBytes(is); // ✅ works on ALL Android versions

            RequestBody fileBody = RequestBody.create(
                    bytes,
                    MediaType.parse("image/*")
            );

            MultipartBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("image", "upload.jpg", fileBody) // ✅ BACKEND EXPECTS THIS
                    .build();

            Request request = new Request.Builder()
                    .url(OCR_URL)
                    .post(requestBody)
                    .build();

            new OkHttpClient().newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(DashboardActivity.this,
                                "OCR Failed: Network error",
                                Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(@NonNull Call call,
                                       @NonNull Response response) {
                    try {
                        String res = response.body().string();
                        Log.d("OCR_RESPONSE", res);

                        if (!response.isSuccessful()) {
                            runOnUiThread(() -> {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(DashboardActivity.this,
                                        "OCR Failed: Server error",
                                        Toast.LENGTH_LONG).show();
                            });
                            return;
                        }

                        JSONObject json = new JSONObject(res);
                        runOnUiThread(() -> displayOCRResult(json));

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            progressBar.setVisibility(View.GONE);
        }
    }



    // ================= DISPLAY RESULT =================
    private void displayOCRResult(JSONObject json) {
        progressBar.setVisibility(View.GONE);

        StringBuilder report = new StringBuilder("🧾 OCR Medical Analysis\n\n");

        try {
            JSONArray diagnoses = json.getJSONArray("diagnoses");
            for (int i = 0; i < diagnoses.length(); i++) {
                JSONObject d = diagnoses.getJSONObject(i);
                report.append("🔹 ").append(d.getString("disease"))
                        .append(" (")
                        .append(d.getDouble("confidence"))
                        .append("%)\n");
            }

            reportOutput.setText(report.toString());

            JSONObject labs = json.getJSONObject("labs");
            StringBuilder labText = new StringBuilder("🧪 Lab Values\n\n");

            labs.keys().forEachRemaining(k ->
                    labText.append(k.toUpperCase())
                            .append(": ")
                            .append(labs.opt(k))
                            .append("\n"));

            recommendationOutput.setText(labText.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= SIDEBAR =================
    private boolean handleMenu(@NonNull MenuItem item) {

        drawerLayout.closeDrawer(GravityCompat.START);
        Log.d("NAV", "Clicked: " + item.getItemId());


        int id = item.getItemId();

        if (id == R.id.nav_dashboard) {
            Toast.makeText(this, "Dashboard", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(this, ReportsActivity.class));
            return true;

        } else if (id == R.id.nav_analytics) {
            startActivity(new Intent(this, AnalyticsActivity.class));
            return true;

        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;

        } else if (id == R.id.nav_logout) {
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
            return true;
        }

        return false;
    }

}
