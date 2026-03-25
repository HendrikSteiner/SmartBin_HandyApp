package com.example.smartbin_handyapp.api;

import com.example.smartbin_handyapp.models.Device;
import com.example.smartbin_handyapp.models.FillLevel;
import com.example.smartbin_handyapp.models.LoginRequest;
import com.example.smartbin_handyapp.models.LoginResponse;
import com.example.smartbin_handyapp.models.Prediction;
import com.example.smartbin_handyapp.models.RegisterRequest;
import com.example.smartbin_handyapp.models.RegisterResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("/api/devices")
    Call<List<Device>> getAllDevices();

    @GET("/api/device/{device_id}")
    Call<Device> getDevice(@Path("device_id") int deviceId);

    @GET("/api/predictions")
    Call<List<Prediction>> getAllPredictions();

    @GET("/api/prediction/{prediction_id}")
    Call<Prediction> getPrediction(@Path("prediction_id") int predictionId);

    @GET("/api/fill_levels")
    Call<List<FillLevel>> getAllFillLevels();

    @GET("/api/fill_level/device/{device_id}")
    Call<FillLevel> getFillLevelByDevice(@Path("device_id") int deviceId);

    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("/api/user")
    Call<RegisterResponse> register(@Body RegisterRequest request);

    @GET("api/predictions/device/{deviceId}")
    Call<List<Prediction>> getPredictionsByDevice(
            @Path("deviceId") int deviceId,
            @Query("limit") int limit
    );

    @GET("api/predictions/device/{deviceId}/latest")
    Call<Prediction> getLatestPredictionByDevice(
            @Path("deviceId") int deviceId
    );

}
