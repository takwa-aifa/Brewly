package com.brewly.app.ui.staff;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.brewly.app.R;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.model.OrderStatus;
import com.brewly.app.databinding.FragmentStaffOrdersBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.util.MoneyFormatter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** The screen of the barista: every unfinished order, oldest first. */
public class StaffOrdersFragment extends Fragment {

    private StaffOrdersViewModel viewModel;

    public StaffOrdersFragment() {
        super(R.layout.fragment_staff_orders);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentStaffOrdersBinding binding = FragmentStaffOrdersBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(StaffOrdersViewModel.class);

        QueueAdapter adapter = new QueueAdapter(new QueueAdapter.QueueActions() {
            @Override
            public void onNextStep(Order order) {
                moveToNextStep(order);
            }

            @Override
            public void onCancel(Order order) {
                askBeforeCancelling(order);
            }
        });
        binding.queueList.setAdapter(adapter);
        binding.toolbar.setNavigationOnClickListener(button ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.retryButton.setOnClickListener(button -> viewModel.load());

        viewModel.getQueue().observe(getViewLifecycleOwner(), state -> {
            showState(binding, state);
            if (state.getData() != null) {
                adapter.submitList(state.getData());
            }
        });
        viewModel.getSaveError().observe(getViewLifecycleOwner(),
                message -> Forms.showMessage(binding.saveErrorText, message));
    }

    private void showState(FragmentStaffOrdersBinding binding, UiState<List<QueueItem>> state) {
        List<QueueItem> items = state.getData();
        boolean hasItems = items != null && !items.isEmpty();
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        binding.queueList.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        binding.emptyView.setVisibility(items != null && !hasItems ? View.VISIBLE : View.GONE);
        binding.retryButton.setVisibility(state.isError() ? View.VISIBLE : View.GONE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
    }

    private void moveToNextStep(Order order) {
        OrderStatus next = order.readStatus().next();
        if (next == OrderStatus.COMPLETED) {
            askForPayment(order);
        } else if (next != null) {
            viewModel.move(order, next);
        }
    }

    /** The last step cannot be undone, and the customer pays at this moment. */
    private void askForPayment(Order order) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.order_title, order.getOrderNumber()))
                .setMessage(getString(R.string.staff_payment_question,
                        MoneyFormatter.format(order.getTotalMillimes())))
                .setNegativeButton(R.string.not_yet, null)
                .setPositiveButton(R.string.staff_paid, (dialog, button) ->
                        viewModel.move(order, OrderStatus.COMPLETED))
                .show();
    }

    private void askBeforeCancelling(Order order) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.cancel_order_title)
                .setMessage(getString(R.string.staff_cancel_message, order.getOrderNumber(),
                        order.getCustomerName()))
                .setNegativeButton(R.string.keep_order, null)
                .setPositiveButton(R.string.cancel_order, (dialog, button) ->
                        viewModel.move(order, OrderStatus.CANCELLED))
                .show();
    }
}
