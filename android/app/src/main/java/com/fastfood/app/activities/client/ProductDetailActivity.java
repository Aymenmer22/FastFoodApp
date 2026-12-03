package com.fastfood.app.activities.client;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.fastfood.app.R;
import com.fastfood.app.models.Produit;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.CartManager;
import com.fastfood.app.utils.Constants;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView imgProduct;
    private TextView tvNom, tvDescription, tvPrix, tvStock, tvQuantite;
    private Button btnAddToCart;
    private int quantite = 1;
    private Produit currentProduit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        imgProduct = findViewById(R.id.imgProductDetail);
        tvNom = findViewById(R.id.tvDetailNom);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvPrix = findViewById(R.id.tvDetailPrix);
        tvStock = findViewById(R.id.tvDetailStock);
        tvQuantite = findViewById(R.id.tvDetailQuantite);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        ImageButton btnBack = findViewById(R.id.btnBackDetail);
        ImageButton btnMoins = findViewById(R.id.btnDetailMoins);
        ImageButton btnPlus = findViewById(R.id.btnDetailPlus);

        btnBack.setOnClickListener(v -> finish());

        btnMoins.setOnClickListener(v -> {
            if (quantite > 1) {
                quantite--;
                tvQuantite.setText(String.valueOf(quantite));
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (currentProduit != null && quantite < currentProduit.getQuantiteStock()) {
                quantite++;
                tvQuantite.setText(String.valueOf(quantite));
            }
        });

        btnAddToCart.setOnClickListener(v -> {
            if (currentProduit != null) {
                CartManager cartManager = new CartManager(this);
                cartManager.addItem(currentProduit, quantite);
                Toast.makeText(this, "Ajout au panier !", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        long produitId = getIntent().getLongExtra(Constants.EXTRA_PRODUIT_ID, -1);
        if (produitId != -1) {
            loadProduit(produitId);
        }
    }

    private void loadProduit(long id) {
        ApiService apiService = ApiClient.getApiService();
        apiService.getProduitById(id).enqueue(new Callback<Produit>() {
            @Override
            public void onResponse(Call<Produit> call, Response<Produit> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentProduit = response.body();
                    displayProduit();
                }
            }

            @Override
            public void onFailure(Call<Produit> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this,
                        "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayProduit() {
        tvNom.setText(currentProduit.getNomProduit());
        tvDescription.setText(currentProduit.getDescription());
        tvPrix.setText(String.format("%.2f DA", currentProduit.getPrix()));

        if (currentProduit.isEnStock()) {
            tvStock.setText("En stock (" + currentProduit.getQuantiteStock() + ")");
            tvStock.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            btnAddToCart.setEnabled(true);
        } else {
            tvStock.setText("Rupture de stock");
            tvStock.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            btnAddToCart.setEnabled(false);
        }

        if (currentProduit.getImageUrl() != null && !currentProduit.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(currentProduit.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(imgProduct);
        }
    }
}
