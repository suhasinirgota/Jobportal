package com.jobportal.model;
import com.jobportal.model.Application;
import java.util.ArrayList;
import java.util.List;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;


public class Job {

    // These fields match the columns in your jobs table
    private int jobId;
    private int recruiterId;      // which recruiter posted this job
    private String title;
    private String company;
    private String location;
    private String description;
    private String salaryRange;
    private String status;        // "open" or "closed"
    private Timestamp postedAt;
    private String jobType;   // date and time it was posted

    // Empty constructor
    public Job() {}

    // Full constructor — used when creating a Job object with all details
    public Job(int jobId, int recruiterId, String title, String company,
               String location, String description, String salaryRange,
               String status, Timestamp postedAt) {
        this.jobId = jobId;
        this.recruiterId = recruiterId;
        this.title = title;
        this.company = company;
        this.location = location;
        this.description = description;
        this.salaryRange = salaryRange;
        this.status = status;
        this.postedAt = postedAt;
    }

    // Getters — to READ each field
    public int getJobId()            { return jobId; }
    public int getRecruiterId()      { return recruiterId; }
    public String getTitle()         { return title; }
    public String getCompany()       { return company; }
    public String getLocation()      { return location; }
    public String getDescription()   { return description; }
    public String getSalaryRange()   { return salaryRange; }
    public String getStatus()        { return status; }
    public Timestamp getPostedAt()   { return postedAt; }
    public String getJobType() { return jobType; }

    // Setters — to UPDATE each field
    public void setJobId(int jobId)                  { this.jobId = jobId; }
    public void setRecruiterId(int recruiterId)      { this.recruiterId = recruiterId; }
    public void setTitle(String title)               { this.title = title; }
    public void setCompany(String company)           { this.company = company; }
    public void setLocation(String location)         { this.location = location; }
    public void setDescription(String description)   { this.description = description; }
    public void setSalaryRange(String salaryRange)   { this.salaryRange = salaryRange; }
    public void setStatus(String status)             { this.status = status; }
    public void setPostedAt(Timestamp postedAt)      { this.postedAt = postedAt; }
    public void setJobType(String jobType) { this.jobType = jobType; }  
    // List of applications for this job — used on recruiter dashboard
    private List<Application> applications = new ArrayList<>();

    public List<Application> getApplications()                        { return applications; }
    public void setApplications(List<Application> applications)       { this.applications = applications; }
}