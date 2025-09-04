package com.example.leafymart_admin.Fragments;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.leafymart_admin.Adapter.ProductsAdapter;
import com.example.leafymart_admin.Model.Product;
import com.example.leafymart_admin.R;
import com.example.leafymart_admin.Structure.ApiConfig;
import com.example.leafymart_admin.helper.VolleyMultipartRequest;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductsFragment extends Fragment {

    private Button btnAddProduct;
    private RecyclerView recyclerViewProducts;
    private ProductsAdapter adapter;
    private ArrayList<Product> productList;
    private SwipeRefreshLayout swipeRefreshLayout;

    private Uri selectedImageUri = null;
    private ImageView imgSelectedProductInDialog;

    private int editingPosition = -1;
    private Product editingProduct = null;

    private static final String BASE_URL = ApiConfig.BASE_URL;

    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ActivityResultLauncher<String> pickImageLauncher;

    public ProductsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_explore, container, false);

        btnAddProduct = rootView.findViewById(R.id.btnAddProduct);
        recyclerViewProducts = rootView.findViewById(R.id.recyclerViewProducts);
        swipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout);

        productList = new ArrayList<>();
        adapter = new ProductsAdapter(productList,
                this::confirmDeleteProduct,
                (product, position) -> openAddOrEditProductDialog(product, position));

        recyclerViewProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewProducts.setAdapter(adapter);

        setupPermissionLaunchers();
        setupButtonListeners();
        setupRefreshListener();

        loadProductsFromServer();

        return rootView;
    }

    private void setupPermissionLaunchers() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) openGallery();
                    else Toast.makeText(getContext(), "Permission denied to read storage", Toast.LENGTH_SHORT).show();
                });

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && imgSelectedProductInDialog != null) {
                        selectedImageUri = uri;
                        imgSelectedProductInDialog.setImageURI(uri);
                    }
                });
    }

    private void setupButtonListeners() {
        btnAddProduct.setOnClickListener(v -> {
            editingPosition = -1;
            editingProduct = null;
            openAddOrEditProductDialog(null, -1);
        });
    }

    private void setupRefreshListener() {
        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadProductsFromServer();
            //swipeRefreshLayout.setRefreshing(false);
        });
    }

    private void loadProductsFromServer() {
        String url = BASE_URL + "/products";

        SharedPreferences prefs = requireContext().getSharedPreferences("AdminPrefs", Context.MODE_PRIVATE);
        int loggedInAdminId = prefs.getInt("loggedInAdminId", 0);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    productList.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject productJson = response.getJSONObject(i);
                            int adminId = productJson.optInt("admin_id", 0);

                            if (adminId == loggedInAdminId) {
                                Product product = new Product(
                                        productJson.getInt("id"),
                                        productJson.getString("name"),
                                        productJson.getDouble("price"),
                                        productJson.getString("image_url"),
                                        productJson.optString("category", ""),
                                        productJson.optString("description", ""),
                                        productJson.optInt("total_item", 0),
                                        productJson.optInt("sold", 0),
                                        productJson.optInt("available", 0),
                                        productJson.optInt("admin_id", 0)
                                );
                                productList.add(product);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    adapter.notifyDataSetChanged();
                },
                error -> Toast.makeText(getContext(), "Failed to load products", Toast.LENGTH_SHORT).show()
        );

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void openAddOrEditProductDialog(@Nullable Product productToEdit, int position) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_product, null);

        EditText etName = dialogView.findViewById(R.id.etProductName);
        EditText etPrice = dialogView.findViewById(R.id.etProductPrice);
        EditText etTotalItem = dialogView.findViewById(R.id.etTotalItem);
        EditText etDescription = dialogView.findViewById(R.id.etProductDescription);
        ChipGroup chipGroupCategories = dialogView.findViewById(R.id.chipGroupCategories);
        imgSelectedProductInDialog = dialogView.findViewById(R.id.imgSelectedProduct);

        selectedImageUri = null;

        setupCategoryChips(chipGroupCategories);
        populateDialogFields(productToEdit, etName, etPrice, etTotalItem,
                etDescription, chipGroupCategories, position);
        AlertDialog dialog = createProductDialog(productToEdit, dialogView, etName, etPrice, etTotalItem, etDescription, chipGroupCategories);
        dialog.show();
    }

    private void setupCategoryChips(ChipGroup chipGroupCategories) {
        String[] categoryOptions = {"Indoor", "Outdoor", "Seeds", "Tools"};
        chipGroupCategories.removeAllViews();
        for (String category : categoryOptions) {
            Chip chip = new Chip(getContext());
            chip.setText(category);
            chip.setCheckable(true);
            chipGroupCategories.addView(chip);
        }
    }

    private void populateDialogFields(Product productToEdit, EditText etName, EditText etPrice,
                                      EditText etTotalItem, EditText etDescription,
                                      ChipGroup chipGroupCategories, int position) {
        if (productToEdit != null) {
            etName.setText(productToEdit.getName());
            etPrice.setText(String.valueOf(productToEdit.getPrice()));
            etTotalItem.setText(String.valueOf(productToEdit.getTotalItem()));
            etDescription.setText(productToEdit.getDescription() != null ? productToEdit.getDescription() : "");

            if (productToEdit.getImageUrl() != null && !productToEdit.getImageUrl().isEmpty()) {
                Glide.with(this).load(productToEdit.getImageUrl()).into(imgSelectedProductInDialog);
            }

            if (productToEdit.getCategory() != null && !productToEdit.getCategory().isEmpty()) {
                String[] selectedCats = productToEdit.getCategory().split(",");
                for (int i = 0; i < chipGroupCategories.getChildCount(); i++) {
                    Chip chip = (Chip) chipGroupCategories.getChildAt(i);
                    for (String cat : selectedCats) {
                        if (chip.getText().toString().equalsIgnoreCase(cat.trim())) {
                            chip.setChecked(true);
                        }
                    }
                }
            }

            editingProduct = productToEdit;
            editingPosition = position;
        }
    }

    private AlertDialog createProductDialog(Product productToEdit, View dialogView, EditText etName,
                                            EditText etPrice, EditText etTotalItem, EditText etDescription,
                                            ChipGroup chipGroupCategories) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(productToEdit == null ? "Add New Product" : "Update Product")
                .setView(dialogView)
                .setPositiveButton(productToEdit == null ? "Add" : "Update", null)
                .setNegativeButton("Cancel", (dialog, which) -> {
                    selectedImageUri = null;
                    dialog.dismiss();
                });

        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(d -> {
            imgSelectedProductInDialog.setOnClickListener(v -> checkPermissionAndOpenGallery());

            Button btnPositive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnPositive.setOnClickListener(v -> handleProductSubmission(
                    productToEdit, etName, etPrice, etTotalItem, etDescription, chipGroupCategories, dialog));
        });

        return dialog;
    }

    private void handleProductSubmission(Product productToEdit, EditText etName, EditText etPrice,
                                         EditText etTotalItem, EditText etDescription, ChipGroup chipGroupCategories,
                                         AlertDialog dialog) {
        String name = etName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String totalItemStr = etTotalItem.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (!validateInputs(etName, etPrice, etTotalItem, name, priceStr, totalItemStr)) return;

        double price = Double.parseDouble(priceStr);
        int totalItem = Integer.parseInt(totalItemStr);
        String categoriesCsv = getSelectedCategoriesCsv(chipGroupCategories);

        if (productToEdit == null) {
            if (selectedImageUri == null) {
                Toast.makeText(getContext(), "Please select an image", Toast.LENGTH_SHORT).show();
                return;
            }
            addProductToServer(createNewProduct(name, price, categoriesCsv, description, totalItem), selectedImageUri);
        } else {
            handleProductUpdate(productToEdit, name, price, categoriesCsv, description, totalItem);
        }

        dialog.dismiss();
    }

    private boolean validateInputs(EditText etName, EditText etPrice, EditText etTotalItem,
                                   String name, String priceStr, String totalItemStr) {
        if (TextUtils.isEmpty(name)) {
            etName.setError("Enter product name");
            return false;
        }
        if (TextUtils.isEmpty(priceStr)) {
            etPrice.setError("Enter price");
            return false;
        }
        if (TextUtils.isEmpty(totalItemStr)) {
            etTotalItem.setError("Enter total items");
            return false;
        }
        try {
            Double.parseDouble(priceStr);
            Integer.parseInt(totalItemStr);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private String getSelectedCategoriesCsv(ChipGroup chipGroupCategories) {
        List<String> selectedCategories = new ArrayList<>();
        for (int i = 0; i < chipGroupCategories.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupCategories.getChildAt(i);
            if (chip.isChecked()) {
                selectedCategories.add(chip.getText().toString());
            }
        }
        return TextUtils.join(",", selectedCategories);
    }

    private Product createNewProduct(String name, double price, String categoriesCsv,
                                     String description, int totalItem) {
        SharedPreferences prefs = requireContext().getSharedPreferences("AdminPrefs", Context.MODE_PRIVATE);
        int loggedInAdminId = prefs.getInt("loggedInAdminId", 0);

        return new Product(
                0, name, price, "", categoriesCsv, description,
                totalItem, 0, totalItem, loggedInAdminId
        );
    }

    private void handleProductUpdate(Product productToEdit, String name, double price,
                                     String categoriesCsv, String description, int totalItem) {
        Product updatedProduct = new Product(
                productToEdit.getId(), name, price,
                productToEdit.getImageUrl(), categoriesCsv, description,
                totalItem, productToEdit.getSold(),
                productToEdit.getAvailable(), productToEdit.getAdminId()
        );

        if (selectedImageUri != null) {
            updateProductWithImage(productToEdit.getId(),
                    new Product(
                            productToEdit.getId(), name, price, "", categoriesCsv, description,
                            totalItem, productToEdit.getSold(),
                            productToEdit.getAvailable(), productToEdit.getAdminId()
                    ),
                    selectedImageUri
            );
        } else {
            updateProductOnServer(productToEdit.getId(), updatedProduct);
        }
    }

    private void addProductToServer(Product product, Uri imageUriToUpload) {
        String url = BASE_URL + "/products";

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                Request.Method.POST, url,
                response -> {
                    Toast.makeText(getContext(), "Product added successfully!", Toast.LENGTH_SHORT).show();
                    loadProductsFromServer();
                },
                error -> handleError("AddProductError", "Failed to add product", error)) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("name", product.getName());
                params.put("price", String.valueOf(product.getPrice()));
                params.put("category", product.getCategory());
                params.put("description", product.getDescription());
                params.put("total_item", String.valueOf(product.getTotalItem()));
                params.put("admin_id", String.valueOf(product.getAdminId()));
                return params;
            }

            @Override
            protected Map<String, VolleyMultipartRequest.DataPart> getByteData() {
                Map<String, VolleyMultipartRequest.DataPart> data = new HashMap<>();
                if (imageUriToUpload != null) {
                    try {
                        InputStream iStream = requireContext().getContentResolver().openInputStream(imageUriToUpload);
                        if (iStream != null) {
                            byte[] inputData = getBytes(iStream);
                            if (inputData != null && inputData.length > 0) {
                                String fileName = "product_" + System.currentTimeMillis() + ".jpg";
                                data.put("image", new VolleyMultipartRequest.DataPart(fileName, inputData, "image/jpeg"));
                            }
                        }
                    } catch (IOException e) {
                        Log.e("AddProductVolley", "Error preparing image byte data", e);
                    }
                }
                return data;
            }
        };

        Volley.newRequestQueue(requireContext()).add(multipartRequest);
    }

    private void updateProductWithImage(int productId, Product product, Uri imageUri) {
        String url = BASE_URL + "/products/" + productId;

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                Request.Method.PUT, url,
                response -> {
                    Toast.makeText(getContext(), "Product updated successfully!", Toast.LENGTH_SHORT).show();
                    loadProductsFromServer();
                },
                error -> handleError("UpdateProductError", "Failed to update product", error)) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("name", product.getName());
                params.put("price", String.valueOf(product.getPrice()));
                params.put("category", product.getCategory());
                params.put("description", product.getDescription());
                params.put("total_item", String.valueOf(product.getTotalItem()));
                return params;
            }

            @Override
            protected Map<String, VolleyMultipartRequest.DataPart> getByteData() {
                Map<String, VolleyMultipartRequest.DataPart> data = new HashMap<>();
                if (imageUri != null) {
                    try {
                        InputStream iStream = requireContext().getContentResolver().openInputStream(imageUri);
                        if (iStream != null) {
                            byte[] inputData = getBytes(iStream);
                            if (inputData != null && inputData.length > 0) {
                                String fileName = "product_update_" + System.currentTimeMillis() + ".jpg";
                                data.put("image", new VolleyMultipartRequest.DataPart(fileName, inputData, "image/jpeg"));
                            }
                        }
                    } catch (IOException e) {
                        Log.e("UpdateProductVolley", "Error preparing updated image byte data", e);
                    }
                }
                return data;
            }
        };
        Volley.newRequestQueue(requireContext()).add(multipartRequest);
    }

    private void updateProductOnServer(int productId, Product product) {
        String url = BASE_URL + "/products/" + productId;

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("name", product.getName());
            jsonBody.put("price", product.getPrice());
            jsonBody.put("image_url", product.getImageUrl());
            jsonBody.put("category", product.getCategory());
            jsonBody.put("description", product.getDescription());
            jsonBody.put("total_item", String.valueOf(product.getTotalItem()));
        } catch (JSONException e) {
            Toast.makeText(getContext(), "Error creating request", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, jsonBody,
                response -> {
                    Toast.makeText(getContext(), "Product updated", Toast.LENGTH_SHORT).show();
                    loadProductsFromServer();
                },
                error -> handleError("UpdateError", "Failed to update product", error));

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void handleError(String tag, String message, Object error) {
        String responseBody = "";
        try {
            if (error instanceof com.android.volley.VolleyError) {
                com.android.volley.VolleyError volleyError = (com.android.volley.VolleyError) error;
                if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                    responseBody = new String(volleyError.networkResponse.data, "UTF-8");
                    Log.e(tag, "Server Response: " + responseBody + " (Status: " + volleyError.networkResponse.statusCode + ")");
                }
            }
        } catch (Exception e) {
            Log.e(tag, "Error parsing error response", e);
        }
        Toast.makeText(getContext(), message + ": " + responseBody, Toast.LENGTH_LONG).show();
    }

    private void confirmDeleteProduct(int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton("Delete", (dialog, which) -> deleteProductFromServer(productList.get(position).getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteProductFromServer(int productId) {
        String url = BASE_URL + "/products/" + productId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, null,
                response -> {
                    Toast.makeText(getContext(), "Product deleted", Toast.LENGTH_SHORT).show();
                    loadProductsFromServer();
                },
                error -> handleError("DeleteError", "Failed to delete product", error));

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void checkPermissionAndOpenGallery() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                Manifest.permission.READ_MEDIA_IMAGES :
                Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void openGallery() {
        pickImageLauncher.launch("image/*");
    }

    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        try {
            while ((len = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, len);
            }
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
        return byteBuffer.toByteArray();
    }
}