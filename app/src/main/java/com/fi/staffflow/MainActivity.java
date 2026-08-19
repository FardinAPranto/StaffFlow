package com.fi.staffflow;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.fi.staffflow.dashboard.ProjectsActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    // =========================================================
    // Views
    // =========================================================

    private TextView tvStaffGreeting;
    private TextView tvStaffRole;
    private TextView tvStaffStatus;

    private Button btnStaffProjects;
    private Button btnStaffLogout;


    // =========================================================
    // onCreate
    // =========================================================

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(
                savedInstanceState
        );

        setContentView(
                R.layout.activity_main
        );


        // =====================================================
        // Staff / Owner Protection
        // =====================================================

        if (UserSession.isOwner()) {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            DashboardActivity.class
                    );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);

            finish();

            return;
        }


        // =====================================================
        // Initialize
        // =====================================================

        initializeViews();

        setupStaffDashboard();

        setupButtons();
    }


    // =========================================================
    // Initialize Views
    // =========================================================

    private void initializeViews() {

        tvStaffGreeting =
                findViewById(
                        R.id.tvStaffGreeting
                );


        tvStaffRole =
                findViewById(
                        R.id.tvStaffRole
                );


        tvStaffStatus =
                findViewById(
                        R.id.tvStaffStatus
                );


        btnStaffProjects =
                findViewById(
                        R.id.btnStaffProjects
                );


        btnStaffLogout =
                findViewById(
                        R.id.btnStaffLogout
                );
    }


    // =========================================================
    // Setup Staff Dashboard
    // =========================================================

    private void setupStaffDashboard() {

        String userName =
                UserSession.getUserName();


        if (
                userName == null ||
                        userName.trim().isEmpty()
        ) {

            tvStaffGreeting.setText(
                    "Welcome to StaffFlow"
            );

        } else {

            tvStaffGreeting.setText(
                    "Welcome, " + userName
            );
        }


        tvStaffRole.setText(
                "STAFF"
        );


        tvStaffStatus.setText(
                "Active"
        );
    }


    // =========================================================
    // Setup Buttons / Cards
    // =========================================================

    private void setupButtons() {

        // =====================================================
        // My Projects Button
        // =====================================================

        btnStaffProjects.setOnClickListener(
                v -> openProjects()
        );


        // =====================================================
        // My Projects Card
        // =====================================================

        findViewById(
                R.id.cardStaffProjects
        ).setOnClickListener(
                v -> openProjects()
        );


        // =====================================================
        // Logout
        // =====================================================

        btnStaffLogout.setOnClickListener(
                v -> showLogoutDialog()
        );
    }


    // =========================================================
    // Open Projects
    // =========================================================

    private void openProjects() {

        Intent intent =
                new Intent(
                        MainActivity.this,
                        ProjectsActivity.class
                );

        startActivity(
                intent
        );
    }


    // =========================================================
    // Logout Confirmation
    // =========================================================

    private void showLogoutDialog() {

        new AlertDialog.Builder(
                this
        )
                .setTitle(
                        "Logout"
                )
                .setMessage(
                        "Are you sure you want to logout?"
                )
                .setNegativeButton(
                        "Cancel",
                        null
                )
                .setPositiveButton(
                        "Logout",
                        (dialog, which) ->
                                logoutUser()
                )
                .show();
    }


    // =========================================================
    // Logout
    // =========================================================

    private void logoutUser() {

        FirebaseAuth
                .getInstance()
                .signOut();


        UserSession.clear();


        Intent intent =
                new Intent(
                        MainActivity.this,
                        LoginActivity.class
                );


        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );


        startActivity(
                intent
        );


        finish();
    }


    // =========================================================
    // Resume Protection
    // =========================================================

    @Override
    protected void onResume() {

        super.onResume();


        // =====================================================
        // Firebase Session Check
        // =====================================================

        if (
                FirebaseAuth
                        .getInstance()
                        .getCurrentUser()
                        == null
        ) {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            LoginActivity.class
                    );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(
                    intent
            );

            finish();

            return;
        }


        // =====================================================
        // Owner Protection
        // =====================================================

        if (UserSession.isOwner()) {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            DashboardActivity.class
                    );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(
                    intent
            );

            finish();
        }
    }
}