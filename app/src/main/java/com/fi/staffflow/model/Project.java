package com.fi.staffflow.model;

public class Project {

    private String projectId;
    private String name;
    private String description;
    private double openingBalance;
    private double balance;
    private boolean active;
    private String createdBy;

    public Project() {
        // Required empty constructor for Firestore
    }

    public Project(String projectId,
                   String name,
                   String description,
                   double openingBalance,
                   double balance,
                   boolean active,
                   String createdBy) {

        this.projectId = projectId;
        this.name = name;
        this.description = description;
        this.openingBalance = openingBalance;
        this.balance = balance;
        this.active = active;
        this.createdBy = createdBy;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(double openingBalance) {
        this.openingBalance = openingBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}