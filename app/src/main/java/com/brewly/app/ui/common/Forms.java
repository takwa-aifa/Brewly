package com.brewly.app.ui.common;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.google.android.material.textfield.TextInputLayout;

/** Small helpers shared by the screens that contain a form. */
public final class Forms {

    private Forms() {
    }

    @NonNull
    public static String textOf(@NonNull EditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }

    /** Shows a message under a field. 0 means there is no error. */
    public static void showFieldError(@NonNull TextInputLayout layout, @StringRes int message) {
        layout.setError(message == 0 ? null : layout.getContext().getString(message));
    }

    /** Shows a message above the button. 0 hides it. */
    public static void showMessage(@NonNull TextView view, @StringRes int message) {
        if (message == 0) {
            view.setVisibility(View.GONE);
        } else {
            view.setText(message);
            view.setVisibility(View.VISIBLE);
        }
    }
}
