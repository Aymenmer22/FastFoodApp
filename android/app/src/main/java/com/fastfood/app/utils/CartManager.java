package com.fastfood.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.fastfood.app.models.CartItem;
import com.fastfood.app.models.Produit;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CartManager {

    private static final String PREF_NAME = "FastFoodCart";
    private static final String KEY_CART = "cart_items";

    private final SharedPreferences prefs;
    private final Gson gson;
    private List<CartItem> cartItems;

    public CartManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        cartItems = loadCart();
    }

    public void addItem(Produit produit, int quantite) {
        for (CartItem item : cartItems) {
            if (item.getProduit().getIdProduit().equals(produit.getIdProduit())) {
                item.setQuantite(item.getQuantite() + quantite);
                saveCart();
                return;
            }
        }
        cartItems.add(new CartItem(produit, quantite));
        saveCart();
    }

    public void removeItem(Long idProduit) {
        cartItems.removeIf(item -> item.getProduit().getIdProduit().equals(idProduit));
        saveCart();
    }

    public void updateQuantity(Long idProduit, int quantite) {
        if (quantite <= 0) {
            removeItem(idProduit);
            return;
        }
        for (CartItem item : cartItems) {
            if (item.getProduit().getIdProduit().equals(idProduit)) {
                item.setQuantite(quantite);
                saveCart();
                return;
            }
        }
    }

    public List<CartItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }

    public double getCartTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getSousTotal();
        }
        return total;
    }

    public int getCartCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantite();
        }
        return count;
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    public void clearCart() {
        cartItems.clear();
        saveCart();
    }

    private void saveCart() {
        String json = gson.toJson(cartItems);
        prefs.edit().putString(KEY_CART, json).apply();
    }

    private List<CartItem> loadCart() {
        String json = prefs.getString(KEY_CART, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<CartItem>>() {}.getType();
        List<CartItem> items = gson.fromJson(json, type);
        return items != null ? items : new ArrayList<>();
    }
}
