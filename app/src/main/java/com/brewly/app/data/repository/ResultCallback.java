package com.brewly.app.data.repository;

import androidx.annotation.StringRes;

/** How a repository answers: with a result, or with a message to show. */
public interface ResultCallback<T> {

    void onSuccess(T result);

    void onError(@StringRes int message);
}
