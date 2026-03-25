package com.example.smartbin_handyapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartbin_handyapp.api.ApiService;
import com.example.smartbin_handyapp.api.RetrofitClient;
import com.example.smartbin_handyapp.models.RegisterRequest;
import com.example.smartbin_handyapp.models.RegisterResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilUserName, tilEmail, tilPassword;
    private TextInputEditText etUserName, etEmail, etPassword;
    private MaterialButton btnCreate;
    private TextView btnBackToLogin;

    private ApiService apiService;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilUserName = findViewById(R.id.tilUserName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);

        etUserName = findViewById(R.id.etUserName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnCreate = findViewById(R.id.btnCreate);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        apiService = RetrofitClient.getApiService();

        btnBackToLogin.setOnClickListener(v -> finish());
        btnCreate.setOnClickListener(v -> doRegister());
    }

    private void doRegister() {
        tilUserName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);

        String userName = etUserName.getText() != null ? etUserName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (userName.isEmpty()) { tilUserName.setError("Bitte Username eingeben"); return; }
        if (email.isEmpty()) { tilEmail.setError("Bitte E-Mail eingeben"); return; }
        if (password.isEmpty()) { tilPassword.setError("Bitte Passwort eingeben"); return; }

        btnCreate.setEnabled(false);
        btnCreate.setText("Erstelle...");

        RegisterRequest req = new RegisterRequest(userName, email, password);

        apiService.register(req).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                btnCreate.setEnabled(true);
                btnCreate.setText("Account erstellen");

                if (response.code() == 201 && response.body() != null && response.body().token != null) {
                    SharedPreferences sp = getSharedPreferences("auth", MODE_PRIVATE);
                    sp.edit().putString("token", response.body().token).apply();

                    Intent i = new Intent(RegisterActivity.this, DevicesActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                } else if (response.code() == 409) {
                    Toast.makeText(RegisterActivity.this, "Username existiert bereits", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(RegisterActivity.this, "Registrierung fehlgeschlagen (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                btnCreate.setEnabled(true);
                btnCreate.setText("Account erstellen");
                Toast.makeText(RegisterActivity.this, "Netzwerkfehler: " + (t.getMessage() != null ? t.getMessage() : "-"), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
