package com.brewly.app.ui.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.AppContainer;
import com.brewly.app.BrewlyApp;
import com.brewly.app.R;
import com.brewly.app.data.model.User;
import com.brewly.app.data.repository.AuthRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.data.repository.Subscription;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.util.Validators;

/** Checks and saves the name and the phone number. */
public class EditProfileViewModel extends AndroidViewModel {

    private final AuthRepository auth;
    private final MutableLiveData<UiState<User>> profile =
            new MutableLiveData<>(UiState.loading());
    private final MutableLiveData<UiState<Void>> saving = new MutableLiveData<>();
    private final MutableLiveData<Integer> nameError = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> phoneError = new MutableLiveData<>(0);
    @Nullable
    private Subscription subscription;

    public EditProfileViewModel(@NonNull Application application) {
        super(application);
        AppContainer container = BrewlyApp.container(application);
        auth = container.getAuthRepository();
        String uid = auth.getUserId();
        if (uid != null) {
            subscription = container.getUserRepository().listenToProfile(uid, showProfile());
        }
    }

    public LiveData<UiState<User>> getProfile() {
        return profile;
    }

    /** The progress of "Save changes". It has no value before the first try. */
    public LiveData<UiState<Void>> getSaving() {
        return saving;
    }

    /** A message for the field, or 0. */
    public LiveData<Integer> getNameError() {
        return nameError;
    }

    public LiveData<Integer> getPhoneError() {
        return phoneError;
    }

    public void save(@NonNull String typedName, @NonNull String typedPhone) {
        String name = typedName.trim();
        String phone = typedPhone.trim();
        boolean validName = Validators.isValidName(name);
        boolean validPhone = Validators.isValidPhone(phone);
        nameError.setValue(validName ? 0 : R.string.error_name);
        phoneError.setValue(validPhone ? 0 : R.string.error_phone);
        boolean busy = saving.getValue() != null && saving.getValue().isLoading();
        if (!validName || !validPhone || busy) {
            return;
        }
        saving.setValue(UiState.loading());
        auth.updateProfile(name, phone, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                saving.setValue(UiState.success(null));
            }

            @Override
            public void onError(int message) {
                saving.setValue(UiState.error(message));
            }
        });
    }

    private ResultCallback<User> showProfile() {
        return new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                profile.setValue(user == null
                        ? UiState.error(R.string.error_general) : UiState.success(user));
            }

            @Override
            public void onError(int message) {
                profile.setValue(UiState.error(message));
            }
        };
    }

    @Override
    protected void onCleared() {
        if (subscription != null) {
            subscription.stop();
        }
    }
}
