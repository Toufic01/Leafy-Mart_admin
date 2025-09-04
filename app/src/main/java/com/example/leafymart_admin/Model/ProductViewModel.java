package com.example.leafymart_admin.Model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class ProductViewModel extends ViewModel {

    private final MutableLiveData<List<Product>> products = new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public void addProduct(Product product) {
        List<Product> current = products.getValue();
        current.add(product);
        products.setValue(current);
    }

    public void removeProduct(int position) {
        List<Product> current = products.getValue();
        if (position >= 0 && position < current.size()) {
            current.remove(position);
            products.setValue(current);
        }
    }

    public void updateProduct(int position, Product product) {
        List<Product> current = products.getValue();
        if (position >= 0 && position < current.size()) {
            current.set(position, product);
            products.setValue(current);
        }
    }

    public void updateProductStock(int position, int newStock) {
        List<Product> current = products.getValue();
        if (position >= 0 && position < current.size()) {
            Product product = current.get(position);
            product.setAvailable(newStock); // update available stock
            // soldOut is inferred: available <= 0
            products.setValue(current);
        }
    }

}