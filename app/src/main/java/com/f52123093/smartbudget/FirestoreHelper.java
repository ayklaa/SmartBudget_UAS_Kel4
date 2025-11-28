package com.f52123093.smartbudget;

import android.util.Log;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FirestoreHelper {

    private static final String TAG = "FirestoreHelper";
    private static final String COLLECTION_USERS = "users";
    private static final String COLLECTION_TRANSAKSI = "transaksi";

    private FirebaseFirestore db;
    private String userId;

    public FirestoreHelper(String userId) {
        this.db = FirebaseFirestore.getInstance();
        this.userId = userId;
    }

    public interface OnTransaksiLoadedListener {
        void onSuccess(ArrayList<TransaksiModel> transaksiList);
        void onFailure(Exception e);
    }

    public interface OnOperationListener {
        void onSuccess();
        void onFailure(Exception e);
    }

    public interface OnSaldoLoadedListener {
        void onSuccess(double totalSaldo, double totalPenghasilan, double totalPengeluaran);
        void onFailure(Exception e);
    }

    private CollectionReference getUserTransaksiCollection() {
        return db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_TRANSAKSI);
    }

    public void tambahTransaksi(String kategori, String catatan, double jumlah,
                                String tipe, long timestamp, OnOperationListener listener) {
        Map<String, Object> transaksi = new HashMap<>();
        transaksi.put("kategori", kategori);
        transaksi.put("catatan", catatan);
        transaksi.put("jumlah", jumlah);
        transaksi.put("tipe", tipe);
        transaksi.put("timestamp", timestamp);

        getUserTransaksiCollection()
                .add(transaksi)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Transaksi berhasil ditambahkan: " + documentReference.getId());
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error menambahkan transaksi", e);
                    if (listener != null) listener.onFailure(e);
                });
    }

    public void getSemuaTransaksi(OnTransaksiLoadedListener listener) {
        getUserTransaksiCollection()
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    ArrayList<TransaksiModel> transaksiList = new ArrayList<>();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String id = document.getId();  // Ambil ID dokumen
                        String kategori = document.getString("kategori");
                        String catatan = document.getString("catatan");
                        Double jumlah = document.getDouble("jumlah");
                        String tipe = document.getString("tipe");
                        Long timestampVal = document.getLong("timestamp");
                        long timestamp = (timestampVal != null) ? timestampVal : 0;

                        if (kategori != null && catatan != null && jumlah != null && tipe != null) {
                            boolean isPengeluaran = tipe.equals("pengeluaran");
                            // Gunakan constructor dengan ID
                            transaksiList.add(new TransaksiModel(id, kategori, catatan, jumlah, isPengeluaran, timestamp));
                        }
                    }

                    Log.d(TAG, "Berhasil load " + transaksiList.size() + " transaksi");
                    if (listener != null) listener.onSuccess(transaksiList);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error mengambil transaksi", e);
                    if (listener != null) listener.onFailure(e);
                });
    }

    public void hitungSaldo(OnSaldoLoadedListener listener) {
        getUserTransaksiCollection()
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    double totalPenghasilan = 0;
                    double totalPengeluaran = 0;

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Double jumlah = document.getDouble("jumlah");
                        String tipe = document.getString("tipe");

                        if (jumlah != null && tipe != null) {
                            if (tipe.equals("pengeluaran")) {
                                totalPengeluaran += jumlah;
                            } else {
                                totalPenghasilan += jumlah;
                            }
                        }
                    }

                    double totalSaldo = totalPenghasilan - totalPengeluaran;

                    Log.d(TAG, "Saldo: " + totalSaldo + ", Penghasilan: " + totalPenghasilan +
                            ", Pengeluaran: " + totalPengeluaran);

                    if (listener != null) {
                        listener.onSuccess(totalSaldo, totalPenghasilan, totalPengeluaran);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error menghitung saldo", e);
                    if (listener != null) listener.onFailure(e);
                });
    }

    public void hapusTransaksi(String transaksiId, OnOperationListener listener) {
        if (transaksiId == null || transaksiId.isEmpty()) {
            Log.e(TAG, "Error: ID transaksi kosong");
            if (listener != null) {
                listener.onFailure(new Exception("ID transaksi tidak valid"));
            }
            return;
        }

        getUserTransaksiCollection()
                .document(transaksiId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Transaksi berhasil dihapus: " + transaksiId);
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error menghapus transaksi: " + transaksiId, e);
                    if (listener != null) listener.onFailure(e);
                });
    }

    public void updateTransaksi(String transaksiId, String kategori, String catatan,
                                double jumlah, String tipe, OnOperationListener listener) {
        if (transaksiId == null || transaksiId.isEmpty()) {
            Log.e(TAG, "Error: ID transaksi kosong");
            if (listener != null) {
                listener.onFailure(new Exception("ID transaksi tidak valid"));
            }
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("kategori", kategori);
        updates.put("catatan", catatan);
        updates.put("jumlah", jumlah);
        updates.put("tipe", tipe);
        updates.put("timestamp", System.currentTimeMillis());

        getUserTransaksiCollection()
                .document(transaksiId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Transaksi berhasil diupdate: " + transaksiId);
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error mengupdate transaksi: " + transaksiId, e);
                    if (listener != null) listener.onFailure(e);
                });
    }

    public void hapusSemuaTransaksi(OnOperationListener listener) {
        getUserTransaksiCollection()
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalDeleted = 0;
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        document.getReference().delete();
                        totalDeleted++;
                    }
                    Log.d(TAG, "Berhasil menghapus " + totalDeleted + " transaksi");
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error menghapus semua transaksi", e);
                    if (listener != null) listener.onFailure(e);
                });
    }
}