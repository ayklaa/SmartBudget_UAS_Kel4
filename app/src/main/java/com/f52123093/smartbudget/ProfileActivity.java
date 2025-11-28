package com.f52123093.smartbudget;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Import Toolbar

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private TextInputEditText edtUsername, edtNewPassword;
    private Button btnUpdateUsername, btnChangePassword, btnLogout;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbar_profile);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        user = mAuth.getCurrentUser();

        edtUsername = findViewById(R.id.edt_profile_username);
        edtNewPassword = findViewById(R.id.edt_new_password);
        btnUpdateUsername = findViewById(R.id.btn_update_username);
        btnChangePassword = findViewById(R.id.btn_change_password);
        btnLogout = findViewById(R.id.btn_logout_profile);

        loadCurrentData();

        btnUpdateUsername.setOnClickListener(v -> {
            String newName = edtUsername.getText().toString().trim();
            if (TextUtils.isEmpty(newName)) {
                edtUsername.setError("Username tidak boleh kosong");
            } else {
                updateUsername(newName);
            }
        });

        btnChangePassword.setOnClickListener(v -> {
            String newPass = edtNewPassword.getText().toString().trim();
            if (TextUtils.isEmpty(newPass)) {
                edtNewPassword.setError("Masukkan password baru");
            } else if (newPass.length() < 6) {
                edtNewPassword.setError("Password minimal 6 karakter");
            } else {
                updatePassword(newPass);
            }
        });

        btnLogout.setOnClickListener(v -> performLogout());
    }

    private void loadCurrentData() {
        if (user != null) {
            SharedPreferences prefs = getSharedPreferences("USER", MODE_PRIVATE);
            String savedUsername = prefs.getString("username", "User");
            edtUsername.setText(savedUsername);

            db.collection("users").document(user.getUid()).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String firestoreName = documentSnapshot.getString("username");
                            if (firestoreName != null) {
                                edtUsername.setText(firestoreName);
                            }
                        }
                    });
        }
    }

    private void updateUsername(String newUsername) {
        if (user == null) return;

        btnUpdateUsername.setEnabled(false);
        btnUpdateUsername.setText("Menyimpan...");

        Map<String, Object> updates = new HashMap<>();
        updates.put("username", newUsername);

        db.collection("users").document(user.getUid())
                .set(updates, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    getSharedPreferences("USER", MODE_PRIVATE)
                            .edit()
                            .putString("username", newUsername)
                            .apply();

                    Toast.makeText(this, "Username berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                    btnUpdateUsername.setEnabled(true);
                    btnUpdateUsername.setText("Simpan Username");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnUpdateUsername.setEnabled(true);
                    btnUpdateUsername.setText("Simpan Username");
                });
    }

    private void updatePassword(String newPassword) {
        if (user == null) return;

        btnChangePassword.setEnabled(false);
        btnChangePassword.setText("Memproses...");

        user.updatePassword(newPassword)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Password berhasil diganti!", Toast.LENGTH_LONG).show();
                    edtNewPassword.setText("");
                    btnChangePassword.setEnabled(true);
                    btnChangePassword.setText("Update Password");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnChangePassword.setEnabled(true);
                    btnChangePassword.setText("Update Password");
                });
    }

    private void performLogout() {
        mAuth.signOut();
        getSharedPreferences("USER", MODE_PRIVATE).edit().clear().apply();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}