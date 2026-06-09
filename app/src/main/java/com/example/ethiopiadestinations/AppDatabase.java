package com.example.ethiopiadestinations;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// IMPORTANT: version must be increased to 2 because we modified the schema (added is_synced column)
@Database(entities = {User.class, Booking.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract UserDao userDao();
    public abstract BookingDao bookingDao();

    public static AppDatabase getInstance(final Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "ethiopia_destinations_db"
                            )
                            .allowMainThreadQueries()
                            // This ensures the app doesn't crash after changing the Booking entity
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}