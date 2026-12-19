package com.brewly.app.ui.common;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/** What a screen shows: loading, a result, or an error message. */
public final class UiState<T> {

    private enum Status { LOADING, SUCCESS, ERROR }

    private final Status status;
    @Nullable
    private final T data;
    @StringRes
    private final int errorMessage;

    private UiState(Status status, @Nullable T data, @StringRes int errorMessage) {
        this.status = status;
        this.data = data;
        this.errorMessage = errorMessage;
    }

    public static <T> UiState<T> loading() {
        return new UiState<>(Status.LOADING, null, 0);
    }

    public static <T> UiState<T> success(@Nullable T data) {
        return new UiState<>(Status.SUCCESS, data, 0);
    }

    public static <T> UiState<T> error(@StringRes int message) {
        return new UiState<>(Status.ERROR, null, message);
    }

    public boolean isLoading() {
        return status == Status.LOADING;
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isError() {
        return status == Status.ERROR;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @StringRes
    public int getErrorMessage() {
        return errorMessage;
    }
}
