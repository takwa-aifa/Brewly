package com.brewly.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.brewly.app.BrewlyApp;
import com.brewly.app.MainActivity;
import com.brewly.app.databinding.ActivityAuthBinding;

/** First screen of the app. Skips straight to MainActivity when the user is signed in. */
public class AuthActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        if (BrewlyApp.container(this).getAuthRepository().isSignedIn()) {
            openMainScreen();
            return;
        }

        EdgeToEdge.enable(this);
        ActivityAuthBinding binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Keep the forms clear of the status bar, the system buttons and the keyboard
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets space = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            view.setPadding(space.left, space.top, space.right, space.bottom);
            return insets;
        });
    }

    /** Closes this activity, so Back never returns to the login form. */
    void openMainScreen() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
