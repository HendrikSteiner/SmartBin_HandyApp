package com.example.smartbin_handyapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartbin_handyapp.api.ApiService;
import com.example.smartbin_handyapp.api.RetrofitClient;
import com.example.smartbin_handyapp.models.Device;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DevicesActivity extends AppCompatActivity {

    private static final String TAG = "DevicesActivity";

    private MaterialToolbar toolbar;

    private RecyclerView rvDevices;
    private DevicesAdapter adapter;
    private ApiService apiService;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_devices);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        rvDevices = findViewById(R.id.rvDevices);
        rvDevices.setLayoutManager(new LinearLayoutManager(this));

        adapter = new DevicesAdapter(new ArrayList<>());
        rvDevices.setAdapter(adapter);

        apiService = RetrofitClient.getApiService();
        loadDevices();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_devices, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Willst du dich wirklich ausloggen?")
                .setNegativeButton("Abbrechen", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Logout", (dialog, which) -> doLogout())
                .show();
    }

    private void doLogout() {
        SharedPreferences sp = getSharedPreferences("auth", MODE_PRIVATE);
        sp.edit().clear().apply();

        Intent i = new Intent(DevicesActivity.this, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void loadDevices() {
        apiService.getAllDevices().enqueue(new Callback<List<Device>>() {
            @Override
            public void onResponse(Call<List<Device>> call, Response<List<Device>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateDevices(response.body());
                } else {
                    Log.w(TAG, "getAllDevices failed, code=" + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Device>> call, Throwable t) {
                Log.e(TAG, "getAllDevices network/unexpected failure", t);
            }
        });
    }
}
