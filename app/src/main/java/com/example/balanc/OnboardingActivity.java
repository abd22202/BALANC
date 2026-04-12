package com.example.balanc;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.balanc.databinding.ActivityOnboardingBinding;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        binding.btnGetStarted.setOnClickListener(v -> {

            int selectedId = binding.currencyGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {

                Toast.makeText(this, "الرجاء اختيار العملة", Toast.LENGTH_SHORT).show();

                return;
            }

            RadioButton selectedRadio = findViewById(selectedId);
            String currency = selectedRadio.getText().toString();


            SharedPreferences prefs = getSharedPreferences("MyBalancePrefs", MODE_PRIVATE);
            prefs.edit()
                    .putBoolean("isFirstRun", false).putString("currency", currency).apply();



            startActivity(new Intent(OnboardingActivity.this, DashboardActivity.class));
            finish();
        });
    }
}