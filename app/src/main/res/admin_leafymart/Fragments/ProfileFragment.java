package com.admin_leafymart.Fragments;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.admin_leafymart.Adapter.InvoiceAdapter;
import com.admin_leafymart.R;
import com.admin_leafymart.Structure.ApiConfig;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class ProfileFragment extends Fragment {

    private static final String BASE_URL = ApiConfig.BASE_URL;
    private ImageView ivProfile;
    private TextView tvAdminName, tvAdminEmail, tvTotalOrders, tvTotalEarnings;
    private RecyclerView rvInvoices;
    private Button btnDownloadAll;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        ivProfile = view.findViewById(R.id.ivProfile);
        tvAdminName = view.findViewById(R.id.tvAdminName);
        tvAdminEmail = view.findViewById(R.id.tvAdminEmail);
        tvTotalOrders = view.findViewById(R.id.tvTotalOrders);
        tvTotalEarnings = view.findViewById(R.id.tvTotalEarnings);
        rvInvoices = view.findViewById(R.id.rvInvoices);
        btnDownloadAll = view.findViewById(R.id.btnDownloadAll);

        rvInvoices.setLayoutManager(new LinearLayoutManager(getContext()));

        loadAdminProfile();

        return view;
    }

    private void loadAdminProfile() {
        String url = BASE_URL + "/admin/profile/1"; // replace 1 with dynamic admin id

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                this::handleProfileResponse,
                error -> {
                    error.printStackTrace();
                    Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(requireContext()).add(request);
    }

    @SuppressLint("SetTextI18n")
    private void handleProfileResponse(JSONObject response) {
        try {
            JSONObject admin = response.getJSONObject("admin");
            tvAdminName.setText(admin.getString("username"));
            tvAdminEmail.setText(admin.getString("email"));

            String profileImage = admin.optString("profile_image", "");
            if (!profileImage.isEmpty()) {
                String imageUrl = BASE_URL + profileImage;
                Glide.with(this)
                        .load(imageUrl)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .placeholder(R.drawable.add_image)
                        .error(R.drawable.add_image)
                        .into(ivProfile);
            }

            JSONObject stats = response.getJSONObject("stats");
            tvTotalOrders.setText(String.valueOf(stats.getInt("confirmed_orders")));
            tvTotalEarnings.setText(NumberFormat.getCurrencyInstance(Locale.US).format(stats.getDouble("confirmed_earnings")));

            JSONArray recentOrders = response.getJSONArray("recent_orders");
            List<JSONObject> invoiceList = new ArrayList<>();
            for (int i = 0; i < recentOrders.length(); i++) {
                invoiceList.add(recentOrders.getJSONObject(i));
            }

            InvoiceAdapter adapter = new InvoiceAdapter(invoiceList, this::generateInvoicePDF);
            rvInvoices.setAdapter(adapter);

            btnDownloadAll.setOnClickListener(v -> {
                for (JSONObject order : invoiceList) {
                    generateInvoicePDF(order);
                }
                Toast.makeText(getContext(), "Downloading all invoices", Toast.LENGTH_SHORT).show();
            });

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error parsing profile data", Toast.LENGTH_SHORT).show();
        }
    }

    // --- PDF Generation ---
    private void generateInvoicePDF(JSONObject order) {
        try {
            int orderId = order.getInt("id");
            JSONArray items = order.getJSONArray("items");

            Document document = new Document();
            String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath();
            File file = new File(path, "Invoice_" + orderId + ".pdf");
            PdfWriter.getInstance(document, new FileOutputStream(file));

            document.open();
            document.add(new Paragraph("Invoice #" + orderId));
            document.add(new Paragraph("Status: " + order.getString("status")));
            document.add(new Paragraph("Total Amount: $" + order.getDouble("total_amount")));
            document.add(new Paragraph("Created At: " + order.getString("created_at")));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(3);
            table.addCell("Item Name");
            table.addCell("Quantity");
            table.addCell("Unit Price");

            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                table.addCell(item.getString("name"));
                table.addCell(String.valueOf(item.getInt("quantity")));
                table.addCell("$" + item.getDouble("unit_price"));
            }

            document.add(table);
            document.close();

            Toast.makeText(getContext(), "Invoice #" + orderId + " saved to Downloads", Toast.LENGTH_SHORT).show();

        } catch (JSONException | DocumentException | java.io.IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Failed to generate invoice", Toast.LENGTH_SHORT).show();
        }
    }
}
