package com.brewly.app.util;

import androidx.annotation.Nullable;

import java.text.DateFormat;
import java.util.Date;

/** Shows dates in the language of the phone. */
public final class DateFormatter {

    private DateFormatter() {
    }

    /** For example "Dec 19, 2026, 10:34 PM". Empty when there is no date. */
    public static String format(@Nullable Date date) {
        if (date == null) {
            return "";
        }
        return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(date);
    }
}
