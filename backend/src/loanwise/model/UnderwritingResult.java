package loanwise.model;

import java.time.LocalDateTime;

/**
 * Represents the persisted underwriting engine v3 decision and JSON breakdown.
 * Maps to the `underwriting_results` table in database/loanwise.sql.
 */
public class UnderwritingResult {
    private long resultId;
    private long applicationId;
    private String underwritingVersion;
    private int score;
    private String category;
    private String chanceText;
    private String coApplicantStatus;
    private String metricsJson;
    private String factorsJson;
    private String penaltiesJson;
    private String hardStopsJson;
    private String policyNotesJson;
    private LocalDateTime resultDate;

    public UnderwritingResult() {
        this.underwritingVersion = "v3";
        this.coApplicantStatus = "none";
    }

    public UnderwritingResult(long resultId, long applicationId, String underwritingVersion,
                              int score, String category, String chanceText,
                              String coApplicantStatus, String metricsJson, String factorsJson,
                              String penaltiesJson, String hardStopsJson, String policyNotesJson,
                              LocalDateTime resultDate) {
        this.resultId = resultId;
        this.applicationId = applicationId;
        this.underwritingVersion = underwritingVersion;
        this.score = score;
        this.category = category;
        this.chanceText = chanceText;
        this.coApplicantStatus = coApplicantStatus;
        this.metricsJson = metricsJson;
        this.factorsJson = factorsJson;
        this.penaltiesJson = penaltiesJson;
        this.hardStopsJson = hardStopsJson;
        this.policyNotesJson = policyNotesJson;
        this.resultDate = resultDate;
    }

    public long getResultId() {
        return resultId;
    }

    public void setResultId(long resultId) {
        this.resultId = resultId;
    }

    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public String getUnderwritingVersion() {
        return underwritingVersion;
    }

    public void setUnderwritingVersion(String underwritingVersion) {
        this.underwritingVersion = underwritingVersion;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getChanceText() {
        return chanceText;
    }

    public void setChanceText(String chanceText) {
        this.chanceText = chanceText;
    }

    public String getCoApplicantStatus() {
        return coApplicantStatus;
    }

    public void setCoApplicantStatus(String coApplicantStatus) {
        this.coApplicantStatus = coApplicantStatus;
    }

    public String getMetricsJson() {
        return metricsJson;
    }

    public void setMetricsJson(String metricsJson) {
        this.metricsJson = metricsJson;
    }

    public String getFactorsJson() {
        return factorsJson;
    }

    public void setFactorsJson(String factorsJson) {
        this.factorsJson = factorsJson;
    }

    public String getPenaltiesJson() {
        return penaltiesJson;
    }

    public void setPenaltiesJson(String penaltiesJson) {
        this.penaltiesJson = penaltiesJson;
    }

    public String getHardStopsJson() {
        return hardStopsJson;
    }

    public void setHardStopsJson(String hardStopsJson) {
        this.hardStopsJson = hardStopsJson;
    }

    public String getPolicyNotesJson() {
        return policyNotesJson;
    }

    public void setPolicyNotesJson(String policyNotesJson) {
        this.policyNotesJson = policyNotesJson;
    }

    public LocalDateTime getResultDate() {
        return resultDate;
    }

    public void setResultDate(LocalDateTime resultDate) {
        this.resultDate = resultDate;
    }

    @Override
    public String toString() {
        return "UnderwritingResult{resultId=" + resultId + ", applicationId=" + applicationId
                + ", underwritingVersion='" + underwritingVersion + "', score=" + score
                + ", category='" + category + "'}";
    }
}
