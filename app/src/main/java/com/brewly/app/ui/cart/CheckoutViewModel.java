package com.brewly.app.ui.cart;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.AppContainer;
import com.brewly.app.BrewlyApp;
import com.brewly.app.data.repository.AuthRepository;
import com.brewly.app.data.repository.OrderRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.ui.common.UiState;

/** Sends the order. A successful state contains the id of the new order. */
public class CheckoutViewModel extends AndroidViewModel {

    private final AuthRepository auth;
    private final OrderRepository orders;
    private final MutableLiveData<UiState<String>> order = new MutableLiveData<>();

    public CheckoutViewModel(@NonNull Application application) {
        super(application);
        AppContainer container = BrewlyApp.container(application);
        auth = container.getAuthRepository();
        orders = container.getOrderRepository();
    }

    public LiveData<UiState<String>> getOrder() {
        return order;
    }

    public void placeOrder(@NonNull CartSummary cart, @NonNull String note) {
        String uid = auth.getUserId();
        UiState<String> state = order.getValue();
        boolean busyOrDone = state != null && !state.isError();
        if (uid == null || !cart.canOrder || busyOrDone) {
            return; // A double tap must never create two orders
        }
        order.setValue(UiState.loading());
        orders.placeOrder(uid, auth.getUserName(), cart.getItems(), note.trim(), cart.total,
                new ResultCallback<String>() {
                    @Override
                    public void onSuccess(String orderId) {
                        order.setValue(UiState.success(orderId));
                    }

                    @Override
                    public void onError(int message) {
                        order.setValue(UiState.error(message));
                    }
                });
    }
}
