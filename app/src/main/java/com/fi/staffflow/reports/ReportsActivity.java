package com.fi.staffflow.reports;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.fi.staffflow.R;
import com.fi.staffflow.repository.ReportRepository;

import java.io.File;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private TextView tvReportTotalProjects;
    private TextView tvReportTotalBalance;

    private TextView tvReportTotalIncome;
    private TextView tvReportTotalExpense;
    private TextView tvReportNetMovement;

    private TextView tvReportTotalStaff;
    private TextView tvReportActiveStaff;
    private TextView tvReportInactiveStaff;

    private Button btnExportPdf;
    private Button btnExportCsv;

    private ReportRepository reportRepository;
    private ReportExportManager reportExportManager;

    private int totalProjects;
    private double totalBalance;
    private double totalIncome;
    private double totalExpense;
    private double netMovement;

    private int totalStaff;
    private int activeStaff;
    private int inactiveStaff;

    private boolean reportLoaded = false;


    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(
                savedInstanceState
        );

        setContentView(
                R.layout.activity_reports
        );

        initializeViews();

        reportRepository =
                new ReportRepository();

        reportExportManager =
                new ReportExportManager(
                        this
                );

        setupButtons();

        loadReport();
    }


    @Override
    protected void onResume() {

        super.onResume();

        if (reportRepository != null) {
            loadReport();
        }
    }


    private void initializeViews() {

        tvReportTotalProjects =
                findViewById(
                        R.id.tvReportTotalProjects
                );

        tvReportTotalBalance =
                findViewById(
                        R.id.tvReportTotalBalance
                );

        tvReportTotalIncome =
                findViewById(
                        R.id.tvReportTotalIncome
                );

        tvReportTotalExpense =
                findViewById(
                        R.id.tvReportTotalExpense
                );

        tvReportNetMovement =
                findViewById(
                        R.id.tvReportNetMovement
                );

        tvReportTotalStaff =
                findViewById(
                        R.id.tvReportTotalStaff
                );

        tvReportActiveStaff =
                findViewById(
                        R.id.tvReportActiveStaff
                );

        tvReportInactiveStaff =
                findViewById(
                        R.id.tvReportInactiveStaff
                );

        btnExportPdf =
                findViewById(
                        R.id.btnExportPdf
                );

        btnExportCsv =
                findViewById(
                        R.id.btnExportCsv
                );
    }


    private void setupButtons() {

        btnExportPdf.setOnClickListener(
                v -> exportPdf()
        );

        btnExportCsv.setOnClickListener(
                v -> exportCsv()
        );
    }


    private void loadReport() {

        reportRepository.getReport(
                new ReportRepository.OnReportListener() {

                    @Override
                    public void onSuccess(
                            int projects,
                            double balance,
                            double income,
                            double expense,
                            double movement,
                            int staff,
                            int active,
                            int inactive
                    ) {

                        totalProjects =
                                projects;

                        totalBalance =
                                balance;

                        totalIncome =
                                income;

                        totalExpense =
                                expense;

                        netMovement =
                                movement;

                        totalStaff =
                                staff;

                        activeStaff =
                                active;

                        inactiveStaff =
                                inactive;

                        reportLoaded =
                                true;

                        updateReportViews();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        reportLoaded =
                                false;

                        Toast.makeText(
                                ReportsActivity.this,
                                "Failed to load report: "
                                        + (
                                        error != null
                                                ? error
                                                : "Unknown error"
                                ),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    private void updateReportViews() {

        tvReportTotalProjects.setText(
                "Total Projects: "
                        + totalProjects
        );

        tvReportTotalBalance.setText(
                "Total Balance: "
                        + formatAmount(
                        totalBalance
                )
        );

        tvReportTotalIncome.setText(
                "Total Income: "
                        + formatAmount(
                        totalIncome
                )
        );

        tvReportTotalExpense.setText(
                "Total Expense: "
                        + formatAmount(
                        totalExpense
                )
        );

        tvReportNetMovement.setText(
                "Net Movement: "
                        + formatAmount(
                        netMovement
                )
        );

        tvReportTotalStaff.setText(
                "Total Staff: "
                        + totalStaff
        );

        tvReportActiveStaff.setText(
                "Active Staff: "
                        + activeStaff
        );

        tvReportInactiveStaff.setText(
                "Inactive Staff: "
                        + inactiveStaff
        );
    }


    // =========================================================
    // Export PDF
    // =========================================================

    private void exportPdf() {

        if (!reportLoaded) {

            Toast.makeText(
                    this,
                    "Please wait for the report to load",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        btnExportPdf.setEnabled(
                false
        );

        btnExportPdf.setText(
                "Generating PDF..."
        );

        try {

            File file =
                    reportExportManager.generatePdf(
                            totalProjects,
                            totalBalance,
                            totalIncome,
                            totalExpense,
                            netMovement,
                            totalStaff,
                            activeStaff,
                            inactiveStaff
                    );

            btnExportPdf.setEnabled(
                    true
            );

            btnExportPdf.setText(
                    "Export PDF"
            );

            reportExportManager.sharePdf(
                    file
            );

        } catch (Exception e) {

            btnExportPdf.setEnabled(
                    true
            );

            btnExportPdf.setText(
                    "Export PDF"
            );

            Toast.makeText(
                    this,
                    "PDF export failed: "
                            + (
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unknown error"
                    ),
                    Toast.LENGTH_LONG
            ).show();
        }
    }


    // =========================================================
    // Export CSV
    // =========================================================

    private void exportCsv() {

        if (!reportLoaded) {

            Toast.makeText(
                    this,
                    "Please wait for the report to load",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        btnExportCsv.setEnabled(
                false
        );

        btnExportCsv.setText(
                "Generating Excel..."
        );

        try {

            File file =
                    reportExportManager.generateCsv(
                            totalProjects,
                            totalBalance,
                            totalIncome,
                            totalExpense,
                            netMovement,
                            totalStaff,
                            activeStaff,
                            inactiveStaff
                    );

            btnExportCsv.setEnabled(
                    true
            );

            btnExportCsv.setText(
                    "Export Excel (CSV)"
            );

            reportExportManager.shareCsv(
                    file
            );

        } catch (Exception e) {

            btnExportCsv.setEnabled(
                    true
            );

            btnExportCsv.setText(
                    "Export Excel (CSV)"
            );

            Toast.makeText(
                    this,
                    "CSV export failed: "
                            + (
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unknown error"
                    ),
                    Toast.LENGTH_LONG
            ).show();
        }
    }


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