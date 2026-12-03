package com.fastfood.app.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.fastfood.app.R;
import com.fastfood.app.activities.LoginActivity;
import com.fastfood.app.models.StatistiquesDTO;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvTotalOrders, tvInPreparation, tvRevenue, tvClients, tvProducts, tvLowStock;
    private ProgressBar progressBar;
    private ApiService apiService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        apiService = ApiClient.getApiService();
        sessionManager = new SessionManager(this);

        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvInPreparation = findViewById(R.id.tvInPreparation);
        tvRevenue = findViewById(R.id.tvRevenue);
        tvClients = findViewById(R.id.tvClients);
        tvProducts = findViewById(R.id.tvProducts);
        tvLowStock = findViewById(R.id.tvLowStock);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.cardManageProducts).setOnClickListener(v ->
                startActivity(new Intent(this, ManageProductsActivity.class)));
        findViewById(R.id.cardManageOrders).setOnClickListener(v ->
                startActivity(new Intent(this, ManageOrdersActivity.class)));
        findViewById(R.id.cardManageClients).setOnClickListener(v ->
                startActivity(new Intent(this, ManageClientsActivity.class)));
        findViewById(R.id.cardManageSales).setOnClickListener(v ->
                startActivity(new Intent(this, ManageSalesActivity.class)));
        findViewById(R.id.cardManageStock).setOnClickListener(v ->
                startActivity(new Intent(this, ManageStockActivity.class)));

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_dashboard);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_products) {
                startActivity(new Intent(this, ManageProductsActivity.class));
                return true;
            } else if (id == R.id.nav_orders) {
                startActivity(new Intent(this, ManageOrdersActivity.class));
                return true;
            } else if (id == R.id.nav_sales) {
                startActivity(new Intent(this, ManageSalesActivity.class));
                return true;
            }
            return id == R.id.nav_dashboard;
        });

        loadStatistiques();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistiques();
    }

    private void loadStatistiques() {
        progressBar.setVisibility(View.VISIBLE);
        apiService.getStatistiques().enqueue(new Callback<StatistiquesDTO>() {
            @Override
            public void onResponse(Call<StatistiquesDTO> call, Response<StatistiquesDTO> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    StatistiquesDTO stats = response.body();
                    tvTotalOrders.setText(String.valueOf(stats.getNombreTotalCommandes()));
                    tvInPreparation.setText(String.valueOf(stats.getCommandesEnPreparation()));
                    tvRevenue.setText(String.format(Locale.FRANCE, "%.0f DA",
                            stats.getChiffreAffairesTotal() != null ? stats.getChiffreAffairesTotal() : 0));
                    tvClients.setText(String.valueOf(stats.getNombreClients()));
                    tvProducts.setText(String.valueOf(stats.getNombreProduits()));
                    tvLowStock.setText(String.valueOf(stats.getProduitsStockFaible()));
                }
            }

            @Override
            public void onFailure(Call<StatistiquesDTO> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminDashboardActivity.this,
                        "Erreur de connexion: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Déconnexion")
                .setIcon(android.R.drawable.ic_menu_close_clear_cancel)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            FirebaseAuth.getInstance().signOut();
            sessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
