package es.ugr.dss.dssshop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.model.ShoppingCart;
import es.ugr.dss.dssshop.MainActivity;

/** Pantalla del carrito: líneas, total y botón de compra. */
public class CartActivity extends AppCompatActivity {

    private ShoppingCart cart;
    private CartAdapter adapter;
    private TextView txtTotal, txtEmpty;
    private Button btnCheckout, btnBack;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cart = ShoppingCart.getInstance(this);
        txtTotal = findViewById(R.id.txtTotal);
        txtEmpty = findViewById(R.id.txtEmpty);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnBack = findViewById(R.id.btnBack);

        RecyclerView recycler = findViewById(R.id.recyclerCart);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(cart, this::updateSummary);
            recycler.setAdapter(adapter);

        //compra
        btnCheckout.setOnClickListener(v ->
                startActivity(new Intent(this, CheckoutActivity.class)));
        //regresar a la lidata de productos
        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.refresh();
        updateSummary();
    }

    /** Recalcula el total y activa o desactiva el botón de compra. */
    private void updateSummary() {
        boolean empty = cart.isEmpty();
        txtEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        btnCheckout.setEnabled(!empty);
        txtTotal.setText(String.format(Locale.getDefault(),
                "Total: %.2f €  (%d unidades)", cart.getTotal(), cart.getCount()));
    }
}