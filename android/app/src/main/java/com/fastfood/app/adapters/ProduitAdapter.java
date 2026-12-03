package com.fastfood.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.fastfood.app.R;
import com.fastfood.app.models.Produit;

import java.util.List;

public class ProduitAdapter extends RecyclerView.Adapter<ProduitAdapter.ViewHolder> {

    private final Context context;
    private List<Produit> produits;
    private final OnProduitClickListener listener;

    public interface OnProduitClickListener {
        void onProduitClick(Produit produit);
    }

    public ProduitAdapter(Context context, List<Produit> produits, OnProduitClickListener listener) {
        this.context = context;
        this.produits = produits;
        this.listener = listener;
    }

    public void updateList(List<Produit> newList) {
        this.produits = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_produit, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Produit produit = produits.get(position);
        holder.tvNom.setText(produit.getNomProduit());
        holder.tvDescription.setText(produit.getDescription());
        holder.tvPrix.setText(String.format("%.0f DA", produit.getPrix()));

        if (produit.getImageUrl() != null && !produit.getImageUrl().isEmpty()) {
            Glide.with(context).load(produit.getImageUrl()).into(holder.imgProduit);
        }

        holder.itemView.setOnClickListener(v -> listener.onProduitClick(produit));
    }

    @Override
    public int getItemCount() {
        return produits.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduit;
        TextView tvNom, tvDescription, tvPrix;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduit = itemView.findViewById(R.id.imgProduit);
            tvNom = itemView.findViewById(R.id.tvNomProduit);
            tvDescription = itemView.findViewById(R.id.tvDescriptionProduit);
            tvPrix = itemView.findViewById(R.id.tvPrixProduit);
        }
    }
}
