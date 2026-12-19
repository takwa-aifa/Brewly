package com.brewly.app.util;

import android.content.res.ColorStateList;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import com.brewly.app.R;
import com.brewly.app.data.model.Product;
import com.bumptech.glide.Glide;

import java.util.HashMap;
import java.util.Map;

/** Finds the bundled photo of a product. Shows its category icon when there is no photo. */
public final class ProductImages {

    /** Image key in Firestore to photo in res/drawable-nodpi. Empty until the photos are added. */
    private static final Map<String, Integer> PHOTOS = new HashMap<>();

    private ProductImages() {
    }

    public static void show(@NonNull ImageView view, @NonNull Product product) {
        show(view, product.getImageKey(), product.getCategoryId());
    }

    public static void show(@NonNull ImageView view, @NonNull String imageKey,
                            @NonNull String categoryId) {
        Integer photo = PHOTOS.get(imageKey);
        if (photo != null) {
            view.setImageTintList(null);
            Glide.with(view).load(photo).centerCrop().into(view);
        } else {
            Glide.with(view).clear(view);
            view.setScaleType(ImageView.ScaleType.CENTER);
            view.setImageTintList(ColorStateList.valueOf(
                    view.getContext().getColor(R.color.espresso)));
            view.setImageResource(categoryIcon(categoryId));
        }
    }

    @DrawableRes
    public static int categoryIcon(@NonNull String key) {
        switch (key) {
            case "iced":
                return R.drawable.ic_category_iced;
            case "tea":
                return R.drawable.ic_category_tea;
            case "pastry":
                return R.drawable.ic_category_pastry;
            default:
                return R.drawable.ic_category_hot;
        }
    }
}
