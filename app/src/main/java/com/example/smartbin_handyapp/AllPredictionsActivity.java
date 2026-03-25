package com.example.smartbin_handyapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartbin_handyapp.api.ApiService;
import com.example.smartbin_handyapp.api.RetrofitClient;
import com.example.smartbin_handyapp.models.Prediction;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AllPredictionsActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;

    private TextView tvAllTitle, tvAllSubtitle, tvAllError;
    private RecyclerView rvPredictions;
    private PieChart pieChart;

    private ApiService apiService;

    private int deviceId;
    private String deviceName;
    private String deviceLocation;
    private boolean deviceUp;

    private PredictionsAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_predictions);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar ab = getSupportActionBar();
        if (ab != null) {
            ab.setDisplayHomeAsUpEnabled(true);
            ab.setDisplayShowTitleEnabled(false);
        }

        tvAllTitle = findViewById(R.id.tvAllTitle);
        tvAllSubtitle = findViewById(R.id.tvAllSubtitle);
        tvAllError = findViewById(R.id.tvAllError);
        rvPredictions = findViewById(R.id.rvPredictions);
        pieChart = findViewById(R.id.pieChart);

        // Intent extras (vom Dashboard)
        Intent intent = getIntent();
        deviceId = intent.getIntExtra("device_id", -1);
        deviceName = intent.getStringExtra("device_name");
        deviceLocation = intent.getStringExtra("device_location");
        deviceUp = intent.getBooleanExtra("device_up", false);

        if (deviceId == -1) {
            finish();
            return;
        }

        tvAllTitle.setText("Alle Einwürfe");
        tvAllSubtitle.setText(
                (deviceName != null ? deviceName : "Device")
                        + " • " + (deviceLocation != null ? deviceLocation : "-")
                        + " • " + (deviceUp ? "Online" : "Offline")
                        + " • device_id=" + deviceId
        );

        setupPieChart();
        showEmptyChart();

        rvPredictions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PredictionsAdapter();
        rvPredictions.setAdapter(adapter);

        apiService = RetrofitClient.getApiService();
        loadAllPredictions(deviceId);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_all_predictions, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_back_to_dashboard) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void loadAllPredictions(int deviceId) {
        tvAllError.setVisibility(View.GONE);

        apiService.getPredictionsByDevice(deviceId, 200).enqueue(new Callback<List<Prediction>>() {
            @Override
            public void onResponse(Call<List<Prediction>> call, Response<List<Prediction>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Prediction> list = response.body();
                    adapter.setItems(list);
                    updateChartFromPredictions(list);
                } else {
                    showError("Fehler (Code: " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<Prediction>> call, Throwable t) {
                showError("Netzwerkfehler: " + (t.getMessage() != null ? t.getMessage() : "-"));
            }
        });
    }

    private void showError(String msg) {
        tvAllError.setText(msg);
        tvAllError.setVisibility(View.VISIBLE);
    }


    private void setupPieChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawEntryLabels(false);

        pieChart.setUsePercentValues(true);
        pieChart.setHoleRadius(58f);
        pieChart.setTransparentCircleRadius(62f);
        pieChart.setHoleColor(Color.TRANSPARENT);

        pieChart.getLegend().setTextColor(Color.parseColor("#BDBDBD"));
    }

    private void showEmptyChart() {
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(1f, "Keine Daten"));

        PieDataSet ds = new PieDataSet(entries, "");
        ds.setColors(new int[]{Color.parseColor("#3A3A3C")});
        ds.setValueTextColor(Color.WHITE);
        ds.setValueTextSize(12f);

        PieData data = new PieData(ds);
        pieChart.setData(data);
        pieChart.invalidate();
    }

    private void updateChartFromPredictions(List<Prediction> list) {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("PAPER", 0);
        counts.put("PLASTIC", 0);
        counts.put("METAL", 0);
        counts.put("WASTE", 0);

        for (Prediction p : list) {
            String key = safe(p.getPredictionLabel()).toUpperCase(Locale.US);
            if (!counts.containsKey(key)) counts.put(key, 0);
            counts.put(key, counts.get(key) + 1);
        }

        int total = 0;
        for (int v : counts.values()) total += v;

        List<PieEntry> entries = new ArrayList<>();
        if (total == 0) {
            entries.add(new PieEntry(1f, "Keine Daten"));
        } else {
            if (counts.get("PAPER") > 0) entries.add(new PieEntry(counts.get("PAPER"), "Papier"));
            if (counts.get("PLASTIC") > 0) entries.add(new PieEntry(counts.get("PLASTIC"), "Plastik"));
            if (counts.get("METAL") > 0) entries.add(new PieEntry(counts.get("METAL"), "Metall"));
            if (counts.get("WASTE") > 0) entries.add(new PieEntry(counts.get("WASTE"), "Restmüll"));
        }

        PieDataSet ds = new PieDataSet(entries, "");
        ds.setColors(new int[]{
                Color.parseColor("#5E5CE6"), // Papier
                Color.parseColor("#BF5AF2"), // Plastik
                Color.parseColor("#64D2FF"), // Metall
                Color.parseColor("#FF453A")  // Restmüll
        });
        ds.setValueTextColor(Color.WHITE);
        ds.setValueTextSize(12f);

        PieData data = new PieData(ds);
        pieChart.setData(data);
        pieChart.invalidate();
    }


    private class PredictionsAdapter extends RecyclerView.Adapter<PredictionsViewHolder> {

        private final List<Prediction> items = new ArrayList<>();

        void setItems(List<Prediction> newItems) {
            items.clear();
            if (newItems != null) items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public PredictionsViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            View v = getLayoutInflater().inflate(R.layout.item_prediction, parent, false);
            return new PredictionsViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull PredictionsViewHolder holder, int position) {
            Prediction p = items.get(position);

            String raw = safe(p.getPredictionLabel()).toUpperCase(Locale.US);
            holder.tvBadge.setText(raw);

            holder.tvTitle.setText(prettyLabel(p.getPredictionLabel()));
            holder.tvMeta.setText("Confidence " + formatPercent(p.getConfidence()) + " • #" + p.getId());
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }

    private static class PredictionsViewHolder extends RecyclerView.ViewHolder {
        TextView tvBadge, tvTitle, tvMeta;

        PredictionsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMeta = itemView.findViewById(R.id.tvMeta);
        }
    }


    private String safe(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    private String prettyLabel(String rawLabel) {
        if (rawLabel == null) return "-";
        String x = rawLabel.trim().toUpperCase(Locale.US);
        switch (x) {
            case "PAPER":
                return "Papier";
            case "PLASTIC":
                return "Plastik";
            case "WASTE":
                return "Restmüll";
            case "METAL":
                return "Metall";
            default:
                return rawLabel;
        }
    }

    private String formatPercent(double confidence0to1) {
        if (confidence0to1 <= 0) return "—";
        int pct = (int) Math.round(confidence0to1 * 100.0);
        return pct + "%";
    }
}
