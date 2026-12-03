package es.ugr.dss.dssshop;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.ugr.dss.dssshop.adapter.AdminProductAdapter;
import es.ugr.dss.dssshop.api.AdminSession;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.api.ApiErrors;
import es.ugr.dss.dssshop.api.ApiProduct;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ProductRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Gestión de productos (solo ADMIN): alta y borrado contra la API. */
public class AdminActivity extends AppCompatActivity {


    private final ApiProduct api = ApiClient.getApiProduct();
    private AdminProductAdapter adapter;
    private EditText edtName, edtPrice, edtStock, edtDescription;
    private TextView txtMsg;
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si alguien abre esta pantalla sin haber pasado por el login, la cerramos
        if (!AdminSession.isLoggedIn()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_admin);

        TextView txtTitle = findViewById(R.id.txtAdminTitle);
        txtTitle.setText("Gestión de productos · " + AdminSession.getUsername());

        edtName = findViewById(R.id.edtName);
        edtPrice = findViewById(R.id.edtPrice);
        edtStock = findViewById(R.id.edtStock);
        edtDescription = findViewById(R.id.edtDescription);

        txtMsg = findViewById(R.id.txtAdminMsg);
        btnAdd = findViewById(R.id.btnAddProduct);
        Button btnLogout = findViewById(R.id.btnLogout);

        RecyclerView recycler = findViewById(R.id.recyclerAdmin);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProductAdapter(this::confirmDelete);
        recycler.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> addProduct());
        btnLogout.setOnClickListener(v -> {
            AdminSession.logout();
            finish();
        });

        loadProducts();
    }

    private void loadProducts() {
        api.getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setProducts(response.body());
                } else {
                    showMessage(ApiErrors.message(response), true);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                showMessage("Error de conexión: " + t.getMessage(), true);
            }
        });
    }

    /** Valida el formulario en la app y envía POST /api/products. */
    private void addProduct() {
        String name = edtName.getText().toString().trim();
        String priceText = edtPrice.getText().toString().trim().replace(',', '.');
        String stockText = edtStock.getText().toString().trim();

        if (name.isEmpty()) { showMessage("El nombre es obligatorio", true); return; }

        double price;
        int stock;
        try {
            price = Double.parseDouble(priceText);
            stock = stockText.isEmpty() ? 0 : Integer.parseInt(stockText);
        } catch (NumberFormatException e) {
            showMessage("Precio o stock no válidos", true);
            return;
        }
        if (price <= 0) { showMessage("El precio debe ser mayor que 0", true); return; }
        if (stock < 0)  { showMessage("El stock no puede ser negativo", true); return; }

        String description = edtDescription.getText().toString().trim();

        ProductRequest request = new ProductRequest(name, price,
                description.isEmpty() ? null : description, stock);



        btnAdd.setEnabled(false);
        api.createProduct(AdminSession.getAuthHeader(), request).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                btnAdd.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    showMessage("Producto añadido: " + response.body().getName()
                            + " (id " + response.body().getId() + ")", false);
                    clearForm();
                    loadProducts();
                } else {
                    showMessage(ApiErrors.message(response), true);
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                btnAdd.setEnabled(true);
                showMessage("Error de conexión: " + t.getMessage(), true);
            }
        });
    }

    /** Pide confirmación antes de borrar. */
    private void confirmDelete(Product p) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar producto")
                .setMessage("¿Eliminar \"" + p.getName() + "\" del catálogo?")
                .setPositiveButton("Eliminar", (d, w) -> deleteProduct(p))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void deleteProduct(Product p) {
        api.deleteProduct(AdminSession.getAuthHeader(), p.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {                       // 204 No Content
                    showMessage("Producto eliminado: " + p.getName(), false);
                    loadProducts();
                } else {
                    showMessage(ApiErrors.message(response), true);  // 401, 403, 404...
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showMessage("Error de conexión: " + t.getMessage(), true);
            }
        });
    }

    private void clearForm() {
        edtName.setText("");
        edtPrice.setText("");
        edtStock.setText("");
        edtDescription.setText("");

    }

    private void showMessage(String msg, boolean error) {
        txtMsg.setText(msg);
        txtMsg.setTextColor(error ? Color.rgb(200, 0, 0) : Color.rgb(0, 130, 0));
        txtMsg.setVisibility(View.VISIBLE);
    }
}