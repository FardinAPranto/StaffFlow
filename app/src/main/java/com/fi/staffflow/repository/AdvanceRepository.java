package com.fi.staffflow.repository;

import com.fi.staffflow.model.Advance;
import com.fi.staffflow.model.Project;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdvanceRepository {

    private final FirebaseFirestore db;


    // =========================================================
    // Constructor
    // =========================================================

    public AdvanceRepository() {

        db =
                FirebaseFirestore.getInstance();
    }


    // =========================================================
    // ADD ADVANCE
    // =========================================================

    public void addAdvance(
            Advance advance,
            OnAdvanceResultListener listener
    ) {

        // =====================================================
        // Advance Validation
        // =====================================================

        if (advance == null) {

            listener.onError(
                    "Advance cannot be null"
            );

            return;
        }


        // =====================================================
        // Project ID Validation
        // =====================================================

        String projectId =
                advance.getProjectId();


        if (
                projectId == null
                        ||
                        projectId.trim().isEmpty()
        ) {

            listener.onError(
                    "Project ID is missing"
            );

            return;
        }


        // =====================================================
        // Amount Validation
        // =====================================================

        if (
                advance.getAmount() <= 0
        ) {

            listener.onError(
                    "Amount must be greater than 0"
            );

            return;
        }


        // =====================================================
        // References
        // =====================================================

        DocumentReference projectRef =
                db.collection("projects")
                        .document(projectId);


        DocumentReference advanceRef =
                db.collection("advances")
                        .document();


        // =====================================================
        // Generate Advance ID
        // =====================================================

        advance.setAdvanceId(
                advanceRef.getId()
        );


        // =====================================================
        // Firestore Transaction
        // =====================================================

        db.runTransaction(
                        transaction -> {

                            // =========================================
                            // Load Project
                            // =========================================

                            DocumentSnapshot projectSnapshot =
                                    transaction.get(
                                            projectRef
                                    );


                            // =========================================
                            // Project Exists?
                            // =========================================

                            if (
                                    !projectSnapshot.exists()
                            ) {

                                throw new IllegalStateException(
                                        "Project not found"
                                );
                            }


                            // =========================================
                            // Convert Project
                            // =========================================

                            Project project =
                                    projectSnapshot.toObject(
                                            Project.class
                                    );


                            if (project == null) {

                                throw new IllegalStateException(
                                        "Unable to read project"
                                );
                            }


                            // =========================================
                            // Current Balance
                            // =========================================

                            double currentBalance =
                                    project.getBalance();


                            // =========================================
                            // Advance Amount
                            // =========================================

                            double advanceAmount =
                                    advance.getAmount();


                            /*
                             * IMPORTANT
                             *
                             * No balance restriction.
                             *
                             * Advance is allowed when:
                             *
                             * Balance = 0
                             * Balance = positive
                             * Balance = negative
                             *
                             * Example:
                             *
                             * 0 - 500 = -500
                             *
                             * -500 - 1000 = -1500
                             */


                            // =========================================
                            // Calculate New Balance
                            // =========================================

                            double newBalance =
                                    currentBalance
                                            - advanceAmount;


                            // =========================================
                            // Update Project Balance
                            // =========================================

                            transaction.update(
                                    projectRef,
                                    "balance",
                                    newBalance
                            );


                            // =========================================
                            // Save Advance
                            // =========================================

                            transaction.set(
                                    advanceRef,
                                    advance
                            );


                            // =========================================
                            // Return New Balance
                            // =========================================

                            return newBalance;
                        }
                )
                .addOnSuccessListener(
                        newBalance -> {

                            listener.onSuccess(
                                    newBalance
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    getErrorMessage(
                                            e,
                                            "Failed to save advance"
                                    )
                            );
                        }
                );
    }


    // =========================================================
    // GET PROJECT ADVANCES
    // =========================================================

    public void getAdvances(
            String projectId,
            OnAdvancesListener listener
    ) {

        // =====================================================
        // Validate Project ID
        // =====================================================

        if (
                projectId == null
                        ||
                        projectId.trim().isEmpty()
        ) {

            listener.onError(
                    "Project ID is missing"
            );

            return;
        }


        // =====================================================
        // Load Advances
        // =====================================================

        db.collection("advances")
                .whereEqualTo(
                        "projectId",
                        projectId
                )
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            List<Advance> advances =
                                    new ArrayList<>();


                            // =========================================
                            // Convert Documents
                            // =========================================

                            for (
                                    DocumentSnapshot document
                                    : querySnapshot
                                    .getDocuments()
                            ) {

                                try {

                                    Advance advance =
                                            document.toObject(
                                                    Advance.class
                                            );


                                    if (
                                            advance == null
                                    ) {

                                        continue;
                                    }


                                    // =============================
                                    // Ensure Advance ID
                                    // =============================

                                    if (
                                            advance.getAdvanceId()
                                                    == null
                                                    ||
                                                    advance.getAdvanceId()
                                                            .trim()
                                                            .isEmpty()
                                    ) {

                                        advance.setAdvanceId(
                                                document.getId()
                                        );
                                    }


                                    advances.add(
                                            advance
                                    );

                                } catch (
                                        Exception conversionError
                                ) {

                                    /*
                                     * Ignore malformed documents.
                                     * One invalid document will not
                                     * break the complete list.
                                     */
                                }
                            }


                            // =========================================
                            // Sort Latest → Oldest
                            // =========================================

                            Collections.sort(
                                    advances,
                                    (first, second) ->
                                            Long.compare(
                                                    second.getCreatedAt(),
                                                    first.getCreatedAt()
                                            )
                            );


                            // =========================================
                            // Success
                            // =========================================

                            listener.onSuccess(
                                    advances
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    getErrorMessage(
                                            e,
                                            "Failed to load advances"
                                    )
                            );
                        }
                );
    }


    // =========================================================
    // ERROR MESSAGE
    // =========================================================

    private String getErrorMessage(
            Exception e,
            String fallback
    ) {

        if (
                e == null
        ) {

            return fallback;
        }


        String message =
                e.getMessage();


        if (
                message == null
                        ||
                        message.trim().isEmpty()
        ) {

            return fallback;
        }


        return message;
    }


    // =========================================================
    // ADD ADVANCE LISTENER
    // =========================================================

    public interface OnAdvanceResultListener {

        void onSuccess(
                double newBalance
        );


        void onError(
                String error
        );
    }


    // =========================================================
    // GET ADVANCES LISTENER
    // =========================================================

    public interface OnAdvancesListener {

        void onSuccess(
                List<Advance> advances
        );


        void onError(
                String error
        );
    }
}