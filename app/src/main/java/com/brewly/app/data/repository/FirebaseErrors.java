package com.brewly.app.data.repository;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.brewly.app.R;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestoreException;

/** Turns Firebase exceptions into messages a customer can understand. */
final class FirebaseErrors {

    private FirebaseErrors() {
    }

    @StringRes
    static int forSignIn(@Nullable Exception error) {
        // One message for both cases, so nobody can find out which emails have an account
        if (error instanceof FirebaseAuthInvalidCredentialsException
                || error instanceof FirebaseAuthInvalidUserException) {
            return R.string.error_wrong_login;
        }
        return general(error);
    }

    @StringRes
    static int forRegistration(@Nullable Exception error) {
        // The weak password check comes first: it is a kind of "invalid credentials"
        if (error instanceof FirebaseAuthWeakPasswordException) {
            return R.string.error_password_short;
        }
        if (error instanceof FirebaseAuthInvalidCredentialsException) {
            return R.string.error_email_invalid;
        }
        if (error instanceof FirebaseAuthUserCollisionException) {
            return R.string.error_email_used;
        }
        return general(error);
    }

    @StringRes
    static int general(@Nullable Exception error) {
        if (error instanceof FirebaseNetworkException) {
            return R.string.error_no_connection;
        }
        if (error instanceof FirebaseTooManyRequestsException) {
            return R.string.error_too_many_attempts;
        }
        if (error instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException.Code code = ((FirebaseFirestoreException) error).getCode();
            if (code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                return R.string.error_no_connection;
            }
            if (code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                return R.string.error_not_allowed;
            }
        }
        return R.string.error_general;
    }
}
