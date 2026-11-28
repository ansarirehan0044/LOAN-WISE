package loanwise.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Shared validation helpers used by LoanWise validation services.
 */
final class ValidationHelper {
    private ValidationHelper() {
    }

    static void requireNonBlank(String value, String fieldName, List<String> errors) {
        if (value == null || value.trim().isEmpty()) {
            errors.add(fieldName + " is required.");
        }
    }

    static void requireInSet(String value, Set<String> allowed, String fieldName, List<String> errors) {
        if (value == null || !allowed.contains(value)) {
            errors.add(fieldName + " must be one of " + allowed + ".");
        }
    }

    static void requirePositive(BigDecimal value, String fieldName, List<String> errors) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            errors.add(fieldName + " must be greater than 0.");
        }
    }

    static void requireNonNegative(BigDecimal value, String fieldName, List<String> errors) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            errors.add(fieldName + " must be 0 or greater.");
        }
    }

    static void requireNonNegativeInt(int value, String fieldName, List<String> errors) {
        if (value < 0) {
            errors.add(fieldName + " must be 0 or greater.");
        }
    }

    static void requireRange(int value, int min, int max, String fieldName, List<String> errors) {
        if (value < min || value > max) {
            errors.add(fieldName + " must be between " + min + " and " + max + ".");
        }
    }
}
