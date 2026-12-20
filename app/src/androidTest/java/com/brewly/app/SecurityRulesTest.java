package com.brewly.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Source;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Tries to break the published Firestore rules from a real customer account.
 * Needs an internet connection. Creates one temporary account and deletes it at the end.
 * Its profile and its cancelled orders stay, because the rules let nobody delete them.
 */
@RunWith(AndroidJUnit4.class)
public class SecurityRulesTest {

    private static FirebaseAuth auth;
    private static FirebaseFirestore database;
    private static DocumentReference profile;
    private DocumentReference order;

    @BeforeClass
    public static void createCustomer() throws Exception {
        auth = FirebaseAuth.getInstance();
        database = FirebaseFirestore.getInstance();
        String email = "rules-test-" + UUID.randomUUID() + "@example.com";
        waitFor(auth.createUserWithEmailAndPassword(email, UUID.randomUUID().toString()));
        profile = database.collection("users").document(auth.getCurrentUser().getUid());

        // Registering directly as staff must fail, and as a customer must work
        assertRefused(profile.set(newProfile("staff")));
        waitFor(profile.set(newProfile("customer")));
    }

    @AfterClass
    public static void deleteCustomer() throws Exception {
        if (auth != null && auth.getCurrentUser() != null) {
            waitFor(auth.getCurrentUser().delete());
            auth.signOut();
        }
    }

    /** Test orders must not stay in the staff queue. */
    @After
    public void cancelTestOrder() throws Exception {
        if (order != null) {
            DocumentSnapshot saved = waitFor(order.get(Source.SERVER));
            if ("PENDING".equals(saved.getString("status"))) {
                waitFor(changeStatus("CANCELLED"));
            }
        }
    }

    @Test
    public void customerCannotBecomeStaff() throws Exception {
        assertRefused(profile.update("role", "staff"));
        DocumentSnapshot saved = waitFor(profile.get(Source.SERVER));
        assertEquals("customer", saved.getString("role"));
    }

    @Test
    public void customerCanChangeTheirName() throws Exception {
        waitFor(profile.update("displayName", "New name"));
        DocumentSnapshot saved = waitFor(profile.get(Source.SERVER));
        assertEquals("New name", saved.getString("displayName"));
    }

    @Test
    public void customerCannotReadAnotherProfile() throws Exception {
        assertRefused(database.collection("users").document("someone-else").get(Source.SERVER));
    }

    @Test
    public void customerCannotSeeAnotherCartOrFavorites() throws Exception {
        DocumentReference other = database.collection("users").document("someone-else");
        assertRefused(other.collection("cart").get(Source.SERVER));
        assertRefused(other.collection("favorites").get(Source.SERVER));
    }

    @Test
    public void customerCannotListAllProfiles() throws Exception {
        assertRefused(database.collection("users").get(Source.SERVER));
    }

    @Test
    public void customerCannotListAllOrders() throws Exception {
        assertRefused(database.collection("orders").get(Source.SERVER));
    }

    @Test
    public void customerCannotReadTheStaffQueue() throws Exception {
        assertRefused(database.collection("orders")
                .whereEqualTo("status", "PENDING").get(Source.SERVER));
    }

    @Test
    public void customerCanCancelTheirOrderOnce() throws Exception {
        placeOrder();
        waitFor(changeStatus("CANCELLED"));
        assertRefused(changeStatus("PENDING"));
    }

    @Test
    public void customerCannotDoTheWorkOfStaff() throws Exception {
        placeOrder();
        assertRefused(changeStatus("PREPARING"));
        assertRefused(changeStatus("READY"));
        assertRefused(changeStatus("COMPLETED"));
    }

    @Test
    public void customerCannotChangeOrDeleteAnOrder() throws Exception {
        placeOrder();
        assertRefused(order.update("totalMillimes", 1,
                "updatedAt", FieldValue.serverTimestamp()));
        assertRefused(order.delete());
    }

    @Test
    public void customerCannotOrderForSomebodyElse() throws Exception {
        Map<String, Object> data = newOrder();
        data.put("userId", "someone-else");
        assertRefused(database.collection("orders").document().set(data));
    }

    @Test
    public void newOrderMustBePendingAndHaveAPrice() throws Exception {
        Map<String, Object> data = newOrder();
        data.put("status", "READY");
        assertRefused(database.collection("orders").document().set(data));
        data = newOrder();
        data.put("totalMillimes", 0);
        assertRefused(database.collection("orders").document().set(data));
    }

    @Test
    public void customerCannotChangeTheMenu() throws Exception {
        Map<String, Object> product = new HashMap<>();
        product.put("name", "Free coffee");
        assertRefused(database.collection("products").document("rules-test").set(product));
    }

    private static Map<String, Object> newProfile(String role) {
        Map<String, Object> data = new HashMap<>();
        data.put("displayName", "Rules test");
        data.put("email", auth.getCurrentUser().getEmail());
        data.put("role", role);
        data.put("createdAt", FieldValue.serverTimestamp());
        return data;
    }

    private void placeOrder() throws Exception {
        DocumentReference document = database.collection("orders").document();
        waitFor(document.set(newOrder()));
        order = document;
    }

    private Task<Void> changeStatus(String status) {
        return order.update("status", status, "updatedAt", FieldValue.serverTimestamp());
    }

    private static Map<String, Object> newOrder() {
        Map<String, Object> item = new HashMap<>();
        item.put("name", "Rules test");
        item.put("quantity", 1);
        Map<String, Object> data = new HashMap<>();
        data.put("userId", auth.getCurrentUser().getUid());
        data.put("customerName", "Rules test");
        data.put("orderNumber", "TEST");
        data.put("items", Collections.singletonList(item));
        data.put("totalMillimes", 1000);
        data.put("paymentMethod", "PAY_AT_COUNTER");
        data.put("status", "PENDING");
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());
        return data;
    }

    private static <T> T waitFor(Task<T> task) throws Exception {
        return Tasks.await(task, 30, TimeUnit.SECONDS);
    }

    private static void assertRefused(Task<?> task) throws Exception {
        try {
            waitFor(task);
        } catch (ExecutionException error) {
            Throwable cause = error.getCause();
            assertTrue("Unexpected error: " + cause, cause instanceof FirebaseFirestoreException);
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED,
                    ((FirebaseFirestoreException) cause).getCode());
            return;
        }
        fail("The rules accepted a request that they must refuse");
    }
}
