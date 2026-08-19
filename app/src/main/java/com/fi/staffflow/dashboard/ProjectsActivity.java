package com.fi.staffflow.dashboard;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.fi.staffflow.adapter.ProjectAdapter;
import com.fi.staffflow.model.Project;
import com.fi.staffflow.model.StaffProjectAssignment;
import com.fi.staffflow.repository.AuditLogRepository;
import com.fi.staffflow.repository.ProjectRepository;
import com.fi.staffflow.repository.StaffProjectRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProjectsActivity extends AppCompatActivity {

    // =========================================================
    // Views
    // =========================================================

    private RecyclerView rvProjects;

    private TextView tvEmptyProjects;

    private TextInputEditText etProjectSearch;

    private FloatingActionButton fabAddProject;


    // =========================================================
    // Adapter
    // =========================================================

    private ProjectAdapter projectAdapter;


    // =========================================================
    // Project Lists
    // =========================================================

    private final List<Project> projectList =
            new ArrayList<>();

    private final List<Project> allProjects =
            new ArrayList<>();


    // =========================================================
    // Repositories
    // =========================================================

    private ProjectRepository projectRepository;

    private StaffProjectRepository staffProjectRepository;

    private AuditLogRepository auditLogRepository;


    // =========================================================
    // Firebase
    // =========================================================

    private FirebaseFirestore db;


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
                R.layout.activity_projects
        );


        // =====================================================
        // Initialize Views
        // =====================================================

        initializeViews();


        // =====================================================
        // Initialize Firebase / Repositories
        // =====================================================

        initializeRepositories();


        // =====================================================
        // Setup RecyclerView
        // =====================================================

        setupRecyclerView();


        // =====================================================
        // Setup Search
        // =====================================================

        setupProjectSearch();


        // =====================================================
        // Setup Role UI
        // =====================================================

        setupRoleBasedUI();


        // =====================================================
        // Load Projects
        // =====================================================

        loadProjects();
    }


    // =========================================================
    // onResume
    // =========================================================

    @Override
    protected void onResume() {

        super.onResume();


        if (db != null) {

            loadProjects();
        }
    }


    // =========================================================
    // Initialize Views
    // =========================================================

    private void initializeViews() {

        rvProjects =
                findViewById(
                        R.id.rvProjects
                );


        tvEmptyProjects =
                findViewById(
                        R.id.tvEmptyProjects
                );


        etProjectSearch =
                findViewById(
                        R.id.etProjectSearch
                );


        fabAddProject =
                findViewById(
                        R.id.fabAddProject
                );
    }


    // =========================================================
    // Initialize Firebase / Repositories
    // =========================================================

    private void initializeRepositories() {

        db =
                FirebaseFirestore.getInstance();


        projectRepository =
                new ProjectRepository();


        staffProjectRepository =
                new StaffProjectRepository();


        auditLogRepository =
                new AuditLogRepository();
    }


    // =========================================================
    // Setup Role Based UI
    // =========================================================

    private void setupRoleBasedUI() {

        if (fabAddProject == null) {

            return;
        }


        /*
         * OWNER and active STAFF can create projects.
         *
         * Final permission is controlled by Firestore Rules.
         */

        fabAddProject.setVisibility(
                View.VISIBLE
        );


        fabAddProject.setOnClickListener(
                v -> showAddProjectDialog()
        );
    }


    // =========================================================
    // Setup RecyclerView
    // =========================================================

    private void setupRecyclerView() {

        projectAdapter =
                new ProjectAdapter(
                        projectList
                );


        rvProjects.setLayoutManager(
                new LinearLayoutManager(
                        this
                )
        );


        rvProjects.setHasFixedSize(
                true
        );


        rvProjects.setAdapter(
                projectAdapter
        );
    }


    // =========================================================
    // Setup Search
    // =========================================================

    private void setupProjectSearch() {

        if (etProjectSearch == null) {

            return;
        }


        etProjectSearch.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after
                    ) {
                        // Not required
                    }


                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count
                    ) {

                        String query =
                                s == null
                                        ? ""
                                        : s.toString()
                                          .trim()
                                          .toLowerCase(
                                                  Locale.US
                                          );


                        filterProjects(
                                query
                        );
                    }


                    @Override
                    public void afterTextChanged(
                            Editable s
                    ) {
                        // Not required
                    }
                }
        );
    }


    // =========================================================
    // Load Projects
    // =========================================================

    private void loadProjects() {

        if (UserSession.isOwner()) {

            loadOwnerProjects();

            return;
        }


        if (UserSession.isStaff()) {

            loadStaffProjects();

            return;
        }


        updateProjectList(
                new ArrayList<>()
        );
    }


    // =========================================================
    // Load Owner Projects
    // =========================================================

    private void loadOwnerProjects() {

        db.collection("projects")
                .whereEqualTo(
                        "active",
                        true
                )
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            List<Project> projects =
                                    new ArrayList<>();


                            for (
                                    DocumentSnapshot document
                                    : querySnapshot.getDocuments()
                            ) {

                                Project project =
                                        document.toObject(
                                                Project.class
                                        );


                                if (project == null) {

                                    continue;
                                }


                                // =================================
                                // Ensure Project ID
                                // =================================

                                if (
                                        project.getProjectId()
                                                == null
                                                ||
                                                project.getProjectId()
                                                        .trim()
                                                        .isEmpty()
                                ) {

                                    project.setProjectId(
                                            document.getId()
                                    );
                                }


                                projects.add(
                                        project
                                );
                            }


                            updateProjectList(
                                    projects
                            );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            showLoadError(
                                    e.getMessage(),
                                    "Failed to load projects"
                            );
                        }
                );
    }


    // =========================================================
    // Load Staff Projects
    // =========================================================

    private void loadStaffProjects() {

        final String staffId =
                UserSession.getUserId();


        if (
                staffId == null
                        ||
                        staffId.trim().isEmpty()
        ) {

            updateProjectList(
                    new ArrayList<>()
            );


            Toast.makeText(
                    this,
                    "Staff session not found",
                    Toast.LENGTH_LONG
            ).show();


            return;
        }


        /*
         * Staff can see:
         *
         * 1. Projects created by this Staff.
         * 2. Projects actively assigned to this Staff.
         *
         * Both lists are merged.
         * Duplicate projects are prevented.
         */

        db.collection("projects")
                .whereEqualTo(
                        "active",
                        true
                )
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            final List<Project>
                                    allActiveProjects =
                                    new ArrayList<>();


                            // =========================================
                            // Read All Active Projects
                            // =========================================

                            for (
                                    DocumentSnapshot document
                                    : querySnapshot.getDocuments()
                            ) {

                                Project project =
                                        document.toObject(
                                                Project.class
                                        );


                                if (project == null) {

                                    continue;
                                }


                                // =================================
                                // Ensure Project ID
                                // =================================

                                if (
                                        project.getProjectId()
                                                == null
                                                ||
                                                project.getProjectId()
                                                        .trim()
                                                        .isEmpty()
                                ) {

                                    project.setProjectId(
                                            document.getId()
                                    );
                                }


                                allActiveProjects.add(
                                        project
                                );
                            }


                            // =========================================
                            // Visible Projects
                            // =========================================

                            final List<Project>
                                    visibleProjects =
                                    new ArrayList<>();


                            // =========================================
                            // 1. Staff-created Projects
                            // =========================================

                            for (
                                    Project project
                                    : allActiveProjects
                            ) {

                                if (project == null) {

                                    continue;
                                }


                                if (
                                        staffId.equals(
                                                project.getCreatedBy()
                                        )
                                ) {

                                    addProjectIfNotExists(
                                            visibleProjects,
                                            project
                                    );
                                }
                            }


                            // =========================================
                            // 2. Assigned Projects
                            // =========================================

                            staffProjectRepository
                                    .getStaffAssignments(
                                            staffId,
                                            new StaffProjectRepository
                                                    .OnAssignmentsListener() {

                                                @Override
                                                public void onSuccess(
                                                        List<StaffProjectAssignment>
                                                                assignments
                                                ) {

                                                    if (
                                                            assignments
                                                                    != null
                                                    ) {

                                                        for (
                                                                StaffProjectAssignment
                                                                        assignment
                                                                : assignments
                                                        ) {

                                                            if (
                                                                    assignment
                                                                            == null
                                                            ) {

                                                                continue;
                                                            }


                                                            if (
                                                                    !assignment
                                                                            .isActive()
                                                            ) {

                                                                continue;
                                                            }


                                                            String projectId =
                                                                    assignment
                                                                            .getProjectId();


                                                            if (
                                                                    projectId
                                                                            == null
                                                                            ||
                                                                            projectId
                                                                                    .trim()
                                                                                    .isEmpty()
                                                            ) {

                                                                continue;
                                                            }


                                                            // Find
                                                            // matching
                                                            // project
                                                            for (
                                                                    Project project
                                                                    : allActiveProjects
                                                            ) {

                                                                if (
                                                                        project
                                                                                == null
                                                                ) {

                                                                    continue;
                                                                }


                                                                if (
                                                                        projectId
                                                                                .equals(
                                                                                        project
                                                                                                .getProjectId()
                                                                                )
                                                                ) {

                                                                    addProjectIfNotExists(
                                                                            visibleProjects,
                                                                            project
                                                                    );


                                                                    break;
                                                                }
                                                            }
                                                        }
                                                    }


                                                    updateProjectList(
                                                            visibleProjects
                                                    );
                                                }


                                                @Override
                                                public void onError(
                                                        String error
                                                ) {

                                                    /*
                                                     * Even if assignment
                                                     * loading fails,
                                                     * Staff-created
                                                     * projects remain
                                                     * visible.
                                                     */

                                                    updateProjectList(
                                                            visibleProjects
                                                    );
                                                }
                                            }
                                    );
                        }
                )
                .addOnFailureListener(
                        e -> {

                            showLoadError(
                                    e.getMessage(),
                                    "Failed to load projects"
                            );
                        }
                );
    }


    // =========================================================
    // Add Project If Not Exists
    // =========================================================

    private void addProjectIfNotExists(
            List<Project> projects,
            Project project
    ) {

        if (
                projects == null
                        ||
                        project == null
        ) {

            return;
        }


        String projectId =
                project.getProjectId();


        if (
                projectId == null
                        ||
                        projectId.trim().isEmpty()
        ) {

            return;
        }


        for (
                Project existing
                : projects
        ) {

            if (existing == null) {

                continue;
            }


            if (
                    projectId.equals(
                            existing.getProjectId()
                    )
            ) {

                return;
            }
        }


        projects.add(
                project
        );
    }


    // =========================================================
    // Update Project List
    // =========================================================

    private void updateProjectList(
            List<Project> projects
    ) {

        allProjects.clear();


        if (projects != null) {

            allProjects.addAll(
                    projects
            );
        }


        String query = "";


        if (
                etProjectSearch != null
                        &&
                        etProjectSearch.getText() != null
        ) {

            query =
                    etProjectSearch
                            .getText()
                            .toString()
                            .trim()
                            .toLowerCase(
                                    Locale.US
                            );
        }


        filterProjects(
                query
        );
    }


    // =========================================================
    // Filter Projects
    // =========================================================

    private void filterProjects(
            String query
    ) {

        projectList.clear();


        if (
                query == null
                        ||
                        query.trim().isEmpty()
        ) {

            projectList.addAll(
                    allProjects
            );

        } else {

            String normalizedQuery =
                    query
                            .trim()
                            .toLowerCase(
                                    Locale.US
                            );


            for (
                    Project project
                    : allProjects
            ) {

                if (project == null) {

                    continue;
                }


                String name =
                        project.getName() == null
                                ? ""
                                : project.getName()
                                  .toLowerCase(
                                          Locale.US
                                  );


                String description =
                        project.getDescription() == null
                                ? ""
                                : project.getDescription()
                                  .toLowerCase(
                                          Locale.US
                                  );


                if (
                        name.contains(
                                normalizedQuery
                        )
                                ||
                                description.contains(
                                        normalizedQuery
                                )
                ) {

                    projectList.add(
                            project
                    );
                }
            }
        }


        if (
                projectAdapter != null
        ) {

            projectAdapter.setProjects(
                    projectList
            );
        }


        updateEmptyState(
                query
        );
    }


    // =========================================================
    // Empty State
    // =========================================================

    private void updateEmptyState(
            String query
    ) {

        if (
                tvEmptyProjects == null
        ) {

            return;
        }


        if (
                projectList.isEmpty()
        ) {

            boolean searching =
                    query != null
                            &&
                            !query.trim().isEmpty();


            if (searching) {

                tvEmptyProjects.setText(
                        "No projects found"
                );

            } else {

                tvEmptyProjects.setText(
                        "No projects yet"
                );
            }


            tvEmptyProjects.setVisibility(
                    View.VISIBLE
            );


            rvProjects.setVisibility(
                    View.GONE
            );

        } else {

            tvEmptyProjects.setVisibility(
                    View.GONE
            );


            rvProjects.setVisibility(
                    View.VISIBLE
            );
        }
    }


    // =========================================================
    // Show Load Error
    // =========================================================

    private void showLoadError(
            String error,
            String fallback
    ) {

        String message =
                error == null
                        ||
                        error.trim().isEmpty()
                        ? fallback
                        : error;


        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }


    // =========================================================
    // Add Project Dialog
    // =========================================================

    private void showAddProjectDialog() {

        View view =
                LayoutInflater.from(this)
                        .inflate(
                                R.layout.dialog_add_project,
                                null
                        );


        // =====================================================
        // Input Fields
        // =====================================================

        TextInputEditText etProjectName =
                view.findViewById(
                        R.id.etProjectName
                );


        TextInputEditText etProjectDescription =
                view.findViewById(
                        R.id.etProjectDescription
                );


        TextInputEditText etOpeningBalance =
                view.findViewById(
                        R.id.etOpeningBalance
                );


        // =====================================================
        // Dialog
        // =====================================================

        AlertDialog dialog =
                new AlertDialog.Builder(
                        this
                )
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setPositiveButton(
                                "Add Project",
                                null
                        )
                        .create();


        // =====================================================
        // Dialog Show
        // =====================================================

        dialog.setOnShowListener(
                dialogInterface -> {

                    Button positiveButton =
                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            );


                    positiveButton.setOnClickListener(
                            v -> {

                                // =================================
                                // Project Name
                                // =================================

                                String name =
                                        etProjectName.getText() == null
                                                ? ""
                                                : etProjectName
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                // =================================
                                // Description
                                // =================================

                                String description =
                                        etProjectDescription
                                                .getText() == null
                                                ? ""
                                                : etProjectDescription
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                // =================================
                                // Opening Balance
                                // =================================

                                String balanceText =
                                        etOpeningBalance.getText() == null
                                                ? ""
                                                : etOpeningBalance
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                // =================================
                                // Validate Name
                                // =================================

                                if (
                                        name.isEmpty()
                                ) {

                                    etProjectName.setError(
                                            "Project name is required"
                                    );


                                    etProjectName.requestFocus();


                                    return;
                                }


                                // =================================
                                // Parse Balance
                                // =================================

                                double openingBalance =
                                        0.0;


                                if (
                                        !balanceText.isEmpty()
                                ) {

                                    try {

                                        openingBalance =
                                                Double.parseDouble(
                                                        balanceText
                                                );

                                    } catch (
                                            NumberFormatException e
                                    ) {

                                        etOpeningBalance.setError(
                                                "Enter a valid amount"
                                        );


                                        etOpeningBalance.requestFocus();


                                        return;
                                    }
                                }


                                // =================================
                                // Negative Opening Balance
                                // =================================

                                if (
                                        openingBalance < 0
                                ) {

                                    etOpeningBalance.setError(
                                            "Opening balance cannot be negative"
                                    );


                                    etOpeningBalance.requestFocus();


                                    return;
                                }


                                // =================================
                                // Creator ID
                                // =================================

                                String creatorId =
                                        UserSession.getUserId();


                                if (
                                        creatorId == null
                                                ||
                                                creatorId.trim().isEmpty()
                                ) {

                                    Toast.makeText(
                                            ProjectsActivity.this,
                                            "User session not found",
                                            Toast.LENGTH_LONG
                                    ).show();


                                    return;
                                }


                                // =================================
                                // Disable Button
                                // =================================

                                positiveButton.setEnabled(
                                        false
                                );


                                positiveButton.setText(
                                        "Adding..."
                                );


                                // =================================
                                // Create Project
                                // =================================

                                Project project =
                                        new Project(
                                                "",
                                                name,
                                                description,
                                                openingBalance,
                                                openingBalance,
                                                true,
                                                creatorId
                                        );


                                // =================================
                                // Save Project
                                // =================================

                                projectRepository.addProject(
                                        project,
                                        new ProjectRepository
                                                .OnProjectResultListener() {

                                            @Override
                                            public void onSuccess(
                                                    String projectId
                                            ) {

                                                // =================
                                                // Audit Log
                                                // =================

                                                auditLogRepository.addLog(
                                                        "PROJECT_CREATED",
                                                        creatorId,
                                                        projectId,
                                                        "PROJECT",
                                                        "Project created: "
                                                                + name,
                                                        new AuditLogRepository
                                                                .OnAuditLogListener() {

                                                            @Override
                                                            public void onSuccess(
                                                                    String logId
                                                            ) {
                                                                // Audit saved
                                                            }


                                                            @Override
                                                            public void onError(
                                                                    String error
                                                            ) {
                                                                // Do not block
                                                                // project creation
                                                            }
                                                        }
                                                );


                                                // =================
                                                // Close Dialog
                                                // =================

                                                dialog.dismiss();


                                                // =================
                                                // Success Message
                                                // =================

                                                Toast.makeText(
                                                        ProjectsActivity.this,
                                                        "Project added successfully",
                                                        Toast.LENGTH_SHORT
                                                ).show();


                                                // =================
                                                // Reload List
                                                // =================

                                                loadProjects();
                                            }


                                            @Override
                                            public void onError(
                                                    String error
                                            ) {

                                                positiveButton.setEnabled(
                                                        true
                                                );


                                                positiveButton.setText(
                                                        "Add Project"
                                                );


                                                showLoadError(
                                                        error,
                                                        "Failed to add project"
                                                );
                                            }
                                        }
                                );
                            }
                    );
                }
        );


        // =====================================================
        // Show Dialog
        // =====================================================

        dialog.show();
    }
}