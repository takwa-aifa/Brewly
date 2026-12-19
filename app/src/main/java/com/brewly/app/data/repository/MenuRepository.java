package com.brewly.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.brewly.app.R;
import com.brewly.app.data.model.Category;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Product;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reads the menu. Firestore keeps a copy on the phone, so it also works offline. */
public class MenuRepository {

    private static final String CATEGORIES = "categories";
    private static final String PRODUCTS = "products";

    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    /** Sends the menu now and again after every change. */
    public Subscription listenToMenu(@NonNull ResultCallback<CoffeeMenu> callback) {
        return new MenuListener(callback);
    }

    /** Writes the starter menu in one step: either everything is saved or nothing is. */
    public void addStarterMenu(@NonNull ResultCallback<Void> callback) {
        WriteBatch batch = database.batch();
        for (Map.Entry<String, Map<String, Object>> entry : StarterMenu.categories().entrySet()) {
            batch.set(database.collection(CATEGORIES).document(entry.getKey()), entry.getValue());
        }
        for (Map.Entry<String, Map<String, Object>> entry : StarterMenu.products().entrySet()) {
            batch.set(database.collection(PRODUCTS).document(entry.getKey()), entry.getValue());
        }
        batch.commit()
                .addOnSuccessListener(nothing -> callback.onSuccess(null))
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    /** Waits for both collections, then combines them into one CoffeeMenu. */
    private class MenuListener implements Subscription {

        private final ResultCallback<CoffeeMenu> callback;
        private final ListenerRegistration categoryRegistration;
        private final ListenerRegistration productRegistration;
        @Nullable
        private QuerySnapshot categories;
        @Nullable
        private QuerySnapshot products;

        MenuListener(ResultCallback<CoffeeMenu> callback) {
            this.callback = callback;
            categoryRegistration = database.collection(CATEGORIES).orderBy("sortOrder")
                    .addSnapshotListener((snapshot, error) -> {
                        categories = snapshot;
                        send(error);
                    });
            productRegistration = database.collection(PRODUCTS).orderBy("sortOrder")
                    .addSnapshotListener((snapshot, error) -> {
                        products = snapshot;
                        send(error);
                    });
        }

        private void send(@Nullable FirebaseFirestoreException error) {
            if (error != null) {
                callback.onError(FirebaseErrors.general(error));
            } else if (categories != null && products != null) {
                if (products.isEmpty() && products.getMetadata().isFromCache()) {
                    // Offline, and this phone has no saved copy yet
                    callback.onError(R.string.error_no_connection);
                } else {
                    callback.onSuccess(new CoffeeMenu(readCategories(), readProducts()));
                }
            }
        }

        private List<Category> readCategories() {
            List<Category> result = new ArrayList<>();
            for (DocumentSnapshot document : categories.getDocuments()) {
                Category category = document.toObject(Category.class);
                if (category != null && category.isActive()) {
                    category.setId(document.getId());
                    result.add(category);
                }
            }
            return result;
        }

        private List<Product> readProducts() {
            List<Product> result = new ArrayList<>();
            for (DocumentSnapshot document : products.getDocuments()) {
                Product product = document.toObject(Product.class);
                if (product != null) {
                    product.setId(document.getId());
                    result.add(product);
                }
            }
            return result;
        }

        @Override
        public void stop() {
            categoryRegistration.remove();
            productRegistration.remove();
        }
    }
}
