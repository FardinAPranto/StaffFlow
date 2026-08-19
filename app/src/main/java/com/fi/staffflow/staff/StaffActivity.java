package com.fi.staffflow.staff;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fi.staffflow.R;
import com.fi.staffflow.UserSession;
import com.fi.staffflow.adapter.StaffAdapter;
import com.fi.staffflow.model.User;
import com.fi.staffflow.repository.UserRepository;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class StaffActivity extends AppCompatActivity {

    private RecyclerView rvStaff;
    private TextView tvEmptyStaff;

    private StaffAdapter staffAdapter;

    private final List<User> staffList =
            new ArrayList<>();

    private UserRepository userRepository;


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
                R.layout.activity_staff
        );


        // =====================================================
        // Owner Protection
        // =====================================================

        if (!UserSession.isOwner()) {

            Toast.makeText(
                    this,
                    "Access denied",
                    Toast.LENGTH_LONG
            ).show();

            finish();

            return;
        }


        initializeViews();

        setupRecyclerView();

        setupAddStaffButton();

        loadStaff();
    }


    // =========================================================
    // onResume
    // =========================================================

    @Override
    protected void onResume() {

        super.onResume();

        if (userRepository != null &&
                UserSession.isOwner()) {

            loadStaff();
        }
    }


    // =========================================================
    // Initialize Views
    // =========================================================

    private void initializeViews() {

        rvStaff =
                findViewById(
                        R.id.rvStaff
                );

        tvEmptyStaff =
                findViewById(
                        R.id.tvEmptyStaff
                );

        userRepository =
                new UserRepository();
    }


    // =========================================================
    // Setup RecyclerView
    // =========================================================

    private void setupRecyclerView() {

        staffAdapter =
                new StaffAdapter(
                        staffList
                );

        rvStaff.setLayoutManager(
                new LinearLayoutManager(
                        this
                )
        );

        rvStaff.setHasFixedSize(
                true
        );

        rvStaff.setAdapter(
                staffAdapter
        );
    }


    // =========================================================
    // Setup Add Staff Button
    // =========================================================

    private void setupAddStaffButton() {

        findViewById(
                R.id.fabAddStaff
        ).setOnClickListener(
                v -> showAddStaffDialog()
        );
    }


    // =========================================================
    // Add Staff Dialog
    // =========================================================

    private void showAddStaffDialog() {

        View view =
                LayoutInflater.from(this)
                        .inflate(
                                R.layout.dialog_add_staff,
                                null
                        );


        TextInputEditText etStaffName =
                view.findViewById(
                        R.id.etStaffName
                );


        TextInputEditText etStaffEmail =
                view.findViewById(
                        R.id.etStaffEmail
                );


        TextInputEditText etStaffPassword =
                view.findViewById(
                        R.id.etStaffPassword
                );


        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setPositiveButton(
                                "Create Staff",
                                null
                        )
                        .create();


        dialog.setOnShowListener(
                dialogInterface -> {

                    Button createButton =
                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            );


                    createButton.setOnClickListener(
                            v -> {

                                // =================================
                                // Name
                                // =================================

                                String name =
                                        etStaffName.getText() == null
                                                ? ""
                                                : etStaffName
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                // =================================
                                // Email
                                // =================================

                                String email =
                                        etStaffEmail.getText() == null
                                                ? ""
                                                : etStaffEmail
                                                  .getText()
                                                  .toString()
                                                  .trim()
                                                  .toLowerCase();


                                // =================================
                                // Password
                                // =================================

                                String password =
                                        etStaffPassword.getText() == null
                                                ? ""
                                                : etStaffPassword
                                                  .getText()
                                                  .toString();


                                // =================================
                                // Validate Name
                                // =================================

                                if (name.isEmpty()) {

                                    etStaffName.setError(
                                            "Staff name is required"
                                    );

                                    etStaffName.requestFocus();

                                    return;
                                }


                                // =================================
                                // Validate Email
                                // =================================

                                if (email.isEmpty()) {

                                    etStaffEmail.setError(
                                            "Email is required"
                                    );

                                    etStaffEmail.requestFocus();

                                    return;
                                }


                                if (!Patterns.EMAIL_ADDRESS
                                        .matcher(email)
                                        .matches()) {

                                    etStaffEmail.setError(
                                            "Enter a valid email"
                                    );

                                    etStaffEmail.requestFocus();

                                    return;
                                }


                                // =================================
                                // Validate Password
                                // =================================

                                if (password.isEmpty()) {

                                    etStaffPassword.setError(
                                            "Password is required"
                                    );

                                    etStaffPassword.requestFocus();

                                    return;
                                }


                                if (password.length() < 6) {

                                    etStaffPassword.setError(
                                            "Password must be at least 6 characters"
                                    );

                                    etStaffPassword.requestFocus();

                                    return;
                                }


                                // =================================
                                // Owner UID
                                // =================================

                                String ownerUid =
                                        UserSession.getUserId();


                                if (ownerUid == null ||
                                        ownerUid.trim().isEmpty()) {

                                    Toast.makeText(
                                            StaffActivity.this,
                                            "Owner session not found",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }


                                // =================================
                                // Disable Button
                                // =================================

                                createButton.setEnabled(
                                        false
                                );

                                createButton.setText(
                                        "Creating..."
                                );


                                // =================================
                                // Create Staff Account
                                // =================================

                                userRepository.createStaffAccount(
                                        StaffActivity.this,
                                        name,
                                        email,
                                        password,
                                        ownerUid,
                                        new UserRepository.OnStaffCreateListener() {

                                            @Override
                                            public void onSuccess(
                                                    User user
                                            ) {

                                                Toast.makeText(
                                                        StaffActivity.this,
                                                        "Staff account created successfully",
                                                        Toast.LENGTH_LONG
                                                ).show();


                                                dialog.dismiss();


                                                loadStaff();
                                            }


                                            @Override
                                            public void onError(
                                                    String error
                                            ) {

                                                createButton.setEnabled(
                                                        true
                                                );

                                                createButton.setText(
                                                        "Create Staff"
                                                );


                                                Toast.makeText(
                                                        StaffActivity.this,
                                                        error != null &&
                                                                !error.trim().isEmpty()
                                                                ? error
                                                                : "Failed to create staff account",
                                                        Toast.LENGTH_LONG
                                                ).show();
                                            }
                                        }
                                );
                            }
                    );
                }
        );


        dialog.show();
    }


    // =========================================================
    // Load Staff
    // =========================================================

    private void loadStaff() {

        userRepository.getStaffUsers(
                new UserRepository.OnUsersResultListener() {

                    @Override
                    public void onSuccess(
                            List<User> users
                    ) {

                        staffList.clear();


                        if (users != null) {

                            staffList.addAll(
                                    users
                            );
                        }


                        staffAdapter.notifyDataSetChanged();


                        updateEmptyState();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        Toast.makeText(
                                StaffActivity.this,
                                "Failed to load staff: "
                                        + (
                                        error != null
                                                ? error
                                                : "Unknown error"
                                ),
                                Toast.LENGTH_LONG
                        ).show();


                        updateEmptyState();
                    }
                }
        );
    }


    // =========================================================
    // Empty State
    // =========================================================

    private void updateEmptyState() {

        if (tvEmptyStaff == null ||
                rvStaff == null) {

            return;
        }


        if (staffList.isEmpty()) {

            tvEmptyStaff.setVisibility(
                    View.VISIBLE
            );

            rvStaff.setVisibility(
                    View.GONE
            );

        } else {

            tvEmptyStaff.setVisibility(
                    View.GONE
            );

            rvStaff.setVisibility(
                    View.VISIBLE
            );
        }
    }
}