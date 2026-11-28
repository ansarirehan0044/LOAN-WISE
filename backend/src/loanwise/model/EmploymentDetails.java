package loanwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents employment classification and income metrics for a loan application.
 * Maps to the `employment_details` table in database/loanwise.sql.
 */
public class EmploymentDetails {
    private long employmentId;
    private long applicationId;
    private String employmentType;
    private String employerCategory;
    private BigDecimal currentJobYears;
    private BigDecimal totalWorkTenureYears;
    private BigDecimal monthlyIncome;
    private BigDecimal otherIncome;
    private BigDecimal businessVintageYears;
    private BigDecimal annualTurnover;
    private BigDecimal netProfitMargin;
    private BigDecimal itrGrowthYoy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public EmploymentDetails() {
        this.employmentType = "salaried";
        this.employerCategory = "mnc";
        this.currentJobYears = BigDecimal.ZERO;
        this.totalWorkTenureYears = BigDecimal.ZERO;
        this.monthlyIncome = BigDecimal.ZERO;
        this.otherIncome = BigDecimal.ZERO;
        this.businessVintageYears = BigDecimal.ZERO;
        this.annualTurnover = BigDecimal.ZERO;
        this.netProfitMargin = BigDecimal.ZERO;
        this.itrGrowthYoy = BigDecimal.ZERO;
    }

    public EmploymentDetails(long employmentId, long applicationId, String employmentType,
                             String employerCategory, BigDecimal currentJobYears,
                             BigDecimal totalWorkTenureYears, BigDecimal monthlyIncome,
                             BigDecimal otherIncome, BigDecimal businessVintageYears,
                             BigDecimal annualTurnover, BigDecimal netProfitMargin,
                             BigDecimal itrGrowthYoy) {
        this.employmentId = employmentId;
        this.applicationId = applicationId;
        this.employmentType = employmentType;
        this.employerCategory = employerCategory;
        this.currentJobYears = currentJobYears;
        this.totalWorkTenureYears = totalWorkTenureYears;
        this.monthlyIncome = monthlyIncome;
        this.otherIncome = otherIncome;
        this.businessVintageYears = businessVintageYears;
        this.annualTurnover = annualTurnover;
        this.netProfitMargin = netProfitMargin;
        this.itrGrowthYoy = itrGrowthYoy;
    }

    public long getEmploymentId() {
        return employmentId;
    }

    public void setEmploymentId(long employmentId) {
        this.employmentId = employmentId;
    }

    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public String getEmployerCategory() {
        return employerCategory;
    }

    public void setEmployerCategory(String employerCategory) {
        this.employerCategory = employerCategory;
    }

    public BigDecimal getCurrentJobYears() {
        return currentJobYears;
    }

    public void setCurrentJobYears(BigDecimal currentJobYears) {
        this.currentJobYears = currentJobYears;
    }

    public BigDecimal getTotalWorkTenureYears() {
        return totalWorkTenureYears;
    }

    public void setTotalWorkTenureYears(BigDecimal totalWorkTenureYears) {
        this.totalWorkTenureYears = totalWorkTenureYears;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(BigDecimal monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public BigDecimal getOtherIncome() {
        return otherIncome;
    }

    public void setOtherIncome(BigDecimal otherIncome) {
        this.otherIncome = otherIncome;
    }

    public BigDecimal getBusinessVintageYears() {
        return businessVintageYears;
    }

    public void setBusinessVintageYears(BigDecimal businessVintageYears) {
        this.businessVintageYears = businessVintageYears;
    }

    public BigDecimal getAnnualTurnover() {
        return annualTurnover;
    }

    public void setAnnualTurnover(BigDecimal annualTurnover) {
        this.annualTurnover = annualTurnover;
    }

    public BigDecimal getNetProfitMargin() {
        return netProfitMargin;
    }

    public void setNetProfitMargin(BigDecimal netProfitMargin) {
        this.netProfitMargin = netProfitMargin;
    }

    public BigDecimal getItrGrowthYoy() {
        return itrGrowthYoy;
    }

    public void setItrGrowthYoy(BigDecimal itrGrowthYoy) {
        this.itrGrowthYoy = itrGrowthYoy;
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
        return "EmploymentDetails{employmentId=" + employmentId + ", applicationId=" + applicationId
                + ", employmentType='" + employmentType + "', monthlyIncome=" + monthlyIncome + "}";
    }
}
