package com.fastfood.app.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.adapters.AdminOrderAdapter;
import com.fastfood.app.models.Achat;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageOrdersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminOrderAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private ApiService apiService;
    private List<Achat> allOrders = new ArrayList<>();
    private String currentFilter = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_orders);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        apiService = ApiClient.getApiService();
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminOrderAdapter(order -> {
            Intent intent = new Intent(this, AdminOrderDetailActivity.class);
            intent.putExtra("achat_id", order.getIdAchat());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 1: currentFilter = "EN_PREPARATION"; break;
                    case 2: currentFilter = "PRETE"; break;
                    case 3: currentFilter = "LIVREE"; break;
                    case 4: currentFilter = "ANNULEE"; break;
                    default: currentFilter = null; break;
                }
                applyFilter();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        loadOrders();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        apiService.getAllAchats().enqueue(new Callback<List<Achat>>() {
            @Override
            public void onResponse(Call<List<Achat>> call, Response<List<Achat>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    allOrders = response.body();
                    applyFilter();
                }
            }

            @Override
            public void onFailure(Call<List<Achat>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ManageOrdersActivity.this,
                        "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter() {
        List<Achat> filtered;
        if (currentFilter == null) {
            filtered = allOrders;
        } else {
            filtered = new ArrayList<>();
            for (Achat a : allOrders) {
                if (currentFilter.equals(a.getStatut())) {
                    filtered.add(a);
                }
            }
        }
        adapter.setOrders(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
