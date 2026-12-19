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

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Tries to break the published Firestore rules from a real customer account.
 * Needs an internet connection. Creates one temporary account and deletes it at the end.
 * Its profile document stays in "users", because the rules let nobody delete a profile.
 */
@RunWith(AndroidJUnit4.class)
public class SecurityRulesTest {

    private static FirebaseAuth auth;
    private static FirebaseFirestore database;
    private static DocumentReference profile;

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
    public void customerCannotListAllProfiles() throws Exception {
        assertRefused(database.collection("users").get(Source.SERVER));
    }

    @Test
    public void customerCannotListAllOrders() throws Exception {
        assertRefused(database.collection("orders").get(Source.SERVER));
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
