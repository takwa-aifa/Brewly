package com.brewly.app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.annotation.IdRes;
import androidx.annotation.StringRes;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.brewly.app.ui.auth.AuthActivity;
import com.google.firebase.auth.FirebaseAuth;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Uses the account screens like a customer who makes mistakes. Works without internet. */
@RunWith(AndroidJUnit4.class)
public class AccountScreensTest {

    private ActivityScenario<AuthActivity> scenario;

    @Before
    public void openWelcome() {
        FirebaseAuth.getInstance().signOut();
        scenario = ActivityScenario.launch(AuthActivity.class);
    }

    @After
    public void close() {
        scenario.close();
    }

    @Test
    public void emptyLoginShowsBothErrors() {
        tap(R.id.login_button);
        seeText(R.string.login_title);
        tap(R.id.login_button);
        seeText(R.string.error_email_invalid);
        seeText(R.string.error_password_required);
    }

    @Test
    public void differentPasswordsAreRefused() {
        tap(R.id.register_button);
        type(R.id.name_field, "Takwa");
        type(R.id.email_field, "takwa@example.com");
        type(R.id.password_field, "coffee-123");
        type(R.id.confirmation_field, "coffee-124");
        tap(R.id.register_button);
        seeText(R.string.error_password_mismatch);
    }

    /** Android destroys and rebuilds the screen, as it does when the phone rotates. */
    @Test
    public void rotationKeepsWhatTheUserTyped() {
        tap(R.id.register_button);
        type(R.id.name_field, "Takwa");
        type(R.id.email_field, "takwa@example.com");
        scenario.recreate();
        onView(withId(R.id.name_field)).check(matches(withText("Takwa")));
        onView(withId(R.id.email_field)).check(matches(withText("takwa@example.com")));
    }

    private static void tap(@IdRes int id) {
        onView(withId(id)).perform(scrollTo(), click());
    }

    private static void type(@IdRes int id, String text) {
        onView(withId(id)).perform(scrollTo(), replaceText(text), closeSoftKeyboard());
    }

    private static void seeText(@StringRes int text) {
        onView(withText(text)).perform(scrollTo()).check(matches(isDisplayed()));
    }
}
