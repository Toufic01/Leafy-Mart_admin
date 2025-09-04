package com.example.leafymart_admin.Activities;

import android.annotation.SuppressLint;
import android.content.ComponentCallbacks;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;


import com.example.leafymart_admin.Fragments.OrdersFragment;
import com.example.leafymart_admin.Fragments.ProductsFragment;
import com.example.leafymart_admin.Fragments.ProfileFragment;
import com.example.leafymart_admin.R;
import com.example.leafymart_admin.databinding.ActivityMainBinding;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Fragment currentFragment;
    private ActivityMainBinding binding; // ViewBinding instance

    @SuppressLint("NonConstantResourceId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Initialize ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Handle system bars padding
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize first fragment
        if (savedInstanceState == null) {
            replaceFragment(new ProductsFragment(), false, true);
            currentFragment = new ProductsFragment();
        }

        // Bottom Navigation View setup
        binding.bottomNavView.setBackground(null);
        binding.bottomNavView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment selectedFragment = null;

            if (id == R.id.bottom_products) {
                selectedFragment = new ProductsFragment();
            } else if (id == R.id.bottom_order) {
                selectedFragment = new OrdersFragment();
            } //else if (id == R.id.bottom_messages) {
               // startActivity(new Intent(this, ChatActivity.class));
               // return true;
           // }
                else if (id == R.id.bottom_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null && !selectedFragment.getClass().equals(currentFragment.getClass())) {
                boolean isForward = isForwardNavigation(selectedFragment);
                replaceFragment(selectedFragment, true, isForward);
                currentFragment = selectedFragment;
            }
            return true;
        });

    }

    // Replace fragment with animations
    private void replaceFragment(Fragment fragment, boolean addToBackStack, boolean isForward) {
        androidx.fragment.app.FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        if (isForward) {
            transaction.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left);
        } else {
            transaction.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right);
        }

        transaction.replace(R.id.frame_layout, fragment);

        if (addToBackStack) {
            transaction.addToBackStack(fragment.getClass().getSimpleName());
        }

        transaction.commit();
    }

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            super.onBackPressed();
        }
    }

    // Determine forward navigation order
    private boolean isForwardNavigation(Fragment newFragment) {
        List<? extends Class<? extends ComponentCallbacks>> fragmentOrder = Arrays.asList(
                ProductsFragment.class,
                OrdersFragment.class,
               // ChatActivity.class,
                ProductsFragment.class
        );

        int currentIndex = fragmentOrder.indexOf(currentFragment.getClass());
        int newIndex = fragmentOrder.indexOf(newFragment.getClass());

        return newIndex > currentIndex;
    }
}
