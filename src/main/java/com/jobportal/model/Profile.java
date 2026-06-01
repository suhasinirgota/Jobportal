package com.jobportal.model;

public class Profile {

    private int profileId;
    private int userId;
    private String fullName;
    private String skills;
    private String experience;
    private String resumeFilename;

    public Profile() {}

    public int getProfileId()         { return profileId; }
    public int getUserId()            { return userId; }
    public String getFullName()       { return fullName; }
    public String getSkills()         { return skills; }
    public String getExperience()     { return experience; }
    public String getResumeFilename() { return resumeFilename; }

    public void setProfileId(int profileId)              { this.profileId = profileId; }
    public void setUserId(int userId)                    { this.userId = userId; }
    public void setFullName(String fullName)             { this.fullName = fullName; }
    public void setSkills(String skills)                 { this.skills = skills; }
    public void setExperience(String experience)         { this.experience = experience; }
    public void setResumeFilename(String resumeFilename) { this.resumeFilename = resumeFilename; }
}