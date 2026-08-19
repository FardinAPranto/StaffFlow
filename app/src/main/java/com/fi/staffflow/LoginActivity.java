package com.fi.staffflow;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.fi.staffflow.model.User;
import com.fi.staffflow.repository.UserRepository;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etLoginEmail;
    private TextInputEditText etLoginPassword;
    private Button btnLogin;

    private FirebaseAuth auth;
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
                R.layout.activity_login
        );


        auth =
                FirebaseAuth.getInstance();

        userRepository =
                new UserRepository();


        // =====================================================
        // Existing Firebase Session
        // =====================================================

        if (
                auth.getCurrentUser() != null
        ) {

            loadCurrentUserProfile(
                    auth.getCurrentUser()
            );

            return;
        }


        initializeViews();

        setupLoginButton();
    }


    // =========================================================
    // Initialize Views
    // =========================================================

    private void initializeViews() {

        etLoginEmail =
                findViewById(
                        R.id.etLoginEmail
                );

        etLoginPassword =
                findViewById(
                        R.id.etLoginPassword
                );

        btnLogin =
                findViewById(
                        R.id.btnLogin
                );
    }


    // =========================================================
    // Login Button
    // =========================================================

    private void setupLoginButton() {

        btnLogin.setOnClickListener(
                v -> {

                    String email =
                            etLoginEmail.getText() == null
                                    ? ""
                                    : etLoginEmail
                                      .getText()
                                      .toString()
                                      .trim();


                    String password =
                            etLoginPassword.getText() == null
                                    ? ""
                                    : etLoginPassword
                                      .getText()
                                      .toString();


                    // =========================================
                    // Email Validation
                    // =========================================

                    if (email.isEmpty()) {

                        etLoginEmail.setError(
                                "Email is required"
                        );

                        etLoginEmail.requestFocus();

                        return;
                    }


                    // =========================================
                    // Password Validation
                    // =========================================

                    if (password.isEmpty()) {

                        etLoginPassword.setError(
                                "Password is required"
                        );

                        etLoginPassword.requestFocus();

                        return;
                    }


                    if (password.length() < 6) {

                        etLoginPassword.setError(
                                "Password must be at least 6 characters"
                        );

                        etLoginPassword.requestFocus();

                        return;
                    }


                    loginUser(
                            email,
                            password
                    );
                }
        );
    }


    // =========================================================
    // Firebase Login
    // =========================================================

    private void loginUser(
            String email,
            String password
    ) {

        btnLogin.setEnabled(
                false
        );

        btnLogin.setText(
                "Logging in..."
        );


        auth.signInWithEmailAndPassword(
                        email,
                        password
                )
                .addOnSuccessListener(
                        authResult -> {

                            FirebaseUser firebaseUser =
                                    authResult.getUser();


                            if (
                                    firebaseUser == null
                            ) {

                                showLoginError(
                                        "Unable to get logged-in user"
                                );

                                return;
                            }


                            loadCurrentUserProfile(
                                    firebaseUser
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            showLoginError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Login failed"
                            );
                        }
                );
    }


    // =========================================================
    // Load Firestore User Profile
    // =========================================================

    private void loadCurrentUserProfile(
            FirebaseUser firebaseUser
    ) {

        String userId =
                firebaseUser.getUid();


        userRepository.getCurrentUser(
                userId,
                new UserRepository.OnUserResultListener() {

                    @Override
                    public void onSuccess(
                            User user
                    ) {

                        // =====================================
                        // User Profile Validation
                        // =====================================

                        if (
                                user == null
                        ) {

                            auth.signOut();

                            UserSession.clear();

                            showLoginError(
                                    "User profile not found"
                            );

                            return;
                        }


                        // =====================================
                        // Active Check
                        // =====================================

                        if (
                                !user.isActive()
                        ) {

                            auth.signOut();

                            UserSession.clear();

                            showLoginError(
                                    "Your account is inactive"
                            );

                            return;
                        }


                        // =====================================
                        // Save Session
                        // =====================================

                        UserSession.setCurrentUser(
                                user
                        );


                        // =====================================
                        // Role Based Navigation
                        // =====================================

                        openDashboardScreen(
                                user
                        );
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        auth.signOut();

                        UserSession.clear();

                        showLoginError(
                                error
                        );
                    }
                }
        );
    }


    // =========================================================
    // Role Based Navigation
    // =========================================================

    private void openDashboardScreen(
            User user
    ) {

        if (
                user == null
        ) {

            auth.signOut();

            UserSession.clear();

            showLoginError(
                    "Invalid user profile"
            );

            return;
        }


        String role =
                user.getRole();


        // =====================================================
        // OWNER
        // =====================================================

        if (
                "OWNER".equalsIgnoreCase(
                        role
                )
        ) {

            Intent intent =
                    new Intent(
                            LoginActivity.this,
                            DashboardActivity.class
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

            return;
        }


        // =====================================================
        // STAFF
        // =====================================================

        if (
                "STAFF".equalsIgnoreCase(
                        role
                )
        ) {

            Intent intent =
                    new Intent(
                            LoginActivity.this,
                            MainActivity.class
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

            return;
        }


        // =====================================================
        // Invalid Role
        // =====================================================

        auth.signOut();

        UserSession.clear();

        showLoginError(
                "Invalid user role"
        );
    }


    // =========================================================
    // Login Error
    // =========================================================

    private void showLoginError(
            String message
    ) {

        if (
                btnLogin != null
        ) {

            btnLogin.setEnabled(
                    true
            );

            btnLogin.setText(
                    "Login"
            );
        }


        Toast.makeText(
                LoginActivity.this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}