package com.admin_leafymart.Activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.admin_leafymart.Fragments.ProductsFragment;
import com.admin_leafymart.R;
import com.admin_leafymart.Structure.ApiConfig;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    Button login;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        email = findViewById(R.id.user_email);
        password = findViewById(R.id.user_password);
        login = findViewById(R.id.btn_login);

        login.setOnClickListener(v -> {
            String usr_email = email.getText().toString().trim();
            String usr_password = password.getText().toString().trim();

            if (usr_email.isEmpty() || usr_password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            loginUser(usr_email, usr_password);
        });
    }

    private void loginUser(String usr_email, String usr_password) {
        String url = ApiConfig.BASE_URL + "/login_admin";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", usr_email);
            jsonBody.put("password", usr_password);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    try {
                        boolean success = response.optBoolean("success", false);
                        String message = response.optString("message", "Unknown response");

                        if (success) {
                            Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                            // Save admin ID for later use
                            int adminId = response.optInt("user_id", 0);
                            getSharedPreferences("AdminPrefs", MODE_PRIVATE)
                                    .edit()
                                    .putInt("loggedInAdminId", adminId)
                                    .apply();


                            // Example: Navigate to DashboardActivity after login
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();


                        } else {
                            Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(LoginActivity.this, "Invalid server response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String errMsg = parseVolleyError(error);
                    Toast.makeText(LoginActivity.this, errMsg, Toast.LENGTH_SHORT).show();
                });

        // Add request to queue
        RequestQueue queue = Volley.newRequestQueue(LoginActivity.this);
        queue.add(request);
    }

    private String parseVolleyError(VolleyError error) {
        if (error.networkResponse != null) {
            return "Error: " + error.networkResponse.statusCode;
        } else {
            return "Network error: " + error.getMessage();
        }
    }
}
