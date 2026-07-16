package com.prms.dto;

public class ManagerReportDTO {

    private long totalProjects;
    private long totalTeamMembers;
    private long completedTasks;
    private long pendingTasks;
    private long inProgressTasks;
    private long blockedTasks;
    private long pendingTimesheets;
    private double completionPercentage;

    public ManagerReportDTO() {
    }

    public long getTotalProjects() {
        return totalProjects;
    }

    public void setTotalProjects(long totalProjects) {
        this.totalProjects = totalProjects;
    }

    public long getTotalTeamMembers() {
        return totalTeamMembers;
    }

    public void setTotalTeamMembers(long totalTeamMembers) {
        this.totalTeamMembers = totalTeamMembers;
    }

    public long getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(long completedTasks) {
        this.completedTasks = completedTasks;
    }

    public long getPendingTasks() {
        return pendingTasks;
    }

    public void setPendingTasks(long pendingTasks) {
        this.pendingTasks = pendingTasks;
    }

    public long getInProgressTasks() {
        return inProgressTasks;
    }

    public void setInProgressTasks(long inProgressTasks) {
        this.inProgressTasks = inProgressTasks;
    }

    public long getBlockedTasks() {
        return blockedTasks;
    }

    public void setBlockedTasks(long blockedTasks) {
        this.blockedTasks = blockedTasks;
    }

    public long getPendingTimesheets() {
        return pendingTimesheets;
    }

    public void setPendingTimesheets(long pendingTimesheets) {
        this.pendingTimesheets = pendingTimesheets;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
}