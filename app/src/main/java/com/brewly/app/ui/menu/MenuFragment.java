package com.brewly.app.ui.menu;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.brewly.app.R;
import com.brewly.app.data.model.Category;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.databinding.FragmentMenuBinding;
import com.brewly.app.databinding.ItemChipBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.ui.product.ProductFragment;
import com.brewly.app.util.MenuFilter;

public class MenuFragment extends Fragment {

    private MenuViewModel viewModel;

    public MenuFragment() {
        super(R.layout.fragment_menu);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentMenuBinding binding = FragmentMenuBinding.bind(view);
        viewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);

        ProductAdapter adapter = new ProductAdapter(false,
                product -> ProductFragment.open(this, product.getId()));
        binding.productList.setAdapter(adapter);
        Forms.onTextChanged(binding.searchField, viewModel::search);
        binding.starterButton.setOnClickListener(button -> viewModel.addStarterMenu());

        viewModel.getMenu().observe(getViewLifecycleOwner(), state -> showMenu(binding, state));
        viewModel.isStaff().observe(getViewLifecycleOwner(), staff -> showEmptyMenu(binding));
        viewModel.getCategory().observe(getViewLifecycleOwner(),
                category -> checkChip(binding, category));
        viewModel.getVisibleProducts().observe(getViewLifecycleOwner(), products -> {
            adapter.submitList(products);
            showNoResult(binding);
        });
    }

    private void showMenu(FragmentMenuBinding binding, UiState<CoffeeMenu> state) {
        CoffeeMenu menu = state.getData();
        boolean hasProducts = menu != null && !menu.isEmpty();
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        binding.content.setVisibility(hasProducts ? View.VISIBLE : View.GONE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
        if (hasProducts) {
            showChips(binding, menu);
        }
        showEmptyMenu(binding);
        showNoResult(binding);
    }

    private void showChips(FragmentMenuBinding binding, CoffeeMenu menu) {
        binding.categoryChips.removeAllViews();
        addChip(binding, MenuFilter.ALL, getString(R.string.all_categories));
        addChip(binding, MenuFilter.FAVORITES, getString(R.string.favorites));
        for (Category category : menu.getCategories()) {
            addChip(binding, category.getId(), category.getName());
        }
        checkChip(binding, viewModel.getCategory().getValue());
    }

    private void addChip(FragmentMenuBinding binding, String categoryId, String name) {
        ItemChipBinding chip = ItemChipBinding.inflate(
                getLayoutInflater(), binding.categoryChips, false);
        chip.getRoot().setId(View.generateViewId());
        chip.getRoot().setTag(categoryId);
        chip.getRoot().setText(name);
        chip.getRoot().setOnClickListener(view -> viewModel.selectCategory(categoryId));
        binding.categoryChips.addView(chip.getRoot());
    }

    private void checkChip(FragmentMenuBinding binding, String categoryId) {
        View chip = binding.categoryChips.findViewWithTag(categoryId);
        if (chip != null) {
            binding.categoryChips.check(chip.getId());
        }
    }

    /** An empty menu offers staff a button that adds the first products. */
    private void showEmptyMenu(FragmentMenuBinding binding) {
        UiState<CoffeeMenu> state = viewModel.getMenu().getValue();
        CoffeeMenu menu = state == null ? null : state.getData();
        boolean empty = menu != null && menu.isEmpty();
        boolean staff = Boolean.TRUE.equals(viewModel.isStaff().getValue());
        binding.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.starterButton.setVisibility(empty && staff ? View.VISIBLE : View.GONE);
    }

    private void showNoResult(FragmentMenuBinding binding) {
        UiState<CoffeeMenu> state = viewModel.getMenu().getValue();
        CoffeeMenu menu = state == null ? null : state.getData();
        boolean nothingFound = menu != null && !menu.isEmpty()
                && viewModel.getVisibleProducts().getValue() != null
                && viewModel.getVisibleProducts().getValue().isEmpty();
        boolean noFavorites = MenuFilter.FAVORITES.equals(viewModel.getCategory().getValue())
                && Forms.textOf(binding.searchField).trim().isEmpty();
        binding.noResultText.setText(
                noFavorites ? R.string.favorites_empty : R.string.menu_no_result);
        binding.noResultText.setVisibility(nothingFound ? View.VISIBLE : View.GONE);
    }
}
