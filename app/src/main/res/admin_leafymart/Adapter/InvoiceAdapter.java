package com.admin_leafymart.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.admin_leafymart.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.ViewHolder> {

    private final List<JSONObject> invoiceList;
    private final OnInvoiceClickListener listener;

    public interface OnInvoiceClickListener {
        void onInvoiceClick(JSONObject order);
    }

    public InvoiceAdapter(List<JSONObject> invoiceList, OnInvoiceClickListener listener) {
        this.invoiceList = invoiceList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_invoice, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            JSONObject order = invoiceList.get(position);
            holder.bind(order, listener);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return invoiceList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInvoiceNumber, tvOrderDate, tvOrderAmount, tvItems, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInvoiceNumber = itemView.findViewById(R.id.tvInvoiceNumber);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderAmount = itemView.findViewById(R.id.tvOrderAmount);
            tvItems = itemView.findViewById(R.id.tvItems);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }

        public void bind(JSONObject order, OnInvoiceClickListener listener) throws JSONException {
            int orderId = order.getInt("id");
            double totalAmount = order.getDouble("total_amount");
            String createdAt = order.getString("created_at");
            String items = order.optString("items_details", "No items");
            String status = order.optString("status", "unknown");

            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

            tvInvoiceNumber.setText("INV-#" + orderId);
            tvOrderAmount.setText(currencyFormat.format(totalAmount));
            tvItems.setText(formatItemsPreview(items));
            tvStatus.setText(formatStatus(status));

            // Format status color
            int statusColor = getStatusColor(status);
            tvStatus.setTextColor(itemView.getContext().getResources().getColor(statusColor));

            // Format date
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                Date date = inputFormat.parse(createdAt);
                tvOrderDate.setText(outputFormat.format(date));
            } catch (Exception e) {
                tvOrderDate.setText(createdAt);
            }

            itemView.setOnClickListener(v -> listener.onInvoiceClick(order));
        }

        private String formatItemsPreview(String items) {
            if (items.length() > 50) {
                return items.substring(0, 47) + "...";
            }
            return items;
        }

        private String formatStatus(String status) {
            switch (status) {
                case "in_station": return "Confirmed";
                case "delivery": return "In Delivery";
                case "delivered": return "Delivered";
                default: return status;
            }
        }

        private int getStatusColor(String status) {
            switch (status) {
                case "in_station": return com.google.android.material.R.color.design_default_color_primary;
                case "delivery": return R.color.tracking_in_progress;
                case "delivered": return R.color.green;
                default: return android.R.color.darker_gray;
            }
        }
    }
}