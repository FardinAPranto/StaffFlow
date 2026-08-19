package com.fi.staffflow.model;

public class Advance {

    private String advanceId;
    private String projectId;

    private String name;
    private String iqama;

    private double amount;

    private String note;

    private String createdBy;
    private String createdByName;

    private long createdAt;

    public Advance() {
        // Required empty constructor for Firestore
    }

    public Advance(
            String advanceId,
            String projectId,
            String name,
            String iqama,
            double amount,
            String note,
            String createdBy,
            String createdByName,
            long createdAt
    ) {

        this.advanceId = advanceId;
        this.projectId = projectId;
        this.name = name;
        this.iqama = iqama;
        this.amount = amount;
        this.note = note;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
        this.createdAt = createdAt;
    }

    public String getAdvanceId() {
        return advanceId;
    }

    public void setAdvanceId(String advanceId) {
        this.advanceId = advanceId;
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

    public String getIqama() {
        return iqama;
    }

    public void setIqama(String iqama) {
        this.iqama = iqama;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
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