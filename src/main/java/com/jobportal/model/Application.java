package com.jobportal.model;

import java.sql.Timestamp;

public class Application {

    // These fields match the columns in your applications table
    private int appId;
    private int jobId;          // which job was applied to
    private int seekerId;       // which user applied
    private String coverLetter; // optional message from the seeker
    private String status;      // "pending", "reviewed", "accepted", "rejected"
    private Timestamp appliedAt; // when they applied

    // Empty constructor
    public Application() {}

    // Full constructor
    public Application(int appId, int jobId, int seekerId,
                       String coverLetter, String status, Timestamp appliedAt) {
        this.appId = appId;
        this.jobId = jobId;
        this.seekerId = seekerId;
        this.coverLetter = coverLetter;
        this.status = status;
        this.appliedAt = appliedAt;
    }

    // Getters — to READ each field
    public int getAppId()              { return appId; }
    public int getJobId()              { return jobId; }
    public int getSeekerId()           { return seekerId; }
    public String getCoverLetter()     { return coverLetter; }
    public String getStatus()          { return status; }
    public Timestamp getAppliedAt()    { return appliedAt; }

    // Setters — to UPDATE each field
    public void setAppId(int appId)                  { this.appId = appId; }
    public void setJobId(int jobId)                  { this.jobId = jobId; }
    public void setSeekerId(int seekerId)            { this.seekerId = seekerId; }
    public void setCoverLetter(String coverLetter)   { this.coverLetter = coverLetter; }
    public void setStatus(String status)             { this.status = status; }
    public void setAppliedAt(Timestamp appliedAt)    { this.appliedAt = appliedAt; }
}