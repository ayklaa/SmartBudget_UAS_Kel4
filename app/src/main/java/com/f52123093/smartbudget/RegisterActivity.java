package com.f52123093.smartbudget;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtUsername, edtPassword;
    private Button btnRegister;
    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        edtUsername = findViewById(R.id.edt_username_register);
        edtPassword = findViewById(R.id.edt_password_register);
        btnRegister = findViewById(R.id.btn_register_submit);

        btnRegister.setOnClickListener(v -> {
            String username = edtUsername.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            // Validasi input
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(RegisterActivity.this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show();
                return;
            }

            // ⭐ VALIDASI USERNAME ⭐
            if (!isValidUsername(username)) {
                Toast.makeText(RegisterActivity.this,
                        "Username hanya boleh huruf, angka, dan underscore (tanpa spasi)",
                        Toast.LENGTH_LONG).show();
                return;
            }

            registerWithFirebase(username, password);
        });
    }

    /**
     * Validasi username: hanya huruf, angka, underscore, panjang 3-20 karakter
     */
    private boolean isValidUsername(String username) {
        // Regex: hanya huruf (a-z, A-Z), angka (0-9), dan underscore (_)
        // Panjang 3-20 karakter
        String regex = "^[a-zA-Z0-9_]{3,20}$";
        return username.matches(regex);
    }

    private void registerWithFirebase(String username, String password) {
        String email = username.toLowerCase() + "@smartbudget.app";

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        if (user != null) {
                            createUserDocument(user.getUid(), username, email, password);
                        }
                    } else {
                        btnRegister.setEnabled(true);
                        btnRegister.setText("Register Berhasil! Silahkan Login");

                        String errorMessage = "Registrasi Gagal";
                        if (task.getException() != null) {
                            errorMessage = task.getException().getMessage();

                            if (errorMessage.contains("already in use")) {
                                errorMessage = "Username sudah digunakan";
                            } else if (errorMessage.contains("network")) {
                                errorMessage = "Tidak ada koneksi internet";
                            }
                        }

                        Toast.makeText(RegisterActivity.this,
                                errorMessage,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void createUserDocument(String userId, String username, String email, String password) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("username", username);
        userData.put("email", email);
        userData.put("createdAt", System.currentTimeMillis());

        firestore.collection("users")
                .document(userId)
                .set(userData)
                .addOnSuccessListener(aVoid -> {

                    Toast.makeText(RegisterActivity.this,
                            "Registrasi Berhasil! Silakan login",
                            Toast.LENGTH_SHORT).show();

                    btnRegister.setEnabled(true);
                    btnRegister.setText("Register");
                    finish();
                })
                .addOnFailureListener(e -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        user.delete();
                    }

                    btnRegister.setEnabled(true);
                    btnRegister.setText("Register");

                    Toast.makeText(RegisterActivity.this,
                            "Gagal menyimpan data: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}