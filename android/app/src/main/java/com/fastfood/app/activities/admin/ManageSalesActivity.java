package com.fastfood.app.activities.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.adapters.VenteAdapter;
import com.fastfood.app.models.Vente;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageSalesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private VenteAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvTotalVentes, tvChiffreAffaires;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_sales);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        apiService = ApiClient.getApiService();
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTotalVentes = findViewById(R.id.tvTotalVentes);
        tvChiffreAffaires = findViewById(R.id.tvChiffreAffaires);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VenteAdapter();
        recyclerView.setAdapter(adapter);

        loadVentes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadVentes();
    }

    private void loadVentes() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        apiService.getAllVentes().enqueue(new Callback<List<Vente>>() {
            @Override
            public void onResponse(Call<List<Vente>> call, Response<List<Vente>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Vente> ventes = response.body();
                    adapter.setVentes(ventes);
                    tvEmpty.setVisibility(ventes.isEmpty() ? View.VISIBLE : View.GONE);

                    tvTotalVentes.setText(String.valueOf(ventes.size()));
                    double total = 0;
                    for (Vente v : ventes) {
                        if (v.getMontantTotal() != null) total += v.getMontantTotal();
                    }
                    tvChiffreAffaires.setText(String.format(Locale.FRANCE, "%.0f DA", total));
                }
            }

            @Override
            public void onFailure(Call<List<Vente>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ManageSalesActivity.this,
                        "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
