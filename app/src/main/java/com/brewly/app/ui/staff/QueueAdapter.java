package com.brewly.app.ui.staff;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.brewly.app.R;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.model.OrderItem;
import com.brewly.app.data.model.OrderStatus;
import com.brewly.app.databinding.ItemQueueBinding;
import com.brewly.app.ui.orders.OrderStatusViews;
import com.brewly.app.util.DateFormatter;
import com.brewly.app.util.MoneyFormatter;
import com.brewly.app.util.OptionsFormatter;

/** The cards of the staff queue. */
public class QueueAdapter extends ListAdapter<QueueItem, QueueAdapter.QueueHolder> {

    public interface QueueActions {
        void onNextStep(Order order);

        void onCancel(Order order);
    }

    private final QueueActions actions;

    public QueueAdapter(@NonNull QueueActions actions) {
        super(DIFF);
        this.actions = actions;
    }

    @NonNull
    @Override
    public QueueHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new QueueHolder(ItemQueueBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull QueueHolder holder, int position) {
        QueueItem item = getItem(position);
        Order order = item.order;
        OrderStatus status = order.readStatus();
        ItemQueueBinding binding = holder.binding;
        Context context = binding.getRoot().getContext();

        binding.numberText.setText(order.getOrderNumber());
        OrderStatusViews.showLabel(binding.statusLabel, status);
        binding.customerText.setText(context.getString(R.string.staff_customer,
                order.getCustomerName(), DateFormatter.format(order.getCreatedAt())));
        binding.itemsText.setText(describeItems(context, order));
        binding.noteText.setText(context.getString(R.string.staff_note, order.getNote()));
        binding.noteText.setVisibility(order.getNote().isEmpty() ? View.GONE : View.VISIBLE);
        binding.totalText.setText(MoneyFormatter.format(order.getTotalMillimes()));
        binding.priceWarning.setVisibility(item.checkPrice ? View.VISIBLE : View.GONE);

        binding.nextButton.setText(nextStepText(status));
        binding.nextButton.setEnabled(!item.saving);
        binding.nextButton.setOnClickListener(view -> actions.onNextStep(order));
        binding.cancelButton.setVisibility(status.canBeCancelled() ? View.VISIBLE : View.GONE);
        binding.cancelButton.setEnabled(!item.saving);
        binding.cancelButton.setOnClickListener(view -> actions.onCancel(order));
    }

    @StringRes
    private static int nextStepText(OrderStatus status) {
        switch (status) {
            case PREPARING:
                return R.string.staff_mark_ready;
            case READY:
                return R.string.staff_mark_collected;
            default:
                return R.string.staff_start;
        }
    }

    /** One line for each item, with everything the barista needs to prepare it. */
    private static String describeItems(Context context, Order order) {
        StringBuilder text = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            if (text.length() > 0) {
                text.append('\n');
            }
            String line = context.getString(
                    R.string.checkout_line, item.getQuantity(), item.getName());
            String options = OptionsFormatter.format(item.getSizeName(), item.getExtraNames());
            text.append(options.isEmpty()
                    ? line : context.getString(R.string.staff_item_options, line, options));
        }
        return text.toString();
    }

    public static class QueueHolder extends RecyclerView.ViewHolder {

        private final ItemQueueBinding binding;

        QueueHolder(ItemQueueBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<QueueItem> DIFF =
            new DiffUtil.ItemCallback<QueueItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull QueueItem a, @NonNull QueueItem b) {
                    return a.order.getId().equals(b.order.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull QueueItem a, @NonNull QueueItem b) {
                    return a.order.readStatus().equals(b.order.readStatus())
                            && a.checkPrice == b.checkPrice
                            && a.saving == b.saving;
                }
            };
}
