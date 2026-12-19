package com.brewly.app.ui.staff;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.AppContainer;
import com.brewly.app.BrewlyApp;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.model.OrderStatus;
import com.brewly.app.data.repository.OrderRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.data.repository.Subscription;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.util.PriceCheck;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The live queue of unfinished orders. Only a staff account is allowed to read it. */
public class StaffOrdersViewModel extends AndroidViewModel {

    private final OrderRepository repository;
    private final MutableLiveData<UiState<List<QueueItem>>> queue = new MutableLiveData<>();
    private final MutableLiveData<Integer> saveError = new MutableLiveData<>(0);
    private final Set<String> savingIds = new HashSet<>();
    private final Subscription menuSubscription;
    @Nullable
    private Subscription queueSubscription;
    @Nullable
    private List<Order> orders;
    @Nullable
    private CoffeeMenu menu;

    public StaffOrdersViewModel(@NonNull Application application) {
        super(application);
        AppContainer container = BrewlyApp.container(application);
        repository = container.getOrderRepository();
        menuSubscription = container.getMenuRepository().listenToMenu(useMenu());
        load();
    }

    public LiveData<UiState<List<QueueItem>>> getQueue() {
        return queue;
    }

    /** A message when a change could not be saved, or 0. */
    public LiveData<Integer> getSaveError() {
        return saveError;
    }

    /** Also used by "Try again": Firestore stops a listener after an error. */
    public void load() {
        if (queueSubscription != null) {
            queueSubscription.stop();
        }
        orders = null;
        queue.setValue(UiState.loading());
        queueSubscription = repository.listenToQueue(new ResultCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                orders = result;
                update();
            }

            @Override
            public void onError(int message) {
                orders = null;
                queue.setValue(UiState.error(message));
            }
        });
    }

    public void move(@NonNull Order order, @NonNull OrderStatus newStatus) {
        if (!savingIds.add(order.getId())) {
            return; // A double tap must not skip a step
        }
        saveError.setValue(0);
        update();
        repository.moveOrder(order, newStatus, new ResultCallback<String>() {
            @Override
            public void onSuccess(String orderId) {
                finish(orderId);
            }

            @Override
            public void onError(int message) {
                saveError.setValue(message);
                finish(order.getId());
            }
        });
    }

    private void finish(String orderId) {
        savingIds.remove(orderId);
        update();
    }

    private ResultCallback<CoffeeMenu> useMenu() {
        return new ResultCallback<CoffeeMenu>() {
            @Override
            public void onSuccess(CoffeeMenu result) {
                menu = result;
                update();
            }

            @Override
            public void onError(int message) {
                // The queue still works. Only the price check waits for the menu.
            }
        };
    }

    private void update() {
        if (orders == null) {
            return;
        }
        List<QueueItem> items = new ArrayList<>();
        for (Order order : orders) {
            boolean checkPrice = menu != null && !PriceCheck.matchesMenu(order, menu);
            items.add(new QueueItem(order, checkPrice, savingIds.contains(order.getId())));
        }
        queue.setValue(UiState.success(items));
    }

    @Override
    protected void onCleared() {
        menuSubscription.stop();
        if (queueSubscription != null) {
            queueSubscription.stop();
        }
    }
}
