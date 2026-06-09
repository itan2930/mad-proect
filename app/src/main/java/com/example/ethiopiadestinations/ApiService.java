package com.example.ethiopiadestinations;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {

    // Maps out to your app.post('/api/register') endpoint
    @POST("api/register")
    Call<AuthResponse> registerUser(@Body User user);

    // Maps out to your app.post('/api/login') endpoint
    @POST("api/login")
    Call<AuthResponse> loginUser(@Body LoginRequest loginRequest);

    // Maps out to your app.post('/api/bookings/sync') endpoint
    @POST("api/bookings/sync")
    Call<SyncResponse> syncBooking(@Body Booking booking);
}