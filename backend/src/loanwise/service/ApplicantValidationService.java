package loanwise.service;

import loanwise.model.Applicant;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Validates Applicant input data before persistence or processing.
 */
public class ApplicantValidationService {
    private static final Set<String> CITY_TIERS = Set.of("metro", "tier2", "tier3");
    private static final Set<String> CUSTOMER_TYPES = Set.of("etb", "ntb");

    public List<String> validate(Applicant applicant) {
        List<String> errors = new ArrayList<>();
        if (applicant == null) {
            errors.add("Applicant cannot be null.");
            return errors;
        }
        ValidationHelper.requireNonBlank(applicant.getName(), "name", errors);
        ValidationHelper.requireRange(applicant.getAge(), 18, 70, "age", errors);
        ValidationHelper.requireInSet(applicant.getCityTier(), CITY_TIERS, "cityTier", errors);
        ValidationHelper.requireInSet(applicant.getCustomerType(), CUSTOMER_TYPES, "customerType", errors);
        ValidationHelper.requireNonNegative(applicant.getEtbVintageYears(), "etbVintageYears", errors);
        return errors;
    }

    public boolean isValid(Applicant applicant) {
        return validate(applicant).isEmpty();
    }
}
