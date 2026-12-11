package com.bmiapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private EditText etEmail, etPassword;
    private TextView tvError;
    private Button btnLogin, btnSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignUp);

        btnLogin.setOnClickListener(v -> {
            if (!inputsValid()) return;
            setBusy(true);
            auth.signInWithEmailAndPassword(email(), password())
                    .addOnSuccessListener(result -> goToMain())
                    .addOnFailureListener(this::showError);
        });

        btnSignUp.setOnClickListener(v -> {
            if (!inputsValid()) return;
            setBusy(true);
            auth.createUserWithEmailAndPassword(email(), password())
                    .addOnSuccessListener(result -> goToMain())
                    .addOnFailureListener(this::showError);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Already logged in from a previous session? Skip the login screen.
        if (auth.getCurrentUser() != null) {
            goToMain();
        }
    }

    private String email() {
        return etEmail.getText().toString().trim();
    }

    private String password() {
        return etPassword.getText().toString();
    }

    private boolean inputsValid() {
        if (email().isEmpty() || password().isEmpty()) {
            tvError.setText("Please enter your email and password.");
            return false;
        }
        if (password().length() < 6) {
            tvError.setText("Password must be at least 6 characters.");
            return false;
        }
        tvError.setText("");
        return true;
    }

    private void showError(Exception e) {
        setBusy(false);
        tvError.setText(e.getMessage());
    }

    private void setBusy(boolean busy) {
        btnLogin.setEnabled(!busy);
        btnSignUp.setEnabled(!busy);
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
