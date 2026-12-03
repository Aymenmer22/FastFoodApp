package com.fastfood.app.activities.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.adapters.DetailAchatAdapter;
import com.fastfood.app.models.Achat;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminOrderDetailActivity extends AppCompatActivity {

    private TextView tvOrderNumber, tvDate, tvStatus, tvMode, tvAddress;
    private TextView tvClientName, tvClientEmail, tvClientPhone, tvTotal;
    private RecyclerView recyclerDetails;
    private LinearLayout layoutActions;
    private MaterialButton btnCancel, btnAdvance;
    private ProgressBar progressBar;
    private ApiService apiService;
    private Long achatId;
    private Achat currentAchat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        apiService = ApiClient.getApiService();
        achatId = getIntent().getLongExtra("achat_id", -1);

        tvOrderNumber = findViewById(R.id.tvOrderNumber);
        tvDate = findViewById(R.id.tvDate);
        tvStatus = findViewById(R.id.tvStatus);
        tvMode = findViewById(R.id.tvMode);
        tvAddress = findViewById(R.id.tvAddress);
        tvClientName = findViewById(R.id.tvClientName);
        tvClientEmail = findViewById(R.id.tvClientEmail);
        tvClientPhone = findViewById(R.id.tvClientPhone);
        tvTotal = findViewById(R.id.tvTotal);
        recyclerDetails = findViewById(R.id.recyclerDetails);
        layoutActions = findViewById(R.id.layoutActions);
        btnCancel = findViewById(R.id.btnCancel);
        btnAdvance = findViewById(R.id.btnAdvance);
        progressBar = findViewById(R.id.progressBar);

        recyclerDetails.setLayoutManager(new LinearLayoutManager(this));

        loadOrder();
    }

    private void loadOrder() {
        progressBar.setVisibility(View.VISIBLE);
        apiService.getAchatById(achatId).enqueue(new Callback<Achat>() {
            @Override
            public void onResponse(Call<Achat> call, Response<Achat> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    currentAchat = response.body();
                    displayOrder();
                }
            }

            @Override
            public void onFailure(Call<Achat> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminOrderDetailActivity.this,
                        "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrder() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);

        tvOrderNumber.setText("Commande #" + currentAchat.getIdAchat());
        if (currentAchat.getDateAchat() != null) {
            tvDate.setText("Date: " + sdf.format(currentAchat.getDateAchat()));
        }
        tvStatus.setText("Statut: " + currentAchat.getStatut());
        tvMode.setText("Mode: " + (currentAchat.getModeReception() != null ?
                currentAchat.getModeReception().replace("_", " ") : ""));

        switch (currentAchat.getStatut()) {
            case "EN_PREPARATION": tvStatus.setTextColor(0xFF2980B9); break;
            case "PRETE": tvStatus.setTextColor(0xFFF39C12); break;
            case "LIVREE": tvStatus.setTextColor(0xFF27AE60); break;
            case "ANNULEE": tvStatus.setTextColor(0xFF95A5A6); break;
        }

        if ("LIVRAISON".equals(currentAchat.getModeReception()) && currentAchat.getAdresseLivraison() != null) {
            tvAddress.setVisibility(View.VISIBLE);
            tvAddress.setText("Adresse: " + currentAchat.getAdresseLivraison());
        }

        if (currentAchat.getClient() != null) {
            tvClientName.setText(currentAchat.getClient().getNom() + " " + currentAchat.getClient().getPrenom());
            tvClientEmail.setText(currentAchat.getClient().getEmail());
            tvClientPhone.setText(currentAchat.getClient().getTelephone());
        }

        if (currentAchat.getDetails() != null) {
            DetailAchatAdapter detailAdapter = new DetailAchatAdapter(this, currentAchat.getDetails());
            recyclerDetails.setAdapter(detailAdapter);
        }

        tvTotal.setText(String.format(Locale.FRANCE, "Total: %.2f DA", currentAchat.getMontantTotal()));

        String statut = currentAchat.getStatut();
        if ("EN_PREPARATION".equals(statut) || "PRETE".equals(statut)) {
            layoutActions.setVisibility(View.VISIBLE);

            if ("EN_PREPARATION".equals(statut)) {
                btnAdvance.setText("Marquer prête");
            } else {
                btnAdvance.setText("Marquer livrée");
            }

            btnAdvance.setOnClickListener(v -> advanceOrder());
            btnCancel.setOnClickListener(v -> cancelOrder());
        } else {
            layoutActions.setVisibility(View.GONE);
        }
    }

    private void advanceOrder() {
        String newStatus = "EN_PREPARATION".equals(currentAchat.getStatut()) ? "PRETE" : "LIVREE";
        Map<String, String> body = new HashMap<>();
        body.put("statut", newStatus);
        apiService.changerStatut(achatId, body).enqueue(new Callback<Achat>() {
            @Override
            public void onResponse(Call<Achat> call, Response<Achat> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AdminOrderDetailActivity.this,
                            "Statut mis à jour", Toast.LENGTH_SHORT).show();
                    loadOrder();
                } else {
                    Toast.makeText(AdminOrderDetailActivity.this,
                            "Erreur lors de la mise à jour", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Achat> call, Throwable t) {
                Toast.makeText(AdminOrderDetailActivity.this,
                        "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cancelOrder() {
        new AlertDialog.Builder(this)
                .setTitle("Annuler la commande")
                .setMessage("Voulez-vous vraiment annuler cette commande ? Le stock sera restauré.")
                .setPositiveButton("Annuler la commande", (dialog, which) -> {
                    Map<String, String> cancelBody = new HashMap<>();
                    cancelBody.put("statut", "ANNULEE");
                    apiService.changerStatut(achatId, cancelBody).enqueue(new Callback<Achat>() {
                        @Override
                        public void onResponse(Call<Achat> call, Response<Achat> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(AdminOrderDetailActivity.this,
                                        "Commande annulée", Toast.LENGTH_SHORT).show();
                                loadOrder();
                            }
                        }

                        @Override
                        public void onFailure(Call<Achat> call, Throwable t) {
                            Toast.makeText(AdminOrderDetailActivity.this,
                                    "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Non", null)
                .show();
    }
}
