package com.fastfood.app.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.utils.DateUtils;
import com.fastfood.app.models.Achat;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final Context context;
    private final List<Achat> achats;
    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Achat achat);
    }

    public OrderAdapter(Context context, List<Achat> achats, OnOrderClickListener listener) {
        this.context = context;
        this.achats = achats;
        this.listener = listener;
    }

    public void updateList(List<Achat> newList) {
        this.achats.clear();
        this.achats.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Achat achat = achats.get(position);
        holder.tvOrderId.setText("Commande #" + achat.getIdAchat());
        holder.tvOrderDate.setText(DateUtils.format(achat.getDateAchat(), true));
        holder.tvOrderTotal.setText(String.format("%.0f DA", achat.getMontantTotal()));

        int itemCount = achat.getDetails() != null ? achat.getDetails().size() : 0;
        holder.tvOrderItems.setText(itemCount + " article" + (itemCount > 1 ? "s" : ""));

        String statut = achat.getStatut();
        holder.tvOrderStatut.setText(getStatutLabel(statut));
        GradientDrawable bg = (GradientDrawable) holder.tvOrderStatut.getBackground();
        bg.setColor(Color.parseColor(getStatutColor(statut)));

        holder.itemView.setOnClickListener(v -> listener.onOrderClick(achat));
    }

    private String getStatutLabel(String statut) {
        if (statut == null) return "";
        switch (statut) {
            case "EN_PREPARATION": return "En preparation";
            case "PRETE": return "Prete";
            case "LIVREE": return "Livree";
            case "ANNULEE": return "Annulee";
            default: return statut;
        }
    }

    private String getStatutColor(String statut) {
        if (statut == null) return "#95A5A6";
        switch (statut) {
            case "EN_PREPARATION": return "#F39C12";
            case "PRETE": return "#3498DB";
            case "LIVREE": return "#27AE60";
            case "ANNULEE": return "#E74C3C";
            default: return "#95A5A6";
        }
    }

    @Override
    public int getItemCount() {
        return achats.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatut, tvOrderDate, tvOrderItems, tvOrderTotal;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderStatut = itemView.findViewById(R.id.tvOrderStatut);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderItems = itemView.findViewById(R.id.tvOrderItems);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
        }
    }
}
