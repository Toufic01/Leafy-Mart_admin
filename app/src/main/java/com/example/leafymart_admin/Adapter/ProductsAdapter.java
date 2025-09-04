package com.example.leafymart_admin.Adapter;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.leafymart_admin.Model.Product;
import com.example.leafymart_admin.R;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ProductViewHolder> {

    private final ArrayList<Product> productList;
    private final OnDeleteClickListener deleteListener;
    private final OnEditClickListener editListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public interface OnEditClickListener {
        void onEditClick(Product product, int position);
    }

    public ProductsAdapter(ArrayList<Product> productList,
                           OnDeleteClickListener deleteListener,
                           OnEditClickListener editListener) {
        this.productList = productList;
        this.deleteListener = deleteListener;
        this.editListener = editListener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Product product = productList.get(position);

        // Bind product data to views
        holder.tvProductName.setText(product.getName());
        holder.tvProductPrice.setText("Price: $" + product.getPrice());
        holder.tvTotalItem.setText("Total Item: " + product.getTotalItem());
        holder.tvAvailability.setText("Available: " + product.getAvailable());
        holder.tvSoldQuantity.setText("Sold: " + product.getSold());

        // Handle stock status
        updateStockStatusUI(holder, product);

        // Load product image with Picasso
        loadProductImageWithPicasso(holder, product);

        // Set click listeners
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(position);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onEditClick(product, position);
            }
        });
    }

    private void updateStockStatusUI(ProductViewHolder holder, Product product) {
        if (product.getAvailable() == 0) {
            // Completely sold out
            holder.tvSoldOut.setVisibility(View.VISIBLE);
            holder.overlaySoldOut.setVisibility(View.VISIBLE);
            holder.overlaySoldOut.setAlpha(1f);
            holder.imgProduct.setColorFilter(Color.argb(200, 200, 200, 200));
            holder.itemView.setAlpha(0.9f);
            holder.tvAvailability.setTextColor(Color.BLACK);
        } else if (product.getAvailable() <= 5) {
            // Low stock warning
            holder.tvSoldOut.setVisibility(View.GONE);
            holder.overlaySoldOut.setVisibility(View.VISIBLE);
            holder.overlaySoldOut.setAlpha(0.6f);
            holder.imgProduct.clearColorFilter();
            holder.itemView.setAlpha(1f);
            holder.tvAvailability.setTextColor(Color.RED);
            holder.tvAvailability.setText("LOW STOCK: " + product.getAvailable());
        } else {
            // Normal stock
            holder.tvSoldOut.setVisibility(View.GONE);
            holder.overlaySoldOut.setVisibility(View.GONE);
            holder.imgProduct.clearColorFilter();
            holder.itemView.setAlpha(1f);
            holder.tvAvailability.setTextColor(Color.BLACK);
            holder.tvAvailability.setText("Available: " + product.getAvailable());
        }
    }

    private void loadProductImageWithPicasso(ProductViewHolder holder, Product product) {
        if (product.getImageUrl() == null || product.getImageUrl().isEmpty()) {
            holder.imgProduct.setImageResource(R.drawable.add_product);
            return;
        }

        String finalUrl = fixImageUrl(product.getImageUrl());
        Log.d("PicassoLoading", "Loading image from: " + finalUrl);

        Picasso.get()
                .load(finalUrl)
                .placeholder(R.drawable.add_product)
                .error(R.drawable.add_product)
                .into(holder.imgProduct, new Callback() {
                    @Override
                    public void onSuccess() {
                        Log.d("PicassoSuccess", "Successfully loaded: " + finalUrl);
                        // Clear any color filters on successful load
                        holder.imgProduct.clearColorFilter();
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e("PicassoError", "Failed to load image: " + finalUrl, e);
                        holder.imgProduct.setImageResource(R.drawable.add_product);
                    }
                });
    }

    private String fixImageUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }

        // Clean up the URL
        url = url.replace("\\", "/")
                .replace("//static/", "/static/")
                .trim();

        // If it's already a full URL, return as is
        if (url.startsWith("http")) {
            return url;
        }

        // Handle absolute paths
        if (url.startsWith("/static/")) {
            return "http://10.0.2.2:5000" + url;
        }

        // Handle relative paths
        if (!url.startsWith("/")) {
            return "http://10.0.2.2:5000/static/" + url;
        }

        return "http://10.0.2.2:5000" + url;
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvProductPrice, tvTotalItem, tvAvailability, tvSoldQuantity, tvSoldOut;
        ImageView imgProduct, overlaySoldOut;
        Button btnDelete;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvTotalItem = itemView.findViewById(R.id.tvTotal_item);
            tvAvailability = itemView.findViewById(R.id.tvAvailability);
            tvSoldQuantity = itemView.findViewById(R.id.tvSoldQuantity);
            tvSoldOut = itemView.findViewById(R.id.tvSoldOut);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            overlaySoldOut = itemView.findViewById(R.id.overlaySoldOut);
            btnDelete = itemView.findViewById(R.id.btnDeleteProduct);
        }
    }
}