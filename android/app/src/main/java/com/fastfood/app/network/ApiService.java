package com.fastfood.app.network;

import com.fastfood.app.models.*;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ==================== CLIENTS ====================

    @GET("api/clients")
    Call<List<Client>> getAllClients();

    @GET("api/clients/{id}")
    Call<Client> getClientById(@Path("id") Long id);

    @GET("api/clients/firebase/{uid}")
    Call<Client> getClientByFirebaseUid(@Path("uid") String uid);

    @POST("api/clients")
    Call<Client> createClient(@Body Client client);

    @PUT("api/clients/{id}")
    Call<Client> updateClient(@Path("id") Long id, @Body Client client);

    @GET("api/clients/{id}/commandes")
    Call<List<Achat>> getCommandesClient(@Path("id") Long idClient);

    // ==================== CATEGORIES ====================

    @GET("api/categories")
    Call<List<Categorie>> getAllCategories();

    @GET("api/categories/{id}")
    Call<Categorie> getCategorieById(@Path("id") Long id);

    @POST("api/categories")
    Call<Categorie> createCategorie(@Body Categorie categorie);

    @PUT("api/categories/{id}")
    Call<Categorie> updateCategorie(@Path("id") Long id, @Body Categorie categorie);

    @DELETE("api/categories/{id}")
    Call<Void> deleteCategorie(@Path("id") Long id);

    @GET("api/categories/{id}/produits")
    Call<List<Produit>> getProduitsByCategorie(@Path("id") Long idCategorie);

    // ==================== PRODUITS ====================

    @GET("api/produits")
    Call<List<Produit>> getAllProduits();

    @GET("api/produits/disponibles")
    Call<List<Produit>> getProduitsDisponibles();

    @GET("api/produits/{id}")
    Call<Produit> getProduitById(@Path("id") Long id);

    @GET("api/produits/categorie/{idCategorie}")
    Call<List<Produit>> getProduitsByCategorieId(@Path("idCategorie") Long idCategorie);

    @GET("api/produits/recherche")
    Call<List<Produit>> rechercherProduits(@Query("nom") String nom);

    @POST("api/produits")
    Call<Produit> createProduit(@Body Produit produit, @Query("idCategorie") Long idCategorie);

    @PUT("api/produits/{id}")
    Call<Produit> updateProduit(@Path("id") Long id, @Body Produit produit,
                                @Query("idCategorie") Long idCategorie);

    @DELETE("api/produits/{id}")
    Call<Void> deleteProduit(@Path("id") Long id);

    @PUT("api/produits/{id}/stock")
    Call<Produit> updateStock(@Path("id") Long id, @Body Map<String, Integer> body);

    @GET("api/produits/stock-faible")
    Call<List<Produit>> getProduitsStockFaible(@Query("seuil") int seuil);

    // ==================== ACHATS (COMMANDES) ====================

    @GET("api/achats")
    Call<List<Achat>> getAllAchats();

    @GET("api/achats/{id}")
    Call<Achat> getAchatById(@Path("id") Long id);

    @GET("api/achats/{id}/details")
    Call<List<DetailAchat>> getDetailsAchat(@Path("id") Long idAchat);

    @GET("api/achats/statut/{statut}")
    Call<List<Achat>> getAchatsByStatut(@Path("statut") String statut);

    @GET("api/achats/client/{idClient}")
    Call<List<Achat>> getAchatsByClient(@Path("idClient") Long idClient);

    @POST("api/achats")
    Call<Achat> creerCommande(@Body AchatRequest request);

    @PUT("api/achats/{id}/statut")
    Call<Achat> changerStatut(@Path("id") Long id, @Body Map<String, String> body);

    @PUT("api/achats/{id}/annuler")
    Call<Achat> annulerCommande(@Path("id") Long id, @Query("idClient") Long idClient);

    // ==================== VENTES ====================

    @GET("api/ventes")
    Call<List<Vente>> getAllVentes();

    @GET("api/ventes/{id}")
    Call<Vente> getVenteById(@Path("id") Long id);

    @GET("api/ventes/periode")
    Call<List<Vente>> getVentesParPeriode(@Query("debut") String debut,
                                          @Query("fin") String fin);

    @PUT("api/ventes/{id}/paiement")
    Call<Vente> confirmerPaiement(@Path("id") Long id);

    @GET("api/ventes/statistiques")
    Call<StatistiquesDTO> getStatistiques();
}
