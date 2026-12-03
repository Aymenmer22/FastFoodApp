package com.fastfood.app.adapters;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.models.Vente;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VenteAdapter extends RecyclerView.Adapter<VenteAdapter.ViewHolder> {

    private List<Vente> ventes = new ArrayList<>();
    private OnVenteClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);

    public interface OnVenteClickListener {
        void onVenteClick(Vente vente);
    }

    public VenteAdapter(OnVenteClickListener listener) {
        this.listener = listener;
    }

    public void setVentes(List<Vente> ventes) {
        this.ventes = ventes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vente, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Vente vente = ventes.get(position);

        holder.tvVenteId.setText("Vente #" + vente.getIdVente());

        if (vente.getAchat() != null) {
            holder.tvVenteOrderRef.setText("Commande #" + vente.getAchat().getIdAchat());
        }

        if (vente.getDateVente() != null) {
            holder.tvVenteDate.setText(dateFormat.format(vente.getDateVente()));
        }

        holder.tvVenteMontant.setText(String.format(Locale.FRANCE, "%.2f DA", vente.getMontantTotal()));

        boolean isPaid = "PAYE".equals(vente.getStatutPaiement());
        holder.tvVenteStatut.setText(isPaid ? "Payé" : "En attente");
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(24f);
        bg.setColor(isPaid ? Color.parseColor("#27AE60") : Color.parseColor("#F39C12"));
        holder.tvVenteStatut.setBackground(bg);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onVenteClick(vente);
        });
    }

    @Override
    public int getItemCount() {
        return ventes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvVenteId, tvVenteOrderRef, tvVenteDate, tvVenteMontant, tvVenteStatut;

        ViewHolder(View view) {
            super(view);
            tvVenteId = view.findViewById(R.id.tvVenteId);
            tvVenteOrderRef = view.findViewById(R.id.tvVenteOrderRef);
            tvVenteDate = view.findViewById(R.id.tvVenteDate);
            tvVenteMontant = view.findViewById(R.id.tvVenteMontant);
            tvVenteStatut = view.findViewById(R.id.tvVenteStatut);
        }
    }
}
