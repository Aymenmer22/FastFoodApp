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
import com.fastfood.app.activities.client.HomeClientActivity;
import com.fastfood.app.models.Client;
import com.fastfood.app.network.ApiClient;
import com.fastfood.app.network.ApiService;
import com.fastfood.app.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNom, etPrenom, etEmail, etTelephone, etPassword, etAdresse;
    private Button btnRegister;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        apiService = ApiClient.getApiService();

        etNom = findViewById(R.id.etRegNom);
        etPrenom = findViewById(R.id.etRegPrenom);
        etEmail = findViewById(R.id.etRegEmail);
        etTelephone = findViewById(R.id.etRegTelephone);
        etPassword = findViewById(R.id.etRegPassword);
        etAdresse = findViewById(R.id.etRegAdresse);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressRegister);

        TextView tvLogin = findViewById(R.id.tvGoToLogin);
        tvLogin.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telephone = etTelephone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String adresse = etAdresse.getText().toString().trim();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Le mot de passe doit contenir au moins 6 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            createClientOnServer(user.getUid(), nom, prenom, email, telephone, adresse);
                        }
                    } else {
                        setLoading(false);
                        Toast.makeText(this, "Echec d'inscription : " +
                                task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void createClientOnServer(String uid, String nom, String prenom,
                                       String email, String telephone, String adresse) {
        Client client = new Client();
        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail(email);
        client.setTelephone(telephone);
        client.setFirebaseUid(uid);
        client.setAdresse(adresse);

        apiService.createClient(client).enqueue(new Callback<Client>() {
            @Override
            public void onResponse(Call<Client> call, Response<Client> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    Client created = response.body();
                    SessionManager session = new SessionManager(RegisterActivity.this);
                    session.saveUserSession(created.getIdClient(), uid,
                            nom, prenom, email, false);

                    Toast.makeText(RegisterActivity.this, "Compte cree avec succes !",
                            Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, HomeClientActivity.class));
                    finishAffinity();
                } else {
                    String raison = "code " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String message = new org.json.JSONObject(response.errorBody().string())
                                    .optString("message", "");
                            if (!message.isEmpty()) raison = message;
                        }
                    } catch (Exception ignored) {
                    }
                    Toast.makeText(RegisterActivity.this,
                            "Erreur lors de la creation du profil : " + raison,
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Client> call, Throwable t) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this,
                        "Erreur serveur : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}
