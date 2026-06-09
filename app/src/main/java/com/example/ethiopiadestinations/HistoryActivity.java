package com.example.ethiopiadestinations;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HistoryActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView rvBookingHistory;
    private LinearLayout layoutEmptyState;
    private AppDatabase db;
    private ExecutorService databaseExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Instantiate asynchronous worker thread engine pool
        databaseExecutor = Executors.newSingleThreadExecutor();
        db = AppDatabase.getInstance(this);

        initializeViews();
        loadBookingHistoryData();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar_history);
        rvBookingHistory = findViewById(R.id.rv_booking_history);
        layoutEmptyState = findViewById(R.id.layout_empty_state);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Bookings History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Left Arrow Back Navigation Button
        }

        // Set layout layout orientation parameters for lists
        rvBookingHistory.setLayoutManager(new LinearLayoutManager(this));

        // Modern Toolbar Back Button Operation Hook
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }

    private void loadBookingHistoryData() {
        UserSession session = UserSession.getInstance();

        // Security Guardrail Validation: Fallback bounce out if an unallocated guest slips inside
        if (session.isGuest()) {
            Toast.makeText(this, "Access Denied: Register an account.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int activeUserId = session.getUserId();

        // Query structural records off the Main UI thread using Executors to avoid app freezing
        databaseExecutor.execute(() -> {
            try {
                // FIXED: Changed to getBookingsByUserId to match your BookingDao perfectly!
                final List<Booking> userBookings = db.bookingDao().getBookingsByUserId(activeUserId);

                // Pivot execution contexts back onto the main loop to manipulate UI components safely
                runOnUiThread(() -> {
                    if (userBookings == null || userBookings.isEmpty()) {
                        rvBookingHistory.setVisibility(View.GONE);
                        layoutEmptyState.setVisibility(View.VISIBLE);
                    } else {
                        layoutEmptyState.setVisibility(View.GONE);
                        rvBookingHistory.setVisibility(View.VISIBLE);

                        // Pass lists into adapter layer
                        BookingAdapter adapter = new BookingAdapter(HistoryActivity.this, userBookings);
                        rvBookingHistory.setAdapter(adapter);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(HistoryActivity.this, "Error fetching itinerary history database pools.", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Prevent leaks by shutting down background thread pools safely
        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }
    }
}