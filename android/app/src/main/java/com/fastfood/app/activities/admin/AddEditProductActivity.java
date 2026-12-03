package com.fastfood.app.activities.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.fastfood.app.R;
import com.fastfood.app.models.Categorie;
import com.fastfood.app.models.Produit;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditProductActivity extends AppCompatActivity {

    private TextInputEditText etNom, etDescription, etPrix, etStock;
    private Spinner spinnerCategorie;
    private SwitchMaterial switchDisponible;
    private ImageView ivProductImage;
    private MaterialButton btnSave;
    private ProgressBar progressBar;

    private ApiService apiService;
    private List<Categorie> categories = new ArrayList<>();
    private Long produitId = null;
    private Uri selectedImageUri = null;
    private String currentImageUrl = null;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    ivProductImage.setImageURI(selectedImageUri);
                    ivProductImage.setPadding(0, 0, 0, 0);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        apiService = ApiClient.getApiService();

        etNom = findViewById(R.id.etNom);
        etDescription = findViewById(R.id.etDescription);
        etPrix = findViewById(R.id.etPrix);
        etStock = findViewById(R.id.etStock);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        switchDisponible = findViewById(R.id.switchDisponible);
        ivProductImage = findViewById(R.id.ivProductImage);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        produitId = getIntent().getLongExtra("produit_id", -1);
        if (produitId == -1) produitId = null;

        if (produitId != null) {
            toolbar.setTitle("Modifier le produit");
        }

        ivProductImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> saveProduit());

        loadCategories();
    }

    private void loadCategories() {
        apiService.getAllCategories().enqueue(new Callback<List<Categorie>>() {
            @Override
            public void onResponse(Call<List<Categorie>> call, Response<List<Categorie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categories = response.body();
                    List<String> names = new ArrayList<>();
                    for (Categorie c : categories) {
                        names.add(c.getNomCategorie());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            AddEditProductActivity.this,
                            android.R.layout.simple_spinner_item, names);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerCategorie.setAdapter(adapter);

                    if (produitId != null) {
                        loadProduit();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Categorie>> call, Throwable t) {
                Toast.makeText(AddEditProductActivity.this,
                        "Erreur chargement catégories", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProduit() {
        apiService.getProduitById(produitId).enqueue(new Callback<Produit>() {
            @Override
            public void onResponse(Call<Produit> call, Response<Produit> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Produit p = response.body();
                    etNom.setText(p.getNomProduit());
                    etDescription.setText(p.getDescription());
                    etPrix.setText(String.valueOf(p.getPrix()));
                    etStock.setText(String.valueOf(p.getQuantiteStock()));
                    switchDisponible.setChecked(p.getDisponibilite());
                    currentImageUrl = p.getImageUrl();

                    if (currentImageUrl != null && !currentImageUrl.isEmpty()) {
                        Glide.with(AddEditProductActivity.this)
                                .load(currentImageUrl)
                                .into(ivProductImage);
                        ivProductImage.setPadding(0, 0, 0, 0);
                    }

                    if (p.getCategorie() != null) {
                        for (int i = 0; i < categories.size(); i++) {
                            if (categories.get(i).getIdCategorie().equals(p.getCategorie().getIdCategorie())) {
                                spinnerCategorie.setSelection(i);
                                break;
                            }
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<Produit> call, Throwable t) {
                Toast.makeText(AddEditProductActivity.this,
                        "Erreur chargement produit", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveProduit() {
        String nom = etNom.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String prixStr = etPrix.getText().toString().trim();
        String stockStr = etStock.getText().toString().trim();

        if (nom.isEmpty() || prixStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        if (categories.isEmpty()) {
            Toast.makeText(this, "Aucune catégorie disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        if (selectedImageUri != null) {
            uploadImageThenSave(nom, desc, prixStr, stockStr);
        } else {
            performSave(nom, desc, prixStr, stockStr, currentImageUrl);
        }
    }

    private void uploadImageThenSave(String nom, String desc, String prixStr, String stockStr) {
        StorageReference storageRef = FirebaseStorage.getInstance().getReference()
                .child("produits/" + UUID.randomUUID().toString() + ".jpg");

        storageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot ->
                        storageRef.getDownloadUrl().addOnSuccessListener(uri ->
                                performSave(nom, desc, prixStr, stockStr, uri.toString())))
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Erreur upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void performSave(String nom, String desc, String prixStr, String stockStr, String imageUrl) {
        Produit produit = new Produit();
        produit.setNomProduit(nom);
        produit.setDescription(desc);
        produit.setPrix(Double.parseDouble(prixStr));
        produit.setQuantiteStock(Integer.parseInt(stockStr));
        produit.setDisponibilite(switchDisponible.isChecked());
        produit.setImageUrl(imageUrl);

        Long idCategorie = categories.get(spinnerCategorie.getSelectedItemPosition()).getIdCategorie();

        Callback<Produit> callback = new Callback<Produit>() {
            @Override
            public void onResponse(Call<Produit> call, Response<Produit> response) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(AddEditProductActivity.this,
                            produitId != null ? "Produit modifié" : "Produit ajouté",
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddEditProductActivity.this,
                            "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Produit> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(AddEditProductActivity.this,
                        "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        if (produitId != null) {
            apiService.updateProduit(produitId, produit, idCategorie).enqueue(callback);
        } else {
            apiService.createProduit(produit, idCategorie).enqueue(callback);
        }
    }
}
