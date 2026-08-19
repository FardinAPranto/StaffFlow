package com.fi.staffflow.repository;

import com.fi.staffflow.model.Project;
import com.fi.staffflow.model.Transaction;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class TransactionRepository {

    private final FirebaseFirestore db;


    // =========================================================
    // Constructor
    // =========================================================

    public TransactionRepository() {

        db = FirebaseFirestore.getInstance();
    }


    // =========================================================
    // Add Transaction
    // =========================================================

    public void addTransaction(
            Transaction transaction,
            OnTransactionResultListener listener
    ) {

        // =====================================================
        // Transaction Validation
        // =====================================================

        if (transaction == null) {

            listener.onError(
                    "Transaction cannot be null"
            );

            return;
        }


        // =====================================================
        // Project ID Validation
        // =====================================================

        if (
                transaction.getProjectId() == null
                        ||
                        transaction.getProjectId()
                                .trim()
                                .isEmpty()
        ) {

            listener.onError(
                    "Project ID is missing"
            );

            return;
        }


        // =====================================================
        // Amount Validation
        // =====================================================

        if (transaction.getAmount() <= 0) {

            listener.onError(
                    "Amount must be greater than 0"
            );

            return;
        }


        // =====================================================
        // Transaction Type Validation
        // =====================================================

        if (
                transaction.getType() == null
                        ||
                        transaction.getType()
                                .trim()
                                .isEmpty()
        ) {

            listener.onError(
                    "Transaction type is required"
            );

            return;
        }


        // =====================================================
        // Normalize Transaction Type
        // =====================================================

        String type =
                transaction.getType()
                        .trim()
                        .toUpperCase(
                                Locale.US
                        );


        // =====================================================
        // Validate Transaction Type
        //
        // Supported:
        //
        // INCOME
        // EXPENSE
        // BALANCE_ADDED
        //
        // =====================================================

        if (
                !"INCOME".equals(type)
                        &&
                        !"EXPENSE".equals(type)
                        &&
                        !"BALANCE_ADDED".equals(type)
        ) {

            listener.onError(
                    "Invalid transaction type"
            );

            return;
        }


        // =====================================================
        // Save Normalized Type
        // =====================================================

        transaction.setType(
                type
        );


        // =====================================================
        // Project ID
        // =====================================================

        String projectId =
                transaction.getProjectId()
                        .trim();


        // =====================================================
        // Project Reference
        // =====================================================

        DocumentReference projectRef =
                db.collection("projects")
                        .document(projectId);


        // =====================================================
        // Transaction Reference
        // =====================================================

        DocumentReference transactionRef =
                db.collection("transactions")
                        .document();


        // =====================================================
        // Generate Transaction ID
        // =====================================================

        transaction.setTransactionId(
                transactionRef.getId()
        );


        // =====================================================
        // Ensure Created At
        // =====================================================

        if (transaction.getCreatedAt() <= 0) {

            transaction.setCreatedAt(
                    System.currentTimeMillis()
            );
        }


        // =====================================================
        // Firestore Transaction
        // =====================================================

        db.runTransaction(
                        firestoreTransaction -> {

                            // =========================================
                            // Get Project
                            // =========================================

                            DocumentSnapshot projectSnapshot =
                                    firestoreTransaction.get(
                                            projectRef
                                    );


                            // =========================================
                            // Project Exists?
                            // =========================================

                            if (!projectSnapshot.exists()) {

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
                                        "Unable to load project"
                                );
                            }


                            // =========================================
                            // Current Balance
                            // =========================================

                            double currentBalance =
                                    project.getBalance();


                            // =========================================
                            // Amount
                            // =========================================

                            double amount =
                                    transaction.getAmount();


                            double newBalance;


                            // =================================================
                            // INCOME
                            //
                            // Owner income:
                            //
                            // 1000 + 500
                            // = 1500
                            //
                            // =================================================

                            if (
                                    "INCOME".equals(type)
                            ) {

                                newBalance =
                                        currentBalance
                                                + amount;
                            }


                            // =================================================
                            // BALANCE_ADDED
                            //
                            // Staff can add project balance.
                            //
                            // Example:
                            //
                            // Balance = 1000
                            // Add = 500
                            // New Balance = 1500
                            //
                            // =================================================

                            else if (
                                    "BALANCE_ADDED".equals(type)
                            ) {

                                newBalance =
                                        currentBalance
                                                + amount;
                            }


                            // =================================================
                            // EXPENSE
                            //
                            // IMPORTANT:
                            //
                            // No balance restriction.
                            //
                            // Balance can become negative.
                            //
                            // Example:
                            //
                            // 0 - 500 = -500
                            //
                            // -500 - 1000 = -1500
                            //
                            // =================================================

                            else {

                                newBalance =
                                        currentBalance
                                                - amount;
                            }


                            // =================================================
                            // Update Project Balance
                            // =================================================

                            firestoreTransaction.update(
                                    projectRef,
                                    "balance",
                                    newBalance
                            );


                            // =================================================
                            // Save Transaction
                            // =================================================

                            firestoreTransaction.set(
                                    transactionRef,
                                    transaction
                            );


                            // =================================================
                            // Return New Balance
                            // =================================================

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
                                            "Transaction failed"
                                    )
                            );
                        }
                );
    }


    // =========================================================
    // Get Project Transactions
    // =========================================================

    public void getTransactions(
            String projectId,
            OnTransactionsListener listener
    ) {

        // =====================================================
        // Project ID Validation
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
        // Load Transactions
        // =====================================================

        db.collection("transactions")
                .whereEqualTo(
                        "projectId",
                        projectId.trim()
                )
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            List<Transaction> transactions =
                                    new ArrayList<>();


                            // =================================================
                            // Convert Documents
                            // =================================================

                            for (
                                    DocumentSnapshot document
                                    : querySnapshot.getDocuments()
                            ) {

                                try {

                                    Transaction transaction =
                                            document.toObject(
                                                    Transaction.class
                                            );


                                    if (transaction == null) {

                                        continue;
                                    }


                                    // =========================================
                                    // Ensure Transaction ID
                                    // =========================================

                                    if (
                                            transaction
                                                    .getTransactionId()
                                                    == null
                                                    ||
                                                    transaction
                                                            .getTransactionId()
                                                            .trim()
                                                            .isEmpty()
                                    ) {

                                        transaction.setTransactionId(
                                                document.getId()
                                        );
                                    }


                                    // =========================================
                                    // Ensure Type Is Normalized
                                    // =========================================

                                    if (
                                            transaction.getType() != null
                                    ) {

                                        transaction.setType(
                                                transaction.getType()
                                                        .trim()
                                                        .toUpperCase(
                                                                Locale.US
                                                        )
                                        );
                                    }


                                    transactions.add(
                                            transaction
                                    );

                                } catch (
                                        Exception ignored
                                ) {

                                    // Skip malformed document.
                                }
                            }


                            // =================================================
                            // Sort Latest → Oldest
                            // =================================================

                            Collections.sort(
                                    transactions,
                                    (first, second) ->
                                            Long.compare(
                                                    second.getCreatedAt(),
                                                    first.getCreatedAt()
                                            )
                            );


                            // =================================================
                            // Success
                            // =================================================

                            listener.onSuccess(
                                    transactions
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    getErrorMessage(
                                            e,
                                            "Failed to load transactions"
                                    )
                            );
                        }
                );
    }


    // =========================================================
    // Get Error Message
    // =========================================================

    private String getErrorMessage(
            Exception e,
            String fallback
    ) {

        if (e == null) {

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
    // Transaction Result Listener
    // =========================================================

    public interface OnTransactionResultListener {

        void onSuccess(
                double newBalance
        );


        void onError(
                String error
        );
    }


    // =========================================================
    // Transactions Result Listener
    // =========================================================

    public interface OnTransactionsListener {

        void onSuccess(
                List<Transaction> transactions
        );


        void onError(
                String error
        );
    }
}