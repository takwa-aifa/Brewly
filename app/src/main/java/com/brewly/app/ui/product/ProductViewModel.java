package com.brewly.app.ui.product;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.brewly.app.data.model.Product;
import com.brewly.app.data.model.ProductSize;

import java.util.HashSet;
import java.util.Set;

/** Remembers the chosen size, extras and quantity, also when the phone rotates. */
public class ProductViewModel extends ViewModel {

    public static final int MAX_QUANTITY = 10;

    private final MutableLiveData<Selection> selection = new MutableLiveData<>();
    @Nullable
    private Product product;
    private String sizeId = "";
    private final Set<String> extraIds = new HashSet<>();
    private int quantity = 1;

    public LiveData<Selection> getSelection() {
        return selection;
    }

    /** Called with the first version of the product and after every change in the menu. */
    public void setProduct(@NonNull Product newProduct) {
        product = newProduct;
        if (!hasSize(newProduct, sizeId)) {
            sizeId = newProduct.getSizes().isEmpty() ? "" : newProduct.getSizes().get(0).getId();
        }
        update();
    }

    public void selectSize(@NonNull String id) {
        sizeId = id;
        update();
    }

    public void setExtra(@NonNull String id, boolean chosen) {
        if (chosen) {
            extraIds.add(id);
        } else {
            extraIds.remove(id);
        }
        update();
    }

    public void increase() {
        quantity = Math.min(quantity + 1, MAX_QUANTITY);
        update();
    }

    public void decrease() {
        quantity = Math.max(quantity - 1, 1);
        update();
    }

    private void update() {
        if (product != null) {
            selection.setValue(new Selection(product, sizeId, new HashSet<>(extraIds), quantity));
        }
    }

    private static boolean hasSize(Product product, String id) {
        for (ProductSize size : product.getSizes()) {
            if (size.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }
}
