package com.brewly.app.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.brewly.app.R;
import com.brewly.app.databinding.FragmentLoginBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.UiState;

public class LoginFragment extends Fragment {

    private AuthViewModel viewModel;

    public LoginFragment() {
        super(R.layout.fragment_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentLoginBinding binding = FragmentLoginBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.toolbar.setNavigationOnClickListener(button ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.loginButton.setOnClickListener(button -> submit(binding));
        binding.passwordField.setOnEditorActionListener((field, action, event) -> {
            submit(binding);
            return true;
        });
        binding.forgotButton.setOnClickListener(button ->
                NavHostFragment.findNavController(this).navigate(R.id.action_open_reset));
        binding.registerButton.setOnClickListener(button ->
                NavHostFragment.findNavController(this).navigate(R.id.action_open_register));

        viewModel.getErrors().observe(getViewLifecycleOwner(), errors -> showErrors(binding, errors));
        viewModel.getState().observe(getViewLifecycleOwner(), state -> showState(binding, state));
    }

    private void submit(FragmentLoginBinding binding) {
        viewModel.signIn(Forms.textOf(binding.emailField), Forms.textOf(binding.passwordField));
    }

    private void showErrors(FragmentLoginBinding binding, FormErrors errors) {
        Forms.showFieldError(binding.emailLayout, errors.email);
        Forms.showFieldError(binding.passwordLayout, errors.password);
    }

    private void showState(FragmentLoginBinding binding, UiState<Void> state) {
        if (state.isSuccess()) {
            ((AuthActivity) requireActivity()).openMainScreen();
            return;
        }
        binding.loginButton.setEnabled(!state.isLoading());
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.INVISIBLE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
    }
}

