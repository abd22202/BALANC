// CategoryPagerAdapter.java
package com.example.balanc.adaptre;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.balanc.Fragment.CategoryTransactionsFragment;
import com.example.balanc.database.Category;
import java.util.List;

public class CategoryPagerAdapter extends FragmentStateAdapter {

    private List<Category> categories;

    public CategoryPagerAdapter(@NonNull FragmentActivity fragmentActivity, List<Category> categories) {
        super(fragmentActivity);
        this.categories = categories;
    }

    public void updateCategories(List<Category> newCategories) {
        this.categories = newCategories;
        notifyDataSetChanged();

    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        int categoryId = categories.get(position).getId();
        return CategoryTransactionsFragment.newInstance(categoryId);
    }

    @Override
    public int getItemCount() {
        return categories == null ? 0 : categories.size();
    }
}