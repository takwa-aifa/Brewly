package com.brewly.app.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.BrewlyApp;
import com.brewly.app.R;
import com.brewly.app.data.repository.AuthRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.util.Validators;

/** Checks the form, then asks AuthRepository to do the work. Each screen has its own copy. */
public class AuthViewModel extends AndroidViewModel {

    private final AuthRepository auth;
    private final MutableLiveData<FormErrors> errors = new MutableLiveData<>();
    private final MutableLiveData<UiState<Void>> state = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        auth = BrewlyApp.container(application).getAuthRepository();
    }

    public LiveData<FormErrors> getErrors() {
        return errors;
    }

    public LiveData<UiState<Void>> getState() {
        return state;
    }

    public void signIn(@NonNull String email, @NonNull String password) {
        String cleanEmail = email.trim();
        FormErrors found = new FormErrors();
        found.email = emailError(cleanEmail);
        found.password = password.isEmpty() ? R.string.error_password_required : 0;
        if (isCorrect(found)) {
            auth.signIn(cleanEmail, password, showResult());
        }
    }

    public void register(@NonNull String name, @NonNull String email,
                         @NonNull String password, @NonNull String confirmation) {
        String cleanName = name.trim();
        String cleanEmail = email.trim();
        FormErrors found = new FormErrors();
        found.name = Validators.isValidName(cleanName) ? 0 : R.string.error_name;
        found.email = emailError(cleanEmail);
        found.password = Validators.isValidPassword(password) ? 0 : R.string.error_password_short;
        found.confirmation = password.equals(confirmation) ? 0 : R.string.error_password_mismatch;
        if (isCorrect(found)) {
            auth.register(cleanName, cleanEmail, password, showResult());
        }
    }

    public void sendPasswordReset(@NonNull String email) {
        String cleanEmail = email.trim();
        FormErrors found = new FormErrors();
        found.email = emailError(cleanEmail);
        if (isCorrect(found)) {
            auth.sendPasswordReset(cleanEmail, showResult());
        }
    }

    @StringRes
    private static int emailError(String email) {
        return Validators.isValidEmail(email) ? 0 : R.string.error_email_invalid;
    }

    /** Shows the field errors. Returns true and starts loading when there are none. */
    private boolean isCorrect(FormErrors found) {
        if (state.getValue() != null && state.getValue().isLoading()) {
            return false; // A request is already running: ignore a double tap
        }
        errors.setValue(found);
        if (found.isEmpty()) {
            state.setValue(UiState.loading());
            return true;
        }
        return false;
    }

    private ResultCallback<Void> showResult() {
        return new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                state.setValue(UiState.success(null));
            }

            @Override
            public void onError(int message) {
                state.setValue(UiState.error(message));
            }
        };
    }
}
