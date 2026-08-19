package com.fi.staffflow.model;

public class Transaction {

    private String transactionId;
    private String projectId;
    private String type;
    private double amount;
    private String description;

    private String createdBy;
    private String createdByName;

    private long createdAt;


    public Transaction() {
        // Required empty constructor for Firestore
    }


    public Transaction(
            String transactionId,
            String projectId,
            String type,
            double amount,
            String description,
            String createdBy,
            String createdByName,
            long createdAt
    ) {

        this.transactionId = transactionId;
        this.projectId = projectId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
        this.createdAt = createdAt;
    }


    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }


    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }


    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }


    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}