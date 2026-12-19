package com.brewly.app.ui.orders;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.brewly.app.R;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.model.OrderItem;
import com.brewly.app.data.model.OrderStatus;
import com.brewly.app.databinding.FragmentOrderBinding;
import com.brewly.app.databinding.ItemCheckoutLineBinding;
import com.brewly.app.databinding.ItemOrderStepBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.util.DateFormatter;
import com.brewly.app.util.MoneyFormatter;
import com.brewly.app.util.OptionsFormatter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Follows one order from the counter to the cup. */
public class OrderFragment extends Fragment {

    private static final String ORDER_ID = "orderId";
    private static final OrderStatus[] STEPS = {OrderStatus.PENDING, OrderStatus.PREPARING,
            OrderStatus.READY, OrderStatus.COMPLETED};

    private OrderViewModel viewModel;

    public OrderFragment() {
        super(R.layout.fragment_order);
    }

    /** Tells this screen which order to show. */
    @NonNull
    public static Bundle argumentsFor(@NonNull String orderId) {
        Bundle arguments = new Bundle();
        arguments.putString(ORDER_ID, orderId);
        return arguments;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentOrderBinding binding = FragmentOrderBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        viewModel.follow(requireArguments().getString(ORDER_ID, ""));

        binding.toolbar.setNavigationOnClickListener(button ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.cancelButton.setOnClickListener(button -> askBeforeCancelling());

        viewModel.getOrder().observe(getViewLifecycleOwner(), state -> showState(binding, state));
        viewModel.getCancelling().observe(getViewLifecycleOwner(),
                state -> showCancelling(binding, state));
    }

    private void showState(FragmentOrderBinding binding, UiState<Order> state) {
        Order order = state.getData();
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        binding.content.setVisibility(order != null ? View.VISIBLE : View.GONE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
        if (order != null) {
            showOrder(binding, order);
            showStatus(binding, order.readStatus());
        }
    }

    private void showOrder(FragmentOrderBinding binding, Order order) {
        binding.numberText.setText(order.getOrderNumber());
        binding.dateText.setText(DateFormatter.format(order.getCreatedAt()));
        binding.totalText.setText(MoneyFormatter.format(order.getTotalMillimes()));
        binding.noteText.setText(getString(R.string.order_note, order.getNote()));
        binding.noteText.setVisibility(order.getNote().isEmpty() ? View.GONE : View.VISIBLE);

        binding.lineList.removeAllViews();
        for (OrderItem item : order.getItems()) {
            ItemCheckoutLineBinding row = ItemCheckoutLineBinding.inflate(
                    getLayoutInflater(), binding.lineList, false);
            String options = OptionsFormatter.format(item.getSizeName(), item.getExtraNames());
            row.nameText.setText(getString(
                    R.string.checkout_line, item.getQuantity(), item.getName()));
            row.optionsText.setText(options);
            row.optionsText.setVisibility(options.isEmpty() ? View.GONE : View.VISIBLE);
            row.priceText.setText(MoneyFormatter.format(item.getLineTotalMillimes()));
            binding.lineList.addView(row.getRoot());
        }
    }

    private void showStatus(FragmentOrderBinding binding, OrderStatus status) {
        OrderStatusViews.showLabel(binding.statusLabel, status);
        binding.statusMessage.setText(OrderStatusViews.messageOf(status));
        binding.payText.setVisibility(status.isActive() ? View.VISIBLE : View.GONE);
        binding.cancelButton.setVisibility(status.canBeCancelled() ? View.VISIBLE : View.GONE);

        binding.stepList.removeAllViews();
        if (status == OrderStatus.CANCELLED) {
            return; // A cancelled order has no next step
        }
        for (OrderStatus step : STEPS) {
            addStep(binding, step, status);
        }
    }

    private void addStep(FragmentOrderBinding binding, OrderStatus step, OrderStatus status) {
        ItemOrderStepBinding row = ItemOrderStepBinding.inflate(
                getLayoutInflater(), binding.stepList, false);
        // The last step is not "in progress": the order is finished
        boolean done = step.compareTo(status) < 0 || status == OrderStatus.COMPLETED;
        boolean current = step == status && !done;

        int color = done ? R.color.leaf : current ? R.color.caramel : R.color.outline;
        row.icon.setImageResource(done ? R.drawable.ic_step_done
                : current ? R.drawable.ic_step_current : R.drawable.ic_step_next);
        row.icon.setImageTintList(ColorStateList.valueOf(requireContext().getColor(color)));
        row.icon.setContentDescription(getString(done ? R.string.step_done
                : current ? R.string.step_current : R.string.step_next));
        row.nameText.setText(OrderStatusViews.nameOf(step));
        row.nameText.setTextColor(requireContext().getColor(
                done || current ? R.color.espresso : R.color.mocha));
        binding.stepList.addView(row.getRoot());
    }

    private void askBeforeCancelling() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.cancel_order_title)
                .setMessage(R.string.cancel_order_message)
                .setNegativeButton(R.string.keep_order, null)
                .setPositiveButton(R.string.cancel_order, (dialog, button) -> viewModel.cancel())
                .show();
    }

    private void showCancelling(FragmentOrderBinding binding, UiState<String> state) {
        binding.cancelButton.setEnabled(!state.isLoading());
        binding.cancelProgress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        Forms.showMessage(binding.cancelErrorText, state.isError() ? state.getErrorMessage() : 0);
    }
}
