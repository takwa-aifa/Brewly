package com.brewly.app.ui.home;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.brewly.app.data.model.Category;
import com.brewly.app.databinding.ItemCategoryBinding;
import com.brewly.app.util.ProductImages;

/** The category cards on Home. */
public class CategoryAdapter extends ListAdapter<Category, CategoryAdapter.CategoryHolder> {

    public interface OnCategoryClick {
        void onClick(Category category);
    }

    private final OnCategoryClick onClick;

    public CategoryAdapter(@NonNull OnCategoryClick onClick) {
        super(DIFF);
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public CategoryHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CategoryHolder(ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryHolder holder, int position) {
        Category category = getItem(position);
        holder.binding.icon.setImageResource(ProductImages.categoryIcon(category.getIconKey()));
        holder.binding.nameText.setText(category.getName());
        holder.binding.getRoot().setOnClickListener(view -> onClick.onClick(category));
    }

    public static class CategoryHolder extends RecyclerView.ViewHolder {

        private final ItemCategoryBinding binding;

        CategoryHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<Category> DIFF =
            new DiffUtil.ItemCallback<Category>() {
                @Override
                public boolean areItemsTheSame(@NonNull Category a, @NonNull Category b) {
                    return a.getId().equals(b.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Category a, @NonNull Category b) {
                    return a.getName().equals(b.getName())
                            && a.getIconKey().equals(b.getIconKey());
                }
            };
}
