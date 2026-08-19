package com.fi.staffflow.repository;

import com.fi.staffflow.model.Project;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ProjectRepository {

    private final FirebaseFirestore db;

    public ProjectRepository() {
        db = FirebaseFirestore.getInstance();
    }


    // =========================================================
    // ADD PROJECT
    // =========================================================

    public void addProject(
            Project project,
            OnProjectResultListener listener
    ) {

        if (project == null) {

            listener.onError(
                    "Project cannot be null"
            );

            return;
        }


        if (
                project.getName() == null ||
                        project.getName().trim().isEmpty()
        ) {

            listener.onError(
                    "Project name is required"
            );

            return;
        }


        if (
                project.getCreatedBy() == null ||
                        project.getCreatedBy().trim().isEmpty()
        ) {

            listener.onError(
                    "Project creator is missing"
            );

            return;
        }


        String projectId =
                db.collection("projects")
                        .document()
                        .getId();


        project.setProjectId(
                projectId
        );


        db.collection("projects")
                .document(projectId)
                .set(project)
                .addOnSuccessListener(
                        unused -> {

                            listener.onSuccess(
                                    projectId
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to create project"
                            );
                        }
                );
    }


    // =========================================================
    // GET ALL ACTIVE PROJECTS
    // =========================================================

    public void getProjects(
            OnProjectsListener listener
    ) {

        db.collection("projects")
                .get()
                .addOnSuccessListener(
                        snapshot -> {

                            List<Project> projects =
                                    new ArrayList<>();


                            for (
                                    DocumentSnapshot document
                                    : snapshot.getDocuments()
                            ) {

                                Project project =
                                        document.toObject(
                                                Project.class
                                        );


                                if (project == null) {
                                    continue;
                                }


                                if (
                                        project.getProjectId() == null ||
                                                project.getProjectId()
                                                        .trim()
                                                        .isEmpty()
                                ) {

                                    project.setProjectId(
                                            document.getId()
                                    );
                                }


                                if (
                                        project.isActive()
                                ) {

                                    projects.add(
                                            project
                                    );
                                }
                            }


                            listener.onSuccess(
                                    projects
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
    // UPDATE PROJECT
    // =========================================================

    public void updateProject(
            Project project,
            OnProjectResultListener listener
    ) {

        if (project == null) {

            listener.onError(
                    "Project cannot be null"
            );

            return;
        }


        if (
                project.getProjectId() == null ||
                        project.getProjectId().trim().isEmpty()
        ) {

            listener.onError(
                    "Project ID is missing"
            );

            return;
        }


        db.collection("projects")
                .document(
                        project.getProjectId()
                )
                .set(project)
                .addOnSuccessListener(
                        unused -> {

                            listener.onSuccess(
                                    project.getProjectId()
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to update project"
                            );
                        }
                );
    }


    // =========================================================
    // DEACTIVATE PROJECT
    // =========================================================

    public void deactivateProject(
            String projectId,
            OnProjectResultListener listener
    ) {

        if (
                projectId == null ||
                        projectId.trim().isEmpty()
        ) {

            listener.onError(
                    "Project ID is missing"
            );

            return;
        }


        db.collection("projects")
                .document(projectId)
                .update(
                        "active",
                        false
                )
                .addOnSuccessListener(
                        unused -> {

                            listener.onSuccess(
                                    projectId
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            listener.onError(
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to deactivate project"
                            );
                        }
                );
    }


    // =========================================================
    // LISTENERS
    // =========================================================

    public interface OnProjectsListener {

        void onSuccess(
                List<Project> projects
        );

        void onError(
                String error
        );
    }


    public interface OnProjectResultListener {

        void onSuccess(
                String projectId
        );

        void onError(
                String error
        );
    }
}