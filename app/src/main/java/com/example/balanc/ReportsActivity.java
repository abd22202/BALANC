package com.example.balanc;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.balanc.database.MyBalanceViewModel;
import com.example.balanc.databinding.ActivityReportsBinding;
import com.example.balanc.database.Category;
import com.example.balanc.database.Transaction;
import com.example.balanc.logic.DateRangeHelper;
import com.example.balanc.logic.ReportCalculator;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private ActivityReportsBinding binding;
    private MyBalanceViewModel viewModel;

    private int selectedYear = Calendar.getInstance().get(Calendar.YEAR);
    private List<Integer> yearsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReportsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MyBalanceViewModel.class);

        setupToolbar();
        setupYearSpinner();
        observeData();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupYearSpinner() {
        // إعداد قائمة السنوات (آخر 5 سنوات + الحالي + قادم سنة)
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        yearsList.addAll(DateRangeHelper.buildYearRange(currentYear));
        ArrayAdapter<Integer> yearAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, yearsList);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerYear.setAdapter(yearAdapter);
        binding.spinnerYear.setSelection(yearsList.indexOf(currentYear));

        binding.spinnerYear.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedYear = yearsList.get(position);
                updateCharts();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
    }

    private void observeData() {
        // مراقبة التغييرات في المعاملات (يمكن تحسينها بتحديث يدوي)
        viewModel.getAllTransactions().observe(this, transactions -> {
            if (transactions != null) {
                updateCharts();
            }
        });
    }

    private void updateCharts() {
        updatePieChart();
        updateBarChart();
    }

    private void updatePieChart() {
        int month = Calendar.getInstance().get(Calendar.MONTH);
        Date start = DateRangeHelper.getMonthStart(selectedYear, month);
        Date end = DateRangeHelper.getMonthEnd(selectedYear, month);

        viewModel.getTransactionsByDateRange(start, end).observe(this, transactions -> {
            if (transactions == null) return;

            Map<Integer, Double> expenseByCategory = ReportCalculator.calculateExpenseByCategory(transactions);

            viewModel.getAllCategories().observe(this, categories -> {
                if (categories == null) return;

                Map<Integer, String> categoryNames = ReportCalculator.mapCategoryNames(categories);

                ArrayList<PieEntry> entries = new ArrayList<>();
                for (Map.Entry<Integer, Double> entry : expenseByCategory.entrySet()) {
                    String name = ReportCalculator.resolveCategoryName(categoryNames, entry.getKey());
                    entries.add(new PieEntry(entry.getValue().floatValue(), name));
                }

                if (entries.isEmpty()) {
                    entries.add(new PieEntry(1f, "لا توجد مصروفات"));
                }

                PieDataSet dataSet = new PieDataSet(entries, "");
                dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
                dataSet.setValueTextSize(12f);

                PieData data = new PieData(dataSet);
                binding.pieChart.setData(data);
                binding.pieChart.getDescription().setEnabled(false);
                binding.pieChart.setUsePercentValues(true);
                binding.pieChart.setDrawHoleEnabled(true);
                binding.pieChart.setHoleColor(android.R.color.transparent);
                binding.pieChart.setTransparentCircleRadius(58f);
                binding.pieChart.setEntryLabelColor(getColor(R.color.black));
                binding.pieChart.invalidate();
            });
        });
    }

    private void updateBarChart() {
        Date startYear = DateRangeHelper.getYearStart(selectedYear);
        Date endYear = DateRangeHelper.getYearEnd(selectedYear);

        viewModel.getTransactionsByDateRange(startYear, endYear).observe(this, transactions -> {
            if (transactions == null) return;

            ReportCalculator.MonthlyTotals totals = ReportCalculator.calculateMonthlyTotals(transactions);
            double[] incomeByMonth = totals.getIncomeByMonth();
            double[] expenseByMonth = totals.getExpenseByMonth();

            ArrayList<BarEntry> incomeEntries = new ArrayList<>();
            ArrayList<BarEntry> expenseEntries = new ArrayList<>();
            for (int i = 0; i < 12; i++) {
                incomeEntries.add(new BarEntry(i, (float) incomeByMonth[i]));
                expenseEntries.add(new BarEntry(i, (float) expenseByMonth[i]));
            }

            BarDataSet incomeDataSet = new BarDataSet(incomeEntries, "الدخل");
            incomeDataSet.setColor(getColor(R.color.green));
            BarDataSet expenseDataSet = new BarDataSet(expenseEntries, "المصروفات");
            expenseDataSet.setColor(getColor(R.color.red));

            BarData barData = new BarData(incomeDataSet, expenseDataSet);
            barData.setValueTextSize(10f);
            barData.setBarWidth(0.35f);

            binding.barChart.setData(barData);
            binding.barChart.getDescription().setEnabled(false);
            binding.barChart.setFitBars(true);
            binding.barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
            binding.barChart.getXAxis().setGranularity(1f);
            binding.barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(DateRangeHelper.ARABIC_MONTHS));
            binding.barChart.getAxisLeft().setAxisMinimum(0f);
            binding.barChart.getLegend().setEnabled(true);
            binding.barChart.invalidate();
        });
    }
}