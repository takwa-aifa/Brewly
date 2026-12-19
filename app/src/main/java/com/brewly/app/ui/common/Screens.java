package com.brewly.app.ui.common;

import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;

/** Opens screens safely. */
public final class Screens {

    private Screens() {
    }

    /**
     * Follows an action of the navigation graph. After a quick double tap, the first tap has
     * already left the screen. The action no longer exists there, so the second tap is ignored.
     */
    public static void open(@NonNull Fragment from, @IdRes int actionId) {
        open(from, actionId, null);
    }

    /** The same, for a screen that needs to know what to show. */
    public static void open(@NonNull Fragment from, @IdRes int actionId,
                            @Nullable Bundle arguments) {
        NavController controller = NavHostFragment.findNavController(from);
        NavDestination current = controller.getCurrentDestination();
        if (current != null && current.getAction(actionId) != null) {
            controller.navigate(actionId, arguments);
        }
    }
}
