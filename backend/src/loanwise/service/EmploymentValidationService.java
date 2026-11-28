package loanwise.service;

import loanwise.model.EmploymentDetails;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Validates EmploymentDetails input fields for an application.
 */
public class EmploymentValidationService {
    private static final Set<String> EMPLOYMENT_TYPES = Set.of("salaried", "self-employed", "unemployed");
    private static final Set<String> EMPLOYER_CATEGORIES = Set.of("govt", "mnc", "sme", "startup");

    public List<String> validate(EmploymentDetails details) {
        List<String> errors = new ArrayList<>();
        if (details == null) {
            errors.add("EmploymentDetails cannot be null.");
            return errors;
        }
        ValidationHelper.requireInSet(details.getEmploymentType(), EMPLOYMENT_TYPES, "employmentType", errors);
        ValidationHelper.requireNonNegative(details.getOtherIncome(), "otherIncome", errors);

        if ("salaried".equals(details.getEmploymentType())) {
            ValidationHelper.requireInSet(details.getEmployerCategory(), EMPLOYER_CATEGORIES, "employerCategory", errors);
            ValidationHelper.requireNonNegative(details.getCurrentJobYears(), "currentJobYears", errors);
            ValidationHelper.requireNonNegative(details.getTotalWorkTenureYears(), "totalWorkTenureYears", errors);
            ValidationHelper.requireNonNegative(details.getMonthlyIncome(), "monthlyIncome", errors);
        } else if ("self-employed".equals(details.getEmploymentType())) {
            ValidationHelper.requireNonNegative(details.getBusinessVintageYears(), "businessVintageYears", errors);
            ValidationHelper.requireNonNegative(details.getAnnualTurnover(), "annualTurnover", errors);
        }
        return errors;
    }

    public boolean isValid(EmploymentDetails details) {
        return validate(details).isEmpty();
    }
}
