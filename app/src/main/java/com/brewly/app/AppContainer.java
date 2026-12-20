package com.brewly.app;

import com.brewly.app.data.repository.AuthRepository;
import com.brewly.app.data.repository.CartRepository;
import com.brewly.app.data.repository.FavoritesRepository;
import com.brewly.app.data.repository.MenuRepository;
import com.brewly.app.data.repository.OrderRepository;
import com.brewly.app.data.repository.UserRepository;

/** Creates each repository once and shares it with the whole app. */
public class AppContainer {

    private final UserRepository userRepository = new UserRepository();
    private final AuthRepository authRepository = new AuthRepository(userRepository);
    private final MenuRepository menuRepository = new MenuRepository();
    private final FavoritesRepository favoritesRepository = new FavoritesRepository();
    private final CartRepository cartRepository = new CartRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public AuthRepository getAuthRepository() {
        return authRepository;
    }

    public MenuRepository getMenuRepository() {
        return menuRepository;
    }

    public FavoritesRepository getFavoritesRepository() {
        return favoritesRepository;
    }

    public CartRepository getCartRepository() {
        return cartRepository;
    }

    public OrderRepository getOrderRepository() {
        return orderRepository;
    }
}
