package com.fi.staffflow.model;

import com.google.firebase.Timestamp;

public class AuditLog {

    private String logId;
    private String action;
    private String performedBy;
    private String targetId;
    private String targetType;
    private String description;
    private Timestamp timestamp;

    public AuditLog() {
        // Required empty constructor for Firestore
    }

    public AuditLog(
            String logId,
            String action,
            String performedBy,
            String targetId,
            String targetType,
            String description,
            Timestamp timestamp
    ) {
        this.logId = logId;
        this.action = action;
        this.performedBy = performedBy;
        this.targetId = targetId;
        this.targetType = targetType;
        this.description = description;
        this.timestamp = timestamp;
    }

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}