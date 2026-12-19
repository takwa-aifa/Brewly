package com.brewly.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.brewly.app.R;
import com.brewly.app.data.model.CartItem;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.model.OrderStatus;
import com.brewly.app.data.model.Product;
import com.brewly.app.util.PriceCalculator;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Creates, follows and cancels orders. */
public class OrderRepository {

    private static final String PAY_AT_COUNTER = "PAY_AT_COUNTER";
    private static final int MAX_NAME_LENGTH = 60;
    private static final int HISTORY_LENGTH = 50;

    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    /**
     * Checks the current prices, creates the order and empties the cart in one transaction:
     * either everything happens or nothing does. It needs a connection, so an order can never
     * be sent later without the customer knowing.
     *
     * @param expectedTotal the total that the customer has seen on the screen
     * @param callback      receives the id of the new order
     */
    public void placeOrder(@NonNull String uid, @NonNull String customerName,
                           @NonNull List<CartItem> items, @NonNull String note,
                           long expectedTotal, @NonNull ResultCallback<String> callback) {
        DocumentReference order = database.collection("orders").document();
        database.runTransaction(transaction -> {
            List<Map<String, Object>> orderItems = new ArrayList<>();
            long total = 0;
            for (CartItem item : items) { // A transaction must do all its reads first
                Product product = readProduct(transaction, item.getProductId());
                if (product == null || !product.isAvailable()) {
                    return Outcome.refused(R.string.error_item_sold_out);
                }
                long unitPrice = PriceCalculator.unitPrice(
                        product, item.getSizeId(), item.getExtraIds());
                long lineTotal = PriceCalculator.lineTotal(unitPrice, item.getQuantity());
                orderItems.add(orderItem(item, product, unitPrice, lineTotal));
                total += lineTotal;
            }
            if (total != expectedTotal) {
                return Outcome.refused(R.string.error_prices_changed);
            }

            transaction.set(order, newOrder(uid, customerName,
                    Order.createNumber(order.getId()), orderItems, total, note));
            for (CartItem item : items) {
                transaction.delete(CartRepository.cartOf(database, uid).document(item.getId()));
            }
            return Outcome.accepted(order.getId());
        }).addOnSuccessListener(outcome -> sendOutcome(outcome, callback))
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    /**
     * Sends the latest orders of one customer, newest first, and again after every change.
     * Firestore needs an index for this query: userId ascending, then createdAt descending.
     */
    public Subscription listenToOrders(@NonNull String uid,
                                       @NonNull ResultCallback<List<Order>> callback) {
        ListenerRegistration registration = database.collection("orders")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(HISTORY_LENGTH)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) {
                        callback.onError(FirebaseErrors.general(error));
                        return;
                    }
                    List<Order> orders = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        orders.add(readOrder(document));
                    }
                    callback.onSuccess(orders);
                });
        return registration::remove;
    }

    /** Sends one order now and again each time its status changes. */
    public Subscription listenToOrder(@NonNull String orderId,
                                      @NonNull ResultCallback<Order> callback) {
        ListenerRegistration registration = database.collection("orders").document(orderId)
                .addSnapshotListener((document, error) -> {
                    if (error != null || document == null) {
                        callback.onError(FirebaseErrors.general(error));
                    } else if (document.exists()) {
                        callback.onSuccess(readOrder(document));
                    } else {
                        // Offline, and this phone has no saved copy. The listener keeps trying.
                        callback.onError(R.string.error_no_connection);
                    }
                });
        return registration::remove;
    }

    /**
     * Cancels an order that is still waiting. The transaction reads the real status first, so it
     * cannot cancel an order that the barista has just started.
     */
    public void cancelOrder(@NonNull String orderId, @NonNull ResultCallback<String> callback) {
        DocumentReference order = database.collection("orders").document(orderId);
        database.runTransaction(transaction -> {
            String status = transaction.get(order).getString("status");
            if (!OrderStatus.fromName(status).canBeCancelled()) {
                return Outcome.refused(R.string.error_order_started);
            }
            transaction.update(order, "status", OrderStatus.CANCELLED.name(),
                    "updatedAt", FieldValue.serverTimestamp());
            return Outcome.accepted(orderId);
        }).addOnSuccessListener(outcome -> sendOutcome(outcome, callback))
                .addOnFailureListener(error -> callback.onError(FirebaseErrors.general(error)));
    }

    private static Order readOrder(DocumentSnapshot document) {
        Order order = document.toObject(Order.class);
        if (order == null) {
            throw new IllegalStateException("The order document is empty");
        }
        order.setId(document.getId());
        return order;
    }

    private static void sendOutcome(Outcome outcome, ResultCallback<String> callback) {
        if (outcome.orderId != null) {
            callback.onSuccess(outcome.orderId);
        } else {
            callback.onError(outcome.errorMessage);
        }
    }

    private Product readProduct(Transaction transaction, String productId)
            throws FirebaseFirestoreException {
        return transaction.get(database.collection("products").document(productId))
                .toObject(Product.class);
    }

    /** A copy of the product as it is today, so later menu changes do not alter old receipts. */
    private static Map<String, Object> orderItem(CartItem item, Product product,
                                                 long unitPrice, long lineTotal) {
        Map<String, Object> data = new HashMap<>();
        data.put("productId", item.getProductId());
        data.put("name", product.getName());
        data.put("sizeId", item.getSizeId());
        data.put("sizeName", item.getSizeName());
        data.put("extraIds", item.getExtraIds());
        data.put("extraNames", item.getExtraNames());
        data.put("quantity", item.getQuantity());
        data.put("unitPriceMillimes", unitPrice);
        data.put("lineTotalMillimes", lineTotal);
        return data;
    }

    /** The security rules accept exactly these fields. */
    private static Map<String, Object> newOrder(String uid, String customerName, String number,
                                                List<Map<String, Object>> items, long total,
                                                String note) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", uid);
        data.put("customerName", customerName.length() <= MAX_NAME_LENGTH
                ? customerName : customerName.substring(0, MAX_NAME_LENGTH));
        data.put("orderNumber", number);
        data.put("items", items);
        data.put("totalMillimes", total);
        if (!note.isEmpty()) {
            data.put("note", note);
        }
        data.put("paymentMethod", PAY_AT_COUNTER);
        data.put("status", OrderStatus.PENDING.name());
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());
        return data;
    }

    /** The result of a transaction: the order id, or the reason why nothing was saved. */
    private static final class Outcome {

        final String orderId;
        @StringRes
        final int errorMessage;

        private Outcome(String orderId, @StringRes int errorMessage) {
            this.orderId = orderId;
            this.errorMessage = errorMessage;
        }

        static Outcome accepted(String orderId) {
            return new Outcome(orderId, 0);
        }

        static Outcome refused(@StringRes int errorMessage) {
            return new Outcome(null, errorMessage);
        }
    }
}
