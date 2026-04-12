package com.example.balanc.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.balanc.AddTransactionActivity;
import com.example.balanc.BudgetsActivity;
import com.example.balanc.R;
import com.example.balanc.ReportsActivity;
import com.example.balanc.TransactionListActivity;
import com.example.balanc.adaptre.RecentTransactionsAdapter;
import com.example.balanc.database.MyBalanceViewModel;
import com.example.balanc.database.Transaction;
import com.example.balanc.databinding.FragmentDashboardBinding; // إذا كنت تستخدم ViewBinding
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private MyBalanceViewModel viewModel;
    private RecentTransactionsAdapter adapter;
    private int currentMonth, currentYear;
    private final String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        setupRecyclerView();
        setupViewModel();


        binding.btnPrevMonth.setOnClickListener(v -> changeMonth(-1));
        binding.btnNextMonth.setOnClickListener(v -> changeMonth(1));




        binding.fabAdd.setOnClickListener(v -> startActivity(new Intent(getContext(), AddTransactionActivity.class)));

        binding.btnBudget.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), BudgetsActivity.class));
        });

        binding.btnAllTransactions.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new TransactionFragment()).commit();
        });




        Calendar cal = Calendar.getInstance();
        currentMonth = cal.get(Calendar.MONTH);
        currentYear = cal.get(Calendar.YEAR);

        updateMonthDisplay();

        loadDataForMonth();



    }


    private void setupRecyclerView() {
        adapter = new RecentTransactionsAdapter(new ArrayList<>());
        binding.recyclerRecentTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerRecentTransactions.setAdapter(adapter);
    }

    private void setupViewModel() {

        viewModel = new ViewModelProvider(requireActivity()).get(MyBalanceViewModel.class);
    }


    private void changeMonth(int delta) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, currentYear);
        cal.set(Calendar.MONTH, currentMonth);
        cal.add(Calendar.MONTH, delta);
        currentMonth = cal.get(Calendar.MONTH);
        currentYear = cal.get(Calendar.YEAR);
        updateMonthDisplay();
        loadDataForMonth();
    }

    private void updateMonthDisplay() {
        binding.tvCurrentMonth.setText(monthNames[currentMonth] + " " + currentYear);
    }

    private void loadDataForMonth() {

        Calendar cal = Calendar.getInstance();
        cal.set(currentYear, currentMonth, 1, 0, 0, 0);
        Date start = cal.getTime();
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date end = cal.getTime();


        viewModel.getTransactionsByDateRange(start, end).observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                updateUI(transactions);
                adapter.updateTransactions(transactions);
            }
        });
    }

    private void updateUI(List<Transaction> transactions) {
        double totalIncome = 0;
        double totalExpense = 0;

        for (Transaction t : transactions) {
            if ("income".equals(t.getType())) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
            }
        }

        double balance = totalIncome - totalExpense;

        binding.tvBalanceAmount.setText(String.format(Locale.US, "%.2f", balance));
        binding.tvIncomeAmount.setText(String.format(Locale.US, "+%.2f", totalIncome));
        binding.tvExpenseAmount.setText(String.format(Locale.US, "-%.2f", totalExpense));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}