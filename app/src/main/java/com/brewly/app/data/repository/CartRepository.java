package com.brewly.app.data.repository;

import androidx.annotation.NonNull;

import com.brewly.app.data.model.CartItem;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The cart of each user, stored in users/{uid}/cart. Changes also work offline. */
public class CartRepository {

    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    static CollectionReference cartOf(FirebaseFirestore database, String uid) {
        return database.collection("users").document(uid).collection("cart");
    }

    /** Sends the cart now and again after every change, oldest item first. */
    public Subscription listenToCart(@NonNull String uid,
                                     @NonNull ResultCallback<List<CartItem>> callback) {
        ListenerRegistration registration = cartOf(database, uid).orderBy("addedAt")
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) {
                        callback.onError(FirebaseErrors.general(error));
                        return;
                    }
                    List<CartItem> items = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        CartItem item = document.toObject(CartItem.class);
                        if (item != null) {
                            item.setId(document.getId());
                            items.add(item);
                        }
                    }
                    callback.onSuccess(items);
                });
        return registration::remove;
    }

    public void addItem(@NonNull String uid, @NonNull CartItem item,
                        @NonNull ResultCallback<Void> callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("productId", item.getProductId());
        data.put("name", item.getName());
        data.put("imageKey", item.getImageKey());
        data.put("categoryId", item.getCategoryId());
        data.put("sizeId", item.getSizeId());
        data.put("sizeName", item.getSizeName());
        data.put("extraIds", item.getExtraIds());
        data.put("extraNames", item.getExtraNames());
        data.put("unitPriceMillimes", item.getUnitPriceMillimes());
        data.put("quantity", item.getQuantity());
        data.put("addedAt", FieldValue.serverTimestamp());
        cartOf(database, uid).document(item.getId()).set(data)
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    public void setQuantity(@NonNull String uid, @NonNull String itemId, int quantity,
                            @NonNull ResultCallback<Void> callback) {
        cartOf(database, uid).document(itemId).update("quantity", quantity)
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    public void removeItem(@NonNull String uid, @NonNull String itemId,
                           @NonNull ResultCallback<Void> callback) {
        cartOf(database, uid).document(itemId).delete()
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }
}
