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
import com.example.balanc.logic.DateRangeHelper;
import com.example.balanc.logic.ReportCalculator;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private MyBalanceViewModel viewModel;
    private RecentTransactionsAdapter adapter;
    private int currentMonth, currentYear;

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
        DateRangeHelper.MonthYear next = DateRangeHelper.shiftMonth(currentYear, currentMonth, delta);
        currentMonth = next.getMonth();
        currentYear = next.getYear();
        updateMonthDisplay();
        loadDataForMonth();
    }

    private void updateMonthDisplay() {
        binding.tvCurrentMonth.setText(DateRangeHelper.formatMonthYear(currentMonth, currentYear));
    }

    private void loadDataForMonth() {
        Date start = DateRangeHelper.getMonthStart(currentYear, currentMonth);
        Date end = DateRangeHelper.getMonthEnd(currentYear, currentMonth);

        viewModel.getTransactionsByDateRange(start, end).observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                updateUI(transactions);
                adapter.updateTransactions(transactions);
            }
        });
    }

    private void updateUI(List<Transaction> transactions) {
        ReportCalculator.BalanceSummary summary = ReportCalculator.calculateBalanceSummary(transactions);

        binding.tvBalanceAmount.setText(ReportCalculator.formatAmount(summary.getBalance()));
        binding.tvIncomeAmount.setText(ReportCalculator.formatSignedAmount("income", summary.getTotalIncome()));
        binding.tvExpenseAmount.setText(ReportCalculator.formatSignedAmount("expense", summary.getTotalExpense()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}