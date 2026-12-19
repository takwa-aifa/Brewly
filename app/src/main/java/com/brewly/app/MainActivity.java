package com.brewly.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.brewly.app.databinding.ActivityMainBinding;
import com.brewly.app.ui.auth.AuthActivity;

/** Holds the bottom navigation and the fragment of the selected tab. */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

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

        keepContentBelowStatusBar();
        setUpBottomNavigation();
    }

    /** The bottom navigation already leaves room for the system buttons by itself. */
    private void keepContentBelowStatusBar() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            binding.navHost.setPadding(bars.left, bars.top, bars.right, 0);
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
    }
}
