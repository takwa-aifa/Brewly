package com.brewly.app.data.repository;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** The favourites of each user: one document per product in users/{uid}/favorites. */
public class FavoritesRepository {

    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    /** Sends the ids of the favourite products now and again after every change. */
    public Subscription listenToFavorites(@NonNull String uid,
                                          @NonNull ResultCallback<Set<String>> callback) {
        ListenerRegistration registration = favoritesOf(uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) {
                        callback.onError(FirebaseErrors.general(error));
                        return;
                    }
                    Set<String> productIds = new HashSet<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        productIds.add(document.getId());
                    }
                    callback.onSuccess(productIds);
                });
        return registration::remove;
    }

    /** Works offline too: the listener shows the change at once, and Firestore sends it later. */
    public void setFavorite(@NonNull String uid, @NonNull String productId, boolean favorite) {
        if (favorite) {
            favoritesOf(uid).document(productId).set(
                    Collections.singletonMap("addedAt", FieldValue.serverTimestamp()));
        } else {
            favoritesOf(uid).document(productId).delete();
        }
    }

    private CollectionReference favoritesOf(String uid) {
        return database.collection("users").document(uid).collection("favorites");
    }
}
