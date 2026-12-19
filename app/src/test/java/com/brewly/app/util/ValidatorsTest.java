package com.brewly.app.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidatorsTest {

    @Test
    public void acceptsNormalEmails() {
        assertTrue(Validators.isValidEmail("takwa@example.com"));
        assertTrue(Validators.isValidEmail("first.last+coffee@mail.example.tn"));
    }

    @Test
    public void refusesBrokenEmails() {
        assertFalse(Validators.isValidEmail(""));
        assertFalse(Validators.isValidEmail("takwa"));
        assertFalse(Validators.isValidEmail("takwa@example"));
        assertFalse(Validators.isValidEmail("takwa@@example.com"));
        assertFalse(Validators.isValidEmail("takwa @example.com"));
        assertFalse(Validators.isValidEmail("takwa@example..com"));
    }

    @Test
    public void passwordNeedsEightCharacters() {
        assertFalse(Validators.isValidPassword("1234567"));
        assertTrue(Validators.isValidPassword("12345678"));
    }

    @Test
    public void nameNeedsOneToSixtyCharacters() {
        assertFalse(Validators.isValidName(""));
        assertTrue(Validators.isValidName("T"));
        assertTrue(Validators.isValidName("a".repeat(60)));
        assertFalse(Validators.isValidName("a".repeat(61)));
    }
}
