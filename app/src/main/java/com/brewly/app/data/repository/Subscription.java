package com.brewly.app.data.repository;

/** A live connection to the database. Call stop() when the screen no longer needs it. */
public interface Subscription {

    void stop();
}
