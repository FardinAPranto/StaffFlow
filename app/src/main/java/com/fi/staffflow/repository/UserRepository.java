package com.fi.staffflow.repository;

import android.content.Context;

import com.fi.staffflow.model.User;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    // =========================================================
    // Firebase Firestore
    // =========================================================

    private final FirebaseFirestore db;


    // =========================================================
    // Constructor
    // =========================================================

    public UserRepository() {

        db = FirebaseFirestore.getInstance();
    }


    // =========================================================
    // Get Current User
    // =========================================================

    public void getCurrentUser(
            String userId,
            OnUserResultListener listener
    ) {

        if (userId == null ||
                userId.trim().isEmpty()) {

            listener.onError(
                    "User ID is missing"
            );

            return;
        }


        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(
                        documentSnapshot -> {

                            if (!documentSnapshot.exists()) {

                                listener.onError(
                                        "User profile not found"
                                );

                                return;
                            }


                            User user =
                                    documentSnapshot.toObject(
                                            User.class
                                    );


                            if (user == null) {

                                listener.onError(
                                        "Unable to read user profile"
                                );

                                return;
                            }


                            listener.onSuccess(
                                    user
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to load user"
                            );
                        }
                );
    }


    // =========================================================
    // Get Staff Users
    // =========================================================

    public void getStaffUsers(
            OnUsersResultListener listener
    ) {

        db.collection("users")
                .whereEqualTo(
                        "role",
                        "STAFF"
                )
                .get()
                .addOnSuccessListener(
                        queryDocumentSnapshots -> {

                            List<User> staffList =
                                    new ArrayList<>();


                            for (
                                    DocumentSnapshot document
                                    : queryDocumentSnapshots
                                    .getDocuments()
                            ) {

                                User user =
                                        document.toObject(
                                                User.class
                                        );


                                if (user != null) {

                                    staffList.add(
                                            user
                                    );
                                }
                            }


                            listener.onSuccess(
                                    staffList
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to load staff"
                            );
                        }
                );
    }


    // =========================================================
    // Find Staff By Email
    // =========================================================

    public void findStaffByEmail(
            String email,
            OnUserResultListener listener
    ) {

        if (email == null ||
                email.trim().isEmpty()) {

            listener.onError(
                    "Email is required"
            );

            return;
        }


        String normalizedEmail =
                email.trim().toLowerCase();


        db.collection("users")
                .whereEqualTo(
                        "email",
                        normalizedEmail
                )
                .whereEqualTo(
                        "role",
                        "STAFF"
                )
                .limit(1)
                .get()
                .addOnSuccessListener(
                        queryDocumentSnapshots -> {

                            if (
                                    queryDocumentSnapshots
                                            .isEmpty()
                            ) {

                                listener.onError(
                                        "Staff not found"
                                );

                                return;
                            }


                            User user =
                                    queryDocumentSnapshots
                                            .getDocuments()
                                            .get(0)
                                            .toObject(
                                                    User.class
                                            );


                            if (user == null) {

                                listener.onError(
                                        "Unable to read staff profile"
                                );

                                return;
                            }


                            listener.onSuccess(
                                    user
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to find staff"
                            );
                        }
                );
    }


    // =========================================================
    // Create Staff Firebase Authentication Account
    // =========================================================
    //
    // IMPORTANT:
    //
    // Primary FirebaseAuth = Owner
    //
    // Secondary FirebaseAuth = Staff creation
    //
    // This keeps Owner logged in.
    //
    // =========================================================

    public void createStaffAccount(
            Context context,
            String name,
            String email,
            String password,
            String createdBy,
            OnStaffCreateListener listener
    ) {

        // =====================================================
        // Validate Context
        // =====================================================

        if (context == null) {

            listener.onError(
                    "Context is missing"
            );

            return;
        }


        // =====================================================
        // Validate Name
        // =====================================================

        if (name == null ||
                name.trim().isEmpty()) {

            listener.onError(
                    "Staff name is required"
            );

            return;
        }


        // =====================================================
        // Validate Email
        // =====================================================

        if (email == null ||
                email.trim().isEmpty()) {

            listener.onError(
                    "Staff email is required"
            );

            return;
        }


        // =====================================================
        // Validate Password
        // =====================================================

        if (password == null ||
                password.length() < 6) {

            listener.onError(
                    "Password must be at least 6 characters"
            );

            return;
        }


        // =====================================================
        // Validate Owner ID
        // =====================================================

        if (createdBy == null ||
                createdBy.trim().isEmpty()) {

            listener.onError(
                    "Owner ID is missing"
            );

            return;
        }


        // =====================================================
        // Prepare Final Values
        // =====================================================

        final String finalName =
                name.trim();


        final String finalEmail =
                email.trim().toLowerCase();


        final String finalPassword =
                password;


        final String finalCreatedBy =
                createdBy.trim();


        // =====================================================
        // Get Main Firebase App
        // =====================================================

        FirebaseApp mainApp;

        try {

            mainApp =
                    FirebaseApp.getInstance();

        } catch (Exception exception) {

            listener.onError(
                    "Firebase is not initialized"
            );

            return;
        }


        Context appContext =
                mainApp.getApplicationContext();


        // =====================================================
        // Secondary Firebase App Name
        // =====================================================

        String secondaryAppName =
                "StaffCreationApp_"
                        + System.currentTimeMillis();


        FirebaseApp secondaryApp;


        // =====================================================
        // Initialize Secondary Firebase App
        // =====================================================

        try {

            FirebaseOptions options =
                    FirebaseOptions.fromResource(
                            appContext
                    );


            if (options == null) {

                listener.onError(
                        "Firebase configuration not found"
                );

                return;
            }


            secondaryApp =
                    FirebaseApp.initializeApp(
                            appContext,
                            options,
                            secondaryAppName
                    );


            if (secondaryApp == null) {

                listener.onError(
                        "Failed to initialize Firebase"
                );

                return;
            }

        } catch (Exception exception) {

            listener.onError(
                    exception.getMessage() != null
                            ? exception.getMessage()
                            : "Failed to initialize secondary Firebase"
            );

            return;
        }


        // =====================================================
        // Secondary Firebase Authentication
        // =====================================================

        FirebaseAuth secondaryAuth =
                FirebaseAuth.getInstance(
                        secondaryApp
                );


        // =====================================================
        // Create Firebase Authentication Account
        // =====================================================

        secondaryAuth
                .createUserWithEmailAndPassword(
                        finalEmail,
                        finalPassword
                )
                .addOnSuccessListener(
                        authResult -> {

                            // =========================================
                            // Get Firebase User
                            // =========================================

                            FirebaseUser firebaseUser =
                                    authResult.getUser();


                            if (firebaseUser == null) {

                                secondaryAuth.signOut();

                                cleanupSecondaryApp(
                                        secondaryApp
                                );

                                listener.onError(
                                        "Failed to create staff account"
                                );

                                return;
                            }


                            // =========================================
                            // Get Staff UID
                            // =========================================

                            String staffUid =
                                    firebaseUser.getUid();


                            // =========================================
                            // Create Staff Model
                            // =========================================

                            User staffUser =
                                    new User(
                                            staffUid,
                                            finalName,
                                            finalEmail,
                                            "STAFF",
                                            true
                                    );


                            // =========================================
                            // Create Firestore Profile
                            // =========================================

                            db.collection("users")
                                    .document(staffUid)
                                    .set(
                                            createStaffFirestoreData(
                                                    staffUser,
                                                    finalCreatedBy
                                            )
                                    )
                                    .addOnSuccessListener(
                                            unused -> {

                                                // =================================
                                                // Sign Out Secondary Auth
                                                // =================================

                                                secondaryAuth.signOut();


                                                // =================================
                                                // Delete Secondary Firebase App
                                                // =================================

                                                cleanupSecondaryApp(
                                                        secondaryApp
                                                );


                                                // =================================
                                                // Notify Success
                                                // =================================

                                                listener.onSuccess(
                                                        staffUser
                                                );
                                            }
                                    )
                                    .addOnFailureListener(
                                            firestoreError -> {

                                                // =================================
                                                // Rollback Authentication Account
                                                // =================================

                                                FirebaseUser currentUser =
                                                        secondaryAuth
                                                                .getCurrentUser();


                                                if (currentUser != null) {

                                                    currentUser
                                                            .delete()
                                                            .addOnCompleteListener(
                                                                    deleteTask -> {

                                                                        secondaryAuth
                                                                                .signOut();


                                                                        cleanupSecondaryApp(
                                                                                secondaryApp
                                                                        );


                                                                        String errorMessage =
                                                                                firestoreError
                                                                                        .getMessage();


                                                                        if (
                                                                                errorMessage == null ||
                                                                                        errorMessage
                                                                                                .trim()
                                                                                                .isEmpty()
                                                                        ) {

                                                                            errorMessage =
                                                                                    "Failed to create staff profile";
                                                                        }


                                                                        listener.onError(
                                                                                errorMessage
                                                                        );
                                                                    }
                                                            );

                                                } else {

                                                    secondaryAuth.signOut();


                                                    cleanupSecondaryApp(
                                                            secondaryApp
                                                    );


                                                    String errorMessage =
                                                            firestoreError
                                                                    .getMessage();


                                                    if (
                                                            errorMessage == null ||
                                                                    errorMessage
                                                                            .trim()
                                                                            .isEmpty()
                                                    ) {

                                                        errorMessage =
                                                                "Failed to create staff profile";
                                                    }


                                                    listener.onError(
                                                            errorMessage
                                                    );
                                                }
                                            }
                                    );
                        }
                )
                .addOnFailureListener(
                        authError -> {

                            // =========================================
                            // Cleanup Secondary Firebase App
                            // =========================================

                            cleanupSecondaryApp(
                                    secondaryApp
                            );


                            // =========================================
                            // Duplicate Email
                            // =========================================

                            if (
                                    authError
                                            instanceof FirebaseAuthUserCollisionException
                            ) {

                                listener.onError(
                                        "An account with this email already exists"
                                );

                                return;
                            }


                            // =========================================
                            // Authentication Error
                            // =========================================

                            String errorMessage =
                                    authError.getMessage();


                            if (
                                    errorMessage == null ||
                                            errorMessage
                                                    .trim()
                                                    .isEmpty()
                            ) {

                                errorMessage =
                                        "Failed to create staff account";
                            }


                            listener.onError(
                                    errorMessage
                            );
                        }
                );
    }


    // =========================================================
    // Create Firestore Staff Data
    // =========================================================

    private UserFirestoreData createStaffFirestoreData(
            User user,
            String createdBy
    ) {

        return new UserFirestoreData(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                createdBy
        );
    }


    // =========================================================
    // Firestore Staff Data
    // =========================================================

    private static class UserFirestoreData {

        private String userId;

        private String name;

        private String email;

        private String role;

        private boolean active;

        private String createdBy;


        UserFirestoreData(
                String userId,
                String name,
                String email,
                String role,
                boolean active,
                String createdBy
        ) {

            this.userId = userId;

            this.name = name;

            this.email = email;

            this.role = role;

            this.active = active;

            this.createdBy = createdBy;
        }


        public String getUserId() {

            return userId;
        }


        public String getName() {

            return name;
        }


        public String getEmail() {

            return email;
        }


        public String getRole() {

            return role;
        }


        public boolean isActive() {

            return active;
        }


        public String getCreatedBy() {

            return createdBy;
        }
    }


    // =========================================================
    // Cleanup Secondary Firebase App
    // =========================================================

    private void cleanupSecondaryApp(
            FirebaseApp secondaryApp
    ) {

        if (secondaryApp == null) {

            return;
        }


        try {

            secondaryApp.delete();

        } catch (Exception ignored) {

            // Nothing to do
        }
    }


    // =========================================================
    // Update Staff Profile
    // =========================================================

    public void updateStaff(
            User user,
            OnUserResultListener listener
    ) {

        if (user == null) {

            listener.onError(
                    "Staff cannot be null"
            );

            return;
        }


        if (user.getUserId() == null ||
                user.getUserId().trim().isEmpty()) {

            listener.onError(
                    "Staff ID is missing"
            );

            return;
        }


        if (user.getName() == null ||
                user.getName().trim().isEmpty()) {

            listener.onError(
                    "Staff name is required"
            );

            return;
        }


        if (user.getEmail() == null ||
                user.getEmail().trim().isEmpty()) {

            listener.onError(
                    "Staff email is required"
            );

            return;
        }


        user.setRole(
                "STAFF"
        );


        db.collection("users")
                .document(
                        user.getUserId()
                )
                .set(
                        user
                )
                .addOnSuccessListener(
                        unused -> {

                            listener.onSuccess(
                                    user
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to update staff"
                            );
                        }
                );
    }


    // =========================================================
    // Update Staff Active Status
    // =========================================================

    public void updateStaffActiveStatus(
            String userId,
            boolean active,
            OnUserResultListener listener
    ) {

        if (userId == null ||
                userId.trim().isEmpty()) {

            listener.onError(
                    "Staff ID is missing"
            );

            return;
        }

        db.collection("users")
                .document(userId)
                .update(
                        "active",
                        active
                )
                .addOnSuccessListener(
                        unused -> {

                            listener.onSuccess(
                                    null
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to update staff status"
                            );
                        }
                );
    }


    // =========================================================
    // Staff Create Listener
    // =========================================================

    public interface OnStaffCreateListener {

        void onSuccess(
                User user
        );

        void onError(
                String error
        );
    }


    // =========================================================
    // User Result Listener
    // =========================================================

    public interface OnUserResultListener {

        void onSuccess(
                User user
        );

        void onError(
                String error
        );
    }
    // =========================================================
    // Users Result Listener
    // =========================================================

    public interface OnUsersResultListener {

        void onSuccess(
                List<User> users
        );
        void onError(
                String error
        );
    }
}