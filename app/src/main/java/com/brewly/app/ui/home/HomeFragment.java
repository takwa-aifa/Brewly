package com.brewly.app.ui.home;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.brewly.app.BrewlyApp;
import com.brewly.app.R;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Product;
import com.brewly.app.databinding.FragmentHomeBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.ui.menu.MenuViewModel;
import com.brewly.app.ui.menu.ProductAdapter;
import com.brewly.app.ui.product.ProductFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private MenuViewModel viewModel;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentHomeBinding binding = FragmentHomeBinding.bind(view);
        viewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);

        String name = BrewlyApp.container(requireContext()).getAuthRepository().getUserName();
        binding.greetingText.setText(getString(R.string.home_greeting, name));

        ProductAdapter featured = new ProductAdapter(true,
                product -> ProductFragment.open(this, product.getId()));
        CategoryAdapter categories = new CategoryAdapter(
                category -> openCategory(category.getId()));
        binding.featuredList.setAdapter(featured);
        binding.categoryList.setAdapter(categories);

        viewModel.getMenu().observe(getViewLifecycleOwner(), state -> {
            showState(binding, state);
            if (state.getData() != null) {
                featured.submitList(featuredProducts(state.getData()));
                categories.submitList(state.getData().getCategories());
            }
        });
    }

    private void showState(FragmentHomeBinding binding, UiState<CoffeeMenu> state) {
        boolean hasProducts = state.getData() != null && !state.getData().isEmpty();
        boolean empty = state.getData() != null && state.getData().isEmpty();
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        binding.content.setVisibility(hasProducts ? View.VISIBLE : View.GONE);
        binding.emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
    }

    private static List<Product> featuredProducts(CoffeeMenu menu) {
        List<Product> result = new ArrayList<>();
        for (Product product : menu.getProducts()) {
            if (product.isFeatured() && product.isAvailable()) {
                result.add(product);
            }
        }
        return result;
    }

    /** Selects the category, then switches to the Menu tab. */
    private void openCategory(String categoryId) {
        viewModel.selectCategory(categoryId);
        BottomNavigationView tabs = requireActivity().findViewById(R.id.bottom_nav);
        tabs.setSelectedItemId(R.id.nav_menu);
    }
}
