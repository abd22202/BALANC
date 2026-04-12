package com.example.balanc.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.balanc.AddTransactionActivity;
import com.example.balanc.adaptre.TransactionsAdapter;
import com.example.balanc.databinding.FragmentTransactionListBinding;
import com.example.balanc.database.MyBalanceViewModel;
import com.example.balanc.database.Transaction;
import java.util.ArrayList;
import java.util.List;

public class TransactionListFragment extends Fragment {

    private static final String ARG_TYPE = "transaction_type";
    private FragmentTransactionListBinding binding;
    private MyBalanceViewModel viewModel;
    private TransactionsAdapter adapter;
    private String type;
    private List<Transaction> allTransactions = new ArrayList<>();

    public static TransactionListFragment newInstance(String type) {
        TransactionListFragment fragment = new TransactionListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TYPE, type);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            type = getArguments().getString(ARG_TYPE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTransactionListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MyBalanceViewModel.class);

        setupRecyclerView();
        observeTransactions();
    }

    private void setupRecyclerView() {
        adapter = new TransactionsAdapter(new ArrayList<>(), transaction -> {
                    Intent intent = new Intent(getContext(), AddTransactionActivity.class);
                    intent.putExtra("transaction_id", transaction.getId());
                    startActivity(intent);


        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void observeTransactions() {
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                allTransactions = transactions;
                applyFilter();
            }
        });
    }

    private void applyFilter() {
        List<Transaction> filtered = new ArrayList<>(allTransactions);
        if (!"all".equals(type)) {
            filtered.removeIf(t -> !t.getType().equals(type));
        }
        adapter.updateTransactions(filtered);
        binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}