package com.admin_leafymart.Adapter;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.admin_leafymart.Model.Product;
import com.admin_leafymart.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import java.util.ArrayList;

public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ProductViewHolder> {
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1000;

    private final ArrayList<Product> productList;
    private final OnDeleteClickListener deleteListener;
    private final OnEditClickListener editListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public interface OnEditClickListener {
        void onEditClick(Product product, int position);  // Changed to include Product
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

        // Load product image with retry mechanism
        loadProductImageWithRetry(holder, product);

        // Set click listeners
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(position);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onEditClick(product,position);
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

    private void loadProductImageWithRetry(ProductViewHolder holder, Product product) {
        if (TextUtils.isEmpty(product.getImageUrl())) {
            holder.imgProduct.setImageResource(R.drawable.mesage_removebg_preview);
            return;
        }

        String finalUrl = fixImageUrl(product.getImageUrl());
        Log.d("ImageLoading", "Loading image from: " + finalUrl);

        Glide.with(holder.itemView.getContext())
                .load(finalUrl)
                .placeholder(R.drawable.add_product)
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .skipMemoryCache(false)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                Target<Drawable> target, boolean isFirstResource) {
                        Log.e("GlideError", "Load failed for: " + finalUrl, e);

                        if (holder.getAdapterPosition() != RecyclerView.NO_POSITION) {
                            new Handler(Looper.getMainLooper()).postDelayed(() ->
                                    loadProductImageWithRetry(holder, product), RETRY_DELAY_MS);
                        }
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model,
                                                   Target<Drawable> target, DataSource dataSource,
                                                   boolean isFirstResource) {
                        Log.d("ImageLoading", "Successfully loaded: " + finalUrl);
                        return false;
                    }
                })
                .into(holder.imgProduct);
    }

    private String fixImageUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }

        url = url.replace("//static/", "/static/")
                .replace("\\", "/")
                .trim();

        if (url.startsWith("http")) {
            return url;
        }

        if (url.startsWith("/")) {
            return "http://10.0.2.2:5000" + url; // Update with your base URL
        }

        return "http://10.0.2.2:5000/static/" + url; // Update with your base URL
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