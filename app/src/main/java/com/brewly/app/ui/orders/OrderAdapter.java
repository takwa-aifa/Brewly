package com.brewly.app.ui.orders;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.brewly.app.R;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.model.OrderItem;
import com.brewly.app.databinding.ItemOrderBinding;
import com.brewly.app.util.DateFormatter;
import com.brewly.app.util.MoneyFormatter;

import java.util.function.Consumer;

/** The cards of the order history. */
public class OrderAdapter extends ListAdapter<Order, OrderAdapter.OrderHolder> {

    private final Consumer<Order> onOpen;

    public OrderAdapter(@NonNull Consumer<Order> onOpen) {
        super(DIFF);
        this.onOpen = onOpen;
    }

    @NonNull
    @Override
    public OrderHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OrderHolder(ItemOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull OrderHolder holder, int position) {
        Order order = getItem(position);
        ItemOrderBinding binding = holder.binding;
        Context context = binding.getRoot().getContext();

        binding.numberText.setText(
                context.getString(R.string.order_title, order.getOrderNumber()));
        binding.dateText.setText(DateFormatter.format(order.getCreatedAt()));
        binding.itemsText.setText(describeItems(context, order));
        binding.totalText.setText(MoneyFormatter.format(order.getTotalMillimes()));
        OrderStatusViews.showLabel(binding.statusLabel, order.readStatus());
        binding.getRoot().setOnClickListener(view -> onOpen.accept(order));
    }

    /** For example "2 × Cappuccino, 1 × Croissant". */
    private static String describeItems(Context context, Order order) {
        StringBuilder text = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(context.getString(
                    R.string.checkout_line, item.getQuantity(), item.getName()));
        }
        return text.toString();
    }

    public static class OrderHolder extends RecyclerView.ViewHolder {

        private final ItemOrderBinding binding;

        OrderHolder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<Order> DIFF =
            new DiffUtil.ItemCallback<Order>() {
                @Override
                public boolean areItemsTheSame(@NonNull Order a, @NonNull Order b) {
                    return a.getId().equals(b.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Order a, @NonNull Order b) {
                    // The security rules let nothing else change in an order
                    return a.readStatus().equals(b.readStatus());
                }
            };
}
