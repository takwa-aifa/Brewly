package com.brewly.app.ui.auth;

import androidx.annotation.StringRes;

/** One message for each field of a form. 0 means the field is correct. */
public class FormErrors {

    @StringRes
    public int name;
    @StringRes
    public int email;
    @StringRes
    public int password;
    @StringRes
    public int confirmation;

    public boolean isEmpty() {
        return name == 0 && email == 0 && password == 0 && confirmation == 0;
    }
}
