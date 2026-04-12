package com.example.balanc.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.balanc.adaptre.TransactionsAdapter;
import com.example.balanc.databinding.FragmentTransactionListBinding;
import com.example.balanc.database.MyBalanceViewModel;
import com.example.balanc.database.Transaction;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CategoryTransactionsFragment extends Fragment {

    private static final String ARG_CATEGORY_ID = "category_id";
    private FragmentTransactionListBinding binding;
    private MyBalanceViewModel viewModel;
    private TransactionsAdapter adapter;
    private int categoryId;
    private List<Transaction> allTransactions = new ArrayList<>();

    public static CategoryTransactionsFragment newInstance(int categoryId) {
        CategoryTransactionsFragment fragment = new CategoryTransactionsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY_ID, categoryId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryId = getArguments().getInt(ARG_CATEGORY_ID);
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
            // عند الضغط على معاملة (يمكنك فتح نافذة تعديل)
        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void observeTransactions() {
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                this.allTransactions = transactions;
                filterByCategory();
            }
        });
    }

    private void filterByCategory() {
        List<Transaction> filtered = allTransactions.stream()
                .filter(t -> t.getCategoryId() == categoryId)
                .collect(Collectors.toList());
        adapter.updateTransactions(filtered);
        binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}