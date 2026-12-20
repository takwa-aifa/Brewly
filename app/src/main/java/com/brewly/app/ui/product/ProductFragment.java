package com.brewly.app.ui.product;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.brewly.app.MainActivity;
import com.brewly.app.R;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Product;
import com.brewly.app.data.model.ProductExtra;
import com.brewly.app.data.model.ProductSize;
import com.brewly.app.databinding.FragmentProductBinding;
import com.brewly.app.databinding.ItemChipBinding;
import com.brewly.app.databinding.ItemExtraBinding;
import com.brewly.app.ui.cart.CartViewModel;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.ui.menu.MenuViewModel;
import com.brewly.app.util.MoneyFormatter;
import com.brewly.app.util.ProductImages;
import com.google.android.material.snackbar.Snackbar;

public class ProductFragment extends Fragment {

    private static final String PRODUCT_ID = "productId";

    private ProductViewModel viewModel;
    /** The product whose sizes and extras are on the screen now. */
    @Nullable
    private Product shownProduct;

    public ProductFragment() {
        super(R.layout.fragment_product);
    }

    /** Opens Product details from another screen. */
    public static void open(@NonNull Fragment from, @NonNull String productId) {
        NavController controller = NavHostFragment.findNavController(from);
        boolean alreadyOpen = controller.getCurrentDestination() != null
                && controller.getCurrentDestination().getId() == R.id.nav_product;
        if (!alreadyOpen) { // A quick double tap must not open the screen twice
            Bundle arguments = new Bundle();
            arguments.putString(PRODUCT_ID, productId);
            controller.navigate(R.id.nav_product, arguments);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentProductBinding binding = FragmentProductBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        MenuViewModel menuViewModel =
                new ViewModelProvider(requireActivity()).get(MenuViewModel.class);
        shownProduct = null;

        binding.toolbar.setNavigationOnClickListener(button ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.minusButton.setOnClickListener(button -> viewModel.decrease());
        binding.plusButton.setOnClickListener(button -> viewModel.increase());
        binding.addButton.setOnClickListener(button -> addToCart(binding));

        String productId = requireArguments().getString(PRODUCT_ID, "");
        binding.favoriteButton.setOnClickListener(button ->
                menuViewModel.toggleFavorite(productId));
        menuViewModel.getFavoriteIds().observe(getViewLifecycleOwner(), ids ->
                showFavorite(binding, menuViewModel.isFavorite(productId)));

        menuViewModel.getMenu().observe(getViewLifecycleOwner(), this::findProduct);
        viewModel.getSelection().observe(getViewLifecycleOwner(),
                selection -> showSelection(binding, selection));
    }

    private void showFavorite(FragmentProductBinding binding, boolean favorite) {
        binding.favoriteButton.setIconResource(
                favorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        binding.favoriteButton.setContentDescription(getString(
                favorite ? R.string.favorite_remove : R.string.favorite_add));
    }

    private void addToCart(FragmentProductBinding binding) {
        Selection selection = viewModel.getSelection().getValue();
        if (selection == null) {
            return;
        }
        CartViewModel cart = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        MainActivity activity = (MainActivity) requireActivity();
        int message = cart.add(selection);
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG)
                .setAnchorView(binding.bottomBar)
                .setAction(R.string.view_cart, button -> openCart(activity))
                .show();
    }

    /** Also works when the customer has already left this screen. */
    private void openCart(MainActivity activity) {
        if (isAdded()) {
            NavHostFragment.findNavController(this).popBackStack();
        }
        activity.openTab(R.id.nav_cart);
    }

    private void findProduct(UiState<CoffeeMenu> state) {
        if (state.getData() == null) {
            return; // Still loading, or the last known version stays on the screen
        }
        Product product = state.getData().findProduct(requireArguments().getString(PRODUCT_ID));
        if (product != null) {
            viewModel.setProduct(product);
        } else {
            // Staff removed this product from the menu
            NavHostFragment.findNavController(this).popBackStack();
        }
    }

    private void showSelection(FragmentProductBinding binding, Selection selection) {
        Product product = selection.product;
        if (product != shownProduct) {
            shownProduct = product;
            showProduct(binding, selection);
        }
        View sizeChip = binding.sizeChips.findViewWithTag(selection.sizeId);
        if (sizeChip != null) {
            binding.sizeChips.check(sizeChip.getId());
        }
        binding.quantityText.setText(String.valueOf(selection.quantity));
        binding.minusButton.setEnabled(selection.quantity > 1);
        binding.plusButton.setEnabled(selection.quantity < ProductViewModel.MAX_QUANTITY);
        binding.addButton.setEnabled(product.isAvailable());
        binding.addButton.setText(product.isAvailable()
                ? getString(R.string.add_for_price, MoneyFormatter.format(selection.getTotal()))
                : getString(R.string.sold_out));
    }

    private void showProduct(FragmentProductBinding binding, Selection selection) {
        Product product = selection.product;
        ProductImages.show(binding.image, product);
        binding.nameText.setText(product.getName());
        binding.priceText.setText(MoneyFormatter.format(product.getBasePriceMillimes()));
        binding.descriptionText.setText(product.getDescription());

        binding.sizeTitle.setVisibility(
                product.getSizes().isEmpty() ? View.GONE : View.VISIBLE);
        binding.sizeChips.removeAllViews();
        for (ProductSize size : product.getSizes()) {
            addSize(binding, size);
        }

        binding.extraTitle.setVisibility(
                product.getExtras().isEmpty() ? View.GONE : View.VISIBLE);
        binding.extraList.removeAllViews();
        for (ProductExtra extra : product.getExtras()) {
            addExtra(binding, extra, selection.extraIds.contains(extra.getId()));
        }
    }

    private void addSize(FragmentProductBinding binding, ProductSize size) {
        ItemChipBinding chip = ItemChipBinding.inflate(
                getLayoutInflater(), binding.sizeChips, false);
        chip.getRoot().setId(View.generateViewId());
        chip.getRoot().setTag(size.getId());
        chip.getRoot().setText(size.getPriceDeltaMillimes() == 0
                ? size.getName()
                : getString(R.string.option_with_price, size.getName(),
                        MoneyFormatter.format(size.getPriceDeltaMillimes())));
        chip.getRoot().setOnClickListener(view -> viewModel.selectSize(size.getId()));
        binding.sizeChips.addView(chip.getRoot());
    }

    private void addExtra(FragmentProductBinding binding, ProductExtra extra, boolean chosen) {
        ItemExtraBinding item = ItemExtraBinding.inflate(
                getLayoutInflater(), binding.extraList, false);
        // All the boxes share one layout, so Android must not restore them by id
        item.getRoot().setSaveEnabled(false);
        item.getRoot().setText(getString(R.string.option_with_price, extra.getName(),
                MoneyFormatter.format(extra.getPriceMillimes())));
        item.getRoot().setChecked(chosen);
        item.getRoot().setOnCheckedChangeListener((box, checked) ->
                viewModel.setExtra(extra.getId(), checked));
        binding.extraList.addView(item.getRoot());
    }
}
