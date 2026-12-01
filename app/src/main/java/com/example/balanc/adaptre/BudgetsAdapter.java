package com.example.balanc.adaptre;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.balanc.R;
import com.example.balanc.database.Category;
import com.example.balanc.logic.BudgetCalculator;
import java.util.List;

public class BudgetsAdapter extends RecyclerView.Adapter<BudgetsAdapter.ViewHolder> {

    private List<Category> categories;
    private java.util.Map<Integer, Double> spentMap;
    private java.util.Map<Integer, Double> limitMap;
    private OnSetBudgetListener listener;

    public interface OnSetBudgetListener {
        void onSetBudget(Category category);
    }

    public BudgetsAdapter(List<Category> categories,
                          java.util.Map<Integer, Double> spentMap,
                          java.util.Map<Integer, Double> limitMap,
                          OnSetBudgetListener listener) {
        this.categories = categories;
        this.spentMap = spentMap;
        this.limitMap = limitMap;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_budget, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.tvCategoryName.setText(category.getName());
        holder.viewColor.setBackgroundTintList(android.content.res.ColorStateList.valueOf(category.getColor()));

        double spent = spentMap.getOrDefault(category.getId(), 0.0);
        double limit = limitMap.getOrDefault(category.getId(), 0.0);

        holder.tvSpent.setText(BudgetCalculator.formatSpentLabel(spent));
        holder.tvLimit.setText(BudgetCalculator.formatLimitLabel(limit));

        if (limit > 0) {
            int progress = BudgetCalculator.calculateProgress(spent, limit);
            holder.progress.setProgress(progress);
            if (progress > 100) {
                holder.progress.getProgressDrawable().setColorFilter(
                        holder.itemView.getContext().getColor(R.color.red), android.graphics.PorterDuff.Mode.SRC_IN);
            } else {
                holder.progress.getProgressDrawable().setColorFilter(
                        holder.itemView.getContext().getColor(R.color.accent), android.graphics.PorterDuff.Mode.SRC_IN);
            }
        } else {
            holder.progress.setProgress(0);
        }

        holder.btnSetBudget.setOnClickListener(v -> listener.onSetBudget(category));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public void updateData(List<Category> newCategories,
                           java.util.Map<Integer, Double> newSpentMap,
                           java.util.Map<Integer, Double> newLimitMap) {
        this.categories = newCategories;
        this.spentMap = newSpentMap;
        this.limitMap = newLimitMap;
        notifyDataSetChanged();
    }

    public java.util.Map<Integer, Double> getLimitMap() {
        return limitMap;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        View viewColor;
        TextView tvCategoryName, tvSpent, tvLimit;
        ProgressBar progress;
        com.google.android.material.button.MaterialButton btnSetBudget;

        ViewHolder(View itemView) {
            super(itemView);
            viewColor = itemView.findViewById(R.id.viewColor);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvSpent = itemView.findViewById(R.id.tvSpent);
            tvLimit = itemView.findViewById(R.id.tvLimit);
            progress = itemView.findViewById(R.id.progress);
            btnSetBudget = itemView.findViewById(R.id.btnSetBudget);
        }
    }
}