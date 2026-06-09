package com.example.ethiopiadestinations;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update; // Import this!
import java.util.List;

@Dao
public interface BookingDao {
    @Insert
    long insertBooking(Booking booking);

    // Pull history ONLY for the logged-in user
    @Query("SELECT * FROM bookings WHERE user_id = :userId ORDER BY bookingId DESC")
    List<Booking> getBookingsByUserId(int userId);

    // Get the dynamic count of bookings for the active user dashboard counter
    @Query("SELECT COUNT(*) FROM bookings WHERE user_id = :userId")
    int getBookingCount(int userId);

    // --- NEW METHODS FOR SYNC ---

    // Fetches items that haven't been pushed to the cloud yet
    @Query("SELECT * FROM bookings WHERE is_synced = 0")
    List<Booking> getUnsyncedBookings();

    // Updates the booking locally after a successful cloud sync
    @Update
    void update(Booking booking);
}