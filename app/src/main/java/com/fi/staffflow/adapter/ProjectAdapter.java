package com.fi.staffflow.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fi.staffflow.R;
import com.fi.staffflow.model.Project;
import com.fi.staffflow.projects.ProjectDetailsActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProjectAdapter
        extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    private final List<Project> allProjects;

    private final List<Project> filteredProjects;


    // =========================================================
    // Constructor
    // =========================================================

    public ProjectAdapter(
            List<Project> projectList
    ) {

        this.allProjects =
                new ArrayList<>(
                        projectList
                );

        this.filteredProjects =
                new ArrayList<>(
                        projectList
                );
    }


    // =========================================================
    // Update Full Project List
    // =========================================================

    public void setProjects(
            List<Project> projects
    ) {

        allProjects.clear();

        if (projects != null) {

            allProjects.addAll(
                    projects
            );
        }

        filteredProjects.clear();

        filteredProjects.addAll(
                allProjects
        );

        notifyDataSetChanged();
    }


    // =========================================================
    // Search / Filter
    // =========================================================

    public void filter(
            String query
    ) {

        filteredProjects.clear();


        if (query == null ||
                query.trim().isEmpty()) {

            filteredProjects.addAll(
                    allProjects
            );

        } else {

            String searchQuery =
                    query
                            .trim()
                            .toLowerCase(
                                    Locale.US
                            );


            for (Project project
                    : allProjects) {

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


                if (name.contains(
                        searchQuery
                ) ||
                        description.contains(
                                searchQuery
                        )) {

                    filteredProjects.add(
                            project
                    );
                }
            }
        }


        notifyDataSetChanged();
    }


    // =========================================================
    // Get Filtered Count
    // =========================================================

    public int getFilteredItemCount() {

        return filteredProjects.size();
    }


    // =========================================================
    // Create ViewHolder
    // =========================================================

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(
                        parent.getContext()
                ).inflate(
                        R.layout.item_project,
                        parent,
                        false
                );


        return new ProjectViewHolder(
                view
        );
    }


    // =========================================================
    // Bind ViewHolder
    // =========================================================

    @Override
    public void onBindViewHolder(
            @NonNull ProjectViewHolder holder,
            int position
    ) {

        Project project =
                filteredProjects.get(
                        position
                );


        // -----------------------------------------
        // Project Name
        // -----------------------------------------

        String name =
                project.getName();


        if (name == null ||
                name.trim().isEmpty()) {

            name = "Unnamed Project";
        }


        holder.tvProjectName.setText(
                name
        );


        // -----------------------------------------
        // Description
        // -----------------------------------------

        String description =
                project.getDescription();


        if (description == null ||
                description.trim().isEmpty()) {

            description =
                    "No description";
        }


        holder.tvProjectDescription.setText(
                description
        );


        // -----------------------------------------
        // Opening Balance
        // -----------------------------------------

        holder.tvOpeningBalance.setText(
                formatAmount(
                        project.getOpeningBalance()
                )
        );


        // -----------------------------------------
        // Current Balance
        // -----------------------------------------

        holder.tvProjectBalance.setText(
                formatAmount(
                        project.getBalance()
                )
        );


        // -----------------------------------------
        // Click
        // -----------------------------------------

        holder.itemView.setOnClickListener(
                v -> {

                    Intent intent =
                            new Intent(
                                    v.getContext(),
                                    ProjectDetailsActivity.class
                            );


                    intent.putExtra(
                            ProjectDetailsActivity
                                    .EXTRA_PROJECT_ID,
                            project.getProjectId()
                    );


                    intent.putExtra(
                            ProjectDetailsActivity
                                    .EXTRA_PROJECT_NAME,
                            project.getName()
                    );


                    intent.putExtra(
                            ProjectDetailsActivity
                                    .EXTRA_PROJECT_DESCRIPTION,
                            project.getDescription()
                    );


                    intent.putExtra(
                            ProjectDetailsActivity
                                    .EXTRA_PROJECT_BALANCE,
                            project.getBalance()
                    );


                    v.getContext()
                            .startActivity(
                                    intent
                            );
                }
        );
    }


    // =========================================================
    // Item Count
    // =========================================================

    @Override
    public int getItemCount() {

        return filteredProjects.size();
    }


    // =========================================================
    // Format Amount
    // =========================================================

    private String formatAmount(
            double amount
    ) {

        return String.format(
                Locale.US,
                "SAR %.2f",
                amount
        );
    }


    // =========================================================
    // ViewHolder
    // =========================================================

    public static class ProjectViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvProjectName;

        TextView tvProjectDescription;

        TextView tvOpeningBalance;

        TextView tvProjectBalance;


        public ProjectViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);


            tvProjectName =
                    itemView.findViewById(
                            R.id.tvProjectName
                    );


            tvProjectDescription =
                    itemView.findViewById(
                            R.id.tvProjectDescription
                    );


            tvOpeningBalance =
                    itemView.findViewById(
                            R.id.tvOpeningBalance
                    );


            tvProjectBalance =
                    itemView.findViewById(
                            R.id.tvProjectBalance
                    );
        }
    }
}