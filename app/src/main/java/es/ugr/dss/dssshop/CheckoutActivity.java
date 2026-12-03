package es.ugr.dss.dssshop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Locale;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.api.OrderApi;
import es.ugr.dss.dssshop.model.OrderItem;
import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;
import es.ugr.dss.dssshop.model.ShoppingCart;
import okhttp3.Credentials;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


    public class CheckoutActivity extends AppCompatActivity {

        private ShoppingCart cart;
        private EditText edtUsername, edtPassword;
        private TextView txtError;
        private Button btnConfirm;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_checkout);

            cart = ShoppingCart.getInstance(this);
            edtUsername = findViewById(R.id.edtUsername);
            edtPassword = findViewById(R.id.edtPassword);
            txtError = findViewById(R.id.txtError);
            btnConfirm = findViewById(R.id.btnConfirm);
            TextView txtSummary = findViewById(R.id.txtSummary);
            Button btnCancel = findViewById(R.id.btnCancel);

            txtSummary.setText(buildSummary());
            btnConfirm.setOnClickListener(v -> sendOrder());
            btnCancel.setOnClickListener(v -> finish());
        }

        /**lineas que trae el carrito*/
        private String buildSummary() {
            StringBuilder sb = new StringBuilder();
            for (OrderItem ci : cart.getItems()) {
                sb.append(String.format(Locale.getDefault(), "%d × %s  =  %.2f €\n",
                        ci.getQuantity(), ci.getProduct().getName(), ci.getSubtotal()));
            }
            sb.append(String.format(Locale.getDefault(), "\nTotal: %.2f €", cart.getTotal()));
            return sb.toString();
        }

        private void sendOrder() {
            String user = edtUsername.getText().toString().trim();
            String pass = edtPassword.getText().toString();

            if (user.isEmpty() || pass.isEmpty()) {
                showError("Introduce usuario y contraseña");
                return;
            }
            if (cart.isEmpty()) {
                showError("El carrito está vacío");
                return;
            }

            txtError.setVisibility(View.GONE);
            btnConfirm.setEnabled(false);
            btnConfirm.setText("Enviando pedido...");

            String auth = Credentials.basic(user, pass);
            OrderApi api = ApiClient.create(OrderApi.class);

            api.createOrder(auth, OrderRequest.fromCart(cart)).enqueue(new Callback<OrderResponse>() {
                @Override
                public void onResponse(Call<OrderResponse> call, Response<OrderResponse> response) {
                    resetButton();
                    if (response.isSuccessful() && response.body() != null) {
                        orderConfirmed(response.body());
                    } else if (response.code() == 401) {
                        showError("Usuario o contraseña incorrectos");
                    } else {
                        showError(serverMessage(response));
                    }
                }

                @Override
                public void onFailure(Call<OrderResponse> call, Throwable t) {
                    resetButton();
                    showError("Error de conexión: " + t.getMessage());
                }
            });
        }


        private void orderConfirmed(OrderResponse order) {
            cart.clear();
            new AlertDialog.Builder(this)
                    .setTitle("¡Compra realizada!")
                    .setMessage(String.format(Locale.getDefault(),
                            "Pedido nº %d confirmado.\nTotal: %.2f €\nGracias, %s.",
                            order.getId(), order.getTotal(), order.getUsername()))
                    .setCancelable(false)
                    .setPositiveButton("Volver al catálogo", (d, w) -> {
                        //vuelve al caalogo cerrando carrito y checkout
                        Intent intent = new Intent(this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    })
                    .show();
        }


        private String serverMessage(Response<?> response) {
            try {
                if (response.errorBody() != null) {
                    JsonObject json = JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
                    if (json.has("error")) {
                        return json.get("error").getAsString();
                    }
                }
            } catch (Exception ignored) {

            }
            return "No se pudo completar la compra (HTTP " + response.code() + ")";
        }

        private void showError(String msg) {
            txtError.setText(msg);
            txtError.setVisibility(View.VISIBLE);
        }

        private void resetButton() {
            btnConfirm.setEnabled(true);
            btnConfirm.setText("Confirmar y pagar");
        }
    }

