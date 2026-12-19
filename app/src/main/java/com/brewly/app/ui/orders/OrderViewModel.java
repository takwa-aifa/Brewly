package com.brewly.app.ui.orders;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.BrewlyApp;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.repository.OrderRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.data.repository.Subscription;
import com.brewly.app.ui.common.UiState;

/** Follows one order live, and cancels it. */
public class OrderViewModel extends AndroidViewModel {

    private final OrderRepository repository;
    private final MutableLiveData<UiState<Order>> order =
            new MutableLiveData<>(UiState.loading());
    private final MutableLiveData<UiState<String>> cancelling = new MutableLiveData<>();
    private String orderId = "";
    @Nullable
    private Subscription subscription;

    public OrderViewModel(@NonNull Application application) {
        super(application);
        repository = BrewlyApp.container(application).getOrderRepository();
    }

    public LiveData<UiState<Order>> getOrder() {
        return order;
    }

    /** The progress of "Cancel order". It has no value before the first try. */
    public LiveData<UiState<String>> getCancelling() {
        return cancelling;
    }

    /** Starts the live connection. After a rotation, the first connection continues. */
    public void follow(@NonNull String id) {
        if (subscription != null) {
            return;
        }
        orderId = id;
        subscription = repository.listenToOrder(id, new ResultCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                order.setValue(UiState.success(result));
            }

            @Override
            public void onError(int message) {
                order.setValue(UiState.error(message));
            }
        });
    }

    public void cancel() {
        UiState<String> state = cancelling.getValue();
        if (state != null && state.isLoading()) {
            return;
        }
        cancelling.setValue(UiState.loading());
        repository.cancelOrder(orderId, new ResultCallback<String>() {
            @Override
            public void onSuccess(String id) {
                cancelling.setValue(UiState.success(id));
            }

            @Override
            public void onError(int message) {
                cancelling.setValue(UiState.error(message));
            }
        });
    }

    @Override
    protected void onCleared() {
        if (subscription != null) {
            subscription.stop();
        }
    }
}
