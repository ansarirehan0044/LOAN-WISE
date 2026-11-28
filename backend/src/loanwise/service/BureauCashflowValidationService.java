package loanwise.service;

import loanwise.model.BureauCashflowDetails;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates BureauCashflowDetails bureau hygiene and liquidity fields.
 */
public class BureauCashflowValidationService {

    public List<String> validate(BureauCashflowDetails details) {
        List<String> errors = new ArrayList<>();
        if (details == null) {
            errors.add("BureauCashflowDetails cannot be null.");
            return errors;
        }
        ValidationHelper.requireRange(details.getCreditScore(), 300, 900, "creditScore", errors);
        ValidationHelper.requireNonNegativeInt(details.getCreditInquiries6m(), "creditInquiries6m", errors);
        ValidationHelper.requireNonNegativeInt(details.getMaxDpd12m(), "maxDpd12m", errors);
        ValidationHelper.requireNonNegativeInt(details.getMaxDpd24m(), "maxDpd24m", errors);
        ValidationHelper.requireNonNegative(details.getCreditCardLimit(), "creditCardLimit", errors);
        ValidationHelper.requireNonNegative(details.getCreditCardOutstanding(), "creditCardOutstanding", errors);
        ValidationHelper.requireNonNegative(details.getAverageBankBalance(), "averageBankBalance", errors);
        ValidationHelper.requireNonNegativeInt(details.getEmiBounces6m(), "emiBounces6m", errors);
        ValidationHelper.requireNonNegative(details.getSavingsBalance(), "savingsBalance", errors);
        ValidationHelper.requireNonNegative(details.getMutualFunds(), "mutualFunds", errors);
        ValidationHelper.requireNonNegative(details.getFixedDeposits(), "fixedDeposits", errors);
        return errors;
    }

    public boolean isValid(BureauCashflowDetails details) {
        return validate(details).isEmpty();
    }
}
