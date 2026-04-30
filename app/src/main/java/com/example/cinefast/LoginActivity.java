package com.example.cinefast;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "CineFAST";
    private static final String PREF_NAME = "cinefast_session_pref";
    private static final String KEY_REMEMBER_ME = "remember_me";

    private EditText etEmail, etPassword;
    private CheckBox cbRememberMe;
    private MaterialButton btnLogIn;
    private TextView tvRegister, tvForgotPassword;
    private ImageButton btnBack;

    private FirebaseAuth mAuth;
    private FirebaseUser user;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        mAuth = FirebaseAuth.getInstance();
        user = mAuth.getCurrentUser();

        boolean rememberMe = sharedPreferences.getBoolean(KEY_REMEMBER_ME, false);

        if (user != null && rememberMe) {
            navigateToMain();
        } else {
            mAuth.signOut();
        }

        setContentView(R.layout.activity_login);

        init();
        setupClickListeners();
    }

    private void init() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogIn = findViewById(R.id.btnLogIn);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        btnBack = findViewById(R.id.btnBackLogIn);
    }

    private void setupClickListeners() {
        btnLogIn.setOnClickListener(v -> loginUser());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, SignupActivity.class));
            finish();
        });

        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(this, OnboardingScreen.class));
            finish();
        });

        tvForgotPassword.setOnClickListener(v -> {
            // Optional: Implement forgot password functionality
            Toast.makeText(this, "Forgot password feature coming soon", Toast.LENGTH_SHORT).show();
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        // Show loading state
        btnLogIn.setEnabled(false);
        btnLogIn.setText("Logging in...");

        // Firebase Authentication
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    btnLogIn.setEnabled(true);
                    btnLogIn.setText("Log In");

                    if (task.isSuccessful()) {
                        // Sign in success
                        Log.d(TAG, "signInWithEmail:success");
                        user = mAuth.getCurrentUser();

                        // Save session
                        saveSession();

                        Toast.makeText(LoginActivity.this, "Login successful!",
                                Toast.LENGTH_SHORT).show();

                        navigateToMain();
                    } else {
                        // Sign in failed
                        Log.w(TAG, "signInWithEmail:failure", task.getException());
                        Toast.makeText(LoginActivity.this,
                                "Authentication failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveSession() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_REMEMBER_ME, cbRememberMe.isChecked());
        editor.apply();
    }
    private void navigateToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}