package com.brewly.app.ui.orders;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.brewly.app.MainActivity;
import com.brewly.app.R;
import com.brewly.app.data.model.Order;
import com.brewly.app.databinding.FragmentOrdersBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.Screens;
import com.brewly.app.ui.common.UiState;

import java.util.List;

public class OrdersFragment extends Fragment {

    public OrdersFragment() {
        super(R.layout.fragment_orders);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentOrdersBinding binding = FragmentOrdersBinding.bind(view);
        OrdersViewModel viewModel = new ViewModelProvider(this).get(OrdersViewModel.class);

        OrderAdapter adapter = new OrderAdapter(order -> Screens.open(
                this, R.id.action_open_order, OrderFragment.argumentsFor(order.getId())));
        binding.orderList.setAdapter(adapter);
        binding.retryButton.setOnClickListener(button -> viewModel.load());
        binding.menuButton.setOnClickListener(button ->
                ((MainActivity) requireActivity()).openTab(R.id.nav_menu));

        viewModel.getOrders().observe(getViewLifecycleOwner(), state -> {
            showState(binding, state);
            if (state.getData() != null) {
                adapter.submitList(state.getData());
            }
        });
    }

    private void showState(FragmentOrdersBinding binding, UiState<List<Order>> state) {
        List<Order> orders = state.getData();
        boolean hasOrders = orders != null && !orders.isEmpty();
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        binding.orderList.setVisibility(hasOrders ? View.VISIBLE : View.GONE);
        binding.emptyView.setVisibility(orders != null && !hasOrders ? View.VISIBLE : View.GONE);
        binding.retryButton.setVisibility(state.isError() ? View.VISIBLE : View.GONE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
    }
}
