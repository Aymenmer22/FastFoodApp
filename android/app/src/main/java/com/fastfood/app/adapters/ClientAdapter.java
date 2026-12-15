package com.fastfood.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.utils.DateUtils;
import com.fastfood.app.models.Client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClientAdapter extends RecyclerView.Adapter<ClientAdapter.ViewHolder> {

    private List<Client> clients = new ArrayList<>();
    private OnClientClickListener listener;

    public interface OnClientClickListener {
        void onClientClick(Client client);
    }

    public ClientAdapter(OnClientClickListener listener) {
        this.listener = listener;
    }

    public void setClients(List<Client> clients) {
        this.clients = clients != null ? clients : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_client, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Client client = clients.get(position);

        String prenom = client.getPrenom() != null ? client.getPrenom() : "";
        String nom = client.getNom() != null ? client.getNom() : "";
        holder.tvClientName.setText((prenom + " " + nom).trim());
        holder.tvClientEmail.setText(client.getEmail() != null ? client.getEmail() : "");
        holder.tvClientPhone.setText(client.getTelephone() != null ? client.getTelephone() : "—");

        if (client.getDateInscription() != null) {
            holder.tvClientDate.setText("Inscrit le " + DateUtils.format(client.getDateInscription(), false));
        } else {
            holder.tvClientDate.setText("");
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClientClick(client);
        });
    }

    @Override
    public int getItemCount() {
        return clients.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvClientName, tvClientEmail, tvClientPhone, tvClientDate;

        ViewHolder(View view) {
            super(view);
            tvClientName = view.findViewById(R.id.tvClientName);
            tvClientEmail = view.findViewById(R.id.tvClientEmail);
            tvClientPhone = view.findViewById(R.id.tvClientPhone);
            tvClientDate = view.findViewById(R.id.tvClientDate);
        }
    }
}
