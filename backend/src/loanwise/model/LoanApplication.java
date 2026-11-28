package loanwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a loan application submitted by an applicant.
 * Maps to the `loan_applications` table in database/loanwise.sql.
 */
public class LoanApplication {
    private long applicationId;
    private long applicantId;
    private String loanType;
    private BigDecimal loanAmount;
    private BigDecimal tenureYears;
    private BigDecimal interestRate;
    private String collateralType;
    private BigDecimal collateralValue;
    private LocalDateTime applicationDate;
    private String applicationStatus;

    public LoanApplication() {
        this.loanType = "personal";
        this.collateralType = "none";
        this.collateralValue = BigDecimal.ZERO;
        this.applicationStatus = "SUBMITTED";
    }

    public LoanApplication(long applicationId, long applicantId, String loanType,
                           BigDecimal loanAmount, BigDecimal tenureYears, BigDecimal interestRate,
                           String collateralType, BigDecimal collateralValue,
                           LocalDateTime applicationDate, String applicationStatus) {
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.loanType = loanType;
        this.loanAmount = loanAmount;
        this.tenureYears = tenureYears;
        this.interestRate = interestRate;
        this.collateralType = collateralType;
        this.collateralValue = collateralValue;
        this.applicationDate = applicationDate;
        this.applicationStatus = applicationStatus;
    }

    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public long getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(long applicantId) {
        this.applicantId = applicantId;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(BigDecimal loanAmount) {
        this.loanAmount = loanAmount;
    }

    public BigDecimal getTenureYears() {
        return tenureYears;
    }

    public void setTenureYears(BigDecimal tenureYears) {
        this.tenureYears = tenureYears;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public String getCollateralType() {
        return collateralType;
    }

    public void setCollateralType(String collateralType) {
        this.collateralType = collateralType;
    }

    public BigDecimal getCollateralValue() {
        return collateralValue;
    }

    public void setCollateralValue(BigDecimal collateralValue) {
        this.collateralValue = collateralValue;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDateTime applicationDate) {
        this.applicationDate = applicationDate;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    @Override
    public String toString() {
        return "LoanApplication{applicationId=" + applicationId + ", applicantId=" + applicantId
                + ", loanType='" + loanType + "', loanAmount=" + loanAmount
                + ", tenureYears=" + tenureYears + ", interestRate=" + interestRate
                + ", applicationStatus='" + applicationStatus + "'}";
    }
}
