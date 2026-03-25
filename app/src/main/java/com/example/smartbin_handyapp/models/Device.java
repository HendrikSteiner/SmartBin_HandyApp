package com.example.smartbin_handyapp.models;

import com.google.gson.annotations.SerializedName;

public class Device {
    @SerializedName("id")
    private int id;

    @SerializedName("device_name")
    private String deviceName;

    @SerializedName("location")
    private String location;

    @SerializedName("device_up")
    private boolean deviceUp;

    @SerializedName("last_update")
    private String lastUpdate;

    public Device(int id, String deviceName, String location, boolean deviceUp, String lastUpdate) {
        this.id = id;
        this.deviceName = deviceName;
        this.location = location;
        this.deviceUp = deviceUp;
        this.lastUpdate = lastUpdate;
    }

    public int getId() { return id; }
    public String getDeviceName() { return deviceName; }
    public String getLocation() { return location; }
    public boolean isDeviceUp() { return deviceUp; }
    public String getLastUpdate() { return lastUpdate; }

    public void setId(int id) { this.id = id; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public void setLocation(String location) { this.location = location; }
    public void setDeviceUp(boolean deviceUp) { this.deviceUp = deviceUp; }
    public void setLastUpdate(String lastUpdate) { this.lastUpdate = lastUpdate; }
}
