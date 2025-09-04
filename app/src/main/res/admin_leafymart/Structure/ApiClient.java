package com.admin_leafymart.Structure;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;  // <--- Add this import
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class ApiClient {

    private static final String BASE_URL = ApiConfig.BASE_URL; // replace with your Flask server IP and port

    private static ApiClient instance;
    private RequestQueue requestQueue;
    private Context ctx;

    private ApiClient(Context context) {
        ctx = context;
        requestQueue = Volley.newRequestQueue(ctx.getApplicationContext());
    }

    public static synchronized ApiClient getInstance(Context context) {
        if (instance == null) {
            instance = new ApiClient(context);
        }
        return instance;
    }

    public void getProducts(Response.Listener<JSONArray> listener, Response.ErrorListener errorListener) {
        String url = BASE_URL + "/products";
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null, listener, errorListener);
        requestQueue.add(jsonArrayRequest);
    }

    public void addProduct(JSONObject productJson, Response.Listener<JSONObject> listener, Response.ErrorListener errorListener) {
        String url = BASE_URL + "/products";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, productJson, listener, errorListener);
        requestQueue.add(jsonObjectRequest);
    }

    public void updateProduct(int id, JSONObject productJson, Response.Listener<JSONObject> listener, Response.ErrorListener errorListener) {
        String url = BASE_URL + "/products/" + id;
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.PUT, url, productJson, listener, errorListener);
        requestQueue.add(jsonObjectRequest);
    }

    public void deleteProduct(int id, Response.Listener<JSONObject> listener, Response.ErrorListener errorListener) {
        String url = BASE_URL + "/products/" + id;
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.DELETE, url, null, listener, errorListener);
        requestQueue.add(jsonObjectRequest);
    }

    public void updateRatings(Response.Listener<JSONObject> listener, Response.ErrorListener errorListener) {
        String url = BASE_URL + "/products/update_ratings";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, null, listener, errorListener);
        requestQueue.add(jsonObjectRequest);
    }
}
