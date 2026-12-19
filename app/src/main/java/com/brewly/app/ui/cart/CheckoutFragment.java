package com.brewly.app.ui.cart;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.brewly.app.R;
import com.brewly.app.data.model.Order;
import com.brewly.app.databinding.FragmentCheckoutBinding;
import com.brewly.app.databinding.ItemCheckoutLineBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.Screens;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.ui.orders.OrderFragment;
import com.brewly.app.util.MoneyFormatter;

/** Last check before ordering. Shows the order number when the order has been accepted. */
public class CheckoutFragment extends Fragment {

    private CheckoutViewModel viewModel;
    @Nullable
    private CartSummary cart;

    public CheckoutFragment() {
        super(R.layout.fragment_checkout);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentCheckoutBinding binding = FragmentCheckoutBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(CheckoutViewModel.class);
        CartViewModel cartViewModel =
                new ViewModelProvider(requireActivity()).get(CartViewModel.class);

        binding.toolbar.setNavigationOnClickListener(button -> close());
        binding.doneButton.setOnClickListener(button -> close());
        binding.orderButton.setOnClickListener(button -> {
            if (cart != null) {
                viewModel.placeOrder(cart, Forms.textOf(binding.noteField));
            }
        });

        cartViewModel.getCart().observe(getViewLifecycleOwner(), state -> {
            cart = state.getData();
            showCart(binding);
        });
        viewModel.getOrder().observe(getViewLifecycleOwner(), state -> showOrder(binding, state));
    }

    private void showCart(FragmentCheckoutBinding binding) {
        if (cart == null || cart.lines.isEmpty()) {
            return; // The order has just emptied the cart
        }
        binding.lineList.removeAllViews();
        for (CartLine line : cart.lines) {
            ItemCheckoutLineBinding row = ItemCheckoutLineBinding.inflate(
                    getLayoutInflater(), binding.lineList, false);
            row.nameText.setText(getString(R.string.checkout_line,
                    line.item.getQuantity(), line.item.getName()));
            row.optionsText.setText(line.getOptions());
            row.optionsText.setVisibility(
                    line.getOptions().isEmpty() ? View.GONE : View.VISIBLE);
            row.priceText.setText(line.available
                    ? MoneyFormatter.format(line.getTotal())
                    : getString(R.string.sold_out));
            binding.lineList.addView(row.getRoot());
        }
        binding.totalText.setText(MoneyFormatter.format(cart.total));
        updateButton(binding);
    }

    private void showOrder(FragmentCheckoutBinding binding, UiState<String> state) {
        binding.form.setVisibility(state.isSuccess() ? View.GONE : View.VISIBLE);
        binding.successView.setVisibility(state.isSuccess() ? View.VISIBLE : View.GONE);
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.INVISIBLE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
        if (state.isSuccess()) {
            String orderId = state.getData();
            binding.numberText.setText(Order.createNumber(orderId));
            binding.trackButton.setOnClickListener(button -> Screens.open(
                    this, R.id.action_track_order, OrderFragment.argumentsFor(orderId)));
        }
        updateButton(binding);
    }

    private void updateButton(FragmentCheckoutBinding binding) {
        UiState<String> state = viewModel.getOrder().getValue();
        boolean busy = state != null && state.isLoading();
        binding.orderButton.setEnabled(cart != null && cart.canOrder && !busy);
    }

    private void close() {
        NavHostFragment.findNavController(this).popBackStack();
    }
}
