package com.fi.staffflow.repository;

import com.fi.staffflow.model.StaffProjectAssignment;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class StaffProjectRepository {

    private final FirebaseFirestore db;

    private static final String COLLECTION =
            "staff_project_assignments";


    // =========================================================
    // Constructor
    // =========================================================

    public StaffProjectRepository() {

        db =
                FirebaseFirestore.getInstance();
    }


    // =========================================================
    // Assign Staff To Project
    // =========================================================

    public void assignStaffToProject(
            String staffId,
            String projectId,
            String assignedBy,
            OnAssignmentListener listener
    ) {

        if (staffId == null ||
                staffId.trim().isEmpty()) {

            listener.onError(
                    "Staff ID is missing"
            );

            return;
        }


        if (projectId == null ||
                projectId.trim().isEmpty()) {

            listener.onError(
                    "Project ID is missing"
            );

            return;
        }


        if (assignedBy == null ||
                assignedBy.trim().isEmpty()) {

            listener.onError(
                    "Owner ID is missing"
            );

            return;
        }


        db.collection(COLLECTION)
                .whereEqualTo(
                        "staffId",
                        staffId
                )
                .whereEqualTo(
                        "projectId",
                        projectId
                )
                .limit(1)
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            // =================================
                            // Already Assigned
                            // =================================

                            if (!querySnapshot.isEmpty()) {

                                String assignmentId =
                                        querySnapshot
                                                .getDocuments()
                                                .get(0)
                                                .getId();


                                boolean active =
                                        Boolean.TRUE.equals(
                                                querySnapshot
                                                        .getDocuments()
                                                        .get(0)
                                                        .getBoolean(
                                                                "active"
                                                        )
                                        );


                                if (active) {

                                    listener.onError(
                                            "Staff is already assigned to this project"
                                    );

                                    return;
                                }


                                // =============================
                                // Reactivate Assignment
                                // =============================

                                db.collection(COLLECTION)
                                        .document(assignmentId)
                                        .update(
                                                "active",
                                                true,
                                                "assignedBy",
                                                assignedBy
                                        )
                                        .addOnSuccessListener(
                                                unused ->
                                                        listener.onSuccess(
                                                                assignmentId
                                                        )
                                        )
                                        .addOnFailureListener(
                                                e ->
                                                        listener.onError(
                                                                getErrorMessage(
                                                                        e,
                                                                        "Failed to activate assignment"
                                                                )
                                                        )
                                        );

                                return;
                            }


                            // =================================
                            // New Assignment
                            // =================================

                            String assignmentId =
                                    db.collection(COLLECTION)
                                            .document()
                                            .getId();


                            StaffProjectAssignment assignment =
                                    new StaffProjectAssignment(
                                            assignmentId,
                                            staffId,
                                            projectId,
                                            assignedBy,
                                            true
                                    );


                            db.collection(COLLECTION)
                                    .document(assignmentId)
                                    .set(assignment)
                                    .addOnSuccessListener(
                                            unused ->
                                                    listener.onSuccess(
                                                            assignmentId
                                                    )
                                    )
                                    .addOnFailureListener(
                                            e ->
                                                    listener.onError(
                                                            getErrorMessage(
                                                                    e,
                                                                    "Failed to assign staff"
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
                                                "Failed to check assignment"
                                        )
                                )
                );
    }


    // =========================================================
    // Get Staff Assignments
    // =========================================================

    public void getStaffAssignments(
            String staffId,
            OnAssignmentsListener listener
    ) {

        if (staffId == null ||
                staffId.trim().isEmpty()) {

            listener.onError(
                    "Staff ID is missing"
            );

            return;
        }


        db.collection(COLLECTION)
                .whereEqualTo(
                        "staffId",
                        staffId
                )
                .whereEqualTo(
                        "active",
                        true
                )
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            List<StaffProjectAssignment>
                                    assignments =
                                    new ArrayList<>();


                            for (
                                    com.google.firebase.firestore.DocumentSnapshot document
                                    : querySnapshot.getDocuments()
                            ) {

                                StaffProjectAssignment assignment =
                                        document.toObject(
                                                StaffProjectAssignment.class
                                        );


                                if (assignment != null) {

                                    assignments.add(
                                            assignment
                                    );
                                }
                            }


                            listener.onSuccess(
                                    assignments
                            );
                        }
                )
                .addOnFailureListener(
                        e ->
                                listener.onError(
                                        getErrorMessage(
                                                e,
                                                "Failed to load assignments"
                                        )
                                )
                );
    }


    // =========================================================
    // Get Project Assignments
    // =========================================================

    public void getProjectAssignments(
            String projectId,
            OnAssignmentsListener listener
    ) {

        if (projectId == null ||
                projectId.trim().isEmpty()) {

            listener.onError(
                    "Project ID is missing"
            );

            return;
        }


        db.collection(COLLECTION)
                .whereEqualTo(
                        "projectId",
                        projectId
                )
                .whereEqualTo(
                        "active",
                        true
                )
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            List<StaffProjectAssignment>
                                    assignments =
                                    new ArrayList<>();


                            for (
                                    com.google.firebase.firestore.DocumentSnapshot document
                                    : querySnapshot.getDocuments()
                            ) {

                                StaffProjectAssignment assignment =
                                        document.toObject(
                                                StaffProjectAssignment.class
                                        );


                                if (assignment != null) {

                                    assignments.add(
                                            assignment
                                    );
                                }
                            }


                            listener.onSuccess(
                                    assignments
                            );
                        }
                )
                .addOnFailureListener(
                        e ->
                                listener.onError(
                                        getErrorMessage(
                                                e,
                                                "Failed to load project staff"
                                        )
                                )
                );
    }


    // =========================================================
    // Remove Staff From Project
    // =========================================================

    public void removeStaffFromProject(
            String assignmentId,
            OnAssignmentListener listener
    ) {

        if (assignmentId == null ||
                assignmentId.trim().isEmpty()) {

            listener.onError(
                    "Assignment ID is missing"
            );

            return;
        }


        db.collection(COLLECTION)
                .document(assignmentId)
                .update(
                        "active",
                        false
                )
                .addOnSuccessListener(
                        unused ->
                                listener.onSuccess(
                                        assignmentId
                                )
                )
                .addOnFailureListener(
                        e ->
                                listener.onError(
                                        getErrorMessage(
                                                e,
                                                "Failed to remove assignment"
                                        )
                                )
                );
    }


    // =========================================================
    // Error Helper
    // =========================================================

    private String getErrorMessage(
            Exception e,
            String fallback
    ) {

        if (e != null &&
                e.getMessage() != null &&
                !e.getMessage()
                        .trim()
                        .isEmpty()) {

            return e.getMessage();
        }

        return fallback;
    }


    // =========================================================
    // Assignment Listener
    // =========================================================

    public interface OnAssignmentListener {

        void onSuccess(
                String assignmentId
        );

        void onError(
                String error
        );
    }


    // =========================================================
    // Assignments Listener
    // =========================================================

    public interface OnAssignmentsListener {

        void onSuccess(
                List<StaffProjectAssignment> assignments
        );

        void onError(
                String error
        );
    }
}