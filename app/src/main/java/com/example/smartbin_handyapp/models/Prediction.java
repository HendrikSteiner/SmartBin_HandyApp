package com.example.smartbin_handyapp.models;

import com.google.gson.annotations.SerializedName;

public class Prediction {
    private int id;
    private int image_id;
    private int device_id;
    private String prediction_label;
    private float confidence;
    private String real_label;

    public Prediction(int id, int image_id, int device_id, String prediction_label,
                      float confidence, String real_label) {
        this.id = id;
        this.image_id = image_id;
        this.device_id = device_id;
        this.prediction_label = prediction_label;
        this.confidence = confidence;
        this.real_label = real_label;
    }

    public int getId() { return id; }
    public int getImageId() { return image_id; }
    public int getDeviceId() { return device_id; }
    public String getPredictionLabel() { return prediction_label; }
    public double getConfidence() { return confidence; }
    public String getRealLabel() { return real_label; }

    public void setId(int id) { this.id = id; }
    public void setImageId(int image_id) { this.image_id = image_id; }
    public void setDeviceId(int device_id) { this.device_id = device_id; }
    public void setPredictionLabel(String prediction_label) { this.prediction_label = prediction_label; }
    public void setConfidence(float confidence) { this.confidence = confidence; }
    public void setRealLabel(String real_label) { this.real_label = real_label; }
}
