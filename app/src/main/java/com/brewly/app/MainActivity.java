package com.brewly.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.brewly.app.databinding.ActivityMainBinding;
import com.brewly.app.ui.auth.AuthActivity;
import com.brewly.app.ui.cart.CartViewModel;
import com.google.android.material.badge.BadgeDrawable;

/** Holds the bottom navigation and the fragment of the selected tab. */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private boolean onTabScreen = true;
    private boolean keyboardOpen = false;
    private Insets space = Insets.NONE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!BrewlyApp.container(this).getAuthRepository().isSignedIn()) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        watchScreenEdges();
        setUpBottomNavigation();
        showCartBadge();
    }

    /** Switches tab as if the user had tapped it. */
    public void openTab(@IdRes int tabId) {
        binding.bottomNav.setSelectedItemId(tabId);
    }

    /** Measures the status bar, the system buttons and the keyboard. */
    private void watchScreenEdges() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            space = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            keyboardOpen = insets.isVisible(WindowInsetsCompat.Type.ime());
            updateLayout();
            return insets;
        });
    }

    /** Each menu item opens the destination that has the same id in nav_main.xml. */
    private void setUpBottomNavigation() {
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host);
        if (navHost == null) {
            throw new IllegalStateException("nav_host is missing from activity_main.xml");
        }
        NavController navController = navHost.getNavController();
        NavigationUI.setupWithNavController(binding.bottomNav, navController);
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            onTabScreen = destination.getId() != R.id.nav_product
                    && destination.getId() != R.id.nav_checkout
                    && destination.getId() != R.id.nav_order;
            updateLayout();
        });
    }

    /** Shows the number of items on the Cart tab. */
    private void showCartBadge() {
        CartViewModel cart = new ViewModelProvider(this).get(CartViewModel.class);
        cart.getCart().observe(this, state -> {
            int count = state.getData() == null ? 0 : state.getData().itemCount;
            BadgeDrawable badge = binding.bottomNav.getOrCreateBadge(R.id.nav_cart);
            badge.setVisible(count > 0);
            if (count > 0) {
                badge.setNumber(count);
            }
        });
    }

    /**
     * Hides the tabs on detail screens and while the keyboard is open. The tabs leave room for
     * the system buttons by themselves, so the content does it only when they are hidden.
     */
    private void updateLayout() {
        boolean showTabs = onTabScreen && !keyboardOpen;
        binding.bottomNav.setVisibility(showTabs ? View.VISIBLE : View.GONE);
        binding.navHost.setPadding(space.left, space.top, space.right,
                showTabs ? 0 : space.bottom);
    }
}
