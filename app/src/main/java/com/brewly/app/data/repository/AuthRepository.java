package com.brewly.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

/** Accounts: register, sign in, reset the password, sign out. */
public class AuthRepository {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final UserRepository users;

    public AuthRepository(@NonNull UserRepository users) {
        this.users = users;
    }

    public boolean isSignedIn() {
        return auth.getCurrentUser() != null;
    }

    @Nullable
    public String getUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    /** The name to greet the user with. Empty when nobody is signed in. */
    @NonNull
    public String getUserName() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? "" : nameOf(user);
    }

    public void register(@NonNull String name, @NonNull String email, @NonNull String password,
                         @NonNull ResultCallback<Void> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> saveName(result.getUser(), name, callback))
                .addOnFailureListener(error ->
                        callback.onError(FirebaseErrors.forRegistration(error)));
    }

    private void saveName(FirebaseUser user, String name, ResultCallback<Void> callback) {
        // The account exists even if saving the name fails, so continue either way
        user.updateProfile(newName(name))
                .addOnCompleteListener(task -> openAccount(user, name, callback));
    }

    /**
     * Saves the new name in the account and in the profile. The account comes first because,
     * unlike Firestore, it reports a missing connection instead of waiting for it.
     */
    public void updateProfile(@NonNull String name, @NonNull String phone,
                              @NonNull ResultCallback<Void> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            return;
        }
        user.updateProfile(newName(name))
                .addOnSuccessListener(nothing ->
                        users.updateProfile(user.getUid(), name, phone, callback))
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    private static UserProfileChangeRequest newName(String name) {
        return new UserProfileChangeRequest.Builder().setDisplayName(name).build();
    }

    public void signIn(@NonNull String email, @NonNull String password,
                       @NonNull ResultCallback<Void> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    openAccount(user, nameOf(user), callback);
                })
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.forSignIn(error)));
    }

    /** Creates a missing profile for the signed-in user, for example after a lost connection. */
    public void repairProfile(@NonNull ResultCallback<Void> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            users.ensureProfile(user.getUid(), emailOf(user), nameOf(user), callback);
        }
    }

    /** The user is signed in at this point. A failed profile is repaired by the Profile screen. */
    private void openAccount(FirebaseUser user, String name, ResultCallback<Void> callback) {
        users.ensureProfile(user.getUid(), emailOf(user), name, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                callback.onSuccess(null);
            }

            @Override
            public void onError(int message) {
                callback.onSuccess(null);
            }
        });
    }

    public void sendPasswordReset(@NonNull String email, @NonNull ResultCallback<Void> callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(nothing -> callback.onSuccess(null))
                .addOnFailureListener(error -> {
                    if (error instanceof FirebaseAuthInvalidUserException) {
                        // Same answer as a real account: do not reveal that the email is unknown
                        callback.onSuccess(null);
                    } else {
                        callback.onError(FirebaseErrors.general(error));
                    }
                });
    }

    public void signOut() {
        auth.signOut();
    }

    private static String emailOf(FirebaseUser user) {
        return user.getEmail() == null ? "" : user.getEmail();
    }

    /** Falls back to the first part of the email when the account has no name. */
    private static String nameOf(FirebaseUser user) {
        String name = user.getDisplayName();
        return name == null || name.isEmpty() ? emailOf(user).split("@")[0] : name;
    }
}
