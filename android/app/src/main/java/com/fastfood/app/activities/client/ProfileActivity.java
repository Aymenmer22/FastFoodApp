package com.fastfood.app.activities.client;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.fastfood.app.R;
import com.fastfood.app.utils.DateUtils;
import com.fastfood.app.activities.LoginActivity;
import com.fastfood.app.models.Client;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone, tvAddress, tvDate;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);

        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvPhone = findViewById(R.id.tvProfilePhone);
        tvAddress = findViewById(R.id.tvProfileAddress);
        tvDate = findViewById(R.id.tvProfileDate);

        Button btnEdit = findViewById(R.id.btnEditProfile);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnEdit.setOnClickListener(v ->
                Toast.makeText(this, "Fonctionnalite a venir", Toast.LENGTH_SHORT).show());

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            sessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finishAffinity();
        });

        setupBottomNav();
        loadProfile();
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavProfile);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeClientActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_orders) {
                startActivity(new Intent(this, OrdersActivity.class));
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                return true;
            }
            return true;
        });
    }

    private void loadProfile() {
        Long userId = sessionManager.getUserId();
        if (userId == null) return;

        ApiService apiService = ApiClient.getApiService();
        apiService.getClientById(userId).enqueue(new Callback<Client>() {
            @Override
            public void onResponse(Call<Client> call, Response<Client> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Client client = response.body();
                    tvName.setText(client.getNomComplet());
                    tvEmail.setText(client.getEmail());
                    tvPhone.setText(client.getTelephone() != null ? client.getTelephone() : "-");
                    tvAddress.setText(client.getAdresse() != null ? client.getAdresse() : "-");
                    tvDate.setText(client.getDateInscription() != null ?
                            DateUtils.format(client.getDateInscription(), false) : "-");
                }
            }

            @Override
            public void onFailure(Call<Client> call, Throwable t) {
                tvName.setText(sessionManager.getNomComplet());
                tvEmail.setText(sessionManager.getEmail());
            }
        });
    }
}
