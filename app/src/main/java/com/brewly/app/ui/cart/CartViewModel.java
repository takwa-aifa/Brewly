package com.brewly.app.ui.cart;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.AppContainer;
import com.brewly.app.BrewlyApp;
import com.brewly.app.R;
import com.brewly.app.data.model.CartItem;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.ProductExtra;
import com.brewly.app.data.model.ProductSize;
import com.brewly.app.data.repository.CartRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.data.repository.Subscription;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.ui.product.ProductViewModel;
import com.brewly.app.ui.product.Selection;

import java.util.ArrayList;
import java.util.List;

/** Holds the cart. The tabs, Product details, Cart and Checkout share one copy. */
public class CartViewModel extends AndroidViewModel {

    /** The security rules accept at most 20 different items in one order. */
    private static final int MAX_LINES = 20;

    private final CartRepository repository;
    private final String uid;
    private final MutableLiveData<UiState<CartSummary>> cart =
            new MutableLiveData<>(UiState.loading());
    private final MutableLiveData<Integer> saveError = new MutableLiveData<>(0);
    private final List<Subscription> subscriptions = new ArrayList<>();
    @Nullable
    private List<CartItem> items;
    @Nullable
    private CoffeeMenu menu;

    public CartViewModel(@NonNull Application application) {
        super(application);
        AppContainer container = BrewlyApp.container(application);
        repository = container.getCartRepository();
        uid = container.getAuthRepository().getUserId();
        if (uid != null) {
            subscriptions.add(repository.listenToCart(uid, showCart()));
            subscriptions.add(container.getMenuRepository().listenToMenu(useMenu()));
        }
    }

    public LiveData<UiState<CartSummary>> getCart() {
        return cart;
    }

    /** A message when a change could not be saved, or 0. */
    public LiveData<Integer> getSaveError() {
        return saveError;
    }

    /** Adds the chosen product. Returns the message to show. */
    @StringRes
    public int add(@NonNull Selection selection) {
        if (items == null) {
            return R.string.cart_loading;
        }
        String id = CartItem.createId(
                selection.product.getId(), selection.sizeId, selection.extraIds);
        CartItem existing = find(id);
        if (existing == null && items.size() >= MAX_LINES) {
            return R.string.cart_full;
        }
        int wanted = selection.quantity + (existing == null ? 0 : existing.getQuantity());
        int quantity = Math.min(wanted, ProductViewModel.MAX_QUANTITY);
        if (existing != null) {
            repository.setQuantity(uid, id, quantity, reportError());
        } else {
            repository.addItem(uid, createItem(id, selection, quantity), reportError());
        }
        return wanted > quantity ? R.string.cart_max_quantity : R.string.cart_added;
    }

    public void changeQuantity(@NonNull CartItem item, int difference) {
        int quantity = item.getQuantity() + difference;
        if (quantity >= 1 && quantity <= ProductViewModel.MAX_QUANTITY) {
            repository.setQuantity(uid, item.getId(), quantity, reportError());
        }
    }

    public void remove(@NonNull CartItem item) {
        repository.removeItem(uid, item.getId(), reportError());
    }

    /** Puts back an item that was just removed. */
    public void restore(@NonNull CartItem item) {
        repository.addItem(uid, item, reportError());
    }

    @Nullable
    private CartItem find(String id) {
        for (CartItem item : items) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    private static CartItem createItem(String id, Selection selection, int quantity) {
        CartItem item = new CartItem();
        item.setId(id);
        item.setProductId(selection.product.getId());
        item.setName(selection.product.getName());
        item.setImageKey(selection.product.getImageKey());
        item.setCategoryId(selection.product.getCategoryId());
        item.setSizeId(selection.sizeId);
        item.setUnitPriceMillimes(selection.getUnitPrice());
        item.setQuantity(quantity);
        for (ProductSize size : selection.product.getSizes()) {
            if (size.getId().equals(selection.sizeId)) {
                item.setSizeName(size.getName());
            }
        }
        for (ProductExtra extra : selection.product.getExtras()) {
            if (selection.extraIds.contains(extra.getId())) {
                item.getExtraIds().add(extra.getId());
                item.getExtraNames().add(extra.getName());
            }
        }
        return item;
    }

    private ResultCallback<List<CartItem>> showCart() {
        return new ResultCallback<List<CartItem>>() {
            @Override
            public void onSuccess(List<CartItem> result) {
                items = result;
                update();
            }

            @Override
            public void onError(int message) {
                cart.setValue(UiState.error(message));
            }
        };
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
                // The cart keeps its saved prices, and ordering stays off without a menu
            }
        };
    }

    private void update() {
        if (items != null) {
            cart.setValue(UiState.success(CartSummary.create(items, menu)));
        }
    }

    private ResultCallback<Void> reportError() {
        saveError.setValue(0);
        return new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Nothing to do: the listener already shows the new cart
            }

            @Override
            public void onError(int message) {
                saveError.setValue(message);
            }
        };
    }

    @Override
    protected void onCleared() {
        for (Subscription subscription : subscriptions) {
            subscription.stop();
        }
    }
}
