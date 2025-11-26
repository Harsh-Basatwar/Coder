package com.mit.codingPractice.model;

import java.util.List;
import java.util.Map;

public class User {
    private String uid;
    private String email;
    private String displayName;
    private List<String> completedProblems;
    private Map<String, Integer> difficultyStats;
    private long totalSubmissions;
    private long createdAt;

    public User() {}

    public User(String uid, String email, String displayName) {
        this.uid = uid;
        this.email = email;
        this.displayName = displayName;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public List<String> getCompletedProblems() { return completedProblems; }
    public void setCompletedProblems(List<String> completedProblems) { this.completedProblems = completedProblems; }

    public Map<String, Integer> getDifficultyStats() { return difficultyStats; }
    public void setDifficultyStats(Map<String, Integer> difficultyStats) { this.difficultyStats = difficultyStats; }

    public long getTotalSubmissions() { return totalSubmissions; }
    public void setTotalSubmissions(long totalSubmissions) { this.totalSubmissions = totalSubmissions; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}