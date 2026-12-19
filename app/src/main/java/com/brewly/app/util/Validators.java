package com.brewly.app.util;

import java.util.regex.Pattern;

/** Checks what the user typed. Plain Java, so it can be unit tested. */
public final class Validators {

    public static final int MAX_NAME_LENGTH = 60;
    public static final int MIN_PASSWORD_LENGTH = 8;

    private static final Pattern EMAIL =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");

    private Validators() {
    }

    public static boolean isValidName(String name) {
        return !name.isEmpty() && name.length() <= MAX_NAME_LENGTH;
    }

    public static boolean isValidEmail(String email) {
        return EMAIL.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password.length() >= MIN_PASSWORD_LENGTH;
    }
}
