package com.example.ethiopiadestinations;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.navigation.NavigationView;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TextView tvBookingCounter;
    private RecyclerView rvDestinations;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = AppDatabase.getInstance(this);

        initializeViews();
        setupNavigationDrawer();
        updateDrawerHeaderUI();
        updateBookingCounter();
        setupDestinationList();

        // Modern AndroidX Back Gesture Dispatcher Handle Tracker
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Smooth UX: If the sliding drawer panel is open, close it first!
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // Otherwise, temporarily disable this callback and trigger system default finish behavior
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar_home);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        tvBookingCounter = findViewById(R.id.tv_booking_counter);
        rvDestinations = findViewById(R.id.rv_destinations);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.home_toolbar_title);
        }
    }

    private void setupNavigationDrawer() {
        // Tie the hamburger icon rotation to drawer sliding events
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name // Using fallback accessibility values
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Initial menu toggle validation logic upon component mount
        Menu menu = navigationView.getMenu();
        MenuItem logoutItem = menu.findItem(R.id.nav_logout);
        if (logoutItem != null) {
            // Hide menu row immediately if active session is verified as a Guest
            logoutItem.setVisible(!UserSession.getInstance().isGuest());
        }
    }

    private void updateDrawerHeaderUI() {
        View headerView = navigationView.getHeaderView(0);
        TextView tvHeaderUsername = headerView.findViewById(R.id.tv_header_username);
        TextView tvHeaderEmail = headerView.findViewById(R.id.tv_header_email);

        UserSession session = UserSession.getInstance();

        // Structural Session Segregation
        if (session.isGuest()) {
            tvHeaderUsername.setText("Guest Traveler");
            tvHeaderEmail.setText("Tap to Sign In / Register");

            // Clicking the guest header allows instant on-the-fly login
            headerView.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, BookingActivity.class);
                intent.putExtra("AUTH_MODE", true);
                startActivity(intent);
            });
        } else {
            tvHeaderUsername.setText(session.getUsername());
            tvHeaderEmail.setText(session.getEmail());
            headerView.setOnClickListener(null); // Disable login click if authenticated
        }

        // Dynamically alter layout structures for the logout handle upon lifecycle mutations
        Menu menu = navigationView.getMenu();
        MenuItem logoutItem = menu.findItem(R.id.nav_logout);
        if (logoutItem != null) {
            logoutItem.setVisible(!session.isGuest());
        }
    }

    private void updateBookingCounter() {
        UserSession session = UserSession.getInstance();
        if (session.isGuest()) {
            tvBookingCounter.setText("Browsing Catalog as Guest");
        } else {
            // Read active reservation metrics asynchronously from Room
            int count = db.bookingDao().getBookingCount(session.getUserId());
            tvBookingCounter.setText(getString(R.string.booking_count_label, count));
        }
    }

    private void setupDestinationList() {
        rvDestinations.setLayoutManager(new LinearLayoutManager(this));

        // EXPANDED DATA LOOP: Updated to pass the 5th parameter (R.drawable image references)
        List<Destination> list = new ArrayList<>();

        list.add(new Destination("Lalibela",
                "Historic town famous for its 11 rock-hewn churches carved directly from solid rock during the 12th and 13th centuries. It is one of the country's most important religious and cultural sites and a UNESCO World Heritage Site.",
                "12.0316", "39.0412", R.drawable.lalibela));

        list.add(new Destination("Simien Mountains",
                "Known for their dramatic landscapes, deep valleys, and high peaks. The park is home to unique wildlife such as the Gelada baboon, Ethiopian wolf, and Walia ibex, making it one of Africa's most remarkable natural attractions.",
                "13.2989", "38.2125", R.drawable.simin));

        list.add(new Destination("Aksum",
                "An ancient city that was once the capital of the powerful Aksumite Kingdom. It is famous for its giant stone obelisks, archaeological treasures, and its significance in Ethiopian history and Christianity.",
                "14.1245", "38.7152", R.drawable.axum));

        list.add(new Destination("Fasil Ghebbi",
                "Often called the Royal Enclosure of Gondar, is a historic fortress-city built in the 17th century. It contains castles, palaces, and churches that showcase Ethiopia's rich architectural heritage.",
                "12.6078", "37.4697", R.drawable.fasil));

        list.add(new Destination("Danakil Depression",
                "One of the hottest and lowest places on Earth. It is known for its colorful mineral formations, salt flats, volcanic landscapes, and unique geological features.",
                "14.2417", "40.3000", R.drawable.denakil));

        list.add(new Destination("Harar Jugol",
                "The historic walled city of Harar and is considered one of the holiest cities in Islam. It is famous for its narrow alleyways, traditional houses, vibrant markets, and rich cultural heritage.",
                "9.3111", "42.1278", R.drawable.harar));

        list.add(new Destination("Bale Mountains",
                "A protected area known for its diverse ecosystems, alpine landscapes, and rare wildlife. It is one of the best places to see the Ethiopian wolf and many endemic bird species.",
                "6.8667", "39.7500", R.drawable.bala));

        list.add(new Destination("Lake Tana Monasteries",
                "Ancient religious sites located on islands and peninsulas around Lake Tana. They contain valuable religious manuscripts, murals, and artifacts that reflect Ethiopia's Christian heritage.",
                "12.0000", "37.3000", R.drawable.lake_tana));

        list.add(new Destination("Omo Valley",
                "Renowned for its cultural diversity and is home to many indigenous ethnic groups with unique traditions, languages, and lifestyles. It is also an important archaeological region.",
                "5.4000", "36.5000", R.drawable.omo));

        list.add(new Destination("Blue Nile Falls",
                "Locally known as Tis Issat (\"Smoking Water\"), are one of Ethiopia's most spectacular waterfalls. The falls attract visitors with their powerful flow, scenic beauty, and importance to the Blue Nile River.",
                "11.4908", "37.5881", R.drawable.blue_nile));

        // Bind expanded operations directly to the layout recycler
        DestinationAdapter adapter = new DestinationAdapter(this, list);
        rvDestinations.setAdapter(adapter);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_destinations) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
        else if (id == R.id.nav_profile_hub) {
            Toast.makeText(this, "Profile Hub: Viewing as " + UserSession.getInstance().getUsername(), Toast.LENGTH_SHORT).show();
        }
        else if (id == R.id.nav_theme_toggle) {
            int currentMode = AppCompatDelegate.getDefaultNightMode();
            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                Toast.makeText(this, "Luxury Light Theme Enabled", Toast.LENGTH_SHORT).show();
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                Toast.makeText(this, "Obsidian Golden Dark Theme Enabled", Toast.LENGTH_SHORT).show();
            }
        }
        else if (id == R.id.nav_history) {
            if (UserSession.getInstance().isGuest()) {
                Toast.makeText(this, "Please register an account to track booking itineraries.", Toast.LENGTH_LONG).show();
            } else {
                startActivity(new Intent(HomeActivity.this, HistoryActivity.class));
            }
        }
        else if (id == R.id.nav_logout) {
            UserSession.getInstance().logout();
            Intent intent = new Intent(HomeActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Session terminated successfully.", Toast.LENGTH_SHORT).show();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
    @Override
    protected void onResume() {
        super.onResume();

        // Refresh UI components
        updateDrawerHeaderUI();
        updateBookingCounter();

        // --- NEW: Trigger Automatic Background Sync ---
        // This silently scans your local database for any 'is_synced = 0' bookings
        // and pushes them to your backend node server.
        new SyncManager(this).startSync();
    }
}