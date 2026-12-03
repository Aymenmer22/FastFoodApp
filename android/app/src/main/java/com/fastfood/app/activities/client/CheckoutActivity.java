package com.fastfood.app.activities.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.fastfood.app.R;
import com.fastfood.app.models.AchatRequest;
import com.fastfood.app.models.Achat;
import com.fastfood.app.models.CartItem;
import com.fastfood.app.models.DetailAchatRequest;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.CartManager;
import com.fastfood.app.utils.Constants;
import com.fastfood.app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    private RadioGroup rgModeReception;
    private CardView cardAdresse;
    private EditText etAdresse;
    private TextView tvCheckoutItems, tvCheckoutTotal;
    private Button btnConfirm;
    private ProgressBar progressCheckout;
    private CartManager cartManager;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        cartManager = new CartManager(this);
        sessionManager = new SessionManager(this);
        apiService = ApiClient.getApiService();

        rgModeReception = findViewById(R.id.rgModeReception);
        cardAdresse = findViewById(R.id.cardAdresse);
        etAdresse = findViewById(R.id.etAdresseLivraison);
        tvCheckoutItems = findViewById(R.id.tvCheckoutItems);
        tvCheckoutTotal = findViewById(R.id.tvCheckoutTotal);
        btnConfirm = findViewById(R.id.btnConfirmOrder);
        progressCheckout = findViewById(R.id.progressCheckout);

        findViewById(R.id.btnBackCheckout).setOnClickListener(v -> finish());

        rgModeReception.setOnCheckedChangeListener((group, checkedId) -> {
            cardAdresse.setVisibility(
                    checkedId == R.id.rbLivraison ? View.VISIBLE : View.GONE);
        });

        tvCheckoutItems.setText(String.valueOf(cartManager.getCartCount()));
        tvCheckoutTotal.setText(String.format("%.2f DA", cartManager.getCartTotal()));

        btnConfirm.setOnClickListener(v -> confirmOrder());
    }

    private void confirmOrder() {
        String modeReception;
        String adresse = null;

        if (rgModeReception.getCheckedRadioButtonId() == R.id.rbLivraison) {
            modeReception = Constants.MODE_LIVRAISON;
            adresse = etAdresse.getText().toString().trim();
            if (adresse.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer votre adresse de livraison",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            modeReception = Constants.MODE_RETRAIT;
        }

        Long idClient = sessionManager.getUserId();
        if (idClient == null) {
            Toast.makeText(this, "Session expiree", Toast.LENGTH_SHORT).show();
            return;
        }

        List<DetailAchatRequest> details = new ArrayList<>();
        for (CartItem item : cartManager.getCartItems()) {
            details.add(new DetailAchatRequest(
                    item.getProduit().getIdProduit(), item.getQuantite()));
        }

        AchatRequest request = new AchatRequest(idClient, modeReception, adresse, details);

        setLoading(true);
        apiService.creerCommande(request).enqueue(new Callback<Achat>() {
            @Override
            public void onResponse(Call<Achat> call, Response<Achat> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    cartManager.clearCart();
                    Toast.makeText(CheckoutActivity.this,
                            "Commande confirmee !", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(CheckoutActivity.this, OrdersActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(CheckoutActivity.this,
                            "Erreur lors de la commande", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Achat> call, Throwable t) {
                setLoading(false);
                Toast.makeText(CheckoutActivity.this,
                        "Erreur serveur : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressCheckout.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnConfirm.setEnabled(!loading);
    }
}
