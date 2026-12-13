package com.example.deentrack;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        EditText etName = findViewById(R.id.etName);
        EditText etEmail = findViewById(R.id.etSignupEmail);
        EditText etPassword = findViewById(R.id.etSignupPassword);
        EditText etConfirmPassword = findViewById(R.id.etConfirmPassword);

        Button btnSignup = findViewById(R.id.btnSignup);
        TextView tvLogin = findViewById(R.id.tvLogin);

        btnSignup.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword =
                    etConfirmPassword.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Please enter your name");
                etName.requestFocus();

            } else if (email.isEmpty()) {
                etEmail.setError("Please enter your email");
                etEmail.requestFocus();

            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email address");
                etEmail.requestFocus();

            } else if (password.length() < 6) {
                etPassword.setError("Password must contain at least 6 characters");
                etPassword.requestFocus();

            } else if (confirmPassword.isEmpty()) {
                etConfirmPassword.setError("Please confirm your password");
                etConfirmPassword.requestFocus();

            } else if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                etConfirmPassword.requestFocus();

            } else {

                Toast.makeText(
                        SignupActivity.this,
                        "Signup form validated successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                Intent intent = new Intent(
                        SignupActivity.this,
                        LoginActivity.class
                );

                startActivity(intent);
                finish();
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }
}
