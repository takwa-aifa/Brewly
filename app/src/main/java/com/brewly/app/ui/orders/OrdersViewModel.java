package com.brewly.app.ui.orders;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.AppContainer;
import com.brewly.app.BrewlyApp;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.repository.OrderRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.data.repository.Subscription;
import com.brewly.app.ui.common.UiState;

import java.util.List;

/** The order history of the signed-in customer. */
public class OrdersViewModel extends AndroidViewModel {

    private final OrderRepository repository;
    private final String uid;
    private final MutableLiveData<UiState<List<Order>>> orders = new MutableLiveData<>();
    @Nullable
    private Subscription subscription;

    public OrdersViewModel(@NonNull Application application) {
        super(application);
        AppContainer container = BrewlyApp.container(application);
        repository = container.getOrderRepository();
        uid = container.getAuthRepository().getUserId();
        load();
    }

    public LiveData<UiState<List<Order>>> getOrders() {
        return orders;
    }

    /** Also used by "Try again": Firestore stops a listener after an error. */
    public void load() {
        stopListening();
        orders.setValue(UiState.loading());
        if (uid == null) {
            return; // The customer is signing out
        }
        subscription = repository.listenToOrders(uid, new ResultCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                orders.setValue(UiState.success(result));
            }

            @Override
            public void onError(int message) {
                orders.setValue(UiState.error(message));
            }
        });
    }

    @Override
    protected void onCleared() {
        stopListening();
    }

    private void stopListening() {
        if (subscription != null) {
            subscription.stop();
            subscription = null;
        }
    }
}
