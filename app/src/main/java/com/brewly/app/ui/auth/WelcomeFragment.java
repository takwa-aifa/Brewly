package com.brewly.app.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.brewly.app.R;
import com.brewly.app.databinding.FragmentWelcomeBinding;
import com.brewly.app.ui.common.Screens;

public class WelcomeFragment extends Fragment {

    public WelcomeFragment() {
        super(R.layout.fragment_welcome);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentWelcomeBinding binding = FragmentWelcomeBinding.bind(view);
        binding.loginButton.setOnClickListener(button ->
                Screens.open(this, R.id.action_open_login));
        binding.registerButton.setOnClickListener(button ->
                Screens.open(this, R.id.action_open_register));
    }
}
