package com.example.ethiopiadestinations;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.os.Build;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class WelcomeActivity extends AppCompatActivity {

    // Unique request identifier code for the login navigation path
    private static final int RC_LOGIN = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Structural Check: Stay Logged In Logic
        if (UserSession.getInstance().isLoggedIn() || UserSession.getInstance().isGuest()) {
            navigateToHome();
            return;
        }

        setContentView(R.layout.activity_welcome);

        // Hide the action bar if it's visible to allow true fullscreen
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Force the layout and image to go completely edge-to-edge/fullscreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars());
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
        }

        MaterialButton btnLogin = findViewById(R.id.btn_welcome_login);
        MaterialButton btnGuest = findViewById(R.id.btn_welcome_guest);

        // Click Handler for Register/Login Hub
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // FIXED: Start the activity expecting a success result back!
                Intent intent = new Intent(WelcomeActivity.this, BookingActivity.class);
                intent.putExtra("AUTH_MODE", true);
                startActivityForResult(intent, RC_LOGIN);
            }
        });

        // Click Handler for Instant Guest Access
        btnGuest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserSession.getInstance().startGuestSession();
                navigateToHome();
            }
        });
    }

    // FIXED: This listener intercepts when BookingActivity finishes processing auth details
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_LOGIN && resultCode == RESULT_OK) {
            // Display a professional welcome alert toast using the active session profile name
            String username = UserSession.getInstance().getUsername();
            Toast.makeText(this, "Welcome " + (username != null ? username : "User") + "!", Toast.LENGTH_LONG).show();

            // Redirect immediately to the primary map display activity catalogs
            navigateToHome();
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(WelcomeActivity.this, HomeActivity.class);
        startActivity(intent);
        finish(); // Removes the welcome screen from back history stacks permanently
    }
}