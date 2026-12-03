package com.fastfood.app.adapters;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.fastfood.app.R;
import com.fastfood.app.models.Produit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminProduitAdapter extends RecyclerView.Adapter<AdminProduitAdapter.ViewHolder> {

    private List<Produit> produits = new ArrayList<>();
    private OnProduitActionListener listener;

    public interface OnProduitActionListener {
        void onEdit(Produit produit);
        void onDelete(Produit produit);
    }

    public AdminProduitAdapter(OnProduitActionListener listener) {
        this.listener = listener;
    }

    public void setProduits(List<Produit> produits) {
        this.produits = produits;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_produit, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Produit produit = produits.get(position);

        holder.tvProductName.setText(produit.getNomProduit());
        holder.tvProductPrice.setText(String.format(Locale.FRANCE, "%.2f DA", produit.getPrix()));

        if (produit.getCategorie() != null) {
            holder.tvProductCategory.setText(produit.getCategorie().getNomCategorie());
        }

        int stock = produit.getQuantiteStock();
        holder.tvStockBadge.setText("Stock: " + stock);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(24f);
        bg.setColor(stock < 5 ? Color.parseColor("#E84C3D") : Color.parseColor("#27AE60"));
        holder.tvStockBadge.setBackground(bg);

        if (produit.getImageUrl() != null && !produit.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(produit.getImageUrl())
                    .placeholder(R.drawable.bg_rounded_image)
                    .into(holder.ivProductImage);
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(produit);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(produit);
        });
    }

    @Override
    public int getItemCount() {
        return produits.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName, tvProductCategory, tvProductPrice, tvStockBadge;
        ImageButton btnEdit, btnDelete;

        ViewHolder(View view) {
            super(view);
            ivProductImage = view.findViewById(R.id.ivProductImage);
            tvProductName = view.findViewById(R.id.tvProductName);
            tvProductCategory = view.findViewById(R.id.tvProductCategory);
            tvProductPrice = view.findViewById(R.id.tvProductPrice);
            tvStockBadge = view.findViewById(R.id.tvStockBadge);
            btnEdit = view.findViewById(R.id.btnEdit);
            btnDelete = view.findViewById(R.id.btnDelete);
        }
    }
}
