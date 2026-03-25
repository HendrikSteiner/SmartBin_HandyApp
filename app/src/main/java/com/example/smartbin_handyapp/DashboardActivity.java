package com.example.smartbin_handyapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartbin_handyapp.api.ApiService;
import com.example.smartbin_handyapp.api.RetrofitClient;
import com.example.smartbin_handyapp.models.FillLevel;
import com.example.smartbin_handyapp.models.Prediction;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;

    private TextView tvDeviceTitle, tvDeviceLocation, tvDeviceStatus, tvError;

    private TextView tvCurrentLabel, tvCurrentMeta;
    private LinearLayout containerLetzteEinwuerfe;
    private TextView btnAlleEinwuerfe;

    private ProgressBar pbPlastic, pbPaper, pbWaste;
    private TextView tvPctPlastic, tvPctPaper, tvPctWaste;

    private int deviceId;
    private String deviceName;
    private String deviceLocation;
    private boolean deviceUp;

    private ApiService apiService;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar ab = getSupportActionBar();
        if (ab != null) {
            ab.setDisplayHomeAsUpEnabled(true);
            ab.setDisplayShowTitleEnabled(false);
        }

        tvDeviceTitle = findViewById(R.id.tvDeviceTitle);
        tvDeviceLocation = findViewById(R.id.tvDeviceLocation);
        tvDeviceStatus = findViewById(R.id.tvDeviceStatus);
        tvError = findViewById(R.id.tvError);

        tvCurrentLabel = findViewById(R.id.tvCurrentLabel);
        tvCurrentMeta = findViewById(R.id.tvCurrentMeta);

        containerLetzteEinwuerfe = findViewById(R.id.containerLetzteEinwuerfe);
        btnAlleEinwuerfe = findViewById(R.id.btnAlleEinwuerfe);

        pbPlastic = findViewById(R.id.pbPlastic);
        pbPaper = findViewById(R.id.pbPaper);
        pbWaste = findViewById(R.id.pbWaste);

        tvPctPlastic = findViewById(R.id.tvPctPlastic);
        tvPctPaper   = findViewById(R.id.tvPctPaper);
        tvPctWaste   = findViewById(R.id.tvPctWaste);

        tvPctPlastic.setText("0%");
        tvPctPaper.setText("0%");
        tvPctWaste.setText("0%");

        Intent intent = getIntent();
        deviceId = intent.getIntExtra("device_id", -1);
        deviceName = intent.getStringExtra("device_name");
        deviceLocation = intent.getStringExtra("device_location");
        deviceUp = intent.getBooleanExtra("device_up", false);

        tvDeviceTitle.setText((deviceName != null ? deviceName : "Device") + " – Dashboard");
        tvDeviceLocation.setText("Standort: " + (deviceLocation != null ? deviceLocation : "-"));
        tvDeviceStatus.setText(deviceUp ? "Status: Online" : "Status: Offline");

        if (deviceId == -1) {
            Toast.makeText(this, "Ungültige Device ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        pbPlastic.setProgress(0);
        pbPaper.setProgress(0);
        pbWaste.setProgress(0);

        tvCurrentLabel.setText("Lade...");
        tvCurrentMeta.setText(" ");

        containerLetzteEinwuerfe.removeAllViews();
        addEmptyMiniRow("Lade...");

        btnAlleEinwuerfe.setOnClickListener(v -> openAllPredictions());

        apiService = RetrofitClient.getApiService();

        loadFillLevelByDevice(deviceId);
        loadLatestPrediction(deviceId);
        loadLastPredictions(deviceId, 5);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void openAllPredictions() {
        Intent i = new Intent(this, AllPredictionsActivity.class);
        i.putExtra("device_id", deviceId);
        i.putExtra("device_name", deviceName);
        i.putExtra("device_location", deviceLocation);
        i.putExtra("device_up", deviceUp);
        startActivity(i);
    }

    private void loadFillLevelByDevice(int deviceId) {
        tvError.setVisibility(View.GONE);

        apiService.getFillLevelByDevice(deviceId).enqueue(new Callback<FillLevel>() {
            @Override
            public void onResponse(Call<FillLevel> call, Response<FillLevel> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateFillLevelUI(response.body());
                } else {
                    showError("Füllstand nicht verfügbar (Code: " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<FillLevel> call, Throwable t) {
                showError("Netzwerkfehler: " + safe(t.getMessage()));
            }
        });
    }

    private void loadLatestPrediction(int deviceId) {
        apiService.getLatestPredictionByDevice(deviceId).enqueue(new Callback<Prediction>() {
            @Override
            public void onResponse(Call<Prediction> call, Response<Prediction> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Prediction p = response.body();
                    tvCurrentLabel.setText(prettyLabel(p.getPredictionLabel()));
                    tvCurrentMeta.setText("Confidence " + formatPercent(p.getConfidence()) + " • #" + p.getId());
                } else if (response.code() == 404) {
                    tvCurrentLabel.setText("Noch kein Einwurf");
                    tvCurrentMeta.setText(" ");
                } else {
                    tvCurrentLabel.setText("Fehler");
                    tvCurrentMeta.setText("Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Prediction> call, Throwable t) {
                tvCurrentLabel.setText("Netzwerkfehler");
                tvCurrentMeta.setText(safe(t.getMessage()));
            }
        });
    }

    private void loadLastPredictions(int deviceId, int limit) {
        apiService.getPredictionsByDevice(deviceId, limit).enqueue(new Callback<List<Prediction>>() {
            @Override
            public void onResponse(Call<List<Prediction>> call, Response<List<Prediction>> response) {
                containerLetzteEinwuerfe.removeAllViews();

                if (response.isSuccessful() && response.body() != null) {
                    List<Prediction> list = response.body();

                    if (list.isEmpty()) {
                        addEmptyMiniRow("Keine Einwürfe");
                        return;
                    }

                    LayoutInflater inflater = LayoutInflater.from(DashboardActivity.this);

                    for (Prediction p : list) {
                        View row = inflater.inflate(R.layout.item_prediction_mini, containerLetzteEinwuerfe, false);

                        TextView tvBadge = row.findViewById(R.id.tvBadge);
                        TextView tvTitle = row.findViewById(R.id.tvTitle);
                        TextView tvMeta = row.findViewById(R.id.tvMeta);

                        String raw = safe(p.getPredictionLabel()).toUpperCase(Locale.US);
                        tvBadge.setText(raw);

                        tvTitle.setText(prettyLabel(p.getPredictionLabel()));
                        tvMeta.setText("Confidence " + formatPercent(p.getConfidence()) + " • #" + p.getId());

                        containerLetzteEinwuerfe.addView(row);
                    }
                } else {
                    addEmptyMiniRow("Fehler (Code: " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Prediction>> call, Throwable t) {
                containerLetzteEinwuerfe.removeAllViews();
                addEmptyMiniRow("Netzwerkfehler: " + safe(t.getMessage()));
            }
        });
    }

    private void addEmptyMiniRow(String message) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View row = inflater.inflate(R.layout.item_prediction_mini, containerLetzteEinwuerfe, false);

        TextView tvBadge = row.findViewById(R.id.tvBadge);
        TextView tvTitle = row.findViewById(R.id.tvTitle);
        TextView tvMeta = row.findViewById(R.id.tvMeta);

        tvBadge.setText("—");
        tvTitle.setText(message);
        tvMeta.setText(" ");

        containerLetzteEinwuerfe.addView(row);
    }

    private void updateFillLevelUI(FillLevel fillLevel) {
        int plastic = clampToPercent(fillLevel.getFillLevelPlastic());
        int paper   = clampToPercent(fillLevel.getFillLevelPaper());
        int waste   = clampToPercent(fillLevel.getFillLevelWaste());

        pbPlastic.setProgress(plastic);
        pbPaper.setProgress(paper);
        pbWaste.setProgress(waste);

        tvPctPlastic.setText(plastic + "%");
        tvPctPaper.setText(paper + "%");
        tvPctWaste.setText(waste + "%");
    }

    private int clampToPercent(double ratio0to1) {
        int pct = (int) Math.round(ratio0to1 * 100.0);
        if (pct < 0) return 0;
        if (pct > 100) return 100;
        return pct;
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private String safe(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    private String prettyLabel(String rawLabel) {
        if (rawLabel == null) return "-";
        String x = rawLabel.trim().toUpperCase(Locale.US);
        switch (x) {
            case "PAPER":   return "Papier";
            case "PLASTIC": return "Plastik";
            case "WASTE":   return "Restmüll";
            case "METAL":   return "Metall";
            default:        return rawLabel;
        }
    }

    private String formatPercent(double confidence0to1) {
        if (confidence0to1 <= 0) return "—";
        int pct = (int) Math.round(confidence0to1 * 100.0);
        return pct + "%";
    }
}
