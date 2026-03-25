package com.example.smartbin_handyapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartbin_handyapp.api.ApiService;
import com.example.smartbin_handyapp.api.RetrofitClient;
import com.example.smartbin_handyapp.models.LoginRequest;
import com.example.smartbin_handyapp.models.LoginResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private ApiService apiService;
    private TextView btnCreateUser;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnCreateUser = findViewById(R.id.btnCreateUser);
        btnCreateUser.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(i);
        });

        apiService = RetrofitClient.getApiService();

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String username = (etEmail.getText() != null) ? etEmail.getText().toString().trim() : "";
        String password = (etPassword.getText() != null) ? etPassword.getText().toString().trim() : "";

        if (username.isEmpty()) {
            tilEmail.setError("Bitte Username/E-Mail eingeben");
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Bitte Passwort eingeben");
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Login...");

        apiService.login(new LoginRequest(username, password))
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");

                        if (response.isSuccessful() && response.body() != null && response.body().token != null) {
                            SharedPreferences sp = getSharedPreferences("auth", MODE_PRIVATE);
                            sp.edit().putString("token", response.body().token).apply();

                            Intent i = new Intent(MainActivity.this, DevicesActivity.class);
                            startActivity(i);
                            finish();
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "Login fehlgeschlagen (" + response.code() + ")",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");
                        Toast.makeText(MainActivity.this,
                                "Netzwerkfehler: " + (t.getMessage() != null ? t.getMessage() : "-"),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
