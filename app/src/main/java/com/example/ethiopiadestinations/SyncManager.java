package com.example.ethiopiadestinations;

import android.content.Context;
import android.util.Log;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SyncManager {

    private final Context context;
    private final BookingDao bookingDao;
    private final ApiService apiService;

    public SyncManager(Context context) {
        this.context = context;
        this.bookingDao = AppDatabase.getInstance(context).bookingDao();
        this.apiService = NetworkClient.getClient().create(ApiService.class);
    }

    public void startSync() {
        // 1. Fetch all bookings that are NOT synced yet
        List<Booking> unsyncedBookings = bookingDao.getUnsyncedBookings();

        if (unsyncedBookings.isEmpty()) {
            Log.d("SyncManager", "No new bookings to sync.");
            return;
        }

        // 2. Loop through and upload them one by one
        for (Booking booking : unsyncedBookings) {
            uploadBooking(booking);
        }
    }

    private void uploadBooking(Booking booking) {
        apiService.syncBooking(booking).enqueue(new Callback<SyncResponse>() {
            @Override
            public void onResponse(Call<SyncResponse> call, Response<SyncResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    // 3. Success! Mark as synced in local Room database
                    booking.setSynced(true);
                    bookingDao.update(booking);
                    Log.d("SyncManager", "Successfully synced booking: " + booking.getBookingId());
                }
            }

            @Override
            public void onFailure(Call<SyncResponse> call, Throwable t) {
                Log.e("SyncManager", "Sync failed for booking: " + booking.getBookingId());
            }
        });
    }
}