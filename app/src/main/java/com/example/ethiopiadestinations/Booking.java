package com.example.ethiopiadestinations;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "bookings",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "userId",
                childColumns = "user_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("user_id")}
)
public class Booking {
    @PrimaryKey(autoGenerate = true)
    private int bookingId;

    private int user_id;
    private String destination;
    private String travelerName;
    private String email;
    private String phone;
    private String travelDate;
    private int numGuests;

    // NEW: Sync status flag
    @ColumnInfo(name = "is_synced")
    private boolean isSynced = false;

    // Updated Constructor
    public Booking(int user_id, String destination, String travelerName, String email, String phone, String travelDate, int numGuests) {
        this.user_id = user_id;
        this.destination = destination;
        this.travelerName = travelerName;
        this.email = email;
        this.phone = phone;
        this.travelDate = travelDate;
        this.numGuests = numGuests;
        this.isSynced = false; // Default to false when created locally
    }

    // Getters and Setters
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getUser_id() { return user_id; }
    public void setUser_id(int user_id) { this.user_id = user_id; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getTravelerName() { return travelerName; }
    public void setTravelerName(String travelerName) { this.travelerName = travelerName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getTravelDate() { return travelDate; }
    public void setTravelDate(String travelDate) { this.travelDate = travelDate; }

    public int getNumGuests() { return numGuests; }
    public void setNumGuests(int numGuests) { this.numGuests = numGuests; }

    // NEW: Sync flag Getters and Setters
    public boolean isSynced() { return isSynced; }
    public void setSynced(boolean synced) { isSynced = synced; }
}