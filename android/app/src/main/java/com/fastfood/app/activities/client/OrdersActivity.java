package com.fastfood.app.activities.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.adapters.OrderAdapter;
import com.fastfood.app.models.Achat;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.Constants;
import com.fastfood.app.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private ProgressBar progressOrders;
    private TextView tvNoOrders;
    private OrderAdapter adapter;
    private ApiService apiService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        apiService = ApiClient.getApiService();
        sessionManager = new SessionManager(this);

        rvOrders = findViewById(R.id.rvOrders);
        progressOrders = findViewById(R.id.progressOrders);
        tvNoOrders = findViewById(R.id.tvNoOrders);

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(this, new ArrayList<>(), achat -> {
            Intent intent = new Intent(this, OrderDetailActivity.class);
            intent.putExtra(Constants.EXTRA_ACHAT_ID, achat.getIdAchat());
            startActivity(intent);
        });
        rvOrders.setAdapter(adapter);

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavOrders);
        bottomNav.setSelectedItemId(R.id.nav_orders);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeClientActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return true;
        });
    }

    private void loadOrders() {
        Long idClient = sessionManager.getUserId();
        if (idClient == null) return;

        progressOrders.setVisibility(View.VISIBLE);
        apiService.getAchatsByClient(idClient).enqueue(new Callback<List<Achat>>() {
            @Override
            public void onResponse(Call<List<Achat>> call, Response<List<Achat>> response) {
                progressOrders.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Achat> orders = response.body();
                    adapter.updateList(orders);
                    tvNoOrders.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<Achat>> call, Throwable t) {
                progressOrders.setVisibility(View.GONE);
                Toast.makeText(OrdersActivity.this,
                        "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
