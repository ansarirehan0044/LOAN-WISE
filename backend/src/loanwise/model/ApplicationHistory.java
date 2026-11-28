package loanwise.model;

import java.time.LocalDateTime;

/**
 * Represents a status change or audit event for a loan application.
 * Maps to the `application_history` table in database/loanwise.sql.
 */
public class ApplicationHistory {
    private long historyId;
    private long applicationId;
    private String actionDescription;
    private String previousStatus;
    private String newStatus;
    private LocalDateTime actionTimestamp;

    public ApplicationHistory() {
    }

    public ApplicationHistory(long historyId, long applicationId, String actionDescription,
                              String previousStatus, String newStatus,
                              LocalDateTime actionTimestamp) {
        this.historyId = historyId;
        this.applicationId = applicationId;
        this.actionDescription = actionDescription;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.actionTimestamp = actionTimestamp;
    }

    public long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(long historyId) {
        this.historyId = historyId;
    }

    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public String getActionDescription() {
        return actionDescription;
    }

    public void setActionDescription(String actionDescription) {
        this.actionDescription = actionDescription;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public LocalDateTime getActionTimestamp() {
        return actionTimestamp;
    }

    public void setActionTimestamp(LocalDateTime actionTimestamp) {
        this.actionTimestamp = actionTimestamp;
    }

    @Override
    public String toString() {
        return "ApplicationHistory{historyId=" + historyId + ", applicationId=" + applicationId
                + ", actionDescription='" + actionDescription + "', newStatus='" + newStatus + "'}";
    }
}
