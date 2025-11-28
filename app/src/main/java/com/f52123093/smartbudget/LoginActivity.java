package com.f52123093.smartbudget;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText edtUsername, edtPassword;
    private Button btnLogin;
    private TextView btnRegister;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            goToMainActivity(currentUser.getUid());
            return;
        }

        edtUsername = findViewById(R.id.edt_username);
        edtPassword = findViewById(R.id.edt_password);
        btnLogin = findViewById(R.id.btn_login);
        btnRegister = findViewById(R.id.btn_register);

        btnLogin.setOnClickListener(v -> {
            String username = edtUsername.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this,
                        "Username dan Password harus diisi",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidUsername(username)) {
                Toast.makeText(LoginActivity.this,
                        "Format username tidak valid",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            loginWithFirebase(username, password);
        });

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private boolean isValidUsername(String username) {
        String regex = "^[a-zA-Z0-9_]{3,20}$";
        return username.matches(regex);
    }

    private void loginWithFirebase(String username, String password) {
        String email = username.toLowerCase() + "@smartbudget.app";

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            Toast.makeText(LoginActivity.this,
                                    "Login Berhasil",
                                    Toast.LENGTH_SHORT).show();

                            saveUsername(username);

                            goToMainActivity(user.getUid());
                        }
                    } else {
                        String errorMessage = "Login Gagal";
                        if (task.getException() != null) {
                            errorMessage = task.getException().getMessage();

                            if (errorMessage.contains("no user record") ||
                                    errorMessage.contains("password is invalid")) {
                                errorMessage = "Username atau password salah";
                            } else if (errorMessage.contains("network")) {
                                errorMessage = "Tidak ada koneksi internet";
                            } else if (errorMessage.contains("badly formatted")) {
                                errorMessage = "Format username tidak valid";
                            }
                        }

                        Toast.makeText(LoginActivity.this,
                                errorMessage,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUsername(String username) {
        SharedPreferences prefs = getSharedPreferences("USER", MODE_PRIVATE);
        prefs.edit().putString("username", username).apply();
    }

    private void goToMainActivity(String userId) {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
        finish();
    }
}