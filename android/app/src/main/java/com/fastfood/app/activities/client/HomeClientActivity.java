package com.fastfood.app.activities.client;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.adapters.CategorieAdapter;
import com.fastfood.app.adapters.ProduitAdapter;
import com.fastfood.app.models.Categorie;
import com.fastfood.app.models.Produit;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.Constants;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeClientActivity extends AppCompatActivity {

    private RecyclerView rvCategories, rvProduits;
    private ProgressBar progressHome;
    private TextView tvEmpty;
    private EditText etSearch;
    private ApiService apiService;
    private CategorieAdapter categorieAdapter;
    private ProduitAdapter produitAdapter;
    private List<Produit> allProduits = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_client);

        apiService = ApiClient.getApiService();

        etSearch = findViewById(R.id.etSearch);
        rvCategories = findViewById(R.id.rvCategories);
        rvProduits = findViewById(R.id.rvProduits);
        progressHome = findViewById(R.id.progressHome);
        tvEmpty = findViewById(R.id.tvEmpty);
        TextView tvViewMore = findViewById(R.id.tvViewMore);

        rvCategories.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvProduits.setLayoutManager(new LinearLayoutManager(this));

        categorieAdapter = new CategorieAdapter(this, new ArrayList<>(), categorie -> {
            Intent intent = new Intent(this, ProductListActivity.class);
            intent.putExtra(Constants.EXTRA_CATEGORIE_ID, categorie.getIdCategorie());
            intent.putExtra(Constants.EXTRA_CATEGORIE_NOM, categorie.getNomCategorie());
            startActivity(intent);
        });
        rvCategories.setAdapter(categorieAdapter);

        produitAdapter = new ProduitAdapter(this, new ArrayList<>(), produit -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUIT_ID, produit.getIdProduit());
            startActivity(intent);
        });
        rvProduits.setAdapter(produitAdapter);

        tvViewMore.setOnClickListener(v ->
                startActivity(new Intent(this, ProductListActivity.class)));

        setupSearch();
        setupBottomNav();
        loadCategories();
        loadProduits();
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    produitAdapter.updateList(allProduits);
                } else {
                    apiService.rechercherProduits(query).enqueue(new Callback<List<Produit>>() {
                        @Override
                        public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                produitAdapter.updateList(response.body());
                            }
                        }

                        @Override
                        public void onFailure(Call<List<Produit>> call, Throwable t) {}
                    });
                }
            }
        });
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_orders) {
                startActivity(new Intent(this, OrdersActivity.class));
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

    private void loadCategories() {
        apiService.getAllCategories().enqueue(new Callback<List<Categorie>>() {
            @Override
            public void onResponse(Call<List<Categorie>> call, Response<List<Categorie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categorieAdapter.updateList(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Categorie>> call, Throwable t) {
                Toast.makeText(HomeClientActivity.this,
                        "Erreur chargement categories", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProduits() {
        progressHome.setVisibility(View.VISIBLE);
        apiService.getProduitsDisponibles().enqueue(new Callback<List<Produit>>() {
            @Override
            public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                progressHome.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    allProduits = response.body();
                    produitAdapter.updateList(allProduits);
                    tvEmpty.setVisibility(allProduits.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<Produit>> call, Throwable t) {
                progressHome.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(HomeClientActivity.this,
                        "Erreur connexion serveur", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
