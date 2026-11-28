package loanwise.service;

import loanwise.model.FinancialDetails;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Validates FinancialDetails obligations, default history, and co-applicant fields.
 */
public class FinancialValidationService {
    private static final Set<String> DEFAULT_HISTORIES = Set.of("none", "settled", "written_off");

    public List<String> validate(FinancialDetails details) {
        List<String> errors = new ArrayList<>();
        if (details == null) {
            errors.add("FinancialDetails cannot be null.");
            return errors;
        }
        ValidationHelper.requireNonNegative(details.getMonthlyRent(), "monthlyRent", errors);
        ValidationHelper.requireNonNegativeInt(details.getDependents(), "dependents", errors);
        ValidationHelper.requireNonNegative(details.getExistingEmi(), "existingEmi", errors);
        ValidationHelper.requireNonNegative(details.getCreditCardEmi(), "creditCardEmi", errors);
        ValidationHelper.requireNonNegative(details.getOtherFixedObligations(), "otherFixedObligations", errors);
        ValidationHelper.requireNonNegativeInt(details.getActiveLoansCount(), "activeLoansCount", errors);
        ValidationHelper.requireInSet(details.getDefaultHistory(), DEFAULT_HISTORIES, "defaultHistory", errors);

        if (details.isHasCoApplicant()) {
            ValidationHelper.requireNonNegative(
                    details.getCoApplicantMonthlyIncome(), "coApplicantMonthlyIncome", errors
            );
            if (details.getCoApplicantCreditScore() == null) {
                errors.add("coApplicantCreditScore is required when hasCoApplicant is true.");
            } else {
                ValidationHelper.requireRange(
                        details.getCoApplicantCreditScore(), 300, 900, "coApplicantCreditScore", errors
                );
            }
            ValidationHelper.requireInSet(
                    details.getCoApplicantDefaultHistory(), DEFAULT_HISTORIES, "coApplicantDefaultHistory", errors
            );
        } else if (details.getCoApplicantCreditScore() != null) {
            ValidationHelper.requireRange(
                    details.getCoApplicantCreditScore(), 300, 900, "coApplicantCreditScore", errors
            );
        }
        return errors;
    }

    public boolean isValid(FinancialDetails details) {
        return validate(details).isEmpty();
    }
}
