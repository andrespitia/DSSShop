package es.ugr.dss.dssshop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import es.ugr.dss.dssshop.api.AdminSession;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.api.ApiErrors;
import es.ugr.dss.dssshop.api.AuthApi;
import es.ugr.dss.dssshop.model.UserInfo;
import okhttp3.Credentials;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AdminLoginActivity extends AppCompatActivity {

    private EditText edtUser, edtPass;
    private TextView txtError;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        edtUser = findViewById(R.id.edtAdminUser);
        edtPass = findViewById(R.id.edtAdminPass);
        txtError = findViewById(R.id.txtAdminError);
        btnLogin = findViewById(R.id.btnAdminLogin);
        Button btnBack = findViewById(R.id.btnAdminLoginBack);

        btnLogin.setOnClickListener(v -> login());
        btnBack.setOnClickListener(v -> finish());
    }

    private void login() {
        String user = edtUser.getText().toString().trim();
        String pass = edtPass.getText().toString();
        if (user.isEmpty() || pass.isEmpty()) {
            showError("Introduce usuario y contraseña");
            return;
        }

        String auth = Credentials.basic(user, pass);
        btnLogin.setEnabled(false);
        txtError.setVisibility(View.GONE);

        ApiClient.create(AuthApi.class).me(auth).enqueue(new Callback<UserInfo>() {
            @Override
            public void onResponse(Call<UserInfo> call, Response<UserInfo> response) {
                btnLogin.setEnabled(true);
                if (!response.isSuccessful() || response.body() == null) {
                    showError(ApiErrors.message(response));
                    return;
                }
                if (!response.body().isAdmin()) {
                    showError("Acceso denegado: '" + user + "' no es personal autorizado (requiere rol ADMIN)");
                    return;
                }
                AdminSession.login(user, auth);
                startActivity(new Intent(AdminLoginActivity.this, AdminActivity.class));
                finish();
            }

            @Override
            public void onFailure(Call<UserInfo> call, Throwable t) {
                btnLogin.setEnabled(true);
                showError("Error de conexión: " + t.getMessage());
            }
        });
    }

    private void showError(String msg) {
        txtError.setText(msg);
        txtError.setVisibility(View.VISIBLE);
    }
}