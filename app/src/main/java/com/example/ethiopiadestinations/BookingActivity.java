package com.example.ethiopiadestinations;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class BookingActivity extends AppCompatActivity {

    private EditText etField1, etField2, etField3, etField4, etField5;
    private Button btnAction;
    private TextView tvSwitchMode, tvFormTitle;

    private boolean isAuthMode = false; // True = Login/Register, False = Book a Tour
    private boolean isSignUp = false;   // Toggle inside Auth Mode
    private String destinationTitle = "";
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking); // We will ensure matching IDs in layout next

        db = AppDatabase.getInstance(this);

        // Check intents to see why this screen was launched
        isAuthMode = getIntent().getBooleanExtra("AUTH_MODE", false);
        destinationTitle = getIntent().getStringExtra("DESTINATION_TITLE");

        initializeViews();
        setupFormUI();
    }

    private void initializeViews() {
        tvFormTitle = findViewById(R.id.tv_form_title);
        etField1 = findViewById(R.id.et_field_1);
        etField2 = findViewById(R.id.et_field_2);
        etField3 = findViewById(R.id.et_field_3);
        etField4 = findViewById(R.id.et_field_4);
        etField5 = findViewById(R.id.et_field_5);
        btnAction = findViewById(R.id.btn_form_action);
        tvSwitchMode = findViewById(R.id.tv_switch_mode);
    }

    private void setupFormUI() {
        if (isAuthMode) {
            // --- UI CONFIGURATION FOR LOGIN / REGISTER ---
            destinationTitle = "";
            tvFormTitle.setText("Welcome Traveler");
            etField1.setHint("Username (Sign Up Only)");
            etField2.setHint("Email Address");
            etField3.setHint("Password");

            // Hide fields not needed for authentication
            etField4.setVisibility(View.GONE);
            etField5.setVisibility(View.GONE);

            toggleAuthSubMode(false); // Default to Login layout layout profile first

            tvSwitchMode.setOnClickListener(v -> toggleAuthSubMode(!isSignUp));
            btnAction.setOnClickListener(v -> handleAuthSubmission());
        } else {
            // --- UI CONFIGURATION FOR BOOKING A TOUR ---
            tvFormTitle.setText("Book Trip to " + (destinationTitle != null ? destinationTitle : "Destination"));
            etField1.setHint("Full Name");
            etField2.setHint("Email Address");
            etField3.setHint("Phone Number");
            etField4.setHint("Travel Date (DD/MM/YYYY)");
            etField5.setHint("Number of Guests");

            tvSwitchMode.setVisibility(View.GONE); // No switching needed here
            btnAction.setText("Confirm Reservation");

            // Structural Auto-fill Logic: If logged in, grab profile info instantly!
            if (UserSession.getInstance().isLoggedIn()) {
                etField1.setText(UserSession.getInstance().getUsername());
                etField2.setText(UserSession.getInstance().getEmail());
            }

            btnAction.setOnClickListener(v -> handleBookingSubmission());
        }
    }

    private void toggleAuthSubMode(boolean signUp) {
        isSignUp = signUp;
        if (isSignUp) {
            etField1.setVisibility(View.VISIBLE);
            btnAction.setText("Create Account");
            tvSwitchMode.setText("Already have an account? Sign In");
        } else {
            etField1.setVisibility(View.GONE);
            btnAction.setText("Sign In");
            tvSwitchMode.setText("New explorer? Create an account");
        }
    }

    private void handleAuthSubmission() {
        String email = etField2.getText().toString().trim();
        String password = etField3.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please satisfy all account entry metrics.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isSignUp) {
            String username = etField1.getText().toString().trim();
            if (username.isEmpty()) {
                Toast.makeText(this, "Please enter a username.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Room DB Insert
            User newUser = new User(username, email, password);
            long id = db.userDao().registerUser(newUser);
            if (id > 0) {
                UserSession.getInstance().startUserSession((int) id, username, email);
                Toast.makeText(this, "Account Registered Successfully!", Toast.LENGTH_SHORT).show();

                // FIXED: Send success token result back to WelcomeActivity flow
                setResult(RESULT_OK);
                finish();
            }
        } else {
            // Room DB Select Query lookup match
            User user = db.userDao().checkLogin(email, password);
            if (user != null) {
                UserSession.getInstance().startUserSession(user.getUserId(), user.getUsername(), user.getEmail());
                Toast.makeText(this, "Welcome back, " + user.getUsername(), Toast.LENGTH_SHORT).show();

                // FIXED: Send success token result back to WelcomeActivity flow
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Invalid credentials profile records.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void handleBookingSubmission() {
        String name = etField1.getText().toString().trim();
        String email = etField2.getText().toString().trim();
        String phone = etField3.getText().toString().trim();
        String date = etField4.getText().toString().trim();
        String guestsStr = etField5.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || date.isEmpty() || guestsStr.isEmpty()) {
            Toast.makeText(this, "Please complete all reservation fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        int guests = Integer.parseInt(guestsStr);
        int currentUserId = UserSession.getInstance().getUserId();

        // Safe fallback mapping validation check
        if (currentUserId == -1) {
            Toast.makeText(this, "Guests are restricted from logging reservations.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Room DB Insert using modern structure mapping explicitly to the authenticated ID
        Booking newBooking = new Booking(currentUserId, destinationTitle, name, email, phone, date, guests);
        long result = db.bookingDao().insertBooking(newBooking);

        if (result > 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Booking Confirmed!")
                    .setMessage("Thank you " + name + ". Your tour to " + destinationTitle + " for " + guests + " guest(s) is locked!")
                    .setPositiveButton("Done", (dialog, which) -> finish())
                    .setCancelable(false)
                    .show();
        } else {
            Toast.makeText(this, "Transaction processing fault. Retry.", Toast.LENGTH_SHORT).show();
        }
    }
}