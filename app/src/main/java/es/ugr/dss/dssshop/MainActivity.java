package es.ugr.dss.dssshop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.ugr.dss.dssshop.adapter.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import es.ugr.dss.dssshop.api.AdminSession;


public class MainActivity extends AppCompatActivity {

    private TextView txtStatus;
    private Button btnCart;
    private ProductAdapter adapter;
    private ShoppingCart cart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cart = ShoppingCart.getInstance(this);
        txtStatus = findViewById(R.id.txtStatus);
        btnCart = findViewById(R.id.btnCart);

        //abrir la pantalla del carrito
        btnCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        Button btnWarehouses = findViewById(R.id.btnWarehouses);
        btnWarehouses.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));

        Button btnAdmin = findViewById(R.id.btnAdmin);
        btnAdmin.setOnClickListener(v -> {
             Class<?> next = AdminSession.isLoggedIn() ? AdminActivity.class : AdminLoginActivity.class;
             startActivity(new Intent(this, next));
        });

        RecyclerView recycler = findViewById(R.id.recyclerProducts);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProductAdapter(product -> {
            if (cart.add(product)) {
                Toast.makeText(this, product.getName() + " añadido al carrito", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No hay más stock de " + product.getName(), Toast.LENGTH_SHORT).show();
            }
            updateCartButton();
        });
        recycler.setAdapter(adapter);

        loadProducts();
    }


    @Override
    protected void onResume() {
        super.onResume();
        updateCartButton();
        loadProducts();
    }

    private void updateCartButton() {
        btnCart.setText("Ver carrito (" + cart.getCount() + ")");
    }


    private void loadProducts() {
        ApiClient.getApiProduct().getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    txtStatus.setText("Error del servidor: HTTP " + response.code());
                    return;
                }
                List<Product> products = response.body();
                if (products.isEmpty()) {
                    txtStatus.setText("No hay productos en el catálogo");
                    return;
                }
                txtStatus.setVisibility(View.GONE);
                adapter.setProducts(products);
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                String msg = "Error de conexión con " + ApiClient.BASE_URL + "\n" + t.getMessage();
                if (!ApiClient.isEmulator()) {
                    msg += "\n\nEn un móvil físico: conéctalo por USB con el servidor arrancado "
                            + "y ejecuta la app desde Android Studio (o 'adb reverse tcp:8080 tcp:8080').";
                }
                txtStatus.setText(msg);
            }
        });
    }
}