package com.fastfood.app.adapters;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.models.Achat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.ViewHolder> {

    private List<Achat> achats = new ArrayList<>();
    private OnOrderClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);

    public interface OnOrderClickListener {
        void onOrderClick(Achat achat);
    }

    public AdminOrderAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    public void setAchats(List<Achat> achats) {
        this.achats = achats;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Achat achat = achats.get(position);

        holder.tvOrderNumber.setText("Commande #" + achat.getIdAchat());

        if (achat.getClient() != null) {
            holder.tvClientName.setText(achat.getClient().getPrenom() + " " + achat.getClient().getNom());
        } else {
            holder.tvClientName.setText("Client");
        }

        if (achat.getDateAchat() != null) {
            holder.tvOrderDate.setText(dateFormat.format(achat.getDateAchat()));
        }

        holder.tvOrderTotal.setText(String.format(Locale.FRANCE, "%.2f DA", achat.getMontantTotal()));
        holder.tvModeReception.setText("LIVRAISON".equals(achat.getModeReception()) ? "Livraison" : "Retrait");

        String statut = achat.getStatut();
        String statusText;
        int statusColor;
        switch (statut) {
            case "PRETE":
                statusText = "Prête";
                statusColor = Color.parseColor("#F39C12");
                break;
            case "LIVREE":
                statusText = "Livrée";
                statusColor = Color.parseColor("#27AE60");
                break;
            case "ANNULEE":
                statusText = "Annulée";
                statusColor = Color.parseColor("#95A5A6");
                break;
            default:
                statusText = "En préparation";
                statusColor = Color.parseColor("#3498DB");
                break;
        }
        holder.tvOrderStatus.setText(statusText);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(24f);
        bg.setColor(statusColor);
        holder.tvOrderStatus.setBackground(bg);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(achat);
        });
    }

    @Override
    public int getItemCount() {
        return achats.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderNumber, tvClientName, tvOrderDate, tvOrderTotal, tvOrderStatus, tvModeReception;
        ImageView ivModeIcon;

        ViewHolder(View view) {
            super(view);
            tvOrderNumber = view.findViewById(R.id.tvOrderNumber);
            tvClientName = view.findViewById(R.id.tvClientName);
            tvOrderDate = view.findViewById(R.id.tvOrderDate);
            tvOrderTotal = view.findViewById(R.id.tvOrderTotal);
            tvOrderStatus = view.findViewById(R.id.tvOrderStatus);
            tvModeReception = view.findViewById(R.id.tvModeReception);
            ivModeIcon = view.findViewById(R.id.ivModeIcon);
        }
    }
}
