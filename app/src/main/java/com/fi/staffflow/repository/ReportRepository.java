package com.fi.staffflow.repository;

import com.fi.staffflow.repository.ReportRepository;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ReportRepository {

    private final FirebaseFirestore db;

    public ReportRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void getReport(
            OnReportListener listener
    ) {

        db.collection("projects")
                .whereEqualTo("active", true)
                .get()
                .addOnSuccessListener(projectSnapshot -> {

                    int totalProjects =
                            projectSnapshot.size();

                    double balanceValue = 0.0;

                    for (
                            DocumentSnapshot document
                            : projectSnapshot.getDocuments()
                    ) {

                        Double balance =
                                document.getDouble("balance");

                        if (balance != null) {
                            balanceValue += balance;
                        }
                    }

                    // Make final copy for inner callbacks
                    final double finalTotalBalance =
                            balanceValue;


                    db.collection("transactions")
                            .get()
                            .addOnSuccessListener(
                                    transactionSnapshot -> {

                                        double incomeValue = 0.0;
                                        double expenseValue = 0.0;

                                        for (
                                                DocumentSnapshot document
                                                : transactionSnapshot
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

                                            if (
                                                    type == null ||
                                                            amount == null
                                            ) {
                                                continue;
                                            }

                                            if (
                                                    "INCOME".equalsIgnoreCase(
                                                            type
                                                    )
                                            ) {

                                                incomeValue += amount;

                                            } else if (
                                                    "EXPENSE".equalsIgnoreCase(
                                                            type
                                                    )
                                            ) {

                                                expenseValue += amount;
                                            }
                                        }

                                        final double finalTotalIncome =
                                                incomeValue;

                                        final double finalTotalExpense =
                                                expenseValue;


                                        db.collection("users")
                                                .whereEqualTo(
                                                        "role",
                                                        "STAFF"
                                                )
                                                .get()
                                                .addOnSuccessListener(
                                                        staffSnapshot -> {

                                                            int totalStaff =
                                                                    staffSnapshot
                                                                            .size();

                                                            int activeStaff =
                                                                    0;

                                                            for (
                                                                    DocumentSnapshot document
                                                                    : staffSnapshot
                                                                    .getDocuments()
                                                            ) {

                                                                Boolean active =
                                                                        document
                                                                                .getBoolean(
                                                                                        "active"
                                                                                );

                                                                if (
                                                                        Boolean.TRUE
                                                                                .equals(
                                                                                        active
                                                                                )
                                                                ) {

                                                                    activeStaff++;
                                                                }
                                                            }

                                                            int inactiveStaff =
                                                                    totalStaff
                                                                            - activeStaff;

                                                            double netMovement =
                                                                    finalTotalIncome
                                                                            - finalTotalExpense;


                                                            listener.onSuccess(
                                                                    totalProjects,
                                                                    finalTotalBalance,
                                                                    finalTotalIncome,
                                                                    finalTotalExpense,
                                                                    netMovement,
                                                                    totalStaff,
                                                                    activeStaff,
                                                                    inactiveStaff
                                                            );
                                                        }
                                                )
                                                .addOnFailureListener(
                                                        e ->
                                                                listener.onError(
                                                                        getErrorMessage(
                                                                                e,
                                                                                "Failed to load staff"
                                                                        )
                                                                )
                                                );
                                    }
                            )
                            .addOnFailureListener(
                                    e ->
                                            listener.onError(
                                                    getErrorMessage(
                                                            e,
                                                            "Failed to load transactions"
                                                    )
                                            )
                            );
                })
                .addOnFailureListener(
                        e ->
                                listener.onError(
                                        getErrorMessage(
                                                e,
                                                "Failed to load projects"
                                        )
                                )
                );
    }


    private String getErrorMessage(
            Exception e,
            String fallback
    ) {

        if (
                e != null &&
                        e.getMessage() != null &&
                        !e.getMessage()
                                .trim()
                                .isEmpty()
        ) {

            return e.getMessage();
        }

        return fallback;
    }


    public interface OnReportListener {

        void onSuccess(
                int totalProjects,
                double totalBalance,
                double totalIncome,
                double totalExpense,
                double netMovement,
                int totalStaff,
                int activeStaff,
                int inactiveStaff
        );

        void onError(
                String error
        );
    }
}