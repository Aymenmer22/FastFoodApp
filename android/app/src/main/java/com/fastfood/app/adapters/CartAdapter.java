package com.fastfood.app.adapters;

import android.content.Context;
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
import com.fastfood.app.models.CartItem;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private final Context context;
    private final List<CartItem> cartItems;
    private final OnCartActionListener listener;

    public interface OnCartActionListener {
        void onQuantityChanged(int position, int newQuantity);
        void onItemRemoved(int position);
    }

    public CartAdapter(Context context, List<CartItem> cartItems, OnCartActionListener listener) {
        this.context = context;
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.tvNom.setText(item.getNomProduit());
        holder.tvPrix.setText(String.format("%.0f DA", item.getPrix()));
        holder.tvQuantite.setText(String.valueOf(item.getQuantite()));

        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(context).load(item.getImageUrl()).into(holder.imgProduit);
        }

        holder.btnPlus.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onQuantityChanged(pos, item.getQuantite() + 1);
            }
        });

        holder.btnMoins.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                if (item.getQuantite() > 1) {
                    listener.onQuantityChanged(pos, item.getQuantite() - 1);
                } else {
                    listener.onItemRemoved(pos);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduit;
        TextView tvNom, tvPrix, tvQuantite;
        ImageButton btnPlus, btnMoins;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduit = itemView.findViewById(R.id.imgCartProduit);
            tvNom = itemView.findViewById(R.id.tvCartNom);
            tvPrix = itemView.findViewById(R.id.tvCartPrix);
            tvQuantite = itemView.findViewById(R.id.tvCartQuantite);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMoins = itemView.findViewById(R.id.btnMoins);
        }
    }
}
