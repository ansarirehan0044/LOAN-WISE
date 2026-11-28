package loanwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents household fixed obligations, default history, and co-applicant details.
 * Maps to the `financial_details` table in database/loanwise.sql.
 */
public class FinancialDetails {
    private long financialId;
    private long applicationId;
    private BigDecimal monthlyRent;
    private int dependents;
    private BigDecimal existingEmi;
    private BigDecimal creditCardEmi;
    private BigDecimal otherFixedObligations;
    private int activeLoansCount;
    private String defaultHistory;
    private boolean hasCoApplicant;
    private BigDecimal coApplicantMonthlyIncome;
    private Integer coApplicantCreditScore;
    private String coApplicantDefaultHistory;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FinancialDetails() {
        this.monthlyRent = BigDecimal.ZERO;
        this.existingEmi = BigDecimal.ZERO;
        this.creditCardEmi = BigDecimal.ZERO;
        this.otherFixedObligations = BigDecimal.ZERO;
        this.defaultHistory = "none";
        this.hasCoApplicant = false;
        this.coApplicantMonthlyIncome = BigDecimal.ZERO;
        this.coApplicantCreditScore = 700;
        this.coApplicantDefaultHistory = "none";
    }

    public FinancialDetails(long financialId, long applicationId, BigDecimal monthlyRent,
                            int dependents, BigDecimal existingEmi, BigDecimal creditCardEmi,
                            BigDecimal otherFixedObligations, int activeLoansCount,
                            String defaultHistory, boolean hasCoApplicant,
                            BigDecimal coApplicantMonthlyIncome, Integer coApplicantCreditScore,
                            String coApplicantDefaultHistory) {
        this.financialId = financialId;
        this.applicationId = applicationId;
        this.monthlyRent = monthlyRent;
        this.dependents = dependents;
        this.existingEmi = existingEmi;
        this.creditCardEmi = creditCardEmi;
        this.otherFixedObligations = otherFixedObligations;
        this.activeLoansCount = activeLoansCount;
        this.defaultHistory = defaultHistory;
        this.hasCoApplicant = hasCoApplicant;
        this.coApplicantMonthlyIncome = coApplicantMonthlyIncome;
        this.coApplicantCreditScore = coApplicantCreditScore;
        this.coApplicantDefaultHistory = coApplicantDefaultHistory;
    }

    public long getFinancialId() {
        return financialId;
    }

    public void setFinancialId(long financialId) {
        this.financialId = financialId;
    }

    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(BigDecimal monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public int getDependents() {
        return dependents;
    }

    public void setDependents(int dependents) {
        this.dependents = dependents;
    }

    public BigDecimal getExistingEmi() {
        return existingEmi;
    }

    public void setExistingEmi(BigDecimal existingEmi) {
        this.existingEmi = existingEmi;
    }

    public BigDecimal getCreditCardEmi() {
        return creditCardEmi;
    }

    public void setCreditCardEmi(BigDecimal creditCardEmi) {
        this.creditCardEmi = creditCardEmi;
    }

    public BigDecimal getOtherFixedObligations() {
        return otherFixedObligations;
    }

    public void setOtherFixedObligations(BigDecimal otherFixedObligations) {
        this.otherFixedObligations = otherFixedObligations;
    }

    public int getActiveLoansCount() {
        return activeLoansCount;
    }

    public void setActiveLoansCount(int activeLoansCount) {
        this.activeLoansCount = activeLoansCount;
    }

    public String getDefaultHistory() {
        return defaultHistory;
    }

    public void setDefaultHistory(String defaultHistory) {
        this.defaultHistory = defaultHistory;
    }

    public boolean isHasCoApplicant() {
        return hasCoApplicant;
    }

    public void setHasCoApplicant(boolean hasCoApplicant) {
        this.hasCoApplicant = hasCoApplicant;
    }

    public BigDecimal getCoApplicantMonthlyIncome() {
        return coApplicantMonthlyIncome;
    }

    public void setCoApplicantMonthlyIncome(BigDecimal coApplicantMonthlyIncome) {
        this.coApplicantMonthlyIncome = coApplicantMonthlyIncome;
    }

    public Integer getCoApplicantCreditScore() {
        return coApplicantCreditScore;
    }

    public void setCoApplicantCreditScore(Integer coApplicantCreditScore) {
        this.coApplicantCreditScore = coApplicantCreditScore;
    }

    public String getCoApplicantDefaultHistory() {
        return coApplicantDefaultHistory;
    }

    public void setCoApplicantDefaultHistory(String coApplicantDefaultHistory) {
        this.coApplicantDefaultHistory = coApplicantDefaultHistory;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "FinancialDetails{financialId=" + financialId + ", applicationId=" + applicationId
                + ", existingEmi=" + existingEmi + ", hasCoApplicant=" + hasCoApplicant + "}";
    }
}
