package com.example.balanc;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.balanc.databinding.ActivityAddTransactionBinding;
import com.example.balanc.database.Category;
import com.example.balanc.database.Transaction;
import com.example.balanc.database.MyBalanceViewModel;
import com.example.balanc.logic.InputValidator;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    private ActivityAddTransactionBinding binding;
    private MyBalanceViewModel viewModel;
    private Calendar selectedDate = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private List<Category> categories;
    private int selectedCategoryId = -1;

    // وضع التعديل
    private boolean isEditMode = false;
    private int editingTransactionId = -1;
    private Transaction editingTransaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MyBalanceViewModel.class);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // التحقق من وجود transactionId للوضع التعديل
        int transactionId = getIntent().getIntExtra("transaction_id", -1);
        if (transactionId != -1) {
            isEditMode = true;
            editingTransactionId = transactionId;
            setTitle("تعديل معاملة");
            loadTransactionForEdit();
        } else {
            setTitle("إضافة معاملة");
        }

        loadCategories();
        setupDatePicker();
        setupListeners();
    }

    private void loadTransactionForEdit() {
        viewModel.getTransactionById(editingTransactionId).observe(this, transaction -> {
            if (transaction != null) {
                editingTransaction = transaction;
                fillDataForEdit();
            }
        });
    }

    private void fillDataForEdit() {
        binding.etAmount.setText(String.valueOf(editingTransaction.getAmount()));




        if ("income".equals(editingTransaction.getType())) {
            binding.radioIncome.setChecked(true);
        } else {
            binding.radioExpense.setChecked(true);
        }

        // التاريخ
        selectedDate.setTime(editingTransaction.getDate());
        binding.tvSelectedDate.setText(dateFormat.format(selectedDate.getTime()));

        // الملاحظة
        binding.etNote.setText(editingTransaction.getNote());

        selectedCategoryId = editingTransaction.getCategoryId();
    }

    private void loadCategories() {
        viewModel.getAllCategories().observe(this, categoryList -> {
            if (categoryList != null) {
                categories = categoryList;
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        categoryList.stream().map(Category::getName).toArray(String[]::new));
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerCategory.setAdapter(adapter);


                if (isEditMode && editingTransaction != null) {
                    for (int i = 0; i < categories.size(); i++) {
                        if (categories.get(i).getId() == editingTransaction.getCategoryId()) {
                            binding.spinnerCategory.setSelection(i);
                            break;
                        }
                    }
                }

                binding.spinnerCategory.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                        selectedCategoryId = categories.get(position).getId();
                    }
                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {
                        selectedCategoryId = -1;
                    }
                });
            }
        });
    }

    private void setupDatePicker() {
        binding.btnSelectDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        selectedDate.set(year, month, dayOfMonth);
                        binding.tvSelectedDate.setText(dateFormat.format(selectedDate.getTime()));
                    },
                    selectedDate.get(Calendar.YEAR),
                    selectedDate.get(Calendar.MONTH),
                    selectedDate.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });
        binding.tvSelectedDate.setText(dateFormat.format(selectedDate.getTime()));
    }

    private void setupListeners() {
        binding.btnSave.setOnClickListener(v -> saveTransaction());
        binding.btnCancel.setOnClickListener(v -> finish());
        binding.btnAddCategory.setOnClickListener(v -> showAddCategoryDialog());
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_category, null);
        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etIcon = dialogView.findViewById(R.id.etIcon);

        builder.setView(dialogView)
                .setTitle("إضافة فئة جديدة")
                .setPositiveButton("إضافة", (dialog, which) -> {
                    String name;
                    try {
                        name = InputValidator.normalizeCategoryName(etName.getText().toString());
                    } catch (IllegalArgumentException e) {
                        Toast.makeText(this, "أدخل اسم الفئة", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String icon = InputValidator.normalizeCategoryIcon(
                            etIcon.getText().toString(),
                            InputValidator.DEFAULT_TRANSACTION_CATEGORY_ICON
                    );

                    Category newCategory = new Category(name, icon, getRandomColor());
                    viewModel.insertCategory(newCategory);
                    Toast.makeText(this, "تم إضافة الفئة، اخترها من القائمة", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private int getRandomColor() {
        return InputValidator.getRandomColor(InputValidator.TRANSACTION_CATEGORY_COLORS);
    }

    private void saveTransaction() {
        String amountStr = binding.etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            binding.etAmount.setError("أدخل المبلغ");
            return;
        }
        double amount;
        try {
            amount = InputValidator.parseTransactionAmount(amountStr);
        } catch (IllegalArgumentException e) {
            binding.etAmount.setError("أدخل مبلغاً صحيحاً أكبر من صفر");
            return;
        }

        String type = binding.radioIncome.isChecked() ? "income" : "expense";

        if (!InputValidator.isCategorySelected(selectedCategoryId)) {
            Toast.makeText(this, "اختر الفئة", Toast.LENGTH_SHORT).show();
            return;
        }

        String note = binding.etNote.getText().toString().trim();

        if (isEditMode && editingTransaction != null) {

            editingTransaction.setAmount(amount);
            editingTransaction.setType(type);
            editingTransaction.setCategoryId(selectedCategoryId);
            editingTransaction.setDate(selectedDate.getTime());
            editingTransaction.setNote(note);
            viewModel.updateTransaction(editingTransaction);
            Toast.makeText(this, "تم التحديث", Toast.LENGTH_SHORT).show();
        } else {

            Transaction transaction = new Transaction(amount, type, selectedCategoryId,
                    selectedDate.getTime(), note);
            viewModel.insertTransaction(transaction);
            Toast.makeText(this, "تم الحفظ", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (isEditMode) {
            getMenuInflater().inflate(R.menu.menu_edit_transaction, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("حذف المعاملة")
                .setMessage("هل أنت متأكد من حذف هذه المعاملة؟")
                .setPositiveButton("حذف", (dialog, which) -> {
                    if (editingTransaction != null) {
                        viewModel.deleteTransaction(editingTransaction);
                        Toast.makeText(this, "تم الحذف", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
}