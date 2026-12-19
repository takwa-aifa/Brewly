package com.brewly.app.ui.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.brewly.app.R;
import com.brewly.app.data.model.CartItem;
import com.brewly.app.databinding.ItemCartBinding;
import com.brewly.app.ui.product.ProductViewModel;
import com.brewly.app.util.MoneyFormatter;
import com.brewly.app.util.ProductImages;

/** The rows of the cart. */
public class CartAdapter extends ListAdapter<CartLine, CartAdapter.CartHolder> {

    public interface CartActions {
        void onChangeQuantity(CartItem item, int difference);

        void onRemove(CartItem item);
    }

    private final CartActions actions;

    public CartAdapter(@NonNull CartActions actions) {
        super(DIFF);
        this.actions = actions;
    }

    @NonNull
    @Override
    public CartHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CartHolder(ItemCartBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CartHolder holder, int position) {
        CartLine line = getItem(position);
        CartItem item = line.item;
        ItemCartBinding binding = holder.binding;

        ProductImages.show(binding.image, item.getImageKey(), item.getCategoryId());
        binding.nameText.setText(item.getName());
        binding.optionsText.setText(line.getOptions());
        binding.optionsText.setVisibility(
                line.getOptions().isEmpty() ? View.GONE : View.VISIBLE);
        binding.priceText.setText(line.available
                ? MoneyFormatter.format(line.getTotal())
                : binding.getRoot().getContext().getString(R.string.sold_out));

        binding.quantityText.setText(String.valueOf(item.getQuantity()));
        binding.minusButton.setEnabled(item.getQuantity() > 1);
        binding.plusButton.setEnabled(item.getQuantity() < ProductViewModel.MAX_QUANTITY);
        binding.minusButton.setOnClickListener(view -> actions.onChangeQuantity(item, -1));
        binding.plusButton.setOnClickListener(view -> actions.onChangeQuantity(item, 1));
        binding.removeButton.setOnClickListener(view -> actions.onRemove(item));
    }

    public static class CartHolder extends RecyclerView.ViewHolder {

        private final ItemCartBinding binding;

        CartHolder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<CartLine> DIFF =
            new DiffUtil.ItemCallback<CartLine>() {
                @Override
                public boolean areItemsTheSame(@NonNull CartLine a, @NonNull CartLine b) {
                    return a.item.getId().equals(b.item.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull CartLine a, @NonNull CartLine b) {
                    return a.item.getQuantity() == b.item.getQuantity()
                            && a.unitPrice == b.unitPrice
                            && a.available == b.available;
                }
            };
}
