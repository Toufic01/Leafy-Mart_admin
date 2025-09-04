package com.example.leafymart_admin.Fragments;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.leafymart_admin.Adapter.OrdersAdapter;
import com.example.leafymart_admin.Model.Order;
import com.example.leafymart_admin.R;
import com.example.leafymart_admin.Structure.ApiConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment {

    private RecyclerView recyclerViewOrders;
    private OrdersAdapter adapter;
    private final List<Order> orderList = new ArrayList<>();

    private static final String BASE_URL = ApiConfig.BASE_URL;

    public OrdersFragment() { /* Required empty public constructor */ }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_order, container, false);

        recyclerViewOrders = view.findViewById(R.id.recyclerViewOrders);
        recyclerViewOrders.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new OrdersAdapter(orderList, requireContext());
        recyclerViewOrders.setAdapter(adapter);

        // Set the click listener
        adapter.setOnItemClickListener(this::showOrderDetailsDialog);

        loadOrders();
        return view;
    }

    private void showOrderDetailsDialog(Order order) {
        String url = BASE_URL + "/orders/" + order.getId() + "/items"; // Updated endpoint for items

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray itemsArr = response.getJSONArray("items");

                        // Build order details string
                        StringBuilder details = new StringBuilder();
                        double total = 0;

                        for (int i = 0; i < itemsArr.length(); i++) {
                            JSONObject item = itemsArr.getJSONObject(i);
                            String name = item.getString("name");
                            int quantity = item.getInt("quantity");
                            double price = item.getDouble("unit_price");
                            double itemTotal = quantity * price;
                            total += itemTotal;

                            details.append(quantity).append("x ").append(name)
                                    .append(" - $").append(String.format("%.2f", itemTotal))
                                    .append("\n");
                        }

                        details.append("\nTotal: $").append(String.format("%.2f", total));

                        // Create and show dialog
                        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                        builder.setTitle("Order #" + order.getId() + " Details")
                                .setMessage(details.toString())
                                .setPositiveButton("CLOSE", (dialog, which) -> dialog.dismiss())
                                .show();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Error parsing order details", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(getContext(), "Failed to load order details", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void loadOrders() {
        int adminId = getActivity().getSharedPreferences("AdminPrefs", MODE_PRIVATE)
                .getInt("loggedInAdminId", -1);
        if (adminId == -1) return;

        String url = BASE_URL + "/orders?admin_id=" + adminId; // Filter orders by admin

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray arr = response.getJSONArray("orders");
                        orderList.clear();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject obj = arr.getJSONObject(i);
                            int id = obj.getInt("id");
                            int userId = obj.getInt("user_id");
                            String status = obj.getString("status");
                            String total = "$" + obj.getDouble("total_amount");
                            String date = obj.optString("created_at", "");
                            String userName = "User #" + userId;
                            String userPhone = "-";

                            orderList.add(new Order(id, userName, userPhone, null, total, date, status));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(getContext(), "Failed to load orders: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });

        Volley.newRequestQueue(requireContext()).add(request);
    }

}