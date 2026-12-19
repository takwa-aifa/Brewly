package com.brewly.app.ui.orders;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.brewly.app.R;
import com.brewly.app.data.model.OrderStatus;

/** The words and colours of each order status. */
public final class OrderStatusViews {

    private OrderStatusViews() {
    }

    /** Fills a status label: a small text on a coloured background. */
    public static void showLabel(@NonNull TextView label, @NonNull OrderStatus status) {
        Context context = label.getContext();
        label.setText(nameOf(status));
        label.setTextColor(context.getColor(textColorOf(status)));
        label.setBackgroundTintList(ColorStateList.valueOf(
                context.getColor(backgroundColorOf(status))));
    }

    @StringRes
    public static int nameOf(@NonNull OrderStatus status) {
        switch (status) {
            case PREPARING:
                return R.string.status_preparing;
            case READY:
                return R.string.status_ready;
            case COMPLETED:
                return R.string.status_completed;
            case CANCELLED:
                return R.string.status_cancelled;
            default:
                return R.string.status_pending;
        }
    }

    @StringRes
    public static int messageOf(@NonNull OrderStatus status) {
        switch (status) {
            case PREPARING:
                return R.string.status_preparing_message;
            case READY:
                return R.string.status_ready_message;
            case COMPLETED:
                return R.string.status_completed_message;
            case CANCELLED:
                return R.string.status_cancelled_message;
            default:
                return R.string.status_pending_message;
        }
    }

    @ColorRes
    private static int backgroundColorOf(OrderStatus status) {
        switch (status) {
            case PREPARING:
                return R.color.caramel;
            case READY:
                return R.color.leaf;
            case COMPLETED:
                return R.color.beige;
            case CANCELLED:
                return R.color.brick_light;
            default:
                return R.color.caramel_light;
        }
    }

    @ColorRes
    private static int textColorOf(OrderStatus status) {
        switch (status) {
            case READY:
                return R.color.white;
            case CANCELLED:
                return R.color.brick_dark;
            default:
                return R.color.espresso;
        }
    }
}
