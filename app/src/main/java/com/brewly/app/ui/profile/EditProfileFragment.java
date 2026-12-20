package com.brewly.app.ui.profile;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.brewly.app.R;
import com.brewly.app.data.model.User;
import com.brewly.app.databinding.FragmentEditProfileBinding;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.UiState;

public class EditProfileFragment extends Fragment {

    private EditProfileViewModel viewModel;

    public EditProfileFragment() {
        super(R.layout.fragment_edit_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentEditProfileBinding binding = FragmentEditProfileBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(EditProfileViewModel.class);

        binding.toolbar.setNavigationOnClickListener(button -> close());
        binding.saveButton.setOnClickListener(button -> save(binding));
        binding.phoneField.setOnEditorActionListener((field, action, event) -> {
            save(binding);
            return true;
        });

        viewModel.getProfile().observe(getViewLifecycleOwner(),
                state -> showProfile(binding, state));
        viewModel.getSaving().observe(getViewLifecycleOwner(), state -> showSaving(binding, state));
        viewModel.getNameError().observe(getViewLifecycleOwner(),
                message -> Forms.showFieldError(binding.nameLayout, message));
        viewModel.getPhoneError().observe(getViewLifecycleOwner(),
                message -> Forms.showFieldError(binding.phoneLayout, message));
    }

    private void save(FragmentEditProfileBinding binding) {
        if (binding.saveButton.isEnabled()) {
            viewModel.save(Forms.textOf(binding.nameField), Forms.textOf(binding.phoneField));
        }
    }

    /** Fills the form once. After a rotation, the fields keep what the user has typed. */
    private void showProfile(FragmentEditProfileBinding binding, UiState<User> state) {
        User user = state.getData();
        if (user != null && !binding.saveButton.isEnabled() && !isSaving()) {
            binding.saveButton.setEnabled(true);
            if (Forms.textOf(binding.nameField).isEmpty()) {
                binding.nameField.setText(user.getDisplayName());
                binding.phoneField.setText(user.getPhone() == null ? "" : user.getPhone());
            }
        }
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
    }

    private void showSaving(FragmentEditProfileBinding binding, UiState<Void> state) {
        if (state.isSuccess()) {
            close();
            return;
        }
        binding.saveButton.setEnabled(!state.isLoading());
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.INVISIBLE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
    }

    private boolean isSaving() {
        UiState<Void> state = viewModel.getSaving().getValue();
        return state != null && state.isLoading();
    }

    private void close() {
        NavHostFragment.findNavController(this).popBackStack();
    }
}
