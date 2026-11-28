package loanwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents credit bureau hygiene, card utilization, ABB, and liquidity metrics.
 * Maps to the `bureau_cashflow_details` table in database/loanwise.sql.
 */
public class BureauCashflowDetails {
    private long bureauId;
    private long applicationId;
    private int creditScore;
    private int creditInquiries6m;
    private int maxDpd12m;
    private int maxDpd24m;
    private BigDecimal creditCardLimit;
    private BigDecimal creditCardOutstanding;
    private BigDecimal averageBankBalance;
    private int emiBounces6m;
    private BigDecimal savingsBalance;
    private BigDecimal mutualFunds;
    private BigDecimal fixedDeposits;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BureauCashflowDetails() {
        this.creditCardLimit = BigDecimal.ZERO;
        this.creditCardOutstanding = BigDecimal.ZERO;
        this.averageBankBalance = BigDecimal.ZERO;
        this.savingsBalance = BigDecimal.ZERO;
        this.mutualFunds = BigDecimal.ZERO;
        this.fixedDeposits = BigDecimal.ZERO;
    }

    public BureauCashflowDetails(long bureauId, long applicationId, int creditScore,
                                 int creditInquiries6m, int maxDpd12m, int maxDpd24m,
                                 BigDecimal creditCardLimit, BigDecimal creditCardOutstanding,
                                 BigDecimal averageBankBalance, int emiBounces6m,
                                 BigDecimal savingsBalance, BigDecimal mutualFunds,
                                 BigDecimal fixedDeposits) {
        this.bureauId = bureauId;
        this.applicationId = applicationId;
        this.creditScore = creditScore;
        this.creditInquiries6m = creditInquiries6m;
        this.maxDpd12m = maxDpd12m;
        this.maxDpd24m = maxDpd24m;
        this.creditCardLimit = creditCardLimit;
        this.creditCardOutstanding = creditCardOutstanding;
        this.averageBankBalance = averageBankBalance;
        this.emiBounces6m = emiBounces6m;
        this.savingsBalance = savingsBalance;
        this.mutualFunds = mutualFunds;
        this.fixedDeposits = fixedDeposits;
    }

    public long getBureauId() {
        return bureauId;
    }

    public void setBureauId(long bureauId) {
        this.bureauId = bureauId;
    }

    public long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(long applicationId) {
        this.applicationId = applicationId;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(int creditScore) {
        this.creditScore = creditScore;
    }

    public int getCreditInquiries6m() {
        return creditInquiries6m;
    }

    public void setCreditInquiries6m(int creditInquiries6m) {
        this.creditInquiries6m = creditInquiries6m;
    }

    public int getMaxDpd12m() {
        return maxDpd12m;
    }

    public void setMaxDpd12m(int maxDpd12m) {
        this.maxDpd12m = maxDpd12m;
    }

    public int getMaxDpd24m() {
        return maxDpd24m;
    }

    public void setMaxDpd24m(int maxDpd24m) {
        this.maxDpd24m = maxDpd24m;
    }

    public BigDecimal getCreditCardLimit() {
        return creditCardLimit;
    }

    public void setCreditCardLimit(BigDecimal creditCardLimit) {
        this.creditCardLimit = creditCardLimit;
    }

    public BigDecimal getCreditCardOutstanding() {
        return creditCardOutstanding;
    }

    public void setCreditCardOutstanding(BigDecimal creditCardOutstanding) {
        this.creditCardOutstanding = creditCardOutstanding;
    }

    public BigDecimal getAverageBankBalance() {
        return averageBankBalance;
    }

    public void setAverageBankBalance(BigDecimal averageBankBalance) {
        this.averageBankBalance = averageBankBalance;
    }

    public int getEmiBounces6m() {
        return emiBounces6m;
    }

    public void setEmiBounces6m(int emiBounces6m) {
        this.emiBounces6m = emiBounces6m;
    }

    public BigDecimal getSavingsBalance() {
        return savingsBalance;
    }

    public void setSavingsBalance(BigDecimal savingsBalance) {
        this.savingsBalance = savingsBalance;
    }

    public BigDecimal getMutualFunds() {
        return mutualFunds;
    }

    public void setMutualFunds(BigDecimal mutualFunds) {
        this.mutualFunds = mutualFunds;
    }

    public BigDecimal getFixedDeposits() {
        return fixedDeposits;
    }

    public void setFixedDeposits(BigDecimal fixedDeposits) {
        this.fixedDeposits = fixedDeposits;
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
        return "BureauCashflowDetails{bureauId=" + bureauId + ", applicationId=" + applicationId
                + ", creditScore=" + creditScore + ", emiBounces6m=" + emiBounces6m + "}";
    }
}
