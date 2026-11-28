package loanwise;

import loanwise.model.Applicant;
import loanwise.model.ApplicationHistory;
import loanwise.model.BureauCashflowDetails;
import loanwise.model.EmiCalculation;
import loanwise.model.EmploymentDetails;
import loanwise.model.FinancialDetails;
import loanwise.model.LoanApplication;
import loanwise.model.UnderwritingResult;
import loanwise.service.ApplicantValidationService;
import loanwise.service.BureauCashflowValidationService;
import loanwise.service.EmiCalculationValidationService;
import loanwise.service.EmploymentValidationService;
import loanwise.service.FinancialValidationService;
import loanwise.service.LoanApplicationValidationService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Demonstrates instantiation and validation of LoanWise Core Java models.
 */
public class Main {
    public static void main(String[] args) {
        Applicant applicant = new Applicant(
                1L, "Ananya Mehta", 34, "Mumbai", "metro",
                "etb", new BigDecimal("3.00"), "[\"salary\",\"savings\",\"fd\"]"
        );

        LoanApplication application = new LoanApplication(
                1L, applicant.getApplicantId(), "personal",
                new BigDecimal("700000.00"), new BigDecimal("4.00"), new BigDecimal("13.00"),
                "none", BigDecimal.ZERO, LocalDateTime.now(), "SUBMITTED"
        );

        EmploymentDetails employment = new EmploymentDetails(
                1L, application.getApplicationId(), "salaried", "mnc",
                new BigDecimal("3.00"), new BigDecimal("8.00"),
                new BigDecimal("95000.00"), new BigDecimal("5000.00"),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO
        );

        FinancialDetails financial = new FinancialDetails(
                1L, application.getApplicationId(),
                new BigDecimal("18000.00"), 1,
                new BigDecimal("12000.00"), new BigDecimal("2000.00"),
                new BigDecimal("3000.00"), 1, "none",
                false, BigDecimal.ZERO, 700, "none"
        );

        BureauCashflowDetails bureau = new BureauCashflowDetails(
                1L, application.getApplicationId(), 712, 2, 0, 0,
                new BigDecimal("180000.00"), new BigDecimal("54000.00"),
                new BigDecimal("48000.00"), 0,
                new BigDecimal("120000.00"), new BigDecimal("90000.00"), new BigDecimal("80000.00")
        );

        EmiCalculation emiCalculation = new EmiCalculation(
                1L, application.getApplicationId(),
                new BigDecimal("700000.00"), new BigDecimal("13.00"), new BigDecimal("4.00"),
                new BigDecimal("18779.00"), new BigDecimal("201392.00"), new BigDecimal("901392.00"),
                LocalDateTime.now()
        );

        UnderwritingResult result = new UnderwritingResult(
                1L, application.getApplicationId(), "v3", 76, "Good",
                "Approval is likely. A few factor lifts would move this into the top pricing band.",
                "none", "{}", "[]", "[]", "[]", "[]", LocalDateTime.now()
        );

        ApplicationHistory history = new ApplicationHistory(
                1L, application.getApplicationId(),
                "Application created in foundation test", null, "SUBMITTED",
                LocalDateTime.now()
        );

        boolean allValid =
                new ApplicantValidationService().isValid(applicant)
                && new LoanApplicationValidationService().isValid(application)
                && new EmploymentValidationService().isValid(employment)
                && new FinancialValidationService().isValid(financial)
                && new BureauCashflowValidationService().isValid(bureau)
                && new EmiCalculationValidationService().isValid(emiCalculation);

        System.out.println("LoanWise Foundation Check");
        System.out.println(applicant);
        System.out.println(application);
        System.out.println(employment);
        System.out.println(financial);
        System.out.println(bureau);
        System.out.println(emiCalculation);
        System.out.println(result);
        System.out.println(history);
        System.out.println("All validations passed: " + allValid);
    }
}
