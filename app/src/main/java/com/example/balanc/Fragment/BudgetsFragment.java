package com.example.balanc.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.balanc.R;
import com.example.balanc.databinding.FragmentBudgetsBinding;
import com.example.balanc.database.Category;
import com.example.balanc.database.Transaction;
import com.example.balanc.database.MyBalanceViewModel;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.*;

public class BudgetsFragment extends Fragment {

    private FragmentBudgetsBinding binding;
    private MyBalanceViewModel viewModel;
    private int selectedYear;
    private List<Transaction> allTransactions = new ArrayList<>();
    private List<Category> allCategories = new ArrayList<>();
    private boolean categoriesLoaded = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBudgetsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MyBalanceViewModel.class);

        setupYearSpinner();
        observeData();
    }

    private void setupYearSpinner() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        List<Integer> yearsList = new ArrayList<>();
        for (int i = currentYear - 2; i <= currentYear + 1; i++) {
            yearsList.add(i);
        }
        ArrayAdapter<Integer> yearAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, yearsList);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerYear.setAdapter(yearAdapter);
        binding.spinnerYear.setSelection(yearsList.indexOf(currentYear));
        selectedYear = currentYear;

        binding.spinnerYear.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                selectedYear = yearsList.get(position);
                updateCharts();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
    }

    private void observeData() {

        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                allTransactions = transactions;

                if (categoriesLoaded) updateCharts();
            }
        });


        viewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories != null) {
                allCategories = categories;
                categoriesLoaded = true;
                if (!allTransactions.isEmpty()) updateCharts();
            }
        });
    }

    private void updateCharts() {
        updatePieChart();
        updateBarChart();
    }

    private void updatePieChart() {

        Calendar cal = Calendar.getInstance();
        int currentMonth = cal.get(Calendar.MONTH);
        int currentYear = cal.get(Calendar.YEAR);

        List<Transaction> monthTransactions = new ArrayList<>();
        for (Transaction t : allTransactions) {
            Calendar transCal = Calendar.getInstance();
            transCal.setTime(t.getDate());
            if (transCal.get(Calendar.YEAR) == selectedYear && transCal.get(Calendar.MONTH) == currentMonth) {
                monthTransactions.add(t);
            }
        }


        Map<Integer, Double> expenseByCategory = new HashMap<>();
        for (Transaction t : monthTransactions) {
            if ("expense".equals(t.getType())) {
                expenseByCategory.put(t.getCategoryId(),
                        expenseByCategory.getOrDefault(t.getCategoryId(), 0.0) + t.getAmount());
            }
        }

        // Build category name map
        Map<Integer, String> categoryNames = new HashMap<>();
        for (Category cat : allCategories) {
            categoryNames.put(cat.getId(), cat.getName());
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : expenseByCategory.entrySet()) {
            String name = categoryNames.getOrDefault(entry.getKey(), "أخرى");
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
        binding.pieChart.setEntryLabelColor(requireContext().getColor(R.color.black));
        binding.pieChart.invalidate();
    }

    private void updateBarChart() {
        List<Transaction> yearTransactions = new ArrayList<>();
        for (Transaction t : allTransactions) {
            Calendar transCal = Calendar.getInstance();
            transCal.setTime(t.getDate());
            if (transCal.get(Calendar.YEAR) == selectedYear) {
                yearTransactions.add(t);
            }
        }

        double[] incomeByMonth = new double[12];
        double[] expenseByMonth = new double[12];
        for (Transaction t : yearTransactions) {
            Calendar transCal = Calendar.getInstance();
            transCal.setTime(t.getDate());
            int month = transCal.get(Calendar.MONTH);
            if ("income".equals(t.getType())) {
                incomeByMonth[month] += t.getAmount();
            } else {
                expenseByMonth[month] += t.getAmount();
            }
        }

        ArrayList<BarEntry> incomeEntries = new ArrayList<>();
        ArrayList<BarEntry> expenseEntries = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            incomeEntries.add(new BarEntry(i, (float) incomeByMonth[i]));
            expenseEntries.add(new BarEntry(i, (float) expenseByMonth[i]));
        }

        BarDataSet incomeDataSet = new BarDataSet(incomeEntries, "الدخل");
        incomeDataSet.setColor(requireContext().getColor(R.color.green));
        BarDataSet expenseDataSet = new BarDataSet(expenseEntries, "المصروفات");
        expenseDataSet.setColor(requireContext().getColor(R.color.red));

        BarData barData = new BarData(incomeDataSet, expenseDataSet);
        barData.setValueTextSize(10f);
        barData.setBarWidth(0.35f);

        binding.barChart.setData(barData);
        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.setFitBars(true);
        binding.barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        binding.barChart.getXAxis().setGranularity(1f);
        binding.barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(new String[]{
                "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        }));
        binding.barChart.getAxisLeft().setAxisMinimum(0f);
        binding.barChart.getLegend().setEnabled(true);
        binding.barChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}