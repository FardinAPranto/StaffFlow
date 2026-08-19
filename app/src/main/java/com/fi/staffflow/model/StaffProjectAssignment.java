package com.fi.staffflow.model;

public class StaffProjectAssignment {

    private String assignmentId;
    private String staffId;
    private String projectId;
    private String assignedBy;
    private boolean active;

    public StaffProjectAssignment() {
        // Required empty constructor for Firestore
    }

    public StaffProjectAssignment(
            String assignmentId,
            String staffId,
            String projectId,
            String assignedBy,
            boolean active
    ) {

        this.assignmentId = assignmentId;
        this.staffId = staffId;
        this.projectId = projectId;
        this.assignedBy = assignedBy;
        this.active = active;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(
            String assignmentId
    ) {
        this.assignmentId = assignmentId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(
            String staffId
    ) {
        this.staffId = staffId;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(
            String projectId
    ) {
        this.projectId = projectId;
    }

    public String getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(
            String assignedBy
    ) {
        this.assignedBy = assignedBy;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(
            boolean active
    ) {
        this.active = active;
    }
}