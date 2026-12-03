package com.fastfood.app.activities.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.adapters.AdminProduitAdapter;
import com.fastfood.app.models.Produit;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageStockActivity extends AppCompatActivity implements AdminProduitAdapter.OnProduitActionListener {

    private RecyclerView recyclerView;
    private AdminProduitAdapter adapter;
    private ProgressBar progressBar;
    private LinearLayout alertBanner;
    private TextView tvAlertCount;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_stock);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        apiService = ApiClient.getApiService();
        progressBar = findViewById(R.id.progressBar);
        alertBanner = findViewById(R.id.alertBanner);
        tvAlertCount = findViewById(R.id.tvAlertCount);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProduitAdapter(this);
        recyclerView.setAdapter(adapter);

        loadProduits();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProduits();
    }

    private void loadProduits() {
        progressBar.setVisibility(View.VISIBLE);
        apiService.getAllProduits().enqueue(new Callback<List<Produit>>() {
            @Override
            public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Produit> produits = new ArrayList<>(response.body());
                    Collections.sort(produits, (a, b) -> Integer.compare(a.getQuantiteStock(), b.getQuantiteStock()));
                    adapter.setProduits(produits);

                    int lowCount = 0;
                    for (Produit p : produits) {
                        if (p.getQuantiteStock() < 5) lowCount++;
                    }
                    if (lowCount > 0) {
                        alertBanner.setVisibility(View.VISIBLE);
                        tvAlertCount.setText(lowCount + " produit(s) en stock faible (< 5 unités)");
                    } else {
                        alertBanner.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Produit>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ManageStockActivity.this,
                        "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEdit(Produit produit) {
        android.content.Intent intent = new android.content.Intent(this, AddEditProductActivity.class);
        intent.putExtra("produit_id", produit.getIdProduit());
        startActivity(intent);
    }

    @Override
    public void onDelete(Produit produit) {}
}
