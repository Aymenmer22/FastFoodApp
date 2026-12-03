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
import com.fastfood.app.adapters.ProduitAdapter;
import com.fastfood.app.models.Produit;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.Constants;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductListActivity extends AppCompatActivity {

    private RecyclerView rvProductList;
    private ProgressBar progressProducts;
    private ProduitAdapter adapter;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        apiService = ApiClient.getApiService();

        rvProductList = findViewById(R.id.rvProductList);
        progressProducts = findViewById(R.id.progressProducts);
        TextView tvTitle = findViewById(R.id.tvCategoryTitle);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvProductList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProduitAdapter(this, new ArrayList<>(), produit -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUIT_ID, produit.getIdProduit());
            startActivity(intent);
        });
        rvProductList.setAdapter(adapter);

        long categorieId = getIntent().getLongExtra(Constants.EXTRA_CATEGORIE_ID, -1);
        String categorieNom = getIntent().getStringExtra(Constants.EXTRA_CATEGORIE_NOM);

        if (categorieNom != null) {
            tvTitle.setText(categorieNom);
        } else {
            tvTitle.setText("Tous les produits");
        }

        if (categorieId != -1) {
            loadByCategorie(categorieId);
        } else {
            loadAll();
        }
    }

    private void loadByCategorie(long categorieId) {
        progressProducts.setVisibility(View.VISIBLE);
        apiService.getProduitsByCategorieId(categorieId).enqueue(new Callback<List<Produit>>() {
            @Override
            public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                progressProducts.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateList(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Produit>> call, Throwable t) {
                progressProducts.setVisibility(View.GONE);
                Toast.makeText(ProductListActivity.this,
                        "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAll() {
        progressProducts.setVisibility(View.VISIBLE);
        apiService.getProduitsDisponibles().enqueue(new Callback<List<Produit>>() {
            @Override
            public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                progressProducts.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateList(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Produit>> call, Throwable t) {
                progressProducts.setVisibility(View.GONE);
                Toast.makeText(ProductListActivity.this,
                        "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
