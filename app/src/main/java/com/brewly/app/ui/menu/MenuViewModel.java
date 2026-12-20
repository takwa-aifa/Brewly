package com.brewly.app.ui.menu;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.brewly.app.AppContainer;
import com.brewly.app.BrewlyApp;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Product;
import com.brewly.app.data.model.User;
import com.brewly.app.data.repository.FavoritesRepository;
import com.brewly.app.data.repository.MenuRepository;
import com.brewly.app.data.repository.ResultCallback;
import com.brewly.app.data.repository.Subscription;
import com.brewly.app.ui.common.UiState;
import com.brewly.app.util.MenuFilter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Holds the menu and the favourites. Home, Menu and Product details share one copy through
 * MainActivity, so the menu is downloaded only once.
 */
public class MenuViewModel extends AndroidViewModel {

    private final MenuRepository repository;
    private final FavoritesRepository favorites;
    private final String uid;
    private final MutableLiveData<UiState<CoffeeMenu>> menu =
            new MutableLiveData<>(UiState.loading());
    private final MutableLiveData<List<Product>> visibleProducts =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<String> category = new MutableLiveData<>(MenuFilter.ALL);
    private final MutableLiveData<Boolean> staff = new MutableLiveData<>(false);
    private final MutableLiveData<Set<String>> favoriteIds =
            new MutableLiveData<>(Collections.emptySet());
    private final List<Subscription> subscriptions = new ArrayList<>();
    private String search = "";

    public MenuViewModel(@NonNull Application application) {
        super(application);
        AppContainer container = BrewlyApp.container(application);
        repository = container.getMenuRepository();
        favorites = container.getFavoritesRepository();
        uid = container.getAuthRepository().getUserId();
        subscriptions.add(repository.listenToMenu(showMenu()));
        if (uid != null) {
            subscriptions.add(container.getUserRepository().listenToProfile(uid, showRole()));
            subscriptions.add(favorites.listenToFavorites(uid, showFavorites()));
        }
    }

    public LiveData<UiState<CoffeeMenu>> getMenu() {
        return menu;
    }

    public LiveData<List<Product>> getVisibleProducts() {
        return visibleProducts;
    }

    public LiveData<String> getCategory() {
        return category;
    }

    public LiveData<Boolean> isStaff() {
        return staff;
    }

    /** The ids of the products that the customer has marked with a heart. */
    public LiveData<Set<String>> getFavoriteIds() {
        return favoriteIds;
    }

    public boolean isFavorite(@NonNull String productId) {
        return favoriteIds.getValue() != null && favoriteIds.getValue().contains(productId);
    }

    public void toggleFavorite(@NonNull String productId) {
        if (uid != null) {
            favorites.setFavorite(uid, productId, !isFavorite(productId));
        }
    }

    public void selectCategory(@NonNull String categoryId) {
        category.setValue(categoryId);
        updateVisibleProducts();
    }

    public void search(@NonNull String text) {
        search = text;
        updateVisibleProducts();
    }

    /** The listener above receives the new menu, so success needs no extra work. */
    public void addStarterMenu() {
        menu.setValue(UiState.loading());
        repository.addStarterMenu(new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
            }

            @Override
            public void onError(int message) {
                menu.setValue(UiState.error(message));
            }
        });
    }

    private void updateVisibleProducts() {
        UiState<CoffeeMenu> state = menu.getValue();
        CoffeeMenu current = state == null ? null : state.getData();
        String categoryId = category.getValue() == null ? MenuFilter.ALL : category.getValue();
        if (current != null) {
            visibleProducts.setValue(
                    MenuFilter.filter(current.getProducts(), categoryId, search,
                            favoriteIds.getValue()));
        }
    }

    private ResultCallback<CoffeeMenu> showMenu() {
        return new ResultCallback<CoffeeMenu>() {
            @Override
            public void onSuccess(CoffeeMenu result) {
                menu.setValue(UiState.success(result));
                updateVisibleProducts();
            }

            @Override
            public void onError(int message) {
                menu.setValue(UiState.error(message));
            }
        };
    }

    private ResultCallback<Set<String>> showFavorites() {
        return new ResultCallback<Set<String>>() {
            @Override
            public void onSuccess(Set<String> result) {
                favoriteIds.setValue(result);
                updateVisibleProducts();
            }

            @Override
            public void onError(int message) {
                // The menu still works without the hearts
            }
        };
    }

    private ResultCallback<User> showRole() {
        return new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                staff.setValue(user != null && user.hasStaffRole());
            }

            @Override
            public void onError(int message) {
                staff.setValue(false);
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
