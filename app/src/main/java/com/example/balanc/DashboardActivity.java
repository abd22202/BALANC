package com.example.balanc;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.example.balanc.Fragment.DashboardFragment;
import com.example.balanc.Fragment.BudgetsFragment;      // تأكد من وجود هذا الـ Fragment
import com.example.balanc.Fragment.TransactionFragment;
import com.example.balanc.Fragment.SettingsFragment;
import com.example.balanc.databinding.ActivityDashboardBinding;

public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new DashboardFragment())
                    .commit();
        }


        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new DashboardFragment())
                        .commit();
                return true;
            } else if (itemId == R.id.nav_reports) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new BudgetsFragment())
                        .commit();
                return true;
            } else if (itemId == R.id.nav_transactions) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new TransactionFragment())
                        .commit();
                return true;
            } else if (itemId == R.id.nav_settings) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new SettingsFragment())
                        .commit();
                return true;
            }
            return false;
        });
    }
}