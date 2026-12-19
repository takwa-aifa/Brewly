package com.brewly.app.ui.cart;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.brewly.app.MainActivity;
import com.brewly.app.R;
import com.brewly.app.data.model.CartItem;
import com.brewly.app.databinding.FragmentCartBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.Screens;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.util.MoneyFormatter;
import com.google.android.material.snackbar.Snackbar;

public class CartFragment extends Fragment {

    private CartViewModel viewModel;

    public CartFragment() {
        super(R.layout.fragment_cart);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentCartBinding binding = FragmentCartBinding.bind(view);
        viewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);

        CartAdapter adapter = new CartAdapter(new CartAdapter.CartActions() {
            @Override
            public void onChangeQuantity(CartItem item, int difference) {
                viewModel.changeQuantity(item, difference);
            }

            @Override
            public void onRemove(CartItem item) {
                removeWithUndo(binding, item);
            }
        });
        binding.cartList.setAdapter(adapter);
        binding.menuButton.setOnClickListener(button ->
                ((MainActivity) requireActivity()).openTab(R.id.nav_menu));
        binding.checkoutButton.setOnClickListener(button ->
                Screens.open(this, R.id.action_open_checkout));

        viewModel.getCart().observe(getViewLifecycleOwner(), state -> {
            showCart(binding, state);
            if (state.getData() != null) {
                adapter.submitList(state.getData().lines);
            }
        });
        viewModel.getSaveError().observe(getViewLifecycleOwner(),
                message -> Forms.showMessage(binding.saveErrorText, message));
    }

    private void showCart(FragmentCartBinding binding, UiState<CartSummary> state) {
        CartSummary cart = state.getData();
        boolean hasItems = cart != null && !cart.lines.isEmpty();
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        binding.emptyView.setVisibility(cart != null && !hasItems ? View.VISIBLE : View.GONE);
        binding.cartList.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        binding.bottomBar.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
        if (hasItems) {
            binding.totalText.setText(MoneyFormatter.format(cart.total));
            binding.checkoutButton.setEnabled(cart.canOrder);
            binding.soldOutText.setVisibility(hasSoldOut(cart) ? View.VISIBLE : View.GONE);
        }
    }

    private static boolean hasSoldOut(CartSummary cart) {
        for (CartLine line : cart.lines) {
            if (!line.available) {
                return true;
            }
        }
        return false;
    }

    private void removeWithUndo(FragmentCartBinding binding, CartItem item) {
        viewModel.remove(item);
        Snackbar.make(binding.getRoot(), getString(R.string.cart_removed, item.getName()),
                        Snackbar.LENGTH_LONG)
                .setAnchorView(requireActivity().findViewById(R.id.bottom_nav))
                .setAction(R.string.undo, button -> viewModel.restore(item))
                .show();
    }
}
