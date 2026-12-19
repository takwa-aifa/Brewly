package com.brewly.app;

import com.brewly.app.data.repository.AuthRepository;
import com.brewly.app.data.repository.UserRepository;

/** Creates each repository once and shares it with the whole app. */
public class AppContainer {

    private final UserRepository userRepository = new UserRepository();
    private final AuthRepository authRepository = new AuthRepository(userRepository);

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public AuthRepository getAuthRepository() {
        return authRepository;
    }
}
