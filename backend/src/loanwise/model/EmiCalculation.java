package loanwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents stored EMI, total interest, and total payment figures for an application.
 * Maps to the `emi_calculations` table in database/loanwise.sql.
 */
public class EmiCalculation {
    private long calculationId;
    private long applicationId;
    private BigDecimal loanAmount;
    private BigDecimal interestRate;
    private BigDecimal tenureYears;
    private BigDecimal emi;
    private BigDecimal totalInterest;
    private BigDecimal totalPayment;
    private LocalDateTime calculationDate;

    public EmiCalculation() {
    }

    public EmiCalculation(long calculationId, long applicationId, BigDecimal loanAmount,
                          BigDecimal interestRate, BigDecimal tenureYears, BigDecimal emi,
                          BigDecimal totalInterest, BigDecimal totalPayment,
                          LocalDateTime calculationDate) {
        this.calculationId = calculationId;
        this.applicationId = applicationId;
        this.loanAmount = loanAmount;
        this.interestRate = interestRate;
        this.tenureYears = tenureYears;
        this.emi = emi;
        this.totalInterest = totalInterest;
        this.totalPayment = totalPayment;
        this.calculationDate = calculationDate;
    }

    public long getCalculationId() {
        return calculationId;
    }

    public void setCalculationId(long calculationId) {
        this.calculationId = calculationId;
    }

    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(BigDecimal loanAmount) {
        this.loanAmount = loanAmount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public BigDecimal getTenureYears() {
        return tenureYears;
    }

    public void setTenureYears(BigDecimal tenureYears) {
        this.tenureYears = tenureYears;
    }

    public BigDecimal getEmi() {
        return emi;
    }

    public void setEmi(BigDecimal emi) {
        this.emi = emi;
    }

    public BigDecimal getTotalInterest() {
        return totalInterest;
    }

    public void setTotalInterest(BigDecimal totalInterest) {
        this.totalInterest = totalInterest;
    }

    public BigDecimal getTotalPayment() {
        return totalPayment;
    }

    public void setTotalPayment(BigDecimal totalPayment) {
        this.totalPayment = totalPayment;
    }

    public LocalDateTime getCalculationDate() {
        return calculationDate;
    }

    public void setCalculationDate(LocalDateTime calculationDate) {
        this.calculationDate = calculationDate;
    }

    @Override
    public String toString() {
        return "EmiCalculation{calculationId=" + calculationId + ", applicationId=" + applicationId
                + ", emi=" + emi + ", totalPayment=" + totalPayment + "}";
    }
}
