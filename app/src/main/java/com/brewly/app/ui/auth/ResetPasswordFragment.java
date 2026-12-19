package com.brewly.app.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.brewly.app.R;
import com.brewly.app.databinding.FragmentResetPasswordBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.UiState;

public class ResetPasswordFragment extends Fragment {

    private AuthViewModel viewModel;

    public ResetPasswordFragment() {
        super(R.layout.fragment_reset_password);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentResetPasswordBinding binding = FragmentResetPasswordBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.toolbar.setNavigationOnClickListener(button ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.sendButton.setOnClickListener(button -> submit(binding));
        binding.emailField.setOnEditorActionListener((field, action, event) -> {
            submit(binding);
            return true;
        });

        viewModel.getErrors().observe(getViewLifecycleOwner(), errors -> showErrors(binding, errors));
        viewModel.getState().observe(getViewLifecycleOwner(), state -> showState(binding, state));
    }

    private void submit(FragmentResetPasswordBinding binding) {
        viewModel.sendPasswordReset(Forms.textOf(binding.emailField));
    }

    private void showErrors(FragmentResetPasswordBinding binding, FormErrors errors) {
        Forms.showFieldError(binding.emailLayout, errors.email);
    }

    private void showState(FragmentResetPasswordBinding binding, UiState<Void> state) {
        Forms.showMessage(binding.sentMessage, state.isSuccess() ? R.string.reset_sent : 0);
        binding.sendButton.setEnabled(!state.isLoading());
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.INVISIBLE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
    }
}

