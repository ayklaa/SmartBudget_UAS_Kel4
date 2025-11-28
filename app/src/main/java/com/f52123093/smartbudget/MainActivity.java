    package com.f52123093.smartbudget;

    import android.content.Intent;
    import android.content.SharedPreferences;
    import android.os.Bundle;
    import android.view.View;
    import android.widget.ImageButton;
    import android.widget.ImageView;
    import android.widget.PopupMenu;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.appcompat.app.AppCompatActivity;
    import androidx.viewpager.widget.ViewPager;

    import com.google.android.material.tabs.TabLayout;
    import com.google.firebase.auth.FirebaseAuth;
    import com.bumptech.glide.Glide; // Tambahkan import Glide
    import com.bumptech.glide.request.RequestOptions;
    import com.google.firebase.auth.FirebaseUser;
    import com.google.firebase.firestore.FirebaseFirestore;

    import java.util.HashMap;
    import java.util.Map;

    public class MainActivity extends AppCompatActivity {
        private TabLayout tabLayout;
        private ViewPager viewPager;
        private TextView tvWelcomeUser;
        private ImageView ivProfileMenu;
        private FirebaseAuth mAuth;
        private FirebaseFirestore db;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);

            mAuth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();

            ensureUserDocumentExists();

            tabLayout = findViewById(R.id.tab_layout);
            viewPager = findViewById(R.id.view_pager);
            tvWelcomeUser = findViewById(R.id.tv_welcome_user);
            ivProfileMenu = findViewById(R.id.iv_profile_menu);

            ivProfileMenu.setOnClickListener(v -> showProfileMenu(v));
            setupViewPager();
            loadUserProfile();

            SharedPreferences prefs = getSharedPreferences("USER", MODE_PRIVATE);
            String username = prefs.getString("username", "User");
            tvWelcomeUser.setText("Hi, " + username + "!");

            setupViewPager();
        }

        private void loadUserProfile() {
            FirebaseUser user = mAuth.getCurrentUser();

            if (ivProfileMenu != null) {
                ivProfileMenu.setImageResource(R.drawable.fp);
            }

            if (user != null) {
                db.collection("users").document(user.getUid())
                        .addSnapshotListener((documentSnapshot, e) -> {
                            if (e != null) return;

                            if (documentSnapshot != null && documentSnapshot.exists()) {
                                String username = documentSnapshot.getString("username");
                                if (username != null) {
                                    tvWelcomeUser.setText("Hi, " + username + "!");

                                    getSharedPreferences("USER", MODE_PRIVATE)
                                            .edit().putString("username", username).apply();
                                }
                            }
                        });
            }
        }

        private void ensureUserDocumentExists() {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user == null) return;

            SharedPreferences prefs = getSharedPreferences("USER", MODE_PRIVATE);
            String username = prefs.getString("username", "User");

            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (!documentSnapshot.exists()) {
                            // Dokumen belum ada, buat baru
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("username", username);
                            userData.put("email", user.getEmail());
                            userData.put("createdAt", System.currentTimeMillis());

                            db.collection("users").document(user.getUid())
                                    .set(userData)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(this, "Data user berhasil disinkronkan",
                                                Toast.LENGTH_SHORT).show();
                                    });
                        }
                    });
        }

        private void showProfileMenu(View view) {
            PopupMenu popup = new PopupMenu(this, view);
            String currentText = tvWelcomeUser.getText().toString();
            String cleanName = currentText.replace("Hi, ", "").replace("!", "");

            popup.getMenu().add(0, 1, 1, "User: " + cleanName).setEnabled(false);
            popup.getMenu().add(0, 2, 2, "Detail Akun");
            popup.getMenu().add(0, 3, 3, "Keluar");

            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == 2) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    return true;
                } else if (item.getItemId() == 3) {
                    logoutUser();
                    return true;
                }
                return false;
            });
            popup.show();
        }

        private void logoutUser() {
            mAuth.signOut();
            getSharedPreferences("USER", MODE_PRIVATE).edit().clear().apply();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }

        private void setupViewPager() {
            ViewPagerAdapter adapter = new ViewPagerAdapter(getSupportFragmentManager());
            adapter.addFragment(new UtamaFragment(), "Utama");
            adapter.addFragment(new IncomeFragment(), "Penghasilan");
            adapter.addFragment(new ExpenseFragment(), "Pengeluaran");

            viewPager.setAdapter(adapter);
            tabLayout.setupWithViewPager(viewPager);
        }

        public ViewPager getViewPager() {
            return viewPager;
        }
    }