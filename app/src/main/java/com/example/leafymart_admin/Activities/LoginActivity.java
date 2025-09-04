package com.example.leafymart_admin.Activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.leafymart_admin.R;
import com.example.leafymart_admin.Structure.ApiConfig;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    Button login;
    private TextView tvForgot;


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

        tvForgot = findViewById(R.id.tv_forgot_password);
        tvForgot.setOnClickListener(v -> showVerifyEmailDialogAdmin());

        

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

    // ---------------- FORGOT PASSWORD ----------------
    private void showVerifyEmailDialogAdmin() {
        final EditText etEmail = new EditText(this);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Verify your email")
                .setView(etEmail)
                .setCancelable(true)
                .setPositiveButton("Verify", (dialog, which) -> {
                    String emailText = etEmail.getText().toString().trim();
                    if (emailText.isEmpty()) {
                        Toast.makeText(this, "Enter email", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    verifyEmailAdmin(emailText, success -> {
                        if (success) showNewPasswordDialogAdmin(emailText);
                        else Toast.makeText(this, "Email not registered", Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showNewPasswordDialogAdmin(String userEmail) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText etNew = new EditText(this);
        etNew.setHint("New password");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);


        final EditText etConfirm = new EditText(this);
        etConfirm.setHint("Confirm password");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);


        layout.addView(etNew);
        layout.addView(etConfirm);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create new password")
                .setView(layout)
                .setCancelable(true)
                .setPositiveButton("Update", (dialog, which) -> {
                    String p1 = etNew.getText().toString();
                    String p2 = etConfirm.getText().toString();
                    if (p1.length() < 6) { Toast.makeText(this, "Password min 6 chars", Toast.LENGTH_SHORT).show(); return; }
                    if (!p1.equals(p2)) { Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show(); return; }

                    updateAdminPassword(userEmail, p1, success -> {
                        if (success) Toast.makeText(this, "Password updated", Toast.LENGTH_LONG).show();
                        else Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // ---------------- NETWORK ----------------
    private void verifyEmailAdmin(String email, java.util.function.Consumer<Boolean> callback) {
        String url = ApiConfig.BASE_URL + "/verify_email_admin"; // <-- correct
        JSONObject body = new JSONObject();
        try { body.put("email", email); } catch (JSONException e) { e.printStackTrace(); callback.accept(false); return; }

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, body,
                response -> callback.accept(response.optBoolean("success", false)),
                error -> { error.printStackTrace(); callback.accept(false); });
        Volley.newRequestQueue(this).add(req);
    }

    private void updateAdminPassword(String email, String newPassword, java.util.function.Consumer<Boolean> callback) {
        String url = ApiConfig.BASE_URL + "/update_password_admin"; // <-- correct
        JSONObject body = new JSONObject();
        try {
            body.put("email", email);
            body.put("new_password", newPassword);
        } catch (JSONException e) { e.printStackTrace(); callback.accept(false); return; }

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, body,
                response -> callback.accept(response.optBoolean("success", false)),
                error -> { error.printStackTrace(); callback.accept(false); });
        Volley.newRequestQueue(this).add(req);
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
