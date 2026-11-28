package loanwise.service;

import loanwise.model.EmiCalculation;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates EmiCalculation data fields.
 */
public class EmiCalculationValidationService {

    public List<String> validate(EmiCalculation calculation) {
        List<String> errors = new ArrayList<>();
        if (calculation == null) {
            errors.add("EmiCalculation cannot be null.");
            return errors;
        }
        ValidationHelper.requirePositive(calculation.getLoanAmount(), "loanAmount", errors);
        ValidationHelper.requirePositive(calculation.getTenureYears(), "tenureYears", errors);
        ValidationHelper.requireNonNegative(calculation.getInterestRate(), "interestRate", errors);
        ValidationHelper.requireNonNegative(calculation.getEmi(), "emi", errors);
        ValidationHelper.requireNonNegative(calculation.getTotalInterest(), "totalInterest", errors);
        ValidationHelper.requireNonNegative(calculation.getTotalPayment(), "totalPayment", errors);
        return errors;
    }

    public boolean isValid(EmiCalculation calculation) {
        return validate(calculation).isEmpty();
    }
}
