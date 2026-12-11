package com.example.deepbluefrontend;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import okhttp3.ResponseBody;
import retrofit2.Response;
import java.util.*;

public class SignupActivity extends AppCompatActivity {

    EditText nameInput, dobInput, emailInput, pincodeInput,
            passwordInput, confirmPasswordInput;

    AutoCompleteTextView cityInput, stateInput, countryInput;
    Spinner bloodGroupSpinner, languageSpinner;

    ProgressBar strengthBar;
    TextView strengthLabel;
    Button signUpBtn;

    String[] bloodGroups = {"Select Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    String[] languages = {"Select Language", "English", "Hindi", "Tamil", "Telugu", "Kannada", "Malayalam"};
    String[] cities = {"Chennai", "Mumbai", "Bengaluru", "Delhi", "Hyderabad"};
    String[] states = {"Tamil Nadu", "Maharashtra", "Karnataka", "Delhi"};
    String[] countries = {"India", "USA", "UK", "Australia"};

    Map<String, String> pincodeMap = new HashMap<String, String>() {{
        put("Chennai", "600001");
        put("Mumbai", "400001");
        put("Bengaluru", "560001");
        put("Delhi", "110001");
        put("Hyderabad", "500001");
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        initializeViews();
        setupAutoComplete();
        setupSpinners();
        setupDOBPicker();
        setupPasswordStrength();
        setupSignUp();
    }

    // -------------------------------
    private void initializeViews() {

        nameInput = findViewById(R.id.nameInput);
        dobInput = findViewById(R.id.dobInput);
        emailInput = findViewById(R.id.emailInput);

        cityInput = findViewById(R.id.cityInput);
        stateInput = findViewById(R.id.stateInput);
        countryInput = findViewById(R.id.countryInput);

        pincodeInput = findViewById(R.id.pincodeInput);

        bloodGroupSpinner = findViewById(R.id.bloodGroupSpinner);
        languageSpinner = findViewById(R.id.languageSpinner);

        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);

        strengthBar = findViewById(R.id.strengthBar);
        strengthLabel = findViewById(R.id.strengthLabel);

        signUpBtn = findViewById(R.id.signUpBtn);
    }

    // -------------------------------
    private void setupAutoComplete() {

        ArrayAdapter<String> cityAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cities);
        cityInput.setAdapter(cityAdapter);

        cityInput.setOnItemClickListener((adapterView, v, index, id) -> {
            String selectedCity = cityAdapter.getItem(index);
            if (pincodeMap.containsKey(selectedCity)) {
                pincodeInput.setText(pincodeMap.get(selectedCity));
            }
        });

        stateInput.setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, states));

        countryInput.setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, countries));
    }

    // -------------------------------
    private void setupSpinners() {

        ArrayAdapter<String> bloodAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bloodGroups);
        bloodGroupSpinner.setAdapter(bloodAdapter);

        ArrayAdapter<String> languageAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, languages);
        languageSpinner.setAdapter(languageAdapter);
    }

    // -------------------------------
    private void setupDOBPicker() {
        dobInput.setOnClickListener(v -> {
            new DatePickerDialog(
                    this,
                    (view, year, month, day) -> dobInput.setText(day + "/" + (month + 1) + "/" + year),
                    2000, 0, 1
            ).show();
        });
    }

    // -------------------------------
    private void setupPasswordStrength() {
        passwordInput.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int strength = calculateStrength(s.toString());
                strengthBar.setProgress(strength);

                String[] labels = {"Very Weak", "Weak", "Okay", "Strong", "Very Strong"};
                int[] colors = {0xFFE53935, 0xFFF57C00, 0xFFFFEB3B, 0xFF8BC34A, 0xFF4CAF50};

                strengthLabel.setText(labels[strength]);
                strengthLabel.setTextColor(colors[strength]);
            }

            @Override public void afterTextChanged(android.text.Editable s) {}
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        });
    }

    private int calculateStrength(String pwd) {
        int score = 0;

        if (pwd.length() >= 8) score++;
        if (pwd.matches(".*[A-Z].*")) score++;
        if (pwd.matches(".*[0-9].*")) score++;
        if (pwd.matches(".*[!@#$%^&*()_+{}|<>].*")) score++;

        return Math.min(score, 4);
    }


    // -------------------------------
    private void setupSignUp() {
        signUpBtn.setOnClickListener(v -> {

            if (!validateAll()) return;

            UserModel user = new UserModel();
            user.fullName = nameInput.getText().toString();
            user.dob = dobInput.getText().toString();
            user.email = emailInput.getText().toString();
            user.city = cityInput.getText().toString();
            user.state = stateInput.getText().toString();
            user.country = countryInput.getText().toString();
            user.pincode = pincodeInput.getText().toString();
            user.bloodGroup = bloodGroupSpinner.getSelectedItem().toString();
            user.language = languageSpinner.getSelectedItem().toString();
            user.password = passwordInput.getText().toString();

            UserApi api = ApiClient.getClient().create(UserApi.class);

            api.registerUser(user).enqueue(new Callback<UserModel>() {
                @Override
                public void onResponse(Call<UserModel> call, Response<UserModel> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        new AlertDialog.Builder(SignupActivity.this)
                                .setTitle("Success")
                                .setMessage("Account created successfully!")
                                .setPositiveButton("OK", (dialog, which) -> finish())
                                .show();
                    } else {
                        Toast.makeText(SignupActivity.this, "Failed! Try again", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<UserModel> call, Throwable t) {
                    Toast.makeText(SignupActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }



    // -------------------------------
    private boolean validateAll() {

        if (nameInput.getText().toString().trim().isEmpty() ||
                dobInput.getText().toString().trim().isEmpty() ||
                emailInput.getText().toString().trim().isEmpty() ||
                cityInput.getText().toString().trim().isEmpty() ||
                stateInput.getText().toString().trim().isEmpty() ||
                countryInput.getText().toString().trim().isEmpty() ||
                pincodeInput.getText().toString().trim().isEmpty() ||
                passwordInput.getText().toString().trim().isEmpty() ||
                confirmPasswordInput.getText().toString().trim().isEmpty()) {

            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (bloodGroupSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Select your blood group", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (languageSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Select a language", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!passwordInput.getText().toString()
                .equals(confirmPasswordInput.getText().toString())) {

            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }
}
