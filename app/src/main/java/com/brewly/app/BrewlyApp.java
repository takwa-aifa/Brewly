package com.brewly.app;

import android.app.Application;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

/** Runs once when the app process starts, before any screen opens. */
public class BrewlyApp extends Application {

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        // Version 1 has a light theme only, so ignore the phone's dark mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        container = new AppContainer();
    }

    @NonNull
    public static AppContainer container(@NonNull Context context) {
        return ((BrewlyApp) context.getApplicationContext()).container;
    }
}
