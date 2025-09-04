package com.admin_leafymart.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.admin_leafymart.Model.Order;
import com.admin_leafymart.R;
import com.admin_leafymart.Structure.ApiConfig;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {

    private final List<Order> orderList;
    private final Context context;
    private static final String BASE_URL = ApiConfig.BASE_URL;
    private static final String[] ALL_STATUSES = {"processing", "in_station", "delivery", "delivered"};
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(Order order);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public OrdersAdapter(List<Order> orderList, Context context) {
        this.orderList = orderList;
        this.context = context;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.tvUserName.setText(order.getUserName());
        holder.tvUserPhone.setText(order.getUserPhone());
        holder.tvOrderPrice.setText("Total: " + order.getTotal());
        holder.tvOrderDate.setText(order.getDate());

        // Dropdown adapter
        ArrayAdapter<String> ddAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_list_item_1, ALL_STATUSES);
        holder.dropdownOrderStatus.setAdapter(ddAdapter);
        holder.dropdownOrderStatus.setText(order.getStatus(), false);

        // Set "See Details" text and click listener
        holder.tvOrderItems.setText("Items: See Details");
        holder.tvOrderItems.setOnClickListener(v -> fetchOrderDetails(order));

        // Enable/disable buttons
        boolean isProcessing = "processing".equals(order.getStatus());
        holder.btnConfirm.setEnabled(isProcessing);
        holder.btnCancel.setEnabled(isProcessing);

        // Adjust colors
        holder.btnConfirm.setAlpha(isProcessing ? 1f : 0.5f);
        holder.btnCancel.setAlpha(isProcessing ? 1f : 0.5f);

        // Confirm -> in_station
        holder.btnConfirm.setOnClickListener(v -> updateOrderStatus(order, "in_station"));

        // Cancel -> DELETE
        holder.btnCancel.setOnClickListener(v -> cancelOrder(order));

        // Dropdown -> update status
        holder.dropdownOrderStatus.setOnItemClickListener((parent, view, pos, id) -> {
            String chosen = ddAdapter.getItem(pos);
            if (chosen == null || chosen.equals(order.getStatus())) return;
            updateOrderStatus(order, chosen);
        });

        // Optional tint based on status
        int color;
        switch (order.getStatus()) {
            case "processing": color = android.R.color.holo_orange_light; break;
            case "in_station": color = android.R.color.holo_blue_light; break;
            case "delivery":  color = android.R.color.holo_purple; break;
            case "delivered": color = android.R.color.holo_green_dark; break;
            default: color = android.R.color.darker_gray;
        }
        holder.tilOrderStatus.setBoxStrokeColor(ContextCompat.getColor(context, color));

        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(order);
            }
        });
    }

    private void fetchOrderDetails(Order order) {
        // Try different endpoint patterns
        String url = BASE_URL + "/orders/" + order.getId();
        Log.d("OrdersAdapter", "Fetching from: " + url);


        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("OrdersAdapter", "Response: " + response.toString());
                    try {
                        JSONObject orderObj = response.getJSONObject("order");
                        JSONArray itemsArr = orderObj.getJSONArray("items");
                        showOrderItemsDialog(itemsArr);
                    } catch (JSONException e) {
                        // If the first format doesn't work, try alternative format
                        try {
                            JSONArray itemsArr = response.getJSONArray("items");
                            showOrderItemsDialog(itemsArr);
                        } catch (JSONException ex) {
                            e.printStackTrace();
                            Toast.makeText(context, "Error parsing order details", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                error -> {
                    Log.e("OrdersAdapter", "Error: " + error.getMessage());
                    error.printStackTrace();
                    Toast.makeText(context, "Failed to load order details", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(context).add(request);
    }

    private void showOrderItemsDialog(JSONArray itemsArr) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Order Details");

        // Build the message content
        StringBuilder message = new StringBuilder();
        double total = 0;

        try {
            for (int i = 0; i < itemsArr.length(); i++) {
                JSONObject item = itemsArr.getJSONObject(i);
                String name = item.getString("name");
                int quantity = item.getInt("quantity");
                double price = item.getDouble("unit_price");
                double itemTotal = quantity * price;
                total += itemTotal;

                message.append(quantity).append("x ").append(name)
                        .append(" - $").append(String.format("%.2f", itemTotal))
                        .append("\n");
            }

            message.append("\nTotal: $").append(String.format("%.2f", total));
        } catch (JSONException e) {
            message.append("Error displaying items");
            e.printStackTrace();
        }

        builder.setMessage(message.toString());
        builder.setPositiveButton("CLOSE", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        MaterialButton btnConfirm, btnCancel;
        TextInputLayout tilOrderStatus;
        MaterialAutoCompleteTextView dropdownOrderStatus;
        android.widget.TextView tvUserName, tvUserPhone, tvOrderItems, tvOrderPrice, tvOrderDate;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserPhone = itemView.findViewById(R.id.tvUserPhone);
            tvOrderItems = itemView.findViewById(R.id.tvOrderItems);
            tvOrderPrice = itemView.findViewById(R.id.tvOrderPrice);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
            btnCancel = itemView.findViewById(R.id.btnCancel);
            tilOrderStatus = itemView.findViewById(R.id.tilOrderStatus);
            dropdownOrderStatus = itemView.findViewById(R.id.dropdownOrderStatus);
        }
    }

    private void updateOrderStatus(Order order, String newStatus) {
        String url = BASE_URL + "/orders/" + order.getId() + "/status";

        JSONObject body = new JSONObject();
        try { body.put("status", newStatus); } catch (JSONException e) { e.printStackTrace(); }

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.PUT, url, body,
                response -> {
                    order.setStatus(newStatus);
                    Toast.makeText(context, "Order → " + newStatus, Toast.LENGTH_SHORT).show();
                    notifyDataSetChanged();
                },
                error -> Toast.makeText(context, "Failed to update: " + newStatus, Toast.LENGTH_SHORT).show()
        );
        Volley.newRequestQueue(context).add(req);
    }

    private void cancelOrder(Order order) {
        String url = BASE_URL + "/orders/" + order.getId() + "/cancel";

        StringRequest req = new StringRequest(Request.Method.DELETE, url,
                response -> {
                    orderList.remove(order);
                    Toast.makeText(context, "Order cancelled", Toast.LENGTH_SHORT).show();
                    notifyDataSetChanged();
                },
                error -> Toast.makeText(context, "Failed to cancel", Toast.LENGTH_SHORT).show()
        );
        Volley.newRequestQueue(context).add(req);
    }
}