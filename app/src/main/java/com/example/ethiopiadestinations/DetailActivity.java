package com.example.ethiopiadestinations;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;

public class DetailActivity extends AppCompatActivity {

    private String title, description, latitude, longitude;

    // Video view media playback controller fields
    private VideoView videoView;
    private ImageView ivPlayPlaceholder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // 1. Extract bundled landmark metadata sent from the list adapter click
        title = getIntent().getStringExtra("DESTINATION_TITLE");
        description = getIntent().getStringExtra("DESTINATION_DESC");
        latitude = getIntent().getStringExtra("LAT");
        longitude = getIntent().getStringExtra("LNG");

        initializeUI();
        setupVideoPlayback();
    }

    private void initializeUI() {
        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Explore Landmark");
        }

        // Modernized non-deprecated back gesture handling system hook
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        TextView tvTitle = findViewById(R.id.tv_detail_title);
        TextView tvDesc = findViewById(R.id.tv_detail_desc);
        MaterialButton btnMap = findViewById(R.id.btn_view_map);
        MaterialButton btnBook = findViewById(R.id.btn_book_tour);

        // Connect the newly added XML layout elements
        videoView = findViewById(R.id.vv_detail_video);
        ivPlayPlaceholder = findViewById(R.id.iv_play_placeholder);

        tvTitle.setText(title);
        tvDesc.setText(description);

        // Map button drops an implicit geo intent to trigger native mapping clients
        btnMap.setOnClickListener(v -> {
            if (latitude != null && longitude != null) {
                Uri geoUri = Uri.parse("geo:" + latitude + "," + longitude + "?q=" + Uri.encode(title));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);

                // Safe check to verify a mapping client application exists on the device
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    Toast.makeText(this, R.string.error_no_maps_app, Toast.LENGTH_LONG).show();
                }
            }
        });

        // Book tour button launches the booking form screen
        btnBook.setOnClickListener(v -> {
            Intent bookingIntent = new Intent(DetailActivity.this, BookingActivity.class);
            bookingIntent.putExtra("AUTH_MODE", false); // Booking Mode path
            bookingIntent.putExtra("DESTINATION_TITLE", title);
            startActivity(bookingIntent);
        });
    }

    private void setupVideoPlayback() {
        int videoResource = 0;

        // Map titles to your raw mp4 file resources safely
        if ("Lalibela".equalsIgnoreCase(title)) {
            videoResource = R.raw.lalibela;
        } else if ("Simien Mountains".equalsIgnoreCase(title)) {
            videoResource = R.raw.simin;
        } else if ("Aksum".equalsIgnoreCase(title)) {
            videoResource = R.raw.axum;
        } else if ("Fasil Ghebbi".equalsIgnoreCase(title)) {
            videoResource = R.raw.fasil_ghebbi_video;
        } else if ("Danakil Depression".equalsIgnoreCase(title)) {
            // VERBATIM MATCH for: Dahanakil_Rotate_Ethiopia_Tours___Addis_Ababa_City_Tours_Guide.mp4
            videoResource = R.raw.danakil_video;
        } else if ("Harar Jugol".equalsIgnoreCase(title)) {
            videoResource = R.raw.harar_video;
        } else if ("Bale Mountains".equalsIgnoreCase(title)) {
            // VERBATIM MATCH for: Bale_mountain_national_park_Wanderlust_Ventures.mp4
            videoResource = R.raw.bale_mountain;
        } else if ("Lake Tana Monasteries".equalsIgnoreCase(title)) {
            videoResource = R.raw.lake_tana_mona;
        } else if ("Omo Valley".equalsIgnoreCase(title)) {
            videoResource = R.raw.omo;
        } else if ("Blue Nile Falls".equalsIgnoreCase(title)) {
            videoResource = R.raw.blue_nile;
        }

        // FIXED: Execute the resource initialization logic so the video actually plays!
        if (videoResource != 0 && videoView != null) {
            String path = "android.resource://" + getPackageName() + "/" + videoResource;
            videoView.setVideoPath(path);

            // Click listener for the play button placeholder graphic
            ivPlayPlaceholder.setOnClickListener(v -> {
                videoView.start();
                ivPlayPlaceholder.setVisibility(View.GONE); // Hide play arrow when running
            });

            // Loop optimization handler
            videoView.setOnCompletionListener(mp -> {
                videoView.start(); // Restart instantly when it finishes
            });

            // Fallback safety logger
            videoView.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(DetailActivity.this, "Error loading local clip asset.", Toast.LENGTH_SHORT).show();
                return true;
            });
        } else {
            // Hide player play assets gracefully if no video resource matches
            if (ivPlayPlaceholder != null) {
                ivPlayPlaceholder.setVisibility(View.GONE);
            }
        }
    }
}