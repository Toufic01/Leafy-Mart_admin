package com.example.leafymart_admin.Activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.leafymart_admin.R;
import com.example.leafymart_admin.Structure.ApiConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class RegisterActivity extends AppCompatActivity {

    EditText username, email, password, retype_password;
    Button submit, btn_already_have_account;
    ImageView profileImage;
    Bitmap bitmap;
    final int IMAGE_REQUEST = 1;
    String REGISTER_URL = ApiConfig.BASE_URL+"/register_admin"; // Change IP

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        username = findViewById(R.id.user_name);
        email = findViewById(R.id.user_email);
        password = findViewById(R.id.user_password);
        retype_password = findViewById(R.id.retype_password);
        submit = findViewById(R.id.btn_login);
        profileImage = findViewById(R.id.profile_image_preview);
        btn_already_have_account = findViewById(R.id.btn_already_have_account);

        // Open gallery for image selection
        profileImage.setOnClickListener(v -> openGallery());

        // Already have account button
        btn_already_have_account.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
        });

        // Register button
        submit.setOnClickListener(v -> registerAdmin());
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri filePath = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), filePath);
                profileImage.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String imageToString(Bitmap bmp) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
        byte[] imageBytes = outputStream.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.NO_WRAP);
    }

    private void registerAdmin() {
        String usr_name = username.getText().toString();
        String usr_email = email.getText().toString();
        String usr_password = password.getText().toString();
        String usr_retype_password = retype_password.getText().toString();

        if (usr_name.isEmpty() || usr_email.isEmpty() || usr_password.isEmpty() || usr_retype_password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!usr_password.equals(usr_retype_password)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (bitmap == null) {
            Toast.makeText(this, "Please select a profile image", Toast.LENGTH_SHORT).show();
            return;
        }

        String encodedImage = imageToString(bitmap);

        JSONObject json = new JSONObject();
        try {
            json.put("name", usr_name);
            json.put("email", usr_email);
            json.put("password", usr_password);
            json.put("profile_image", encodedImage); // ✅ matches Flask key
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, REGISTER_URL, json,
                response -> {
                    try {
                        Toast.makeText(RegisterActivity.this, response.getString("message"), Toast.LENGTH_SHORT).show();

                        // ✅ If registration is successful, go to LoginActivity
                        boolean success = response.optBoolean("success", false);
                        if (success) {
                            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                            startActivity(intent);
                            finish(); // optional, prevents going back to registration
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(RegisterActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
