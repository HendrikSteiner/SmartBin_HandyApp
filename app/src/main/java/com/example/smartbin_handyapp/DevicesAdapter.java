package com.example.smartbin_handyapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartbin_handyapp.models.Device;

import java.util.List;

public class DevicesAdapter extends RecyclerView.Adapter<DevicesAdapter.DeviceViewHolder> {

    private List<Device> devices;

    public DevicesAdapter(List<Device> devices) {
        this.devices = devices;
    }

    public void updateDevices(List<Device> newDevices) {
        this.devices = newDevices;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_device, parent, false);
        return new DeviceViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        Device device = devices.get(position);

        holder.tvName.setText(device.getDeviceName());
        holder.tvLocation.setText("Standort: " + (device.getLocation() != null ? device.getLocation() : "-"));

        boolean online = device.isDeviceUp();
        holder.tvStatus.setText(online ? "Online" : "Offline");
        holder.tvStatus.setTextColor(online ? 0xFFC7F9CC : 0xFFFFB4A9);

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(v.getContext(), DashboardActivity.class);
            i.putExtra("device_id", device.getId());
            i.putExtra("device_name", device.getDeviceName());
            i.putExtra("device_location", device.getLocation());
            i.putExtra("device_up", device.isDeviceUp());
            v.getContext().startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return devices != null ? devices.size() : 0;
    }

    static class DeviceViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvLocation, tvStatus;

        DeviceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvDeviceName);
            tvLocation = itemView.findViewById(R.id.tvDeviceLocation);
            tvStatus = itemView.findViewById(R.id.tvDeviceStatus);
        }
    }
}
