package com.fi.staffflow.repository;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;

public class DashboardRepository {

    private final FirebaseFirestore db;

    public DashboardRepository() {

        db = FirebaseFirestore.getInstance();
    }


    // =========================================================
    // Dashboard Stats
    // =========================================================

    public void getDashboardStats(
            OnDashboardStatsListener listener
    ) {

        db.collection("projects")
                .whereEqualTo(
                        "active",
                        true
                )
                .get()
                .addOnSuccessListener(
                        projectSnapshots -> {

                            int totalProjects =
                                    projectSnapshots.size();

                            double totalBalance = projectSnapshots.getDocuments().stream().map(document -> document.getDouble(
                                    "balance"
                            )).filter(Objects::nonNull).mapToDouble(balance -> balance).sum();


                            // =================================
                            // Calculate Project Balance
                            // =================================


                            // =================================
                            // Load Transactions
                            // =================================

                            db.collection("transactions")
                                    .get()
                                    .addOnSuccessListener(
                                            transactionSnapshots -> {

                                                double totalIncome = 0;

                                                double totalExpense = 0;


                                                // =============================
                                                // Calculate Income / Expense
                                                // =============================

                                                for (
                                                        DocumentSnapshot document
                                                        : transactionSnapshots
                                                        .getDocuments()
                                                ) {

                                                    String type =
                                                            document.getString(
                                                                    "type"
                                                            );

                                                    Double amount =
                                                            document.getDouble(
                                                                    "amount"
                                                            );


                                                    if (type == null ||
                                                            amount == null) {

                                                        continue;
                                                    }


                                                    if (
                                                            "INCOME".equalsIgnoreCase(
                                                                    type
                                                            )
                                                    ) {

                                                        totalIncome +=
                                                                amount;

                                                    } else if (
                                                            "EXPENSE".equalsIgnoreCase(
                                                                    type
                                                            )
                                                    ) {

                                                        totalExpense +=
                                                                amount;
                                                    }
                                                }


                                                // =============================
                                                // Success
                                                // =============================

                                                listener.onSuccess(
                                                        totalProjects,
                                                        totalBalance,
                                                        totalIncome,
                                                        totalExpense
                                                );
                                            }
                                    )
                                    .addOnFailureListener(
                                            e -> {

                                                listener.onError(
                                                        e.getMessage() != null
                                                                ? e.getMessage()
                                                                : "Failed to load transactions"
                                                );
                                            }
                                    );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to load projects"
                            );
                        }
                );
    }


    // =========================================================
    // Listener
    // =========================================================

    public interface OnDashboardStatsListener {

        void onSuccess(
                int totalProjects,
                double totalBalance,
                double totalIncome,
                double totalExpense
        );

        void onError(
                String error
        );
    }
}