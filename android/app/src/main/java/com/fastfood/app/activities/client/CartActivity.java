package com.fastfood.app.activities.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fastfood.app.R;
import com.fastfood.app.adapters.CartAdapter;
import com.fastfood.app.models.CartItem;
import com.fastfood.app.utils.CartManager;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    private static final double DELIVERY_CHARGE = 200.0;

    private RecyclerView rvCart;
    private TextView tvCartEmpty, tvSubTotal, tvTotal;
    private LinearLayout layoutTotals;
    private Button btnPlaceOrder;
    private CartManager cartManager;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartManager = new CartManager(this);

        rvCart = findViewById(R.id.rvCart);
        tvCartEmpty = findViewById(R.id.tvCartEmpty);
        tvSubTotal = findViewById(R.id.tvSubTotal);
        tvTotal = findViewById(R.id.tvTotal);
        layoutTotals = findViewById(R.id.layoutTotals);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        findViewById(R.id.btnBackCart).setOnClickListener(v -> finish());

        rvCart.setLayoutManager(new LinearLayoutManager(this));

        btnPlaceOrder.setOnClickListener(v ->
                startActivity(new Intent(this, CheckoutActivity.class)));

        loadCart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        List<CartItem> items = cartManager.getCartItems();

        adapter = new CartAdapter(this, items, new CartAdapter.OnCartActionListener() {
            @Override
            public void onQuantityChanged(int position, int newQuantity) {
                CartItem item = items.get(position);
                cartManager.updateQuantity(item.getProduit().getIdProduit(), newQuantity);
                loadCart();
            }

            @Override
            public void onItemRemoved(int position) {
                CartItem item = items.get(position);
                cartManager.removeItem(item.getProduit().getIdProduit());
                loadCart();
            }
        });
        rvCart.setAdapter(adapter);

        boolean empty = items.isEmpty();
        tvCartEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        layoutTotals.setVisibility(empty ? View.GONE : View.VISIBLE);
        btnPlaceOrder.setVisibility(empty ? View.GONE : View.VISIBLE);

        if (!empty) {
            double subTotal = cartManager.getCartTotal();
            tvSubTotal.setText(String.format("%.2f DA", subTotal));
            tvTotal.setText(String.format("%.2f DA", subTotal + DELIVERY_CHARGE));
        }
    }
}
