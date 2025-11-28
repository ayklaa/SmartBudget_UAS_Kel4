package com.f52123093.smartbudget;

import static android.service.controls.ControlsProviderService.TAG;

import android.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {

    private ArrayList<TransaksiModel> transaksiList;
    private HashMap<String, Integer> iconMap;
    private OnItemClickListener listener;
    private OnTransaksiDeletedListener deleteListener;

    public interface OnTransaksiDeletedListener {
        void onTransaksiDeleted();
    }
    public interface OnItemClickListener {
        void onItemClick(TransaksiModel transaksi);
    }

    public TransaksiAdapter(ArrayList<TransaksiModel> transaksiList) {
        this.transaksiList = transaksiList;

        iconMap = new HashMap<>();
        iconMap.put("Makanan", R.drawable.img1);
        iconMap.put("Kendaraan", R.drawable.img2);
        iconMap.put("Lainnya", R.drawable.img13);
        iconMap.put("Uang Saku", R.drawable.img3);
        iconMap.put("Freelance", R.drawable.img4);
        iconMap.put("Investasi", R.drawable.img12);
    }

    public void setOnTransaksiDeletedListener(OnTransaksiDeletedListener listener) {
        this.deleteListener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaksi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransaksiModel transaksi = transaksiList.get(position);

        // ⭐ LOGGING UNTUK DEBUG ⭐
        Log.d(TAG, "===== Binding position " + position + " =====");
        Log.d(TAG, "Kategori: " + transaksi.getKategori());
        Log.d(TAG, "Catatan: " + transaksi.getCatatan());
        Log.d(TAG, "Jumlah: " + transaksi.getJumlah());
        Log.d(TAG, "ID: " + transaksi.getId());

        DecimalFormat df = new DecimalFormat("#,###");

        // set data transaksi
        String kategori = transaksi.getKategori() != null ? transaksi.getKategori() : "Tidak ada kategori";
        String catatan = transaksi.getCatatan() != null ? transaksi.getCatatan() : "Tidak ada catatan";
        String jumlahStr = "Rp " + df.format(transaksi.getJumlah());

        holder.txtKategori.setText(kategori);
        holder.txtCatatan.setText(catatan);
        holder.txtJumlah.setText(jumlahStr);

        Log.d(TAG, "Text set - Kategori: " + kategori + ", Catatan: " + catatan + ", Jumlah: " + jumlahStr);

        if (transaksi.getTimestamp() != 0) {
            // format: "28 Nov 2024, 14:30" (Locale Indonesia)
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
            String dateString = sdf.format(transaksi.getTimestamp());
            holder.txtTanggal.setText(dateString);
        } else {
            holder.txtTanggal.setText("-");
        }

        Integer iconRes = iconMap.get(transaksi.getKategori());
        if (iconRes != null) {
            try {
                holder.imgIcon.setImageResource(iconRes);
                Log.d(TAG, "✓ Icon set successfully for: " + transaksi.getKategori());
            } catch (Exception e) {
                Log.e(TAG, "✗ Error setting icon", e);
                setDefaultIcon(holder.imgIcon, transaksi.isPengeluaran());
            }
        } else {
            Log.w(TAG, "⚠ No icon mapping for: " + transaksi.getKategori());
            setDefaultIcon(holder.imgIcon, transaksi.isPengeluaran());
        }

        // set warna / kategori
        if (transaksi.isPengeluaran()) {
            holder.txtJumlah.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.txtJumlah.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_green_dark));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(transaksi);
            }
        });

        // tahan untuk hapus
        holder.itemView.setOnLongClickListener(v -> {
            showDeleteDialog(holder.itemView, transaksi, position);
            return true;
        });
    }

    private void setDefaultIcon(ImageView imgIcon, boolean pengeluaran) {

    }

    private void showDeleteDialog(View view, TransaksiModel transaksi, int position) {
        new AlertDialog.Builder(view.getContext())
                .setTitle("Hapus Transaksi")
                .setMessage("Yakin ingin menghapus transaksi \"" +
                        transaksi.getKategori() + " - " + transaksi.getCatatan() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    hapusTransaksi(view, transaksi, position);
                })
                .setNegativeButton("Batal", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }


    private void hapusTransaksi(View view, TransaksiModel transaksi, int position) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(view.getContext(), "User tidak terautentikasi",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (transaksi.getId() == null || transaksi.getId().isEmpty()) {
            Toast.makeText(view.getContext(), "ID transaksi tidak valid",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // terhapus dari Firestore
        FirestoreHelper firestoreHelper = new FirestoreHelper(currentUser.getUid());

        firestoreHelper.hapusTransaksi(transaksi.getId(),
                new FirestoreHelper.OnOperationListener() {
                    @Override
                    public void onSuccess() {
                        // Hapus dari list lokal
                        transaksiList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, transaksiList.size());

                        Toast.makeText(view.getContext(), "Transaksi berhasil dihapus",
                                Toast.LENGTH_SHORT).show();

                        // Panggil listener untuk refresh data di fragment/activity lain
                        if (deleteListener != null) {
                            deleteListener.onTransaksiDeleted();
                        }
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(view.getContext(), "Gagal menghapus: " +
                                e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public int getItemCount() {
        return transaksiList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtKategori, txtJumlah, txtCatatan;
        TextView txtTanggal;
        ImageView imgIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtKategori = itemView.findViewById(R.id.txtKategori);
            txtJumlah = itemView.findViewById(R.id.txtJumlah);
            txtCatatan = itemView.findViewById(R.id.txtCatatan);
            imgIcon = itemView.findViewById(R.id.img_kategori);
            txtTanggal = itemView.findViewById(R.id.tv_tanggal);
        }
    }
}