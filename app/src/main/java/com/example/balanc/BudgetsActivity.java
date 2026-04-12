package com.example.balanc;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.balanc.databinding.ActivityBudgetsBinding;
import com.example.balanc.adaptre.BudgetsAdapter;
import com.example.balanc.database.Budget;
import com.example.balanc.database.Category;
import com.example.balanc.database.Transaction;
import com.example.balanc.database.MyBalanceViewModel;
import java.util.*;

public class BudgetsActivity extends AppCompatActivity {

    private ActivityBudgetsBinding binding;
    private MyBalanceViewModel viewModel;
    private BudgetsAdapter adapter;
    private List<Category> allCategories = new ArrayList<>();
    private int currentMonth, currentYear;
    private double overallLimit = 0;
    private double overallSpent = 0;
    private Map<Integer, Double> spentMap = new HashMap<>();
    private Map<Integer, Double> limitMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBudgetsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MyBalanceViewModel.class);


        setupRecyclerView();
        setupListeners();

        Calendar cal = Calendar.getInstance();
        currentMonth = cal.get(Calendar.MONTH);
        currentYear = cal.get(Calendar.YEAR);
        updateMonthDisplay();

        loadData();
    }



    private void setupRecyclerView() {
        adapter = new BudgetsAdapter(new ArrayList<>(), spentMap, limitMap,
                category -> showSetBudgetDialog(category, false));
        binding.recyclerViewBudgets.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewBudgets.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.btnPrevMonth.setOnClickListener(v -> changeMonth(-1));
        binding.btnNextMonth.setOnClickListener(v -> changeMonth(1));
        binding.btnSetOverallBudget.setOnClickListener(v -> showSetBudgetDialog(null, true));
    }

    private void changeMonth(int delta) {
        Calendar cal = Calendar.getInstance();
        cal.set(currentYear, currentMonth, 1);
        cal.add(Calendar.MONTH, delta);
        currentMonth = cal.get(Calendar.MONTH);
        currentYear = cal.get(Calendar.YEAR);
        updateMonthDisplay();
        loadData();
    }

    private void updateMonthDisplay() {
        String[] months = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
        binding.tvMonthYear.setText(months[currentMonth] + " " + currentYear);
    }

    private void loadData() {
        // Observe categories
        viewModel.getAllCategories().observe(this, categories -> {
            if (categories != null) {
                allCategories = categories;

                fetchBudgetsAndExpenses();
            } else {
                binding.recyclerViewBudgets.setVisibility(View.GONE);
                binding.tvEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void fetchBudgetsAndExpenses() {
        viewModel.getBudgetsForMonth(currentMonth, currentYear).observe(this, budgets -> {


            limitMap.clear();

            overallLimit = 0;

            if (budgets != null) {

                for (Budget b : budgets) {

                    if (b.getCategoryId() == -1) {
                        overallLimit = b.getLimitAmount();
                    } else {
                        limitMap.put(b.getCategoryId(), b.getLimitAmount());
                    }
                }
            }
            fetchExpenses();
        });
    }

    private void fetchExpenses() {
        Calendar cal = Calendar.getInstance();
        cal.set(currentYear, currentMonth, 1, 0, 0, 0);
        Date start = cal.getTime();
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date end = cal.getTime();

        viewModel.getTransactionsByDateRange(start, end).observe(this, transactions -> {
            if (transactions == null) transactions = new ArrayList<>();

            spentMap.clear();
            overallSpent = 0;
            for (Transaction t : transactions) {
                if ("expense".equals(t.getType())) {
                    spentMap.put(t.getCategoryId(),
                            spentMap.getOrDefault(t.getCategoryId(), 0.0) + t.getAmount());
                    overallSpent += t.getAmount();
                }
            }

            // Update UI
            updateOverallUI();

            adapter.updateData(allCategories, spentMap, limitMap);
            binding.recyclerViewBudgets.setVisibility(View.VISIBLE);
            binding.tvEmpty.setVisibility(View.GONE);
        });
    }

    private void updateOverallUI() {
        binding.tvOverallAmount.setText(String.format("%.2f", overallLimit));
        binding.tvOverallSpent.setText(String.format("المصروف: %.2f", overallSpent));
        double remaining = overallLimit - overallSpent;
        binding.tvOverallRemaining.setText(String.format("المتبقي: %.2f", remaining));
        if (remaining < 0) {
            binding.tvOverallRemaining.setTextColor(getColor(R.color.red));
        } else {
            binding.tvOverallRemaining.setTextColor(getColor(R.color.green));
        }
        int progress = overallLimit > 0 ? (int) ((overallSpent / overallLimit) * 100) : 0;
        progress = Math.min(progress, 100);
        binding.progressOverall.setProgress(progress);
        if (progress > 100) {
            binding.progressOverall.getProgressDrawable().setColorFilter(
                    getColor(R.color.red), android.graphics.PorterDuff.Mode.SRC_IN);
        } else {
            binding.progressOverall.getProgressDrawable().setColorFilter(
                    getColor(R.color.accent), android.graphics.PorterDuff.Mode.SRC_IN);
        }
    }

    private void showSetBudgetDialog(Category category, boolean isOverall) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_budget, null);
        EditText etAmount = dialogView.findViewById(R.id.etAmount);

        double currentLimit = 0;
        if (isOverall) {
            currentLimit = overallLimit;
            builder.setTitle("تعيين الميزانية الإجمالية");
        } else {
            currentLimit = limitMap.getOrDefault(category.getId(), 0.0);
            builder.setTitle("تعيين ميزانية " + category.getName());
        }
        etAmount.setText(String.valueOf(currentLimit));

        builder.setView(dialogView)
                .setPositiveButton("حفظ", (dialog, which) -> {
                    String amountStr = etAmount.getText().toString().trim();
                    if (amountStr.isEmpty()) {
                        Toast.makeText(this, "أدخل المبلغ", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double amount;
                    try {
                        amount = Double.parseDouble(amountStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "مبلغ غير صحيح", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (isOverall) {
                        Budget budget = new Budget(currentMonth, currentYear, -1, amount);
                        viewModel.insertOrUpdateBudget(budget);
                        Toast.makeText(this, "تم حفظ الميزانية الإجمالية", Toast.LENGTH_SHORT).show();
                    } else {
                        Budget budget = new Budget(currentMonth, currentYear, category.getId(), amount);
                        viewModel.insertOrUpdateBudget(budget);
                        Toast.makeText(this, "تم حفظ ميزانية " + category.getName(), Toast.LENGTH_SHORT).show();
                    }
                    loadData();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
}