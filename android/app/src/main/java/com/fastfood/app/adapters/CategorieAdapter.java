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
import com.fastfood.app.models.Categorie;

import java.util.List;

public class CategorieAdapter extends RecyclerView.Adapter<CategorieAdapter.ViewHolder> {

    private final Context context;
    private final List<Categorie> categories;
    private final OnCategorieClickListener listener;
    private int selectedPosition = -1;

    public interface OnCategorieClickListener {
        void onCategorieClick(Categorie categorie);
    }

    public CategorieAdapter(Context context, List<Categorie> categories, OnCategorieClickListener listener) {
        this.context = context;
        this.categories = categories;
        this.listener = listener;
    }

    public void updateList(List<Categorie> newList) {
        this.categories.clear();
        this.categories.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_categorie, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Categorie categorie = categories.get(position);
        holder.tvNom.setText(categorie.getNomCategorie());

        if (categorie.getImageUrl() != null && !categorie.getImageUrl().isEmpty()) {
            Glide.with(context).load(categorie.getImageUrl()).into(holder.imgCategorie);
        }

        holder.itemView.setAlpha(selectedPosition == position ? 1.0f : 0.7f);
        holder.itemView.setOnClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            notifyDataSetChanged();
            listener.onCategorieClick(categorie);
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCategorie;
        TextView tvNom;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCategorie = itemView.findViewById(R.id.imgCategorie);
            tvNom = itemView.findViewById(R.id.tvNomCategorie);
        }
    }
}
