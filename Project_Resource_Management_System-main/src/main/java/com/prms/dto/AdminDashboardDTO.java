package com.prms.dto;

import java.util.List;

public class AdminDashboardDTO {

    private long totalEmployees;
    private long totalProjects;
    private long activeProjects;
    private long completedProjects;
    private long pendingTasks;
    private List<String> utilizationLabels;
    private List<Integer> utilizationValues;

    public long getTotalEmployees() { return totalEmployees; }
    public void setTotalEmployees(long totalEmployees) { this.totalEmployees = totalEmployees; }
    public long getTotalProjects() { return totalProjects; }
    public void setTotalProjects(long totalProjects) { this.totalProjects = totalProjects; }
    public long getActiveProjects() { return activeProjects; }
    public void setActiveProjects(long activeProjects) { this.activeProjects = activeProjects; }
    public long getCompletedProjects() { return completedProjects; }
    public void setCompletedProjects(long completedProjects) { this.completedProjects = completedProjects; }
    public long getPendingTasks() { return pendingTasks; }
    public void setPendingTasks(long pendingTasks) { this.pendingTasks = pendingTasks; }
    public List<String> getUtilizationLabels() { return utilizationLabels; }
    public void setUtilizationLabels(List<String> utilizationLabels) { this.utilizationLabels = utilizationLabels; }
    public List<Integer> getUtilizationValues() { return utilizationValues; }
    public void setUtilizationValues(List<Integer> utilizationValues) { this.utilizationValues = utilizationValues; }
}
