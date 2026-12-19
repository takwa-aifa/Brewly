package com.brewly.app.ui.menu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.brewly.app.R;
import com.brewly.app.data.model.Product;
import com.brewly.app.databinding.ItemProductBinding;
import com.brewly.app.util.MoneyFormatter;
import com.brewly.app.util.ProductImages;

/** Product cards: a grid on Menu, and a row of fixed-width cards on Home. */
public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ProductHolder> {

    public interface OnProductClick {
        void onClick(Product product);
    }

    private final boolean fixedWidth;
    private final OnProductClick onClick;

    public ProductAdapter(boolean fixedWidth, @NonNull OnProductClick onClick) {
        super(DIFF);
        this.fixedWidth = fixedWidth;
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public ProductHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        if (fixedWidth) {
            binding.getRoot().getLayoutParams().width = parent.getResources()
                    .getDimensionPixelSize(R.dimen.featured_card_width);
        }
        return new ProductHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductHolder holder, int position) {
        Product product = getItem(position);
        ItemProductBinding binding = holder.binding;
        ProductImages.show(binding.image, product);
        binding.nameText.setText(product.getName());
        binding.priceText.setText(MoneyFormatter.format(product.getBasePriceMillimes()));
        binding.soldOutText.setVisibility(product.isAvailable() ? View.GONE : View.VISIBLE);
        binding.getRoot().setOnClickListener(view -> onClick.onClick(product));
    }

    public static class ProductHolder extends RecyclerView.ViewHolder {

        private final ItemProductBinding binding;

        ProductHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    /** Lets the list redraw only the cards that changed. */
    private static final DiffUtil.ItemCallback<Product> DIFF =
            new DiffUtil.ItemCallback<Product>() {
                @Override
                public boolean areItemsTheSame(@NonNull Product a, @NonNull Product b) {
                    return a.getId().equals(b.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Product a, @NonNull Product b) {
                    return a.getName().equals(b.getName())
                            && a.getBasePriceMillimes() == b.getBasePriceMillimes()
                            && a.getImageKey().equals(b.getImageKey())
                            && a.isAvailable() == b.isAvailable();
                }
            };
}
