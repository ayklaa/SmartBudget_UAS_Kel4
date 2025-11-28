package com.f52123093.smartbudget;


import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

public class TransaksiDetailActivity extends AppCompatActivity {

    private RecyclerView rvTransactions;
    private TransaksiAdapter adapter;
    private ArrayList<TransaksiModel> list;
    private Toolbar toolbar;
    private ProgressBar progressBar;
    private FirestoreHelper firestoreHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaksi_detail);

        // Inisialisasi views
        toolbar = findViewById(R.id.toolbar_detail);
        rvTransactions = findViewById(R.id.rv_transaction_detail);
        progressBar = findViewById(R.id.progress_bar);

        // Setup toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Semua Transaksi");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Setup RecyclerView
        rvTransactions.setHasFixedSize(true);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));

        // Inisialisasi list
        list = new ArrayList<>();

        // Inisialisasi Firestore Helper
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            firestoreHelper = new FirestoreHelper(currentUser.getUid());
            loadTransaksi();
        } else {
            Toast.makeText(this, "User tidak terautentikasi", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /**
     * Load semua transaksi dari Firestore
     */
    private void loadTransaksi() {
        showLoading(true);

        if (firestoreHelper != null) {
            firestoreHelper.getSemuaTransaksi(new FirestoreHelper.OnTransaksiLoadedListener() {
                @Override
                public void onSuccess(ArrayList<TransaksiModel> transaksiList) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        list = transaksiList;

                        if (list.isEmpty()) {
                            Toast.makeText(TransaksiDetailActivity.this,
                                    "Belum ada transaksi", Toast.LENGTH_SHORT).show();
                        }

                        setupAdapter();
                    });
                }

                @Override
                public void onFailure(Exception e) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(TransaksiDetailActivity.this,
                                "Gagal memuat transaksi: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
                }
            });
        }
    }

    /**
     * Setup adapter dan set listener untuk hapus transaksi
     */
    private void setupAdapter() {
        adapter = new TransaksiAdapter(list);

        // Set listener untuk refresh setelah hapus
        adapter.setOnTransaksiDeletedListener(() -> {
            // Refresh data setelah hapus
            loadTransaksi();
        });

        rvTransactions.setAdapter(adapter);
    }

    /**
     * Tampilkan/sembunyikan loading indicator
     */
    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        rvTransactions.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    /**
     * Inflate menu options (List/Grid toggle)
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    /**
     * Handle menu item clicks
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_list) {
            // Switch ke Linear Layout
            rvTransactions.setLayoutManager(new LinearLayoutManager(this));
            Toast.makeText(this, "Mode List", Toast.LENGTH_SHORT).show();
            return true;

        } else if (itemId == R.id.action_grid) {
            // Switch ke Grid Layout
            rvTransactions.setLayoutManager(new GridLayoutManager(this, 2));
            Toast.makeText(this, "Mode Grid", Toast.LENGTH_SHORT).show();
            return true;

        } else if (itemId == android.R.id.home) {
            // Tombol back di toolbar
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Refresh data ketika kembali ke activity ini
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Reload data setiap kali activity resume
        if (firestoreHelper != null) {
            loadTransaksi();
        }
    }
}