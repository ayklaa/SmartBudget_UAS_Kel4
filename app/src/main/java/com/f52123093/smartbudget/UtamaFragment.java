package com.f52123093.smartbudget;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class UtamaFragment extends Fragment {

    private TextView txtTotal, txtPengeluaran, txtPenghasilan;
    private RecyclerView recyclerView;
    private TransaksiAdapter adapter;
    private Button btnDetail;
    private ProgressBar progressBar;
    private FirestoreHelper firestoreHelper;

    public UtamaFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_utama, container, false);

        txtTotal = v.findViewById(R.id.txtTotal);
        txtPengeluaran = v.findViewById(R.id.txtPengeluaran);
        txtPenghasilan = v.findViewById(R.id.txtPenghasilan);
        recyclerView = v.findViewById(R.id.recyclerTransaksi);
        btnDetail = v.findViewById(R.id.btnDetail);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Inisialisasi Firestore Helper
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            firestoreHelper = new FirestoreHelper(currentUser.getUid());
        }

        btnDetail.setOnClickListener(view -> {
            Intent intent = new Intent(getActivity(), TransaksiDetailActivity.class);
            startActivity(intent);
        });

        tampilkanData();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        tampilkanData();
    }

    public void tampilkanData() {
        if (firestoreHelper == null) {
            Toast.makeText(getContext(), "User tidak terautentikasi", Toast.LENGTH_SHORT).show();
            return;
        }

        // Ambil data transaksi dari Firestore
        firestoreHelper.getSemuaTransaksi(new FirestoreHelper.OnTransaksiLoadedListener() {
            @Override
            public void onSuccess(ArrayList<TransaksiModel> daftarTransaksi) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        // Update RecyclerView
                        adapter = new TransaksiAdapter(daftarTransaksi);
                        recyclerView.setAdapter(adapter);

                        // Hitung dan tampilkan saldo
                        hitungDanTampilkanSaldo();
                    });
                }
            }

            @Override
            public void onFailure(Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() ->
                            Toast.makeText(getContext(), "Gagal memuat data: " +
                                    e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }
            }
        });
    }

    private void hitungDanTampilkanSaldo() {
        if (firestoreHelper == null) return;

        firestoreHelper.hitungSaldo(new FirestoreHelper.OnSaldoLoadedListener() {
            @Override
            public void onSuccess(double totalSaldo, double totalPenghasilan, double totalPengeluaran) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        DecimalFormat df = new DecimalFormat("#,###");
                        txtTotal.setText("Rp" + df.format(totalSaldo));
                        txtPenghasilan.setText("Rp" + df.format(totalPenghasilan));
                        txtPengeluaran.setText("Rp" + df.format(totalPengeluaran));
                    });
                }
            }

            @Override
            public void onFailure(Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() ->
                            Toast.makeText(getContext(), "Gagal menghitung saldo", Toast.LENGTH_SHORT).show()
                    );
                }
            }
        });
    }
}