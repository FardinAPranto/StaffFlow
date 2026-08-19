package com.fi.staffflow.repository;

import com.fi.staffflow.model.AuditLog;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AuditLogRepository {

    private final FirebaseFirestore db;

    private static final String COLLECTION =
            "audit_logs";

    public AuditLogRepository() {
        db = FirebaseFirestore.getInstance();
    }


    // =========================================================
    // Add Audit Log
    // =========================================================

    public void addLog(
            String action,
            String performedBy,
            String targetId,
            String targetType,
            String description,
            OnAuditLogListener listener
    ) {

        if (action == null ||
                action.trim().isEmpty()) {

            listener.onError(
                    "Audit action is missing"
            );

            return;
        }

        if (performedBy == null ||
                performedBy.trim().isEmpty()) {

            listener.onError(
                    "Performed by is missing"
            );

            return;
        }

        String logId =
                db.collection(COLLECTION)
                        .document()
                        .getId();

        AuditLog auditLog =
                new AuditLog(
                        logId,
                        action,
                        performedBy,
                        targetId,
                        targetType,
                        description,
                        Timestamp.now()
                );

        db.collection(COLLECTION)
                .document(logId)
                .set(auditLog)
                .addOnSuccessListener(
                        unused -> {

                            listener.onSuccess(
                                    logId
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to create audit log"
                            );
                        }
                );
    }


    // =========================================================
    // Get Recent Audit Logs
    // =========================================================

    public void getRecentLogs(
            OnAuditLogsListener listener
    ) {

        db.collection(COLLECTION)
                .orderBy(
                        "timestamp",
                        com.google.firebase.firestore.Query.Direction.DESCENDING
                )
                .limit(100)
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            List<AuditLog> logs =
                                    new ArrayList<>();

                            for (
                                    com.google.firebase.firestore.DocumentSnapshot document
                                    : querySnapshot.getDocuments()
                            ) {

                                AuditLog log =
                                        document.toObject(
                                                AuditLog.class
                                        );

                                if (log != null) {
                                    logs.add(log);
                                }
                            }

                            listener.onSuccess(
                                    logs
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to load audit logs"
                            );
                        }
                );
    }


    // =========================================================
    // Listener
    // =========================================================

    public interface OnAuditLogListener {

        void onSuccess(
                String logId
        );

        void onError(
                String error
        );
    }


    public interface OnAuditLogsListener {

        void onSuccess(
                List<AuditLog> logs
        );

        void onError(
                String error
        );
    }
}