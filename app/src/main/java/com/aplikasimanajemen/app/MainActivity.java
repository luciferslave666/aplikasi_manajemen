package com.aplikasimanajemen.app;

import android.app.AlertDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import android.app.DatePickerDialog;
import java.util.Calendar;
import java.util.Locale;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.ScrollView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextWatcher;
import android.os.Environment;
import android.provider.MediaStore;
import android.content.Intent;
import android.net.Uri;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import androidx.core.content.FileProvider;

import java.io.File;

import java.text.SimpleDateFormat;
import java.util.Date;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.aplikasimanajemen.app.database.DatabaseHelper;

public class MainActivity extends AppCompatActivity {


    private RadioGroup rgFilter;
    private RadioButton rbFilterAll, rbFilterIncome, rbFilterExpense;

    private String currentFilter = "all";
    private ScrollView mainScrollView;
    private TextView navHome, navAdd, navHistory, navProfile;
    private LinearLayout sectionHome, sectionAdd;
    private TextView sectionHistoryTitle;
    private DatabaseHelper databaseHelper;

    private TextView tvBalance, tvIncome, tvExpense;
    private TextView tvMonthlyIncome, tvMonthlyExpense, tvTransactionCount, tvTopExpenseCategory;
    private EditText etAmount, etDate, etDescription;
    private EditText etSearchTransaction;
    private String currentSearchKeyword = "";
    private Spinner spinnerCategory;
    private RadioButton rbIncome, rbExpense;
    private Button btnSave;
    private LinearLayout layoutTransactions;
    private int selectedTransactionId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        tvBalance = findViewById(R.id.tvBalance);
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);

        tvMonthlyIncome = findViewById(R.id.tvMonthlyIncome);
        tvMonthlyExpense = findViewById(R.id.tvMonthlyExpense);
        tvTransactionCount = findViewById(R.id.tvTransactionCount);
        tvTopExpenseCategory = findViewById(R.id.tvTopExpenseCategory);

        etAmount = findViewById(R.id.etAmount);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etDate = findViewById(R.id.etDate);
        etDescription = findViewById(R.id.etDescription);
        etSearchTransaction = findViewById(R.id.etSearchTransaction);
        setTodayDate();
        rbIncome = findViewById(R.id.rbIncome);
        rbExpense = findViewById(R.id.rbExpense);
        setupCategorySpinner("income");

        rbIncome.setOnClickListener(v -> setupCategorySpinner("income"));
        rbExpense.setOnClickListener(v -> setupCategorySpinner("expense"));

        btnSave = findViewById(R.id.btnSave);

        layoutTransactions = findViewById(R.id.layoutTransactions);
        mainScrollView = findViewById(R.id.mainScrollView);

        navHome = findViewById(R.id.navHome);
        navAdd = findViewById(R.id.navAdd);
        navHistory = findViewById(R.id.navHistory);
        navProfile = findViewById(R.id.navProfile);

        sectionHome = findViewById(R.id.sectionHome);
        sectionAdd = findViewById(R.id.sectionAdd);
        sectionHistoryTitle = findViewById(R.id.sectionHistoryTitle);

        rgFilter = findViewById(R.id.rgFilter);
        rbFilterAll = findViewById(R.id.rbFilterAll);
        rbFilterIncome = findViewById(R.id.rbFilterIncome);
        rbFilterExpense = findViewById(R.id.rbFilterExpense);

        loadSummary();
        loadReportSummary();
        loadTransactions();

        btnSave.setOnClickListener(v -> saveTransaction());
        etDate.setOnClickListener(v -> showDatePicker());

        btnScanReceipt.setOnClickListener(v -> openImagePicker());
        btnCameraReceipt.setOnClickListener(v -> openCamera());

        setupFilter();
        setupSearch();
        setupBottomNavigation();
    }
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.getDefault()
        ).format(new Date());

        String imageFileName = "RECEIPT_" + timeStamp + "_";

        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        return File.createTempFile(
                imageFileName,
                ".jpg",
                storageDir
        );
    }
    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (intent.resolveActivity(getPackageManager()) != null) {
            File photoFile;

            try {
                photoFile = createImageFile();
            } catch (IOException e) {
                Toast.makeText(this, "Gagal membuat file gambar", Toast.LENGTH_SHORT).show();
                return;
            }

            currentPhotoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );

            intent.putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivityForResult(intent, CAMERA_REQUEST);
        } else {
            Toast.makeText(this, "Kamera tidak tersedia", Toast.LENGTH_SHORT).show();
        }
    }
    private void setupSearch() {
        etSearchTransaction.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Tidak digunakan
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchKeyword = s.toString().trim();
                loadTransactions();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Tidak digunakan
            }
        });
    }
    private void setupCategorySpinner(String type) {
        String[] categories;

        if (type.equals("income")) {
            categories = new String[]{
                    "Gaji",
                    "Bonus",
                    "Uang Saku",
                    "Bisnis",
                    "Investasi",
                    "Lainnya"
            };
        } else {
            categories = new String[]{
                    "Makanan",
                    "Transportasi",
                    "Belanja",
                    "Tagihan",
                    "Hiburan",
                    "Kesehatan",
                    "Pendidikan",
                    "Cicilan",
                    "Lainnya"
            };
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerCategory.setAdapter(adapter);
    }
    private void setupFilter() {
        rgFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbFilterAll) {
                currentFilter = "all";
            } else if (checkedId == R.id.rbFilterIncome) {
                currentFilter = "income";
            } else if (checkedId == R.id.rbFilterExpense) {
                currentFilter = "expense";
            }

            loadTransactions();
        });
    }
    private void setActiveNav(String activeMenu) {
        int activeColor = Color.parseColor("#4F46E5");
        int inactiveColor = Color.parseColor("#6B7280");

        navHome.setTextColor(inactiveColor);
        navAdd.setTextColor(inactiveColor);
        navHistory.setTextColor(inactiveColor);
        navProfile.setTextColor(inactiveColor);

        navHome.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        navAdd.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        navHistory.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        navProfile.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);

        if (activeMenu.equals("home")) {
            navHome.setTextColor(activeColor);
            navHome.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        } else if (activeMenu.equals("add")) {
            navAdd.setTextColor(activeColor);
            navAdd.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        } else if (activeMenu.equals("history")) {
            navHistory.setTextColor(activeColor);
            navHistory.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        } else if (activeMenu.equals("profile")) {
            navProfile.setTextColor(activeColor);
            navProfile.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
    }
    private void setupBottomNavigation() {
        navHome.setOnClickListener(v -> {
            mainScrollView.smoothScrollTo(0, sectionHome.getTop());
            setActiveNav("home");
        });

        navAdd.setOnClickListener(v -> {
            mainScrollView.smoothScrollTo(0, sectionAdd.getTop());
            setActiveNav("add");
        });

        navHistory.setOnClickListener(v -> {
            mainScrollView.smoothScrollTo(0, sectionHistoryTitle.getTop());
            setActiveNav("history");
        });

        navProfile.setOnClickListener(v -> {
            setActiveNav("profile");
            Toast.makeText(this, "Halaman profil akan dibuat nanti", Toast.LENGTH_SHORT).show();
        });
    }
    private void saveTransaction() {
        String amountText = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (amountText.isEmpty()) {
            etAmount.setError("Nominal wajib diisi");
            return;
        }

        if (date.isEmpty()) {
            etDate.setError("Tanggal wajib diisi");
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            etAmount.setError("Nominal tidak valid");
            return;
        }

        String type;

        if (rbIncome.isChecked()) {
            type = "income";
        } else {
            type = "expense";
        }

        boolean success;

        if (isEditMode) {
            success = databaseHelper.updateTransaction(
                    selectedTransactionId,
                    type,
                    amount,
                    category,
                    date,
                    description
            );

            if (success) {
                Toast.makeText(this, "Transaksi berhasil diupdate", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Transaksi gagal diupdate", Toast.LENGTH_SHORT).show();
            }

        } else {
            success = databaseHelper.insertTransaction(
                    type,
                    amount,
                    category,
                    date,
                    description
            );

            if (success) {
                Toast.makeText(this, "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Transaksi gagal disimpan", Toast.LENGTH_SHORT).show();
            }
        }

        if (success) {
            resetForm();
            loadSummary();
            loadReportSummary();
            loadTransactions();
        }
    }
    private void setTodayDate() {
        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        String today = String.format(
                Locale.getDefault(),
                "%04d-%02d-%02d",
                year,
                month,
                day
        );

        etDate.setText(today);
    }
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    etDate.setText(selectedDate);
                },
                year,
                month,
                day
        );

        datePickerDialog.show();
    }

    private void loadSummary() {
        double totalIncome = databaseHelper.getTotalIncome();
        double totalExpense = databaseHelper.getTotalExpense();
        double balance = databaseHelper.getBalance();

        tvBalance.setText("Rp " + formatRupiah(balance));
        tvIncome.setText("Pemasukan\nRp " + formatRupiah(totalIncome));
        tvExpense.setText("Pengeluaran\nRp " + formatRupiah(totalExpense));
    }

    private String getCurrentMonth() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        return dateFormat.format(new Date());
    }

    private void loadReportSummary() {
        String currentMonth = getCurrentMonth();

        double monthlyIncome = databaseHelper.getMonthlyIncome(currentMonth);
        double monthlyExpense = databaseHelper.getMonthlyExpense(currentMonth);
        int transactionCount = databaseHelper.getTransactionCount();
        String topExpenseCategory = databaseHelper.getTopExpenseCategory();

        tvMonthlyIncome.setText("Pemasukan Bulan Ini: Rp " + formatRupiah(monthlyIncome));
        tvMonthlyExpense.setText("Pengeluaran Bulan Ini: Rp " + formatRupiah(monthlyExpense));
        tvTransactionCount.setText("Jumlah Transaksi: " + transactionCount);
        tvTopExpenseCategory.setText("Kategori Terbesar: " + topExpenseCategory);
    }
    private void editTransaction(int id, String type, double amount, String category, String date, String description) {
        selectedTransactionId = id;
        isEditMode = true;

        etAmount.setText(String.valueOf(amount));
        etDate.setText(date);
        etDescription.setText(description);

        if (type.equals("income")) {
            rbIncome.setChecked(true);
            setupCategorySpinner("income");
        } else {
            rbExpense.setChecked(true);
            setupCategorySpinner("expense");
        }

        selectCategory(category);

        btnSave.setText("Update Transaksi");

        Toast.makeText(this, "Mode edit aktif", Toast.LENGTH_SHORT).show();
    }
    private void selectCategory(String category) {
        for (int i = 0; i < spinnerCategory.getCount(); i++) {
            String item = spinnerCategory.getItemAtPosition(i).toString();

            if (item.equals(category)) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }
    private void resetForm() {
        etAmount.setText("");
        etDate.setText("");
        etDescription.setText("");

        rbIncome.setChecked(true);
        setupCategorySpinner("income");
        setTodayDate();

        selectedTransactionId = -1;
        isEditMode = false;

        btnSave.setText("Simpan Transaksi");
    }
    private String formatRupiah(double value) {
        return String.format("%,.0f", value).replace(",", ".");
    }
    private void loadTransactions() {
        layoutTransactions.removeAllViews();

        Cursor cursor;

        if (!currentSearchKeyword.isEmpty()) {
            cursor = databaseHelper.searchTransactions(currentSearchKeyword, currentFilter);
        } else {
            if (currentFilter.equals("income")) {
                cursor = databaseHelper.getTransactionsByType("income");
            } else if (currentFilter.equals("expense")) {
                cursor = databaseHelper.getTransactionsByType("expense");
            } else {
                cursor = databaseHelper.getAllTransactions();
            }
        }

        if (cursor.getCount() == 0) {
            TextView emptyText = new TextView(this);

            if (!currentSearchKeyword.isEmpty()) {
                emptyText.setText("Transaksi tidak ditemukan");
            } else if (currentFilter.equals("income")) {
                emptyText.setText("Belum ada transaksi pemasukan");
            } else if (currentFilter.equals("expense")) {
                emptyText.setText("Belum ada transaksi pengeluaran");
            } else {
                emptyText.setText("Belum ada transaksi");
            }

            emptyText.setTextSize(14);
            emptyText.setTextColor(Color.GRAY);
            emptyText.setPadding(12, 12, 12, 12);

            layoutTransactions.addView(emptyText);
            cursor.close();
            return;
        }

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
            String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION));

            LinearLayout cardLayout = new LinearLayout(this);
            cardLayout.setOrientation(LinearLayout.VERTICAL);
            cardLayout.setBackgroundResource(R.drawable.bg_card);
            cardLayout.setPadding(24, 24, 24, 24);

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, 14);
            cardLayout.setLayoutParams(cardParams);

            TextView transactionText = new TextView(this);

            String typeText;
            int textColor;

            if (type.equals("income")) {
                typeText = "Pemasukan";
                textColor = Color.parseColor("#16A34A");
            } else {
                typeText = "Pengeluaran";
                textColor = Color.parseColor("#DC2626");
            }

            String text =
                    typeText + "\n" +
                            "Rp " + formatRupiah(amount) + "\n" +
                            category + " • " + date;

            if (description != null && !description.isEmpty()) {
                text += "\n" + description;
            }

            transactionText.setText(text);
            transactionText.setTextSize(14);
            transactionText.setTextColor(textColor);

            LinearLayout buttonLayout = new LinearLayout(this);
            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

            LinearLayout.LayoutParams buttonLayoutParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            buttonLayoutParams.setMargins(0, 12, 0, 0);
            buttonLayout.setLayoutParams(buttonLayoutParams);

            Button btnEdit = new Button(this);
            btnEdit.setText("Edit");
            btnEdit.setTextColor(Color.WHITE);
            btnEdit.setBackgroundColor(Color.parseColor("#1565C0"));

            Button btnDelete = new Button(this);
            btnDelete.setText("Hapus");
            btnDelete.setTextColor(Color.WHITE);
            btnDelete.setBackgroundColor(Color.parseColor("#C62828"));

            LinearLayout.LayoutParams editButtonParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            editButtonParams.setMargins(0, 0, 12, 0);
            btnEdit.setLayoutParams(editButtonParams);

            btnEdit.setOnClickListener(v -> editTransaction(
                    id,
                    type,
                    amount,
                    category,
                    date,
                    description
            ));

            btnDelete.setOnClickListener(v -> confirmDeleteTransaction(id));

            buttonLayout.addView(btnEdit);
            buttonLayout.addView(btnDelete);

            cardLayout.addView(transactionText);
            cardLayout.addView(buttonLayout);

            layoutTransactions.addView(cardLayout);
        }

        cursor.close();
    }

    private void confirmDeleteTransaction(int id) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Hapus Transaksi");
        builder.setMessage("Apakah kamu yakin ingin menghapus transaksi ini?");

        builder.setPositiveButton("Hapus", (dialog, which) -> {
            boolean success = databaseHelper.deleteTransaction(id);

            if (success) {
                Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show();
                loadSummary();
                loadReportSummary();
                loadTransactions();
            } else {
                Toast.makeText(this, "Transaksi gagal dihapus", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }
}