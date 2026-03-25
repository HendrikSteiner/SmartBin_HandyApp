package com.example.smartbin_handyapp.models;

public class FillLevel {
    private int id;
    private int device_id;
    private String last_update;
    private double fill_level_plastic;
    private double fill_level_paper;
    private double fill_level_waste;

    public FillLevel(int id, int device_id, String last_update,
                     double fill_level_plastic, double fill_level_paper, double fill_level_waste) {
        this.id = id;
        this.device_id = device_id;
        this.last_update = last_update;
        this.fill_level_plastic = fill_level_plastic;
        this.fill_level_paper = fill_level_paper;
        this.fill_level_waste = fill_level_waste;
    }

    public int getId() { return id; }
    public int getDeviceId() { return device_id; }
    public String getLastUpdate() { return last_update; }
    public double getFillLevelPlastic() { return fill_level_plastic; }
    public double getFillLevelPaper() { return fill_level_paper; }
    public double getFillLevelWaste() { return fill_level_waste; }

    public void setId(int id) { this.id = id; }
    public void setDeviceId(int device_id) { this.device_id = device_id; }
    public void setLastUpdate(String last_update) { this.last_update = last_update; }
    public void setFillLevelPlastic(double fill_level_plastic) { this.fill_level_plastic = fill_level_plastic; }
    public void setFillLevelPaper(double fill_level_paper) { this.fill_level_paper = fill_level_paper; }
    public void setFillLevelWaste(double fill_level_waste) { this.fill_level_waste = fill_level_waste; }
}
