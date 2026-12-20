package com.brewly.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.brewly.app.R;
import com.brewly.app.data.model.User;
import com.brewly.app.databinding.FragmentProfileBinding;
import com.brewly.app.ui.auth.AuthActivity;
import com.brewly.app.ui.common.Forms;
import com.brewly.app.ui.common.Screens;
import com.brewly.app.ui.common.UiState;

public class ProfileFragment extends Fragment {

    private ProfileViewModel viewModel;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentProfileBinding binding = FragmentProfileBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        binding.staffOrdersButton.setOnClickListener(button ->
                Screens.open(this, R.id.action_open_staff_orders));
        binding.editButton.setOnClickListener(button ->
                Screens.open(this, R.id.action_edit_profile));
        binding.signOutButton.setOnClickListener(button -> signOut());
        viewModel.getProfile().observe(getViewLifecycleOwner(), state -> showState(binding, state));
    }

    private void showState(FragmentProfileBinding binding, UiState<User> state) {
        User user = state.getData();
        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        binding.profileCard.setVisibility(user != null ? View.VISIBLE : View.GONE);
        binding.editButton.setVisibility(user != null ? View.VISIBLE : View.GONE);
        Forms.showMessage(binding.errorMessage, state.isError() ? state.getErrorMessage() : 0);
        if (user != null) {
            binding.nameText.setText(user.getDisplayName());
            binding.emailText.setText(user.getEmail());
            boolean hasPhone = user.getPhone() != null && !user.getPhone().isEmpty();
            binding.phoneText.setText(hasPhone ? user.getPhone() : "");
            binding.phoneText.setVisibility(hasPhone ? View.VISIBLE : View.GONE);
            binding.roleText.setText(user.hasStaffRole()
                    ? R.string.staff_account : R.string.customer_account);
            binding.staffOrdersButton.setVisibility(
                    user.hasStaffRole() ? View.VISIBLE : View.GONE);
        }
    }

    /** Opens the welcome screen and removes every other screen, so Back cannot return here. */
    private void signOut() {
        viewModel.signOut();
        Intent intent = new Intent(requireContext(), AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
