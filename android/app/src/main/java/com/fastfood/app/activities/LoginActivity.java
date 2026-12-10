package com.fastfood.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.fastfood.app.R;
import com.fastfood.app.activities.admin.AdminDashboardActivity;
import com.fastfood.app.activities.client.HomeClientActivity;
import com.fastfood.app.models.Client;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.Constants;
import com.fastfood.app.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private ApiService apiService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        apiService = ApiClient.getApiService();
        sessionManager = new SessionManager(this);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressLogin);

        TextView tvRegister = findViewById(R.id.tvGoToRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            fetchClientProfile(user.getUid(), email);
                        }
                    } else {
                        setLoading(false);
                        Toast.makeText(this, "Echec de connexion : " +
                                task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void fetchClientProfile(String uid, String email) {
        apiService.getClientByFirebaseUid(uid).enqueue(new Callback<Client>() {
            @Override
            public void onResponse(Call<Client> call, Response<Client> response) {
                if (response.isSuccessful() && response.body() != null) {
                    setLoading(false);
                    openHome(response.body(), uid, email);
                } else if (response.code() == 400 || response.code() == 404) {
                    createMissingProfile(uid, email);
                } else {
                    setLoading(false);
                    Toast.makeText(LoginActivity.this,
                            "Erreur serveur (code " + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Client> call, Throwable t) {
                setLoading(false);
                Toast.makeText(LoginActivity.this,
                        "Erreur serveur : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // Le compte Firebase existe mais pas la ligne MySQL (base recreee, inscription interrompue...)
    private void createMissingProfile(String uid, String email) {
        FirebaseUser user = mAuth.getCurrentUser();
        String displayName = user != null ? user.getDisplayName() : null;
        String localPart = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;

        Client client = new Client();
        client.setNom(displayName != null && !displayName.trim().isEmpty() ? displayName.trim() : localPart);
        client.setPrenom("Client");
        client.setEmail(email);
        client.setFirebaseUid(uid);

        apiService.createClient(client).enqueue(new Callback<Client>() {
            @Override
            public void onResponse(Call<Client> call, Response<Client> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    openHome(response.body(), uid, email);
                } else {
                    Toast.makeText(LoginActivity.this,
                            "Profil introuvable et creation refusee (email deja utilise par un autre compte ?)",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Client> call, Throwable t) {
                setLoading(false);
                Toast.makeText(LoginActivity.this,
                        "Erreur serveur : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openHome(Client client, String uid, String email) {
        boolean isAdmin = Constants.ADMIN_EMAIL.equalsIgnoreCase(email);

        sessionManager.saveUserSession(
                client.getIdClient(), uid,
                client.getNom(), client.getPrenom(),
                client.getEmail(), isAdmin);

        if (isAdmin) {
            startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
        } else {
            startActivity(new Intent(LoginActivity.this, HomeClientActivity.class));
        }
        finish();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }
}
