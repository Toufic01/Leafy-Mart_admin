package com.example.leafymart_admin.Fragments;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.leafymart_admin.Activities.SplashActivity;
import com.example.leafymart_admin.R;
import com.example.leafymart_admin.Structure.ApiConfig;
import com.google.android.material.button.MaterialButton;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private static final String BASE_URL = ApiConfig.BASE_URL;
    private static final String TAG = "ProfileFragment";
    private ImageView ivProfile;
    private TextView tvAdminName, tvAdminEmail, tvTotalOrders, tvTotalEarnings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        ivProfile = view.findViewById(R.id.ivProfile);
        tvAdminName = view.findViewById(R.id.tvAdminName);
        tvAdminEmail = view.findViewById(R.id.tvAdminEmail);
        tvTotalOrders = view.findViewById(R.id.tvTotalOrders);
        tvTotalEarnings = view.findViewById(R.id.tvTotalEarnings);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        loadAdminProfile();

        btnLogout.setOnClickListener(v -> logoutAdmin());

        return view;
    }

    private void logoutAdmin() {
        if (getActivity() != null) {
            getActivity().getSharedPreferences("AdminPrefs", MODE_PRIVATE)
                    .edit()
                    .remove("loggedInAdminId")
                    .apply();

            Intent intent = new Intent(getActivity(), SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }

    private void loadAdminProfile() {
        if (getActivity() == null) return;

        int adminId = getActivity().getSharedPreferences("AdminPrefs", MODE_PRIVATE).getInt("loggedInAdminId", -1);
        if (adminId == -1) {
            Toast.makeText(getContext(), "No logged in Admin found", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = BASE_URL + "/admin/profile/" + adminId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                this::handleProfileResponse,
                error -> {
                    Log.e(TAG, "Error loading profile: " + error.getMessage());
                    Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(requireContext()).add(request);
    }

    @SuppressLint("SetTextI18n")
    private void handleProfileResponse(JSONObject response) {
        try {
            Log.d(TAG, "API Response received successfully");

            JSONObject admin = response.getJSONObject("admin");
            tvAdminName.setText(admin.getString("username"));
            tvAdminEmail.setText(admin.getString("email"));

            // Handle profile image
            String profileImage = admin.optString("profile_image", "");
            if (!profileImage.isEmpty() && !profileImage.equals("null")) {
                String imageUrl = ApiConfig.BASE_URL +
                        (profileImage.startsWith("/") ? profileImage : "/" + profileImage);

                Picasso.get()
                        .load(imageUrl)
                        .placeholder(R.drawable.add_image)
                        .error(R.drawable.add_face)
                        .into(ivProfile);
            } else {
                ivProfile.setImageResource(R.drawable.add_face);
            }

            // Handle stats
            JSONObject stats = response.getJSONObject("stats");
            int confirmedOrders = stats.getInt("confirmed_orders");
            double confirmedEarnings = stats.getDouble("confirmed_earnings");

            // Update UI with the actual values from API
            tvTotalOrders.setText(String.valueOf(confirmedOrders));
            tvTotalEarnings.setText(
                    NumberFormat.getCurrencyInstance(Locale.US).format(confirmedEarnings)
            );

            Log.d(TAG, "Displaying - Orders: " + confirmedOrders + ", Earnings: " + confirmedEarnings);

            // Handle recent orders (if needed for future use)
            JSONArray recentOrders = response.getJSONArray("recent_orders");
            List<JSONObject> invoiceList = new ArrayList<>();
            for (int i = 0; i < recentOrders.length(); i++) {
                invoiceList.add(recentOrders.getJSONObject(i));
            }

        } catch (JSONException e) {
            Log.e(TAG, "JSON parsing error: " + e.getMessage());
            Toast.makeText(getContext(), "Error parsing profile data", Toast.LENGTH_SHORT).show();
        }
    }
}