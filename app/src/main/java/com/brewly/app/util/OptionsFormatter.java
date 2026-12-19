package com.brewly.app.util;

import androidx.annotation.NonNull;

import java.util.List;

/** Shows the choices of the customer on one line. */
public final class OptionsFormatter {

    private OptionsFormatter() {
    }

    /** For example "Medium, Vanilla syrup". Empty when there is nothing to choose. */
    @NonNull
    public static String format(@NonNull String sizeName, @NonNull List<String> extraNames) {
        StringBuilder options = new StringBuilder(sizeName);
        for (String extra : extraNames) {
            if (options.length() > 0) {
                options.append(", ");
            }
            options.append(extra);
        }
        return options.toString();
    }
}
