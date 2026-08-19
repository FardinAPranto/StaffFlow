package com.fi.staffflow;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.fi.staffflow.dashboard.ProjectsActivity;
import com.fi.staffflow.repository.DashboardRepository;
import com.fi.staffflow.staff.StaffActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvDashboardGreeting;
    private TextView tvTotalBalance;
    private TextView tvTotalProjects;
    private TextView tvTotalStaff;
    private TextView tvTotalIncome;
    private TextView tvTotalExpense;

    private Button btnDashboardStaff;

    private DashboardRepository dashboardRepository;

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(
                savedInstanceState
        );

        setContentView(
                R.layout.activity_dashboard
        );

        dashboardRepository =
                new DashboardRepository();

        initializeViews();

        setupGreeting();

        setupButtons();

        loadDashboardStats();
    }


    // =========================================================
    // onResume
    // =========================================================

    @Override
    protected void onResume() {

        super.onResume();

        if (dashboardRepository != null) {

            setupGreeting();

            loadDashboardStats();
        }
    }


    // =========================================================
    // Initialize Views
    // =========================================================

    private void initializeViews() {

        tvDashboardGreeting =
                findViewById(
                        R.id.tvDashboardGreeting
                );

        tvTotalBalance =
                findViewById(
                        R.id.tvTotalBalance
                );

        tvTotalProjects =
                findViewById(
                        R.id.tvTotalProjects
                );

        tvTotalStaff =
                findViewById(
                        R.id.tvTotalStaff
                );

        tvTotalIncome =
                findViewById(
                        R.id.tvTotalIncome
                );

        tvTotalExpense =
                findViewById(
                        R.id.tvTotalExpense
                );

        btnDashboardStaff =
                findViewById(
                        R.id.btnDashboardStaff
                );
    }


    // =========================================================
    // Greeting
    // =========================================================

    private void setupGreeting() {

        String userName =
                UserSession.getUserName();

        if (userName == null ||
                userName.trim().isEmpty()) {

            tvDashboardGreeting.setText(
                    "Welcome to StaffFlow"
            );

            return;
        }

        tvDashboardGreeting.setText(
                "Welcome, " + userName
        );
    }


    // =========================================================
    // Buttons
    // =========================================================

    private void setupButtons() {

        // -----------------------------------------------------
        // Projects
        // -----------------------------------------------------

        findViewById(
                R.id.btnDashboardProjects
        ).setOnClickListener(
                v -> {

                    Intent intent =
                            new Intent(
                                    DashboardActivity.this,
                                    ProjectsActivity.class
                            );

                    startActivity(intent);
                }
        );


        findViewById(R.id.btnDashboardReports)
                .setOnClickListener(v -> {

                    Intent intent =
                            new Intent(
                                    DashboardActivity.this,
                                    com.fi.staffflow.reports.ReportsActivity.class
                            );

                    startActivity(intent);
                });


        // -----------------------------------------------------
        // Staff
        // -----------------------------------------------------

        if (UserSession.isOwner()) {

            btnDashboardStaff.setVisibility(
                    View.VISIBLE
            );

            btnDashboardStaff.setOnClickListener(
                    v -> {

                        Intent intent =
                                new Intent(
                                        DashboardActivity.this,
                                        StaffActivity.class
                                );

                        startActivity(intent);
                    }
            );

        } else {

            btnDashboardStaff.setVisibility(
                    View.GONE
            );
        }


        // -----------------------------------------------------
        // Logout
        // -----------------------------------------------------

        findViewById(
                R.id.btnLogout
        ).setOnClickListener(
                v -> showLogoutDialog()
        );
    }


    // =========================================================
    // Logout Dialog
    // =========================================================

    private void showLogoutDialog() {

        new AlertDialog.Builder(this)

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
                        (dialog, which) -> {

                            FirebaseAuth
                                    .getInstance()
                                    .signOut();

                            UserSession.clear();

                            Intent intent =
                                    new Intent(
                                            DashboardActivity.this,
                                            LoginActivity.class
                                    );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK
                                            |
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(
                                    intent
                            );

                            finish();
                        }
                )

                .show();
    }


    // =========================================================
    // Load Dashboard Stats
    // =========================================================

    private void loadDashboardStats() {

        dashboardRepository.getDashboardStats(
                new DashboardRepository
                        .OnDashboardStatsListener() {

                    @Override
                    public void onSuccess(
                            int totalProjects,
                            double totalBalance,
                            double totalIncome,
                            double totalExpense
                    ) {

                        // -----------------------------------------
                        // Projects
                        // -----------------------------------------

                        tvTotalProjects.setText(
                                String.valueOf(
                                        totalProjects
                                )
                        );


                        // -----------------------------------------
                        // Balance
                        // -----------------------------------------

                        tvTotalBalance.setText(
                                formatAmount(
                                        totalBalance
                                )
                        );


                        // -----------------------------------------
                        // Income
                        // -----------------------------------------

                        tvTotalIncome.setText(
                                formatAmount(
                                        totalIncome
                                )
                        );


                        // -----------------------------------------
                        // Expense
                        // -----------------------------------------

                        tvTotalExpense.setText(
                                formatAmount(
                                        totalExpense
                                )
                        );


                        // -----------------------------------------
                        // Staff
                        // -----------------------------------------

                        loadTotalStaff();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        Toast.makeText(
                                DashboardActivity.this,
                                "Failed to load dashboard: "
                                        + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    // =========================================================
    // Load Total Staff
    // =========================================================

    private void loadTotalStaff() {

        FirebaseFirestore
                .getInstance()
                .collection("users")
                .whereEqualTo(
                        "role",
                        "STAFF"
                )
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            tvTotalStaff.setText(
                                    String.valueOf(
                                            querySnapshot.size()
                                    )
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            tvTotalStaff.setText(
                                    "0"
                            );
                        }
                );
    }


    // =========================================================
    // Format Amount
    // =========================================================

    private String formatAmount(
            double amount
    ) {

        return String.format(
                Locale.US,
                "SAR %.2f",
                amount
        );
    }
}