package loanwise.service;

import loanwise.model.LoanApplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Validates LoanApplication facility and collateral input data.
 */
public class LoanApplicationValidationService {
    private static final Set<String> LOAN_TYPES = Set.of("personal", "home", "auto", "education");
    private static final Set<String> COLLATERAL_TYPES = Set.of(
            "none", "financial", "residential", "commercial", "vehicle"
    );

    public List<String> validate(LoanApplication application) {
        List<String> errors = new ArrayList<>();
        if (application == null) {
            errors.add("LoanApplication cannot be null.");
            return errors;
        }
        ValidationHelper.requireInSet(application.getLoanType(), LOAN_TYPES, "loanType", errors);
        ValidationHelper.requirePositive(application.getLoanAmount(), "loanAmount", errors);
        ValidationHelper.requirePositive(application.getTenureYears(), "tenureYears", errors);
        ValidationHelper.requireNonNegative(application.getInterestRate(), "interestRate", errors);
        ValidationHelper.requireInSet(application.getCollateralType(), COLLATERAL_TYPES, "collateralType", errors);
        ValidationHelper.requireNonNegative(application.getCollateralValue(), "collateralValue", errors);
        return errors;
    }

    public boolean isValid(LoanApplication application) {
        return validate(application).isEmpty();
    }
}
