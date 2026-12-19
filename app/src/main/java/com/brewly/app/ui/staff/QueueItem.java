package com.brewly.app.ui.staff;

import com.brewly.app.data.model.Order;

/** One card of the staff queue. */
public class QueueItem {

    public final Order order;
    /** True when the total does not match the current menu. */
    public final boolean checkPrice;
    /** True while a change of this order is being saved. */
    public final boolean saving;

    QueueItem(Order order, boolean checkPrice, boolean saving) {
        this.order = order;
        this.checkPrice = checkPrice;
        this.saving = saving;
    }
}
