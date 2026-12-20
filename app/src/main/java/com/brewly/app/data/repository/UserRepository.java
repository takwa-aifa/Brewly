package com.brewly.app.data.repository;

import androidx.annotation.NonNull;

import com.brewly.app.R;
import com.brewly.app.data.model.User;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashMap;
import java.util.Map;

/** Reads and writes the profiles stored in users/{uid}. */
public class UserRepository {

    private static final String USERS = "users";

    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    /** Creates the profile if this account does not have one yet. */
    public void ensureProfile(@NonNull String uid, @NonNull String email, @NonNull String name,
                              @NonNull ResultCallback<Void> callback) {
        DocumentReference document = database.collection(USERS).document(uid);
        document.get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        callback.onSuccess(null);
                    } else {
                        createProfile(document, email, name, callback);
                    }
                })
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    private void createProfile(DocumentReference document, String email, String name,
                               ResultCallback<Void> callback) {
        // The security rules accept only these fields, and only the customer role
        Map<String, Object> profile = new HashMap<>();
        profile.put("displayName", name);
        profile.put("email", email);
        profile.put("role", User.ROLE_CUSTOMER);
        profile.put("createdAt", FieldValue.serverTimestamp());

        document.set(profile)
                .addOnSuccessListener(nothing -> callback.onSuccess(null))
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    /** Changes the two fields that the security rules let a user edit. */
    public void updateProfile(@NonNull String uid, @NonNull String name, @NonNull String phone,
                              @NonNull ResultCallback<Void> callback) {
        Map<String, Object> changes = new HashMap<>();
        changes.put("displayName", name);
        changes.put("phone", phone.isEmpty() ? FieldValue.delete() : phone);
        database.collection(USERS).document(uid).update(changes)
                .addOnSuccessListener(nothing -> callback.onSuccess(null))
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    /** Sends the profile now and again after every change. Sends null if it does not exist. */
    public Subscription listenToProfile(@NonNull String uid, @NonNull ResultCallback<User> callback) {
        ListenerRegistration registration = database.collection(USERS).document(uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) {
                        callback.onError(FirebaseErrors.general(error));
                    } else if (snapshot.exists()) {
                        callback.onSuccess(snapshot.toObject(User.class));
                    } else if (snapshot.getMetadata().isFromCache()) {
                        // Offline, and this phone has no saved copy
                        callback.onError(R.string.error_no_connection);
                    } else {
                        callback.onSuccess(null);
                    }
                });
        return registration::remove;
    }
}
