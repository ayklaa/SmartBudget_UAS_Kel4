package com.f52123093.smartbudget;

import android.util.Log;

public class TransaksiModel {
    private static final String TAG = "TransaksiModel";

    private String id;
    private String kategori;
    private String catatan;
    private double jumlah;
    private boolean isPengeluaran;
    private long timestamp;

    public TransaksiModel(String id, String kategori, String catatan, double jumlah, boolean isPengeluaran, long timestamp) {
        this.id = id;
        this.kategori = kategori;
        this.catatan = catatan;
        this.jumlah = jumlah;
        this.isPengeluaran = isPengeluaran;
        this.timestamp = timestamp;

        Log.d(TAG, "Model created - ID: " + id + ", Kategori: " + kategori +
                ", Catatan: " + catatan + ", Jumlah: " + jumlah);
    }

    public TransaksiModel(String kategori, String catatan, double jumlah, boolean isPengeluaran, long timestamp) {
        this(null, kategori, catatan, jumlah, isPengeluaran, timestamp);
    }

    public TransaksiModel(String id, String kategori, String catatan, double jumlah, boolean isPengeluaran) {
        this(id, kategori, catatan, jumlah, isPengeluaran, System.currentTimeMillis());
    }

    // getter
    public String getId() {
        return id;
    }

    public String getKategori() {
        return kategori;
    }

    public String getCatatan() {
        return catatan;
    }

    public double getJumlah() {
        return jumlah;
    }

    public boolean isPengeluaran() {
        return isPengeluaran;
    }

    public long getTimestamp() {
        return timestamp;
    }

    // setters
    public void setId(String id) {
        this.id = id;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "TransaksiModel{" +
                "id='" + id + '\'' +
                ", kategori='" + kategori + '\'' +
                ", catatan='" + catatan + '\'' +
                ", waktu='" + timestamp + '\'' +
                ", jumlah=" + jumlah +
                ", isPengeluaran=" + isPengeluaran +
                '}';
    }
}