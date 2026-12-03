package com.fastfood.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.models.DetailAchat;

import java.util.List;

public class DetailAchatAdapter extends RecyclerView.Adapter<DetailAchatAdapter.ViewHolder> {

    private final Context context;
    private final List<DetailAchat> details;

    public DetailAchatAdapter(Context context, List<DetailAchat> details) {
        this.context = context;
        this.details = details;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_detail_achat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DetailAchat detail = details.get(position);

        String nomProduit = detail.getProduit() != null ? detail.getProduit().getNomProduit() : "Produit";
        holder.tvNom.setText(nomProduit);
        holder.tvQuantite.setText("x" + detail.getQuantite());
        holder.tvPrixUnit.setText(String.format("%.0f DA", detail.getPrixUnitaire()));
        holder.tvSousTotal.setText(String.format("%.0f DA", detail.getSousTotal()));
    }

    @Override
    public int getItemCount() {
        return details.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNom, tvQuantite, tvPrixUnit, tvSousTotal;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tvDetailNom);
            tvQuantite = itemView.findViewById(R.id.tvDetailQuantite);
            tvPrixUnit = itemView.findViewById(R.id.tvDetailPrixUnit);
            tvSousTotal = itemView.findViewById(R.id.tvDetailSousTotal);
        }
    }
}
