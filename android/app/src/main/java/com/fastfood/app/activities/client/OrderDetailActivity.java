package com.fastfood.app.activities.client;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.utils.DateUtils;
import com.fastfood.app.adapters.DetailAchatAdapter;
import com.fastfood.app.models.Achat;
import com.fastfood.app.models.DetailAchat;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.Constants;
import com.fastfood.app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvOrderNumber, tvOrderStatus, tvOrderDate, tvOrderMode,
            tvOrderAddress, tvOrderTotal;
    private RecyclerView rvOrderDetails;
    private Button btnCancelOrder;
    private ApiService apiService;
    private SessionManager sessionManager;
    private Long achatId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        apiService = ApiClient.getApiService();
        sessionManager = new SessionManager(this);

        tvOrderNumber = findViewById(R.id.tvOrderNumber);
        tvOrderStatus = findViewById(R.id.tvOrderStatus);
        tvOrderDate = findViewById(R.id.tvOrderDate);
        tvOrderMode = findViewById(R.id.tvOrderMode);
        tvOrderAddress = findViewById(R.id.tvOrderAddress);
        tvOrderTotal = findViewById(R.id.tvOrderTotal);
        rvOrderDetails = findViewById(R.id.rvOrderDetails);
        btnCancelOrder = findViewById(R.id.btnCancelOrder);

        findViewById(R.id.btnBackOrderDetail).setOnClickListener(v -> finish());

        rvOrderDetails.setLayoutManager(new LinearLayoutManager(this));
        rvOrderDetails.setAdapter(new DetailAchatAdapter(this, new ArrayList<>()));

        achatId = getIntent().getLongExtra(Constants.EXTRA_ACHAT_ID, -1);
        if (achatId != -1) {
            loadOrder();
        }

        btnCancelOrder.setOnClickListener(v -> confirmCancel());
    }

    private void loadOrder() {
        apiService.getAchatById(achatId).enqueue(new Callback<Achat>() {
            @Override
            public void onResponse(Call<Achat> call, Response<Achat> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displayOrder(response.body());
                    loadDetails();
                }
            }

            @Override
            public void onFailure(Call<Achat> call, Throwable t) {
                Toast.makeText(OrderDetailActivity.this,
                        "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrder(Achat achat) {
        tvOrderNumber.setText("Commande #" + achat.getIdAchat());
        tvOrderDate.setText(DateUtils.format(achat.getDateAchat(), true));
        tvOrderTotal.setText(String.format("%.2f DA", achat.getMontantTotal()));

        String statut = achat.getStatut();
        tvOrderStatus.setText(getStatutLabel(statut));
        tvOrderStatus.getBackground().setTint(getStatutColor(statut));

        String mode = Constants.MODE_LIVRAISON.equals(achat.getModeReception())
                ? "Livraison a domicile" : "Retrait au restaurant";
        tvOrderMode.setText("Mode : " + mode);

        if (achat.getAdresseLivraison() != null && !achat.getAdresseLivraison().isEmpty()) {
            tvOrderAddress.setText("Adresse : " + achat.getAdresseLivraison());
            tvOrderAddress.setVisibility(View.VISIBLE);
        }

        btnCancelOrder.setVisibility(
                Constants.STATUT_EN_PREPARATION.equals(statut) ? View.VISIBLE : View.GONE);
    }

    private void loadDetails() {
        apiService.getDetailsAchat(achatId).enqueue(new Callback<List<DetailAchat>>() {
            @Override
            public void onResponse(Call<List<DetailAchat>> call, Response<List<DetailAchat>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    rvOrderDetails.setAdapter(new DetailAchatAdapter(OrderDetailActivity.this, response.body()));
                }
            }

            @Override
            public void onFailure(Call<List<DetailAchat>> call, Throwable t) {}
        });
    }

    private void confirmCancel() {
        new AlertDialog.Builder(this)
                .setTitle("Annuler la commande")
                .setMessage("Voulez-vous vraiment annuler cette commande ?")
                .setPositiveButton("Oui", (dialog, which) -> cancelOrder())
                .setNegativeButton("Non", null)
                .show();
    }

    private void cancelOrder() {
        Long idClient = sessionManager.getUserId();
        if (idClient == null) return;

        apiService.annulerCommande(achatId, idClient).enqueue(new Callback<Achat>() {
            @Override
            public void onResponse(Call<Achat> call, Response<Achat> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(OrderDetailActivity.this,
                            "Commande annulee", Toast.LENGTH_SHORT).show();
                    loadOrder();
                } else {
                    Toast.makeText(OrderDetailActivity.this,
                            "Impossible d'annuler cette commande", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Achat> call, Throwable t) {
                Toast.makeText(OrderDetailActivity.this,
                        "Erreur serveur", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getStatutLabel(String statut) {
        if (statut == null) return "";
        switch (statut) {
            case Constants.STATUT_EN_PREPARATION: return "En preparation";
            case Constants.STATUT_PRETE: return "Prete";
            case Constants.STATUT_LIVREE: return "Livree";
            case Constants.STATUT_ANNULEE: return "Annulee";
            default: return statut;
        }
    }

    private int getStatutColor(String statut) {
        if (statut == null) return Color.GRAY;
        switch (statut) {
            case Constants.STATUT_EN_PREPARATION: return Color.parseColor("#3498DB");
            case Constants.STATUT_PRETE: return Color.parseColor("#F39C12");
            case Constants.STATUT_LIVREE: return Color.parseColor("#27AE60");
            case Constants.STATUT_ANNULEE: return Color.parseColor("#E74C3C");
            default: return Color.GRAY;
        }
    }
}
