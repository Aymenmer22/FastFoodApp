package com.fastfood.app.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.adapters.AdminProduitAdapter;
import com.fastfood.app.models.Produit;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageProductsActivity extends AppCompatActivity implements AdminProduitAdapter.OnProduitActionListener {

    private RecyclerView recyclerView;
    private AdminProduitAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_products);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        apiService = ApiClient.getApiService();
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProduitAdapter(this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditProductActivity.class);
            startActivity(intent);
        });

        loadProduits();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProduits();
    }

    private void loadProduits() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        apiService.getAllProduits().enqueue(new Callback<List<Produit>>() {
            @Override
            public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Produit> produits = response.body();
                    adapter.setProduits(produits);
                    tvEmpty.setVisibility(produits.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<Produit>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ManageProductsActivity.this,
                        "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEdit(Produit produit) {
        Intent intent = new Intent(this, AddEditProductActivity.class);
        intent.putExtra("produit_id", produit.getIdProduit());
        startActivity(intent);
    }

    @Override
    public void onDelete(Produit produit) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le produit")
                .setMessage("Voulez-vous vraiment supprimer \"" + produit.getNomProduit() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> deleteProduit(produit.getIdProduit()))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteProduit(Long id) {
        apiService.deleteProduit(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ManageProductsActivity.this, "Produit supprimé", Toast.LENGTH_SHORT).show();
                    loadProduits();
                } else {
                    Toast.makeText(ManageProductsActivity.this,
                            "Impossible de supprimer ce produit", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ManageProductsActivity.this,
                        "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
