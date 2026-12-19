package com.brewly.app.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.brewly.app.R;
import com.brewly.app.databinding.FragmentRegisterBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.Screens;
import com.brewly.app.ui.common.UiState;

public class RegisterFragment extends Fragment {

    private AuthViewModel viewModel;

    public RegisterFragment() {
        super(R.layout.fragment_register);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentRegisterBinding binding = FragmentRegisterBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.toolbar.setNavigationOnClickListener(button ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.registerButton.setOnClickListener(button -> submit(binding));
        binding.confirmationField.setOnEditorActionListener((field, action, event) -> {
            submit(binding);
            return true;
        });
        binding.loginButton.setOnClickListener(button ->
                Screens.open(this, R.id.action_open_login));

        viewModel.getErrors().observe(getViewLifecycleOwner(), errors -> showErrors(binding, errors));
        viewModel.getState().observe(getViewLifecycleOwner(), state -> showState(binding, state));
    }

    private void submit(FragmentRegisterBinding binding) {
        viewModel.register(
                Forms.textOf(binding.nameField),
                Forms.textOf(binding.emailField),
                Forms.textOf(binding.passwordField),
                Forms.textOf(binding.confirmationField));
    }

    private void showErrors(FragmentRegisterBinding binding, FormErrors errors) {
        Forms.showFieldError(binding.nameLayout, errors.name);
        Forms.showFieldError(binding.emailLayout, errors.email);
        Forms.showFieldError(binding.passwordLayout, errors.password);
        Forms.showFieldError(binding.confirmationLayout, errors.confirmation);
    }

    private void showState(FragmentRegisterBinding binding, UiState<Void> state) {
        if (state.isSuccess()) {
            ((AuthActivity) requireActivity()).openMainScreen();
            return;
        }
        binding.registerButton.setEnabled(!state.isLoading());
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.INVISIBLE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
    }
}

