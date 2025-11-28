package com.f52123093.smartbudget;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ExpenseFragment extends Fragment {

    private GridView gridKategori;
    private EditText edtNota, edtJumlah, edtTanggal, edtJam;
    private ArrayList<CategoryModel> kategoriList;
    private CategoryAdapter adapter;
    private String selectedKategori = "";
    private FirestoreHelper firestoreHelper;
    private final Calendar calendar = Calendar.getInstance();

    public ExpenseFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_expense, container, false);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            firestoreHelper = new FirestoreHelper(currentUser.getUid());
        }

        gridKategori = view.findViewById(R.id.gridKategori);
        edtNota = view.findViewById(R.id.edtNota);
        edtJumlah = view.findViewById(R.id.edtJumlah);
        edtTanggal = view.findViewById(R.id.edtTanggal);
        edtJam = view.findViewById(R.id.edtJam);

        setupCategoryList();

        setupDateTimePickers();

        view.findViewById(R.id.btnSimpan).setOnClickListener(v -> simpanTransaksi());

        return view;
    }

    private void setupCategoryList() {
        kategoriList = new ArrayList<>();
        kategoriList.add(new CategoryModel(R.drawable.img1, "Makanan"));
        kategoriList.add(new CategoryModel(R.drawable.img2, "Kendaraan"));
        kategoriList.add(new CategoryModel(R.drawable.img13, "Lainnya"));

        adapter = new CategoryAdapter(getContext(), kategoriList);
        gridKategori.setAdapter(adapter);

        gridKategori.setOnItemClickListener((AdapterView<?> parent, View v, int position, long id) -> {
            CategoryModel selected = kategoriList.get(position);
            selectedKategori = selected.getNamaKategori();
            Toast.makeText(getContext(), "Kategori: " + selectedKategori, Toast.LENGTH_SHORT).show();
        });
    }

    private void setupDateTimePickers() {
        updateLabel();

        edtTanggal.setOnClickListener(v -> {
            new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        edtJam.setOnClickListener(v -> {
            new TimePickerDialog(getContext(), (view, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                updateLabel();
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        });
    }

    private void updateLabel() {
        String formatTanggal = "dd MMM yyyy";
        String formatJam = "HH:mm";

        SimpleDateFormat sdfTanggal = new SimpleDateFormat(formatTanggal, new Locale("id", "ID"));
        SimpleDateFormat sdfJam = new SimpleDateFormat(formatJam, new Locale("id", "ID"));

        if (edtTanggal != null) edtTanggal.setText(sdfTanggal.format(calendar.getTime()));
        if (edtJam != null) edtJam.setText(sdfJam.format(calendar.getTime()));
    }

    private void simpanTransaksi() {
        String nota = edtNota.getText().toString();
        String jumlahStr = edtJumlah.getText().toString();

        if (nota.isEmpty() || jumlahStr.isEmpty() || selectedKategori.isEmpty()) {
            Toast.makeText(getContext(), "Lengkapi data & pilih kategori!", Toast.LENGTH_SHORT).show();
        } else {
            double jumlah = Double.parseDouble(jumlahStr);

            long timestamp = calendar.getTimeInMillis();

            if (firestoreHelper != null) {
                // Gunakan method tambahTransaksi dengan parameter timestamp
                firestoreHelper.tambahTransaksi(selectedKategori, nota, jumlah, "pengeluaran", timestamp,
                        new FirestoreHelper.OnOperationListener() {
                            @Override
                            public void onSuccess() {
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        Toast.makeText(getContext(), "Pengeluaran disimpan ke cloud",
                                                Toast.LENGTH_SHORT).show();

                                        resetForm();

                                        refreshUtamaFragment();
                                    });
                                }
                            }

                            @Override
                            public void onFailure(Exception e) {
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() ->
                                            Toast.makeText(getContext(), "Gagal menyimpan: " +
                                                    e.getMessage(), Toast.LENGTH_SHORT).show()
                                    );
                                }
                            }
                        });
            }
        }
    }

    private void resetForm() {
        edtNota.setText("");
        edtJumlah.setText("");
        selectedKategori = "";

        calendar.setTimeInMillis(System.currentTimeMillis());
        updateLabel();
    }

    private void refreshUtamaFragment() {
        if (getActivity() instanceof MainActivity) {
            MainActivity activity = (MainActivity) getActivity();
            Fragment utamaFragment = activity.getSupportFragmentManager()
                    .findFragmentByTag("android:switcher:" + R.id.view_pager + ":0");

            if (utamaFragment instanceof UtamaFragment) {
                ((UtamaFragment) utamaFragment).tampilkanData();
            }
        }
    }
}