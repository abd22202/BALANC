package com.example.balanc.Fragment;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.balanc.BudgetsActivity;
import com.example.balanc.CategoriesActivity;
import com.example.balanc.R;
import com.example.balanc.database.MyBalanceViewModel;
import com.example.balanc.databinding.FragmentSetingBinding;

public class SettingsFragment extends Fragment {

    private FragmentSetingBinding binding;
    private SharedPreferences sharedPreferences;
    private MyBalanceViewModel viewModel;

    private static final String PREF_NAME = "app_settings";
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_THEME = "theme";
    private static final String KEY_FIRST_DAY = "first_day_of_week";

    private String[] currencies = {"شيكل (₪)", "دينار أردني (JD)", "دولار أمريكي ($)"};
    private String[] currencyCodes = {"ILS", "JOD", "USD"};

    private String[] firstDays = {"الاثنين", "السبت", "الأحد"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSetingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPreferences = requireActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        viewModel = new ViewModelProvider(requireActivity()).get(MyBalanceViewModel.class);

        binding.btnCategories.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CategoriesActivity.class);
            startActivity(intent);
        });

        binding.btnBudgets.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), BudgetsActivity.class);
            startActivity(intent);
        });

        setupCurrencySpinner();
        setupFirstDaySpinner();
        setupResetButton();
    }

    private void setupCurrencySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCurrency.setAdapter(adapter);

        String savedCurrency = sharedPreferences.getString(KEY_CURRENCY, "USD");
        int position = 0;
        for (int i = 0; i < currencyCodes.length; i++) {
            if (currencyCodes[i].equals(savedCurrency)) {
                position = i;
                break;
            }
        }
        binding.spinnerCurrency.setSelection(position);

        binding.spinnerCurrency.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selectedCode = currencyCodes[position];
                sharedPreferences.edit().putString(KEY_CURRENCY, selectedCode).apply();
                Toast.makeText(getContext(), "تم تغيير العملة", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }


    private void setupFirstDaySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, firstDays);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerFirstDay.setAdapter(adapter);

        int savedDay = sharedPreferences.getInt(KEY_FIRST_DAY, 0);
        binding.spinnerFirstDay.setSelection(savedDay);

        binding.spinnerFirstDay.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                sharedPreferences.edit().putInt(KEY_FIRST_DAY, position).apply();
                Toast.makeText(getContext(), "تم تغيير أول يوم في الأسبوع", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupResetButton() {
        binding.btnResetData.setOnClickListener(v -> showResetConfirmationDialog());
    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("إعادة تعيين البيانات")
                .setMessage("هل أنت متأكد؟ سيتم حذف جميع المعاملات والفئات والميزانيات نهائياً. لا يمكن التراجع.")
                .setPositiveButton("نعم، إعادة تعيين", (dialog, which) -> resetAllData())
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void resetAllData() {
        viewModel.deleteAllData();
        Toast.makeText(getContext(), "تم حذف جميع البيانات بنجاح", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}