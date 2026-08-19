package com.fi.staffflow.staff;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.fi.staffflow.repository.AuditLogRepository;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fi.staffflow.R;
import com.fi.staffflow.UserSession;
import com.fi.staffflow.adapter.AssignedProjectAdapter;
import com.fi.staffflow.model.Project;
import com.fi.staffflow.model.StaffProjectAssignment;
import com.fi.staffflow.model.User;
import com.fi.staffflow.repository.ProjectRepository;
import com.fi.staffflow.repository.StaffProjectRepository;
import com.fi.staffflow.repository.UserRepository;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class StaffDetailsActivity
        extends AppCompatActivity {

    public static final String EXTRA_STAFF_ID =
            "extra_staff_id";

    private TextInputEditText etStaffName;
    private TextInputEditText etStaffEmail;
    private AuditLogRepository auditLogRepository;
    private TextView tvStaffRole;
    private TextView tvStaffId;
    private TextView tvNoAssignedProjects;

    private Switch switchStaffActive;

    private Button btnSaveStaff;
    private Button btnAssignProject;

    private RecyclerView rvAssignedProjects;

    private UserRepository userRepository;
    private StaffProjectRepository staffProjectRepository;

    private User currentStaff;

    private final List<StaffProjectAssignment>
            assignmentList =
            new ArrayList<>();

    private AssignedProjectAdapter
            assignedProjectAdapter;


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
                R.layout.activity_staff_details
        );


        if (!UserSession.isOwner()) {

            Toast.makeText(
                    this,
                    "Access denied",
                    Toast.LENGTH_LONG
            ).show();

            finish();

            return;
        }


        initializeViews();

        setupAssignedProjectsRecyclerView();

        loadStaff();
    }


    // =========================================================
    // Initialize
    // =========================================================

    private void initializeViews() {

        etStaffName =
                findViewById(
                        R.id.etStaffName
                );

        etStaffEmail =
                findViewById(
                        R.id.etStaffEmail
                );

        tvStaffRole =
                findViewById(
                        R.id.tvStaffRole
                );

        tvStaffId =
                findViewById(
                        R.id.tvStaffId
                );

        tvNoAssignedProjects =
                findViewById(
                        R.id.tvNoAssignedProjects
                );

        switchStaffActive =
                findViewById(
                        R.id.switchStaffActive
                );

        btnSaveStaff =
                findViewById(
                        R.id.btnSaveStaff
                );

        btnAssignProject =
                findViewById(
                        R.id.btnAssignProject
                );

        rvAssignedProjects =
                findViewById(
                        R.id.rvAssignedProjects
                );

        auditLogRepository =
                new AuditLogRepository();

        userRepository =
                new UserRepository();

        staffProjectRepository =
                new StaffProjectRepository();


        btnSaveStaff.setOnClickListener(
                v -> saveStaff()
        );


        btnAssignProject.setOnClickListener(
                v -> showAssignProjectDialog()
        );
    }


    // =========================================================
    // RecyclerView
    // =========================================================

    private void setupAssignedProjectsRecyclerView() {

        assignedProjectAdapter =
                new AssignedProjectAdapter(
                        assignmentList,
                        this::removeAssignment
                );


        rvAssignedProjects.setLayoutManager(
                new LinearLayoutManager(
                        this
                )
        );


        rvAssignedProjects.setHasFixedSize(
                false
        );


        rvAssignedProjects.setAdapter(
                assignedProjectAdapter
        );
    }


    // =========================================================
    // Load Staff
    // =========================================================

    private void loadStaff() {

        String staffId =
                getIntent().getStringExtra(
                        EXTRA_STAFF_ID
                );


        if (staffId == null ||
                staffId.trim().isEmpty()) {

            showError(
                    "Staff ID is missing"
            );

            return;
        }


        userRepository.getCurrentUser(
                staffId,
                new UserRepository.OnUserResultListener() {

                    @Override
                    public void onSuccess(
                            User user
                    ) {

                        if (user == null) {

                            showError(
                                    "Staff not found"
                            );

                            return;
                        }


                        if (!"STAFF".equalsIgnoreCase(
                                user.getRole()
                        )) {

                            showError(
                                    "This user is not a staff member"
                            );

                            return;
                        }


                        currentStaff =
                                user;


                        displayStaff(
                                user
                        );


                        loadAssignments();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        showError(
                                error
                        );
                    }
                }
        );
    }


    // =========================================================
    // Display Staff
    // =========================================================

    private void displayStaff(
            User user
    ) {

        String name =
                user.getName();

        if (name == null) {
            name = "";
        }


        String email =
                user.getEmail();

        if (email == null) {
            email = "";
        }


        etStaffName.setText(
                name
        );

        etStaffEmail.setText(
                email
        );

        tvStaffRole.setText(
                "STAFF"
        );


        String uid =
                user.getUserId();

        if (uid == null ||
                uid.trim().isEmpty()) {

            uid = "Unknown";
        }


        tvStaffId.setText(
                "UID: " + uid
        );


        switchStaffActive.setChecked(
                user.isActive()
        );
    }


    // =========================================================
    // Load Assignments
    // =========================================================

    private void loadAssignments() {

        if (currentStaff == null) {
            return;
        }


        String staffId =
                currentStaff.getUserId();


        staffProjectRepository.getStaffAssignments(
                staffId,
                new StaffProjectRepository.OnAssignmentsListener() {

                    @Override
                    public void onSuccess(
                            List<StaffProjectAssignment>
                                    assignments
                    ) {

                        assignmentList.clear();


                        if (assignments != null) {

                            assignmentList.addAll(
                                    assignments
                            );
                        }


                        assignedProjectAdapter
                                .notifyDataSetChanged();


                        updateAssignmentEmptyState();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        Toast.makeText(
                                StaffDetailsActivity.this,
                                error != null
                                        ? error
                                        : "Failed to load assignments",
                                Toast.LENGTH_LONG
                        ).show();


                        updateAssignmentEmptyState();
                    }
                }
        );
    }


    // =========================================================
    // Empty Assignment State
    // =========================================================

    private void updateAssignmentEmptyState() {

        if (assignmentList.isEmpty()) {

            tvNoAssignedProjects.setVisibility(
                    View.VISIBLE
            );

            rvAssignedProjects.setVisibility(
                    View.GONE
            );

        } else {

            tvNoAssignedProjects.setVisibility(
                    View.GONE
            );

            rvAssignedProjects.setVisibility(
                    View.VISIBLE
            );
        }
    }


    // =========================================================
    // Assign Project Dialog
    // =========================================================

    private void showAssignProjectDialog() {

        if (currentStaff == null) {

            Toast.makeText(
                    this,
                    "Staff data is not loaded",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        View view =
                LayoutInflater.from(this)
                        .inflate(
                                R.layout.dialog_assign_project,
                                null
                        );


        Spinner spinner =
                view.findViewById(
                        R.id.spProjectList
                );


        List<Project> projectList =
                new ArrayList<>();


        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        new ArrayList<>()
                );


        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );


        spinner.setAdapter(
                spinnerAdapter
        );


        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setPositiveButton(
                                "Assign",
                                null
                        )
                        .create();


        dialog.setOnShowListener(
                dialogInterface -> {

                    Button assignButton =
                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            );


                    assignButton.setEnabled(
                            false
                    );


                    loadProjectsForDialog(
                            projectList,
                            spinnerAdapter,
                            assignButton
                    );


                    assignButton.setOnClickListener(
                            v -> {

                                if (projectList.isEmpty()) {

                                    return;
                                }


                                int selectedPosition =
                                        spinner.getSelectedItemPosition();


                                if (selectedPosition < 0 ||
                                        selectedPosition >=
                                                projectList.size()) {

                                    Toast.makeText(
                                            this,
                                            "Please select a project",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    return;
                                }


                                Project selectedProject =
                                        projectList.get(
                                                selectedPosition
                                        );


                                assignProject(
                                        selectedProject,
                                        dialog,
                                        assignButton
                                );
                            }
                    );
                }
        );


        dialog.show();
    }


    // =========================================================
    // Load Projects For Dialog
    // =========================================================

    private void loadProjectsForDialog(
            List<Project> projectList,
            ArrayAdapter<String> spinnerAdapter,
            Button assignButton
    ) {

        FirebaseFirestore.getInstance()
                .collection("projects")
                .whereEqualTo(
                        "active",
                        true
                )
                .get()
                .addOnSuccessListener(
                        querySnapshot -> {

                            projectList.clear();

                            spinnerAdapter.clear();


                            for (
                                    com.google.firebase.firestore.DocumentSnapshot document
                                    : querySnapshot.getDocuments()
                            ) {

                                Project project =
                                        document.toObject(
                                                Project.class
                                        );


                                if (project == null) {
                                    continue;
                                }


                                boolean alreadyAssigned =
                                        isProjectAlreadyAssigned(
                                                project.getProjectId()
                                        );


                                if (!alreadyAssigned) {

                                    projectList.add(
                                            project
                                    );


                                    String projectName =
                                            project.getName();


                                    if (projectName == null ||
                                            projectName
                                                    .trim()
                                                    .isEmpty()) {

                                        projectName =
                                                "Unnamed Project";
                                    }


                                    spinnerAdapter.add(
                                            projectName
                                    );
                                }
                            }


                            spinnerAdapter.notifyDataSetChanged();


                            assignButton.setEnabled(
                                    !projectList.isEmpty()
                            );


                            if (projectList.isEmpty()) {

                                Toast.makeText(
                                        this,
                                        "No available projects to assign",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                )
                .addOnFailureListener(
                        e -> {

                            assignButton.setEnabled(
                                    false
                            );


                            Toast.makeText(
                                    this,
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Failed to load projects",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                );
    }


    // =========================================================
    // Check Already Assigned
    // =========================================================

    private boolean isProjectAlreadyAssigned(
            String projectId
    ) {

        if (projectId == null ||
                projectId.trim().isEmpty()) {

            return true;
        }


        for (
                StaffProjectAssignment assignment
                : assignmentList
        ) {

            if (projectId.equals(
                    assignment.getProjectId()
            )) {

                return true;
            }
        }


        return false;
    }


    // =========================================================
    // Assign Project
    // =========================================================

    private void assignProject(
            Project project,
            AlertDialog dialog,
            Button assignButton
    ) {

        if (project == null) {
            return;
        }


        String staffId =
                currentStaff.getUserId();


        String ownerId =
                UserSession.getUserId();


        if (ownerId == null ||
                ownerId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Owner session not found",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }


        assignButton.setEnabled(
                false
        );

        assignButton.setText(
                "Assigning..."
        );


        staffProjectRepository.assignStaffToProject(
                staffId,
                project.getProjectId(),
                ownerId,
                new StaffProjectRepository.OnAssignmentListener() {

                    @Override
                    public void onSuccess(
                            String assignmentId
                    ) {

                        String ownerId =
                                UserSession.getUserId();

                        auditLogRepository.addLog(
                                "STAFF_PROJECT_ASSIGNED",
                                ownerId,
                                currentStaff.getUserId(),
                                "STAFF_PROJECT",
                                "Staff assigned to project: "
                                        + project.getName(),
                                new AuditLogRepository.OnAuditLogListener() {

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
                                        // Do not block assignment
                                    }
                                }
                        );

                        Toast.makeText(
                                StaffDetailsActivity.this,
                                "Project assigned successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();

                        loadAssignments();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        assignButton.setEnabled(
                                true
                        );

                        assignButton.setText(
                                "Assign"
                        );


                        Toast.makeText(
                                StaffDetailsActivity.this,
                                error != null
                                        ? error
                                        : "Failed to assign project",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    // =========================================================
    // Remove Assignment
    // =========================================================

    private void removeAssignment(
            StaffProjectAssignment assignment
    ) {

        if (assignment == null) {
            return;
        }


        new AlertDialog.Builder(this)
                .setTitle(
                        "Remove Project"
                )
                .setMessage(
                        "Remove this project from the staff member?"
                )
                .setNegativeButton(
                        "Cancel",
                        null
                )
                .setPositiveButton(
                        "Remove",
                        (dialog, which) -> {

                            staffProjectRepository
                                    .removeStaffFromProject(
                                            assignment
                                                    .getAssignmentId(),
                                            new StaffProjectRepository
                                                    .OnAssignmentListener() {

                                                @Override
                                                public void onSuccess(
                                                        String assignmentId
                                                ) {

                                                    String ownerId =
                                                            UserSession.getUserId();

                                                    auditLogRepository.addLog(
                                                            "STAFF_PROJECT_REMOVED",
                                                            ownerId,
                                                            assignment.getStaffId(),
                                                            "STAFF_PROJECT",
                                                            "Staff removed from project: "
                                                                    + assignment.getProjectId(),
                                                            new AuditLogRepository.OnAuditLogListener() {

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
                                                                    // Do not block removal
                                                                }
                                                            }
                                                    );

                                                    Toast.makeText(
                                                            StaffDetailsActivity.this,
                                                            "Project removed",
                                                            Toast.LENGTH_SHORT
                                                    ).show();

                                                    loadAssignments();
                                                }


                                                @Override
                                                public void onError(
                                                        String error
                                                ) {

                                                    Toast.makeText(
                                                            StaffDetailsActivity.this,
                                                            error != null
                                                                    ? error
                                                                    : "Failed to remove project",
                                                            Toast.LENGTH_LONG
                                                    ).show();
                                                }
                                            }
                                    );
                        }
                )
                .show();
    }


    // =========================================================
    // Save Staff
    // =========================================================

    private void saveStaff() {

        if (currentStaff == null) {

            Toast.makeText(
                    this,
                    "Staff data is not loaded",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        String name =
                etStaffName.getText() == null
                        ? ""
                        : etStaffName
                          .getText()
                          .toString()
                          .trim();


        String email =
                etStaffEmail.getText() == null
                        ? ""
                        : etStaffEmail
                          .getText()
                          .toString()
                          .trim()
                          .toLowerCase();


        if (TextUtils.isEmpty(name)) {

            etStaffName.setError(
                    "Staff name is required"
            );

            return;
        }


        if (TextUtils.isEmpty(email)) {

            etStaffEmail.setError(
                    "Staff email is required"
            );

            return;
        }


        if (!Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            etStaffEmail.setError(
                    "Enter a valid email"
            );

            return;
        }


        currentStaff.setName(
                name
        );


        currentStaff.setEmail(
                email
        );


        currentStaff.setRole(
                "STAFF"
        );


        currentStaff.setActive(
                switchStaffActive.isChecked()
        );


        btnSaveStaff.setEnabled(
                false
        );

        btnSaveStaff.setText(
                "Saving..."
        );


        userRepository.updateStaff(
                currentStaff,
                new UserRepository.OnUserResultListener() {

                    @Override
                    public void onSuccess(User user) {

                        btnSaveStaff.setEnabled(true);
                        btnSaveStaff.setText("Save Changes");

                        String action;

                        String description;

                        if (currentStaff.isActive()) {

                            action = "STAFF_ACTIVATED";

                            description =
                                    "Staff account activated";

                        } else {

                            action = "STAFF_DEACTIVATED";

                            description =
                                    "Staff account deactivated";
                        }

                        String ownerId =
                                UserSession.getUserId();

                        auditLogRepository.addLog(
                                action,
                                ownerId,
                                currentStaff.getUserId(),
                                "STAFF",
                                description,
                                new AuditLogRepository.OnAuditLogListener() {

                                    @Override
                                    public void onSuccess(
                                            String logId
                                    ) {
                                        // Audit saved successfully
                                    }

                                    @Override
                                    public void onError(
                                            String error
                                    ) {
                                        // Do not block staff update
                                    }
                                }
                        );

                        Toast.makeText(
                                StaffDetailsActivity.this,
                                currentStaff.isActive()
                                        ? "Staff activated successfully"
                                        : "Staff deactivated successfully",
                                Toast.LENGTH_SHORT
                        ).show();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        btnSaveStaff.setEnabled(
                                true
                        );

                        btnSaveStaff.setText(
                                "Save Changes"
                        );


                        Toast.makeText(
                                StaffDetailsActivity.this,
                                error != null
                                        ? error
                                        : "Failed to update staff",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    // =========================================================
    // Error
    // =========================================================

    private void showError(
            String error
    ) {

        Toast.makeText(
                this,
                error != null
                        ? error
                        : "Something went wrong",
                Toast.LENGTH_LONG
        ).show();


        finish();
    }
}