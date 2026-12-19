package com.brewly.app.util;

import java.util.Locale;

/** Shows prices in dinars. The app stores them as whole millimes: 1 TND = 1000 millimes. */
public final class MoneyFormatter {

    private MoneyFormatter() {
    }

    /** 6500 becomes "6.500 TND". */
    public static String format(long millimes) {
        return String.format(Locale.US, "%d.%03d TND", millimes / 1000, millimes % 1000);
    }
}
