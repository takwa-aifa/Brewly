package com.brewly.app.ui.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.AppContainer;
import com.brewly.app.BrewlyApp;
import com.brewly.app.data.model.User;
import com.brewly.app.data.repository.AuthRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.data.repository.Subscription;
import com.brewly.app.ui.common.UiState;

public class ProfileViewModel extends AndroidViewModel {

    private final AuthRepository auth;
    private final MutableLiveData<UiState<User>> profile = new MutableLiveData<>(UiState.loading());
    @Nullable
    private Subscription subscription;

    public ProfileViewModel(@NonNull Application application) {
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

    public void signOut() {
        stopListening();
        auth.signOut();
    }

    private ResultCallback<User> showProfile() {
        return new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user == null) {
                    // The listener above sends the profile as soon as it has been created
                    auth.repairProfile(showRepairError());
                } else {
                    profile.setValue(UiState.success(user));
                }
            }

            @Override
            public void onError(int message) {
                profile.setValue(UiState.error(message));
            }
        };
    }

    private ResultCallback<Void> showRepairError() {
        return new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Nothing to do: the listener receives the new profile
            }

            @Override
            public void onError(int message) {
                profile.setValue(UiState.error(message));
            }
        };
    }

    @Override
    protected void onCleared() {
        stopListening();
    }

    private void stopListening() {
        if (subscription != null) {
            subscription.stop();
            subscription = null;
        }
    }
}
