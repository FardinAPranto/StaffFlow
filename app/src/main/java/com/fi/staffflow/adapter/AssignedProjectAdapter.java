package com.fi.staffflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fi.staffflow.R;
import com.fi.staffflow.model.Project;
import com.fi.staffflow.model.StaffProjectAssignment;
import com.fi.staffflow.repository.ProjectRepository;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AssignedProjectAdapter
        extends RecyclerView.Adapter<AssignedProjectAdapter.ViewHolder> {

    private final List<StaffProjectAssignment> assignmentList;
    private final OnRemoveClickListener removeClickListener;

    public AssignedProjectAdapter(
            List<StaffProjectAssignment> assignmentList,
            OnRemoveClickListener removeClickListener
    ) {
        this.assignmentList = assignmentList;
        this.removeClickListener = removeClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_assigned_project,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        StaffProjectAssignment assignment =
                assignmentList.get(position);

        holder.tvProjectName.setText(
                "Loading project..."
        );

        holder.tvProjectStatus.setText(
                "Assigned"
        );

        holder.btnRemoveProject.setOnClickListener(
                v -> {

                    if (removeClickListener != null) {

                        removeClickListener.onRemove(
                                assignment
                        );
                    }
                }
        );

        String projectId =
                assignment.getProjectId();

        if (projectId == null ||
                projectId.trim().isEmpty()) {

            holder.tvProjectName.setText(
                    "Unknown Project"
            );

            return;
        }

        FirebaseFirestore.getInstance()
                .collection("projects")
                .document(projectId)
                .get()
                .addOnSuccessListener(
                        documentSnapshot -> {

                            Project project =
                                    documentSnapshot.toObject(
                                            Project.class
                                    );

                            if (project != null) {

                                String name =
                                        project.getName();

                                if (name == null ||
                                        name.trim().isEmpty()) {

                                    name =
                                            "Unnamed Project";
                                }

                                holder.tvProjectName.setText(
                                        name
                                );

                            } else {

                                holder.tvProjectName.setText(
                                        "Project not found"
                                );
                            }
                        }
                )
                .addOnFailureListener(
                        e -> {

                            holder.tvProjectName.setText(
                                    "Failed to load project"
                            );
                        }
                );
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    public interface OnRemoveClickListener {

        void onRemove(
                StaffProjectAssignment assignment
        );
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvProjectName;
        TextView tvProjectStatus;
        TextView btnRemoveProject;

        public ViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            tvProjectName =
                    itemView.findViewById(
                            R.id.tvAssignedProjectName
                    );

            tvProjectStatus =
                    itemView.findViewById(
                            R.id.tvAssignedProjectStatus
                    );

            btnRemoveProject =
                    itemView.findViewById(
                            R.id.btnRemoveAssignedProject
                    );
        }
    }
}