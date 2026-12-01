package com.example.balanc;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import com.example.balanc.adaptre.CategoryPagerAdapter;
import com.example.balanc.databinding.ActivityCategoriesBinding;
import com.example.balanc.database.Category;
import com.example.balanc.database.MyBalanceViewModel;
import com.example.balanc.logic.InputValidator;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class CategoriesActivity extends AppCompatActivity {

    private ActivityCategoriesBinding binding;
    private MyBalanceViewModel viewModel;
    private CategoryPagerAdapter pagerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoriesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MyBalanceViewModel.class);

        setupViewPagerAndTabs();
        setupFab();
        observeCategories();
    }

    private void setupViewPagerAndTabs() {


        pagerAdapter = new CategoryPagerAdapter(this, null);
        binding.viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                }).attach();
    }

    private void setupFab() {
        binding.fabAdd.setOnClickListener(v -> showCategoryDialog(null));
    }

    private void observeCategories() {
        viewModel.getAllCategories().observe(this, categories -> {
            if (categories != null && !categories.isEmpty()) {
                pagerAdapter.updateCategories(categories);
                for (int i = 0; i < binding.tabLayout.getTabCount(); i++) {
                    TabLayout.Tab tab = binding.tabLayout.getTabAt(i);
                    if (tab != null && i < categories.size()) {
                        tab.setText(categories.get(i).getName());
                    }
                }

                binding.tabLayout.removeAllTabs();
                new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                        (tab, position) -> tab.setText(categories.get(position).getName())
                ).attach();
            } else {
               binding.viewPager.setVisibility(View.GONE);
            }
        });
    }

    private void showCategoryDialog(Category category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_category, null);
        EditText etName = view.findViewById(R.id.etName);
        EditText etIcon = view.findViewById(R.id.etIcon);

        if (category != null) {
            etName.setText(category.getName());
            etIcon.setText(category.getIcon());
        }

        builder.setView(view)
                .setTitle(category == null ? "إضافة فئة" : "تعديل فئة")
                .setPositiveButton("حفظ", (dialog, which) -> {
                    String name;
                    try {
                        name = InputValidator.normalizeCategoryName(etName.getText().toString());
                    } catch (IllegalArgumentException e) {
                        Toast.makeText(this, "ادخل اسم الفئة", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String icon = InputValidator.normalizeCategoryIcon(
                            etIcon.getText().toString(),
                            InputValidator.DEFAULT_CATEGORY_ICON_PLACEHOLDER
                    );

                    if (category == null) {
                        Category newCategory = new Category(name, icon, getRandomColor());
                        viewModel.insertCategory(newCategory);
                        Toast.makeText(this, "تم الإضافة", Toast.LENGTH_SHORT).show();
                    } else {
                        category.setName(name);
                        category.setIcon(icon);
                        viewModel.updateCategory(category);
                        Toast.makeText(this, "تم التعديل", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private int getRandomColor() {
        return InputValidator.getRandomColor(InputValidator.CATEGORY_PALETTE_COLORS);
    }
}