package com.fi.staffflow.projects;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fi.staffflow.R;
import com.fi.staffflow.UserSession;
import com.fi.staffflow.adapter.AdvanceAdapter;
import com.fi.staffflow.adapter.TransactionAdapter;
import com.fi.staffflow.model.Advance;
import com.fi.staffflow.model.Project;
import com.fi.staffflow.model.Transaction;
import com.fi.staffflow.repository.AdvanceRepository;
import com.fi.staffflow.repository.ProjectRepository;
import com.fi.staffflow.repository.TransactionRepository;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProjectDetailsActivity extends AppCompatActivity {

    // =========================================================
    // Intent Constants
    // =========================================================

    public static final String EXTRA_PROJECT_ID =
            "project_id";

    public static final String EXTRA_PROJECT_NAME =
            "project_name";

    public static final String EXTRA_PROJECT_DESCRIPTION =
            "project_description";

    public static final String EXTRA_PROJECT_BALANCE =
            "project_balance";


    // =========================================================
    // Firebase
    // =========================================================

    private FirebaseFirestore db;

    private ProjectRepository projectRepository;

    private TransactionRepository transactionRepository;

    private AdvanceRepository advanceRepository;


    // =========================================================
    // Project Data
    // =========================================================

    private String projectId;

    private String projectName;

    private String projectDescription;

    private String projectCreatedBy;

    private double projectOpeningBalance;

    private double projectBalance;

    private boolean projectActive = true;


    // =========================================================
    // Project Views
    // =========================================================

    private TextView tvProjectDetailsName;

    private TextView tvProjectDetailsDescription;

    private TextView tvDetailsBalance;


    // =========================================================
    // Transaction
    // =========================================================

    private RecyclerView rvTransactions;

    private TransactionAdapter transactionAdapter;

    private final List<Transaction> transactionList =
            new ArrayList<>();


    // =========================================================
    // Advance
    // =========================================================

    private RecyclerView rvAdvances;

    private AdvanceAdapter advanceAdapter;

    private final List<Advance> advanceList =
            new ArrayList<>();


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
                R.layout.activity_project_details
        );


        // -----------------------------------------------------
        // Firebase
        // -----------------------------------------------------

        db =
                FirebaseFirestore.getInstance();


        // -----------------------------------------------------
        // Repositories
        // -----------------------------------------------------

        projectRepository =
                new ProjectRepository();

        transactionRepository =
                new TransactionRepository();

        advanceRepository =
                new AdvanceRepository();


        // -----------------------------------------------------
        // Initialize Views
        // -----------------------------------------------------

        initializeViews();


        // -----------------------------------------------------
        // Read Intent Data
        // -----------------------------------------------------

        readIntentData();


        // -----------------------------------------------------
        // Setup RecyclerViews
        // -----------------------------------------------------

        setupTransactionRecyclerView();

        setupAdvanceRecyclerView();


        // -----------------------------------------------------
        // Setup Buttons
        // -----------------------------------------------------

        setupButtons();


        // -----------------------------------------------------
        // Validate Project
        // -----------------------------------------------------

        if (projectId == null ||
                projectId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Project ID is missing",
                    Toast.LENGTH_LONG
            ).show();

            finish();

            return;
        }


        // -----------------------------------------------------
        // Load Complete Project From Firestore
        // -----------------------------------------------------

        loadProjectFromFirestore();


        // -----------------------------------------------------
        // Load History
        // -----------------------------------------------------

        loadTransactions();

        loadAdvances();
    }


    // =========================================================
    // Initialize Views
    // =========================================================

    private void initializeViews() {

        tvProjectDetailsName =
                findViewById(
                        R.id.tvProjectDetailsName
                );


        tvProjectDetailsDescription =
                findViewById(
                        R.id.tvProjectDetailsDescription
                );


        tvDetailsBalance =
                findViewById(
                        R.id.tvDetailsBalance
                );


        rvTransactions =
                findViewById(
                        R.id.rvTransactions
                );


        rvAdvances =
                findViewById(
                        R.id.rvAdvances
                );
    }


    // =========================================================
    // Read Intent Data
    // =========================================================

    private void readIntentData() {

        projectId =
                getIntent().getStringExtra(
                        EXTRA_PROJECT_ID
                );


        projectName =
                getIntent().getStringExtra(
                        EXTRA_PROJECT_NAME
                );


        projectDescription =
                getIntent().getStringExtra(
                        EXTRA_PROJECT_DESCRIPTION
                );


        projectBalance =
                getIntent().getDoubleExtra(
                        EXTRA_PROJECT_BALANCE,
                        0.0
                );


        // -----------------------------------------------------
        // Initial UI
        // -----------------------------------------------------

        if (projectName == null ||
                projectName.trim().isEmpty()) {

            tvProjectDetailsName.setText(
                    "Project"
            );

        } else {

            tvProjectDetailsName.setText(
                    projectName
            );
        }


        if (projectDescription == null ||
                projectDescription.trim().isEmpty()) {

            tvProjectDetailsDescription.setText(
                    "No description"
            );

        } else {

            tvProjectDetailsDescription.setText(
                    projectDescription
            );
        }


        updateBalanceText();
    }


    // =========================================================
    // Load Complete Project
    // =========================================================

    private void loadProjectFromFirestore() {

        db.collection("projects")
                .document(projectId)
                .get()
                .addOnSuccessListener(
                        documentSnapshot -> {

                            if (!documentSnapshot.exists()) {

                                Toast.makeText(
                                        ProjectDetailsActivity.this,
                                        "Project not found",
                                        Toast.LENGTH_LONG
                                ).show();

                                finish();

                                return;
                            }


                            Project project =
                                    documentSnapshot.toObject(
                                            Project.class
                                    );


                            if (project == null) {

                                Toast.makeText(
                                        ProjectDetailsActivity.this,
                                        "Failed to read project",
                                        Toast.LENGTH_LONG
                                ).show();

                                return;
                            }


                            // -----------------------------------------
                            // Store Complete Project Data
                            // -----------------------------------------

                            projectId =
                                    project.getProjectId();


                            projectName =
                                    project.getName();


                            projectDescription =
                                    project.getDescription();


                            projectOpeningBalance =
                                    project.getOpeningBalance();


                            projectBalance =
                                    project.getBalance();


                            projectActive =
                                    project.isActive();


                            projectCreatedBy =
                                    project.getCreatedBy();


                            // -----------------------------------------
                            // Update UI
                            // -----------------------------------------

                            updateProjectUI();

                        }
                )
                .addOnFailureListener(
                        e -> {

                            Toast.makeText(
                                    ProjectDetailsActivity.this,
                                    "Failed to load project: "
                                            + getErrorMessage(e),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                );
    }


    // =========================================================
    // Update Project UI
    // =========================================================

    private void updateProjectUI() {

        if (projectName == null ||
                projectName.trim().isEmpty()) {

            tvProjectDetailsName.setText(
                    "Project"
            );

        } else {

            tvProjectDetailsName.setText(
                    projectName
            );
        }


        if (projectDescription == null ||
                projectDescription.trim().isEmpty()) {

            tvProjectDetailsDescription.setText(
                    "No description"
            );

        } else {

            tvProjectDetailsDescription.setText(
                    projectDescription
            );
        }


        updateBalanceText();
    }


    // =========================================================
    // Update Balance Text
    // =========================================================

    private void updateBalanceText() {

        tvDetailsBalance.setText(
                String.format(
                        Locale.US,
                        "SAR %.2f",
                        projectBalance
                )
        );
    }


    // =========================================================
    // Setup Buttons
    // =========================================================

    private void setupButtons() {

        // -----------------------------------------------------
        // Income / Staff Balance
        // -----------------------------------------------------

        Button btnAddIncome =
                findViewById(
                        R.id.btnAddIncome
                );

        if (UserSession.isStaff()) {

            btnAddIncome.setText(
                    "Add Balance"
            );

            btnAddIncome.setOnClickListener(
                    v -> showTransactionDialog(
                            "INCOME"
                    )
            );

        } else {

            btnAddIncome.setText(
                    "Add Income"
            );

            btnAddIncome.setOnClickListener(
                    v -> showTransactionDialog(
                            "INCOME"
                    )
            );
        }


        // -----------------------------------------------------
        // Expense
        // -----------------------------------------------------

        findViewById(
                R.id.btnAddExpense
        ).setOnClickListener(
                v -> showTransactionDialog(
                        "EXPENSE"
                )
        );


        // -----------------------------------------------------
        // Advance
        // -----------------------------------------------------

        findViewById(
                R.id.btnAddAdvance
        ).setOnClickListener(
                v -> showAdvanceDialog()
        );


        // -----------------------------------------------------
        // Edit Project
        // -----------------------------------------------------

        findViewById(
                R.id.btnEditProject
        ).setOnClickListener(
                v -> showEditProjectDialog()
        );


        findViewById(R.id.btnDeactivateProject)
                .setOnClickListener(
                        v -> showDeactivateProjectDialog()
                );
    }


    // =========================================================
    // Setup Transaction RecyclerView
    // =========================================================

    private void setupTransactionRecyclerView() {

        transactionAdapter =
                new TransactionAdapter(
                        transactionList
                );


        rvTransactions.setLayoutManager(
                new LinearLayoutManager(
                        this
                )
        );


        rvTransactions.setHasFixedSize(
                false
        );


        rvTransactions.setNestedScrollingEnabled(
                false
        );


        rvTransactions.setAdapter(
                transactionAdapter
        );
    }


    // =========================================================
    // Setup Advance RecyclerView
    // =========================================================

    private void setupAdvanceRecyclerView() {

        advanceAdapter =
                new AdvanceAdapter(
                        advanceList
                );


        rvAdvances.setLayoutManager(
                new LinearLayoutManager(
                        this
                )
        );


        rvAdvances.setHasFixedSize(
                false
        );


        rvAdvances.setNestedScrollingEnabled(
                false
        );


        rvAdvances.setAdapter(
                advanceAdapter
        );
    }


    // =========================================================
    // Edit Project Dialog
    // =========================================================

    private void showEditProjectDialog() {

        View view =
                LayoutInflater.from(this)
                        .inflate(
                                R.layout.dialog_edit_project,
                                null
                        );


        TextInputEditText etProjectName =
                view.findViewById(
                        R.id.etEditProjectName
                );


        TextInputEditText etProjectDescription =
                view.findViewById(
                        R.id.etEditProjectDescription
                );


        // -----------------------------------------------------
        // Existing Values
        // -----------------------------------------------------

        etProjectName.setText(
                projectName == null
                        ? ""
                        : projectName
        );


        etProjectDescription.setText(
                projectDescription == null
                        ? ""
                        : projectDescription
        );


        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setPositiveButton(
                                "Save Changes",
                                null
                        )
                        .create();


        dialog.setOnShowListener(
                dialogInterface -> {

                    Button saveButton =
                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            );


                    saveButton.setOnClickListener(
                            v -> {

                                // =================================
                                // New Name
                                // =================================

                                String newName =
                                        etProjectName.getText() == null
                                                ? ""
                                                : etProjectName
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                // =================================
                                // New Description
                                // =================================

                                String newDescription =
                                        etProjectDescription.getText() == null
                                                ? ""
                                                : etProjectDescription
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                // =================================
                                // Name Validation
                                // =================================

                                if (newName.isEmpty()) {

                                    etProjectName.setError(
                                            "Project name is required"
                                    );

                                    etProjectName.requestFocus();

                                    return;
                                }


                                // =================================
                                // Project ID Validation
                                // =================================

                                if (projectId == null ||
                                        projectId.trim().isEmpty()) {

                                    Toast.makeText(
                                            ProjectDetailsActivity.this,
                                            "Project ID is missing",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }


                                // =================================
                                // Disable Save
                                // =================================

                                saveButton.setEnabled(
                                        false
                                );


                                // =================================
                                // Create Updated Project
                                //
                                // IMPORTANT:
                                // Opening Balance stays same
                                // Current Balance stays same
                                // Active stays same
                                // Created By stays same
                                // =================================

                                Project updatedProject =
                                        new Project(
                                                projectId,
                                                newName,
                                                newDescription,
                                                projectOpeningBalance,
                                                projectBalance,
                                                projectActive,
                                                projectCreatedBy
                                        );


                                projectRepository.updateProject(
                                        updatedProject,
                                        new ProjectRepository.OnProjectResultListener() {

                                            @Override
                                            public void onSuccess(
                                                    String updatedProjectId
                                            ) {

                                                projectName =
                                                        newName;


                                                projectDescription =
                                                        newDescription;


                                                updateProjectUI();


                                                Toast.makeText(
                                                        ProjectDetailsActivity.this,
                                                        "Project updated successfully",
                                                        Toast.LENGTH_SHORT
                                                ).show();


                                                dialog.dismiss();
                                            }


                                            @Override
                                            public void onError(
                                                    String error
                                            ) {

                                                saveButton.setEnabled(
                                                        true
                                                );


                                                Toast.makeText(
                                                        ProjectDetailsActivity.this,
                                                        "Failed: "
                                                                + error,
                                                        Toast.LENGTH_LONG
                                                ).show();
                                            }
                                        }
                                );
                            }
                    );
                }
        );


        dialog.show();
    }


    // =========================================================
    // Load Transactions
    // =========================================================

    private void loadTransactions() {

        if (projectId == null ||
                projectId.trim().isEmpty()) {

            return;
        }


        transactionRepository.getTransactions(
                projectId,
                new TransactionRepository.OnTransactionsListener() {

                    @Override
                    public void onSuccess(
                            List<Transaction> transactions
                    ) {

                        transactionList.clear();


                        if (transactions != null) {

                            transactionList.addAll(
                                    transactions
                            );
                        }


                        if (transactionAdapter != null) {

                            transactionAdapter.notifyDataSetChanged();
                        }
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        Toast.makeText(
                                ProjectDetailsActivity.this,
                                "Failed to load transactions: "
                                        + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    private void showDeactivateProjectDialog() {

        new AlertDialog.Builder(this)
                .setTitle("Deactivate Project?")
                .setMessage(
                        "This project will be removed from the active project list. "
                                + "Its transaction and advance history will remain available."
                )
                .setNegativeButton(
                        "Cancel",
                        null
                )
                .setPositiveButton(
                        "Deactivate",
                        (dialog, which) -> {

                            deactivateProject();
                        }
                )
                .show();
    }



    private void deactivateProject() {

        if (projectId == null ||
                projectId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Project ID is missing",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        projectRepository.deactivateProject(
                projectId,
                new ProjectRepository.OnProjectResultListener() {

                    @Override
                    public void onSuccess(
                            String projectId
                    ) {

                        Toast.makeText(
                                ProjectDetailsActivity.this,
                                "Project deactivated successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    }

                    @Override
                    public void onError(
                            String error
                    ) {

                        Toast.makeText(
                                ProjectDetailsActivity.this,
                                "Failed: " + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    // =========================================================
    // Load Advances
    // =========================================================

    private void loadAdvances() {

        if (projectId == null ||
                projectId.trim().isEmpty()) {

            return;
        }


        advanceRepository.getAdvances(
                projectId,
                new AdvanceRepository.OnAdvancesListener() {

                    @Override
                    public void onSuccess(
                            List<Advance> advances
                    ) {

                        advanceList.clear();


                        if (advances != null) {

                            advanceList.addAll(
                                    advances
                            );
                        }


                        if (advanceAdapter != null) {

                            advanceAdapter.notifyDataSetChanged();
                        }
                    }


                    @Override
                    public void onError(String error) {

                        String message =
                                error == null || error.trim().isEmpty()
                                        ? "Unknown Firestore error"
                                        : error;

                        Toast.makeText(
                                ProjectDetailsActivity.this,
                                "ADVANCE ERROR:\n" + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    // =========================================================
    // Show Transaction Dialog
    // =========================================================

    private void showTransactionDialog(
            String type
    ) {

        View view =
                LayoutInflater.from(this)
                        .inflate(
                                R.layout.dialog_add_transaction,
                                null
                        );


        TextInputEditText etAmount =
                view.findViewById(
                        R.id.etTransactionAmount
                );


        TextInputEditText etDescription =
                view.findViewById(
                        R.id.etTransactionDescription
                );


        TextView tvTitle =
                view.findViewById(
                        R.id.tvTransactionDialogTitle
                );


        TextView tvSubtitle =
                view.findViewById(
                        R.id.tvTransactionDialogSubtitle
                );


        // -----------------------------------------------------
        // Dialog Title
        // -----------------------------------------------------

        if ("INCOME".equals(type)) {

            if (UserSession.isStaff()) {

                tvTitle.setText(
                        "Add Balance"
                );

                tvSubtitle.setText(
                        "Add money to this project's balance"
                );

            } else {

                tvTitle.setText(
                        "Add Income"
                );

                tvSubtitle.setText(
                        "Record money received for this project"
                );
            }

        } else {

            tvTitle.setText(
                    "Add Expense"
            );


            tvSubtitle.setText(
                    "Record a new expense for this project"
            );
        }


        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setPositiveButton(
                                "Save",
                                null
                        )
                        .create();


        dialog.setOnShowListener(
                dialogInterface -> {

                    Button saveButton =
                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            );


                    saveButton.setOnClickListener(
                            v -> {

                                String amountText =
                                        etAmount.getText() == null
                                                ? ""
                                                : etAmount
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                String description =
                                        etDescription.getText() == null
                                                ? ""
                                                : etDescription
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                // =================================
                                // Amount Validation
                                // =================================

                                if (amountText.isEmpty()) {

                                    etAmount.setError(
                                            "Amount is required"
                                    );

                                    etAmount.requestFocus();

                                    return;
                                }


                                double amount;


                                try {

                                    amount =
                                            Double.parseDouble(
                                                    amountText
                                            );

                                } catch (
                                        NumberFormatException e
                                ) {

                                    etAmount.setError(
                                            "Enter a valid amount"
                                    );

                                    etAmount.requestFocus();

                                    return;
                                }


                                if (amount <= 0) {

                                    etAmount.setError(
                                            "Amount must be greater than 0"
                                    );

                                    etAmount.requestFocus();

                                    return;
                                }


                                // =================================
                                // Project Validation
                                // =================================

                                if (projectId == null ||
                                        projectId.trim().isEmpty()) {

                                    Toast.makeText(
                                            ProjectDetailsActivity.this,
                                            "Project ID is missing",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }


                                // =================================
                                // Current User
                                // =================================

                                String createdBy =
                                        UserSession.getUserId();


                                String createdByName =
                                        UserSession.getUserName();


                                if (createdBy == null ||
                                        createdBy.trim().isEmpty()) {

                                    Toast.makeText(
                                            ProjectDetailsActivity.this,
                                            "User session not found. Please login again.",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }


                                if (createdByName == null ||
                                        createdByName.trim().isEmpty()) {

                                    createdByName =
                                            "Unknown User";
                                }


                                // =================================
                                // Create Transaction
                                // =================================

                                Transaction transaction =
                                        new Transaction(
                                                "",
                                                projectId,
                                                type,
                                                amount,
                                                description,
                                                createdBy,
                                                createdByName,
                                                System.currentTimeMillis()
                                        );


                                saveTransaction(
                                        transaction,
                                        dialog
                                );
                            }
                    );
                }
        );


        dialog.show();
    }


    // =========================================================
    // Save Transaction
    // =========================================================

    private void saveTransaction(
            Transaction transaction,
            AlertDialog dialog
    ) {

        transactionRepository.addTransaction(
                transaction,
                new TransactionRepository.OnTransactionResultListener() {

                    @Override
                    public void onSuccess(
                            double newBalance
                    ) {

                        projectBalance =
                                newBalance;


                        updateBalanceText();


                        loadTransactions();


                        Toast.makeText(
                                ProjectDetailsActivity.this,
                                UserSession.isStaff()
                                        ? "Balance added successfully"
                                        : "Transaction saved successfully",
                                Toast.LENGTH_SHORT
                        ).show();


                        dialog.dismiss();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        Toast.makeText(
                                ProjectDetailsActivity.this,
                                "Failed: " + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    // =========================================================
    // Show Advance Dialog
    // =========================================================

    private void showAdvanceDialog() {

        View view =
                LayoutInflater.from(this)
                        .inflate(
                                R.layout.dialog_add_advance,
                                null
                        );


        TextInputEditText etName =
                view.findViewById(
                        R.id.etAdvanceName
                );


        TextInputEditText etIqama =
                view.findViewById(
                        R.id.etAdvanceIqama
                );


        TextInputEditText etAmount =
                view.findViewById(
                        R.id.etAdvanceAmount
                );


        TextInputEditText etNote =
                view.findViewById(
                        R.id.etAdvanceNote
                );


        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setPositiveButton(
                                "Save",
                                null
                        )
                        .create();


        dialog.setOnShowListener(
                dialogInterface -> {

                    Button saveButton =
                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            );


                    saveButton.setOnClickListener(
                            v -> {

                                String name =
                                        etName.getText() == null
                                                ? ""
                                                : etName
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                String iqama =
                                        etIqama.getText() == null
                                                ? ""
                                                : etIqama
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                String amountText =
                                        etAmount.getText() == null
                                                ? ""
                                                : etAmount
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                String note =
                                        etNote.getText() == null
                                                ? ""
                                                : etNote
                                                  .getText()
                                                  .toString()
                                                  .trim();


                                // =================================
                                // Name Validation
                                // =================================

                                if (name.isEmpty()) {

                                    etName.setError(
                                            "Name is required"
                                    );

                                    etName.requestFocus();

                                    return;
                                }


                                // =================================
                                // Iqama Validation
                                // =================================

                                if (iqama.isEmpty()) {

                                    etIqama.setError(
                                            "Iqama / ID is required"
                                    );

                                    etIqama.requestFocus();

                                    return;
                                }


                                // =================================
                                // Amount Validation
                                // =================================

                                if (amountText.isEmpty()) {

                                    etAmount.setError(
                                            "Amount is required"
                                    );

                                    etAmount.requestFocus();

                                    return;
                                }


                                double amount;


                                try {

                                    amount =
                                            Double.parseDouble(
                                                    amountText
                                            );

                                } catch (
                                        NumberFormatException e
                                ) {

                                    etAmount.setError(
                                            "Enter a valid amount"
                                    );

                                    etAmount.requestFocus();

                                    return;
                                }


                                if (amount <= 0) {

                                    etAmount.setError(
                                            "Amount must be greater than 0"
                                    );

                                    etAmount.requestFocus();

                                    return;
                                }


                                // =================================
                                // Project Validation
                                // =================================

                                if (projectId == null ||
                                        projectId.trim().isEmpty()) {

                                    Toast.makeText(
                                            ProjectDetailsActivity.this,
                                            "Project ID is missing",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }


                                // =================================
                                // Current User
                                // =================================

                                String createdBy =
                                        UserSession.getUserId();


                                String createdByName =
                                        UserSession.getUserName();


                                if (createdBy == null ||
                                        createdBy.trim().isEmpty()) {

                                    Toast.makeText(
                                            ProjectDetailsActivity.this,
                                            "User session not found. Please login again.",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }


                                if (createdByName == null ||
                                        createdByName.trim().isEmpty()) {

                                    createdByName =
                                            "Unknown User";
                                }


                                // =================================
                                // Create Advance
                                // =================================

                                Advance advance =
                                        new Advance(
                                                "",
                                                projectId,
                                                name,
                                                iqama,
                                                amount,
                                                note,
                                                createdBy,
                                                createdByName,
                                                System.currentTimeMillis()
                                        );


                                saveAdvance(
                                        advance,
                                        dialog
                                );
                            }
                    );
                }
        );


        dialog.show();
    }


    // =========================================================
    // Save Advance
    // =========================================================

    private void saveAdvance(
            Advance advance,
            AlertDialog dialog
    ) {

        advanceRepository.addAdvance(
                advance,
                new AdvanceRepository.OnAdvanceResultListener() {

                    @Override
                    public void onSuccess(
                            double newBalance
                    ) {

                        projectBalance =
                                newBalance;


                        updateBalanceText();


                        loadAdvances();


                        Toast.makeText(
                                ProjectDetailsActivity.this,
                                "Advance saved successfully",
                                Toast.LENGTH_SHORT
                        ).show();


                        dialog.dismiss();
                    }


                    @Override
                    public void onError(
                            String error
                    ) {

                        Toast.makeText(
                                ProjectDetailsActivity.this,
                                "Failed: " + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    // =========================================================
    // Error Message Helper
    // =========================================================

    private String getErrorMessage(
            Exception e
    ) {

        if (e == null) {

            return "Unknown error";
        }


        if (e.getMessage() == null ||
                e.getMessage().trim().isEmpty()) {

            return "Unknown error";
        }


        return e.getMessage();
    }
}