package loanwise.service;

import loanwise.model.Applicant;
import loanwise.model.ApplicationHistory;
import loanwise.model.BureauCashflowDetails;
import loanwise.model.EmiCalculation;
import loanwise.model.EmploymentDetails;
import loanwise.model.FinancialDetails;
import loanwise.model.LoanApplication;
import loanwise.model.UnderwritingResult;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * End-to-end JDBC integration and validation test across all 8 LoanWise services.
 * Creates isolated temporary records in FK order and deletes them in reverse FK order.
 */
public class BackendEndToEndTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        ApplicantService applicantService = new ApplicantService();
        LoanApplicationService loanAppService = new LoanApplicationService();
        EmploymentService employmentService = new EmploymentService();
        FinancialService financialService = new FinancialService();
        BureauCashflowService bureauService = new BureauCashflowService();
        UnderwritingService underwritingService = new UnderwritingService();
        EmiCalculationService emiService = new EmiCalculationService();
        ApplicationHistoryService historyService = new ApplicationHistoryService();

        long applicantId = 0L;
        long applicationId = 0L;
        long employmentId = 0L;
        long financialId = 0L;
        long bureauId = 0L;
        long resultId = 0L;
        long calculationId = 0L;
        long historyId1 = 0L;
        long historyId2 = 0L;

        try {
            // ================================================================
            // 1. ApplicantService
            // ================================================================
            Applicant applicant = new Applicant(
                    0L, "E2E Temp Applicant", 32, "Mumbai", "metro",
                    "etb", new BigDecimal("4.50"), "[\"salary\",\"savings\"]"
            );
            applicantId = applicantService.addApplicant(applicant);
            check("Applicant CREATE (generated ID > 0)", applicantId > 0 && applicant.getApplicantId() == applicantId);

            Applicant fetchedApplicant = applicantService.getApplicantById(applicantId);
            check("Applicant READ BY ID", fetchedApplicant != null
                    && "E2E Temp Applicant".equals(fetchedApplicant.getName())
                    && fetchedApplicant.getEtbProducts() != null
                    && fetchedApplicant.getEtbProducts().contains("salary")
                    && fetchedApplicant.getCreatedAt() != null);

            final long fAppId = applicantId;
            check("Applicant READ ALL", applicantService.getAllApplicants().stream()
                    .anyMatch(a -> a.getApplicantId() == fAppId));

            fetchedApplicant.setName("E2E Updated Applicant");
            fetchedApplicant.setCity("Pune");
            fetchedApplicant.setEtbProducts(null); // Verify SQL NULL on JSON column
            check("Applicant UPDATE (with NULL JSON)", applicantService.updateApplicant(fetchedApplicant));

            Applicant updatedApplicant = applicantService.getApplicantById(applicantId);
            check("Applicant UPDATE persisted & NULL JSON verified", updatedApplicant != null
                    && "E2E Updated Applicant".equals(updatedApplicant.getName())
                    && "Pune".equals(updatedApplicant.getCity())
                    && updatedApplicant.getEtbProducts() == null);

            // Applicant validation tests
            expectThrows("Applicant NULL rejected", IllegalArgumentException.class,
                    () -> applicantService.addApplicant(null));
            expectThrows("Applicant blank name rejected", IllegalArgumentException.class,
                    () -> applicantService.addApplicant(new Applicant(0L, " ", 30, "Pune", "tier2", "ntb", BigDecimal.ZERO, null)));
            expectThrows("Applicant invalid age (16) rejected", IllegalArgumentException.class,
                    () -> applicantService.addApplicant(new Applicant(0L, "Young", 16, "Pune", "tier2", "ntb", BigDecimal.ZERO, null)));
            expectThrows("Applicant invalid cityTier rejected", IllegalArgumentException.class,
                    () -> applicantService.addApplicant(new Applicant(0L, "Valid", 25, "Pune", "tier9", "ntb", BigDecimal.ZERO, null)));
            check("Applicant non-positive ID read returns null", applicantService.getApplicantById(0) == null);
            check("Applicant non-positive ID delete returns false", !applicantService.deleteApplicant(-1));

            // ================================================================
            // 2. LoanApplicationService
            // ================================================================
            LoanApplication app = new LoanApplication(
                    0L, applicantId, "home", new BigDecimal("3500000.00"),
                    new BigDecimal("15.00"), new BigDecimal("8.75"),
                    "residential", new BigDecimal("5000000.00"),
                    LocalDateTime.now(), "SUBMITTED"
            );
            applicationId = loanAppService.addLoanApplication(app);
            check("LoanApplication CREATE (generated ID > 0)", applicationId > 0 && app.getApplicationId() == applicationId);

            LoanApplication fetchedApp = loanAppService.getLoanApplicationById(applicationId);
            check("LoanApplication READ BY ID", fetchedApp != null
                    && fetchedApp.getApplicantId() == applicantId
                    && "home".equals(fetchedApp.getLoanType())
                    && fetchedApp.getLoanAmount().compareTo(new BigDecimal("3500000.00")) == 0);

            final long fLoanAppId = applicationId;
            check("LoanApplication READ BY APPLICANT ID", loanAppService.getLoanApplicationsByApplicantId(applicantId).stream()
                    .anyMatch(a -> a.getApplicationId() == fLoanAppId));
            check("LoanApplication READ ALL", loanAppService.getAllLoanApplications().stream()
                    .anyMatch(a -> a.getApplicationId() == fLoanAppId));

            fetchedApp.setLoanAmount(new BigDecimal("3200000.00"));
            fetchedApp.setApplicationStatus("UNDER_REVIEW");
            check("LoanApplication UPDATE", loanAppService.updateLoanApplication(fetchedApp));
            LoanApplication updatedApp = loanAppService.getLoanApplicationById(applicationId);
            check("LoanApplication UPDATE persisted", updatedApp != null
                    && updatedApp.getLoanAmount().compareTo(new BigDecimal("3200000.00")) == 0
                    && "UNDER_REVIEW".equals(updatedApp.getApplicationStatus()));

            // LoanApplication validation & FK tests
            expectThrows("LoanApplication NULL rejected", IllegalArgumentException.class,
                    () -> loanAppService.addLoanApplication(null));
            expectThrows("LoanApplication zero loanAmount rejected", IllegalArgumentException.class,
                    () -> loanAppService.addLoanApplication(new LoanApplication(0L, fAppId, "personal", BigDecimal.ZERO, new BigDecimal("2"), new BigDecimal("12"), "none", BigDecimal.ZERO, null, "SUBMITTED")));
            expectThrows("LoanApplication nonexistent applicantId FK rejected", IllegalArgumentException.class,
                    () -> loanAppService.addLoanApplication(new LoanApplication(0L, 999999999L, "personal", new BigDecimal("100000"), new BigDecimal("2"), new BigDecimal("12"), "none", BigDecimal.ZERO, null, "SUBMITTED")));
            check("LoanApplication non-positive ID returns null", loanAppService.getLoanApplicationById(0) == null);

            // ================================================================
            // 3. EmploymentService
            // ================================================================
            EmploymentDetails emp = new EmploymentDetails(
                    0L, applicationId, "salaried", "mnc",
                    new BigDecimal("3.50"), new BigDecimal("8.00"),
                    new BigDecimal("110000.00"), new BigDecimal("5000.00"),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO
            );
            employmentId = employmentService.addEmploymentDetails(emp);
            check("Employment CREATE (generated ID > 0)", employmentId > 0 && emp.getEmploymentId() == employmentId);

            EmploymentDetails fetchedEmp = employmentService.getEmploymentDetailsById(employmentId);
            check("Employment READ BY ID", fetchedEmp != null
                    && "salaried".equals(fetchedEmp.getEmploymentType())
                    && "mnc".equals(fetchedEmp.getEmployerCategory()));

            EmploymentDetails empByApp = employmentService.getEmploymentDetailsByApplicationId(applicationId);
            check("Employment READ BY APPLICATION ID", empByApp != null && empByApp.getEmploymentId() == employmentId);

            final long fEmpId = employmentId;
            check("Employment READ ALL", employmentService.getAllEmploymentDetails().stream()
                    .anyMatch(e -> e.getEmploymentId() == fEmpId));

            fetchedEmp.setEmploymentType("self-employed");
            fetchedEmp.setEmployerCategory(null); // Verify SQL NULL on nullable employer_category
            fetchedEmp.setBusinessVintageYears(new BigDecimal("5.00"));
            fetchedEmp.setAnnualTurnover(new BigDecimal("12000000.00"));
            fetchedEmp.setNetProfitMargin(new BigDecimal("12.50"));
            fetchedEmp.setItrGrowthYoy(new BigDecimal("-4.20"));
            check("Employment UPDATE (with NULL employer_category)", employmentService.updateEmploymentDetails(fetchedEmp));
            EmploymentDetails updatedEmp = employmentService.getEmploymentDetailsById(employmentId);
            check("Employment UPDATE persisted & NULL employer_category verified", updatedEmp != null
                    && "self-employed".equals(updatedEmp.getEmploymentType())
                    && updatedEmp.getEmployerCategory() == null
                    && updatedEmp.getItrGrowthYoy().compareTo(new BigDecimal("-4.20")) == 0);

            // Employment validation, UNIQUE, & FK tests
            expectThrows("Employment NULL rejected", IllegalArgumentException.class,
                    () -> employmentService.addEmploymentDetails(null));
            expectThrows("Employment duplicate application_id UNIQUE rejected", IllegalArgumentException.class,
                    () -> employmentService.addEmploymentDetails(new EmploymentDetails(0L, fLoanAppId, "salaried", "govt", BigDecimal.ONE, BigDecimal.ONE, new BigDecimal("50000"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)));
            expectThrows("Employment nonexistent applicationId FK rejected", IllegalArgumentException.class,
                    () -> employmentService.addEmploymentDetails(new EmploymentDetails(0L, 999999999L, "salaried", "govt", BigDecimal.ONE, BigDecimal.ONE, new BigDecimal("50000"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)));
            expectThrows("Employment invalid employmentType rejected", IllegalArgumentException.class,
                    () -> employmentService.addEmploymentDetails(new EmploymentDetails(0L, fLoanAppId, "contractor", "govt", BigDecimal.ONE, BigDecimal.ONE, new BigDecimal("50000"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)));

            // ================================================================
            // 4. FinancialService
            // ================================================================
            FinancialDetails fin = new FinancialDetails(
                    0L, applicationId, new BigDecimal("20000.00"), 2,
                    new BigDecimal("15000.00"), new BigDecimal("2500.00"),
                    new BigDecimal("4000.00"), 1, "none",
                    true, new BigDecimal("55000.00"), 745, "none"
            );
            financialId = financialService.addFinancialDetails(fin);
            check("Financial CREATE (generated ID > 0)", financialId > 0 && fin.getFinancialId() == financialId);

            FinancialDetails fetchedFin = financialService.getFinancialDetailsById(financialId);
            check("Financial READ BY ID", fetchedFin != null
                    && fetchedFin.isHasCoApplicant()
                    && Integer.valueOf(745).equals(fetchedFin.getCoApplicantCreditScore()));

            FinancialDetails finByApp = financialService.getFinancialDetailsByApplicationId(applicationId);
            check("Financial READ BY APPLICATION ID", finByApp != null && finByApp.getFinancialId() == financialId);

            final long fFinId = financialId;
            check("Financial READ ALL", financialService.getAllFinancialDetails().stream()
                    .anyMatch(f -> f.getFinancialId() == fFinId));

            fetchedFin.setHasCoApplicant(false);
            fetchedFin.setCoApplicantCreditScore(null); // Verify SQL NULL on co_applicant_credit_score
            fetchedFin.setMonthlyRent(new BigDecimal("18000.00"));
            check("Financial UPDATE (with NULL co_applicant_credit_score)", financialService.updateFinancialDetails(fetchedFin));
            FinancialDetails updatedFin = financialService.getFinancialDetailsById(financialId);
            check("Financial UPDATE persisted & NULL co_applicant_credit_score verified", updatedFin != null
                    && !updatedFin.isHasCoApplicant()
                    && updatedFin.getCoApplicantCreditScore() == null
                    && updatedFin.getMonthlyRent().compareTo(new BigDecimal("18000.00")) == 0);

            // Financial validation, UNIQUE, & FK tests
            expectThrows("Financial NULL rejected", IllegalArgumentException.class,
                    () -> financialService.addFinancialDetails(null));
            expectThrows("Financial duplicate application_id UNIQUE rejected", IllegalArgumentException.class,
                    () -> financialService.addFinancialDetails(new FinancialDetails(0L, fLoanAppId, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, "none", false, BigDecimal.ZERO, null, "none")));
            expectThrows("Financial invalid coApplicantCreditScore (250) rejected", IllegalArgumentException.class,
                    () -> financialService.addFinancialDetails(new FinancialDetails(0L, fLoanAppId, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, "none", true, BigDecimal.ZERO, 250, "none")));
            expectThrows("Financial nonexistent applicationId FK rejected", IllegalArgumentException.class,
                    () -> financialService.addFinancialDetails(new FinancialDetails(0L, 999999999L, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, "none", false, BigDecimal.ZERO, null, "none")));

            // ================================================================
            // 5. BureauCashflowService
            // ================================================================
            BureauCashflowDetails bureau = new BureauCashflowDetails(
                    0L, applicationId, 760, 1, 0, 0,
                    new BigDecimal("300000.00"), new BigDecimal("45000.00"),
                    new BigDecimal("95000.00"), 0,
                    new BigDecimal("250000.00"), new BigDecimal("150000.00"), new BigDecimal("200000.00")
            );
            bureauId = bureauService.addBureauCashflowDetails(bureau);
            check("BureauCashflow CREATE (generated ID > 0)", bureauId > 0 && bureau.getBureauId() == bureauId);

            BureauCashflowDetails fetchedBureau = bureauService.getBureauCashflowById(bureauId);
            check("BureauCashflow READ BY ID", fetchedBureau != null && fetchedBureau.getCreditScore() == 760);

            BureauCashflowDetails bureauByApp = bureauService.getBureauCashflowByApplicationId(applicationId);
            check("BureauCashflow READ BY APPLICATION ID", bureauByApp != null && bureauByApp.getBureauId() == bureauId);

            final long fBureauId = bureauId;
            check("BureauCashflow READ ALL", bureauService.getAllBureauCashflowDetails().stream()
                    .anyMatch(b -> b.getBureauId() == fBureauId));

            fetchedBureau.setCreditScore(775);
            fetchedBureau.setCreditCardOutstanding(new BigDecimal("25000.00"));
            check("BureauCashflow UPDATE", bureauService.updateBureauCashflowDetails(fetchedBureau));
            BureauCashflowDetails updatedBureau = bureauService.getBureauCashflowById(bureauId);
            check("BureauCashflow UPDATE persisted", updatedBureau != null
                    && updatedBureau.getCreditScore() == 775
                    && updatedBureau.getCreditCardOutstanding().compareTo(new BigDecimal("25000.00")) == 0);

            // Bureau validation & FK tests
            expectThrows("BureauCashflow NULL rejected", IllegalArgumentException.class,
                    () -> bureauService.addBureauCashflowDetails(null));
            expectThrows("BureauCashflow invalid creditScore (200) rejected", IllegalArgumentException.class,
                    () -> bureauService.addBureauCashflowDetails(new BureauCashflowDetails(0L, fLoanAppId, 200, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)));
            expectThrows("BureauCashflow nonexistent applicationId FK rejected", IllegalArgumentException.class,
                    () -> bureauService.addBureauCashflowDetails(new BureauCashflowDetails(0L, 999999999L, 700, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)));

            // ================================================================
            // 6. UnderwritingService
            // ================================================================
            UnderwritingResult uw = new UnderwritingResult(
                    0L, applicationId, "v3", 82, "Excellent",
                    "Strong chance of approval at competitive pricing.",
                    "none",
                    "{\"foir\":0.38,\"lacr\":0.19}",
                    "[{\"key\":\"credit\",\"value\":85}]",
                    "[]",
                    "[]",
                    "[\"ETB relationship verified\"]",
                    LocalDateTime.now()
            );
            resultId = underwritingService.saveUnderwritingResult(uw);
            check("Underwriting CREATE (generated ID > 0)", resultId > 0 && uw.getResultId() == resultId);

            UnderwritingResult fetchedUw = underwritingService.getUnderwritingResultById(resultId);
            check("Underwriting READ BY ID & JSON verified", fetchedUw != null
                    && fetchedUw.getScore() == 82
                    && "Excellent".equals(fetchedUw.getCategory())
                    && fetchedUw.getMetricsJson().contains("0.38"));

            UnderwritingResult uwByApp = underwritingService.getUnderwritingResultByApplicationId(applicationId);
            check("Underwriting READ BY APPLICATION ID", uwByApp != null && uwByApp.getResultId() == resultId);

            final long fResultId = resultId;
            check("Underwriting READ ALL", underwritingService.getAllUnderwritingResults().stream()
                    .anyMatch(r -> r.getResultId() == fResultId));

            fetchedUw.setScore(74);
            fetchedUw.setCategory("Good");
            fetchedUw.setCoApplicantStatus("blended");
            check("Underwriting UPDATE", underwritingService.updateUnderwritingResult(fetchedUw));
            UnderwritingResult updatedUw = underwritingService.getUnderwritingResultById(resultId);
            check("Underwriting UPDATE persisted", updatedUw != null
                    && updatedUw.getScore() == 74
                    && "Good".equals(updatedUw.getCategory())
                    && "blended".equals(updatedUw.getCoApplicantStatus()));

            // Underwriting validation, JSON, & FK tests
            expectThrows("Underwriting NULL rejected", IllegalArgumentException.class,
                    () -> underwritingService.saveUnderwritingResult(null));
            expectThrows("Underwriting invalid score (105) rejected", IllegalArgumentException.class,
                    () -> underwritingService.saveUnderwritingResult(new UnderwritingResult(0L, fLoanAppId, "v3", 105, "Excellent", "ok", "none", "{}", "[]", "[]", "[]", "[]", LocalDateTime.now())));
            expectThrows("Underwriting invalid JSON rejected by MySQL", SQLException.class,
                    () -> underwritingService.saveUnderwritingResult(new UnderwritingResult(0L, fLoanAppId, "v3", 70, "Good", "ok", "none", "not-json", "[]", "[]", "[]", "[]", LocalDateTime.now())));
            expectThrows("Underwriting nonexistent applicationId FK rejected", IllegalArgumentException.class,
                    () -> underwritingService.saveUnderwritingResult(new UnderwritingResult(0L, 999999999L, "v3", 70, "Good", "ok", "none", "{}", "[]", "[]", "[]", "[]", LocalDateTime.now())));

            // ================================================================
            // 7. EmiCalculationService
            // ================================================================
            EmiCalculation emi = new EmiCalculation(
                    0L, applicationId,
                    new BigDecimal("3200000.00"), new BigDecimal("8.75"), new BigDecimal("15.00"),
                    new BigDecimal("31982.00"), new BigDecimal("2556760.00"), new BigDecimal("5756760.00"),
                    LocalDateTime.now()
            );
            calculationId = emiService.saveEmiCalculation(emi);
            check("EmiCalculation CREATE (generated ID > 0)", calculationId > 0 && emi.getCalculationId() == calculationId);

            EmiCalculation fetchedEmi = emiService.getEmiCalculationById(calculationId);
            check("EmiCalculation READ BY ID", fetchedEmi != null
                    && fetchedEmi.getEmi().compareTo(new BigDecimal("31982.00")) == 0);

            EmiCalculation emiByApp = emiService.getEmiCalculationByApplicationId(applicationId);
            check("EmiCalculation READ BY APPLICATION ID", emiByApp != null && emiByApp.getCalculationId() == calculationId);

            final long fCalcId = calculationId;
            check("EmiCalculation READ ALL", emiService.getAllEmiCalculations().stream()
                    .anyMatch(c -> c.getCalculationId() == fCalcId));

            fetchedEmi.setEmi(new BigDecimal("31500.00"));
            fetchedEmi.setTotalInterest(new BigDecimal("2470000.00"));
            fetchedEmi.setTotalPayment(new BigDecimal("5670000.00"));
            check("EmiCalculation UPDATE", emiService.updateEmiCalculation(fetchedEmi));
            EmiCalculation updatedEmi = emiService.getEmiCalculationById(calculationId);
            check("EmiCalculation UPDATE persisted", updatedEmi != null
                    && updatedEmi.getEmi().compareTo(new BigDecimal("31500.00")) == 0);

            // EmiCalculation validation & FK tests
            expectThrows("EmiCalculation NULL rejected", IllegalArgumentException.class,
                    () -> emiService.saveEmiCalculation(null));
            expectThrows("EmiCalculation negative EMI rejected", IllegalArgumentException.class,
                    () -> emiService.saveEmiCalculation(new EmiCalculation(0L, fLoanAppId, new BigDecimal("100000"), new BigDecimal("10"), new BigDecimal("2"), new BigDecimal("-1"), BigDecimal.ZERO, BigDecimal.ZERO, LocalDateTime.now())));
            expectThrows("EmiCalculation nonexistent applicationId FK rejected", IllegalArgumentException.class,
                    () -> emiService.saveEmiCalculation(new EmiCalculation(0L, 999999999L, new BigDecimal("100000"), new BigDecimal("10"), new BigDecimal("2"), new BigDecimal("4614"), new BigDecimal("10748"), new BigDecimal("110748"), LocalDateTime.now())));

            // ================================================================
            // 8. ApplicationHistoryService (Append-Only)
            // ================================================================
            ApplicationHistory h1 = new ApplicationHistory(
                    0L, applicationId, "E2E test application submitted", null, "SUBMITTED", LocalDateTime.now()
            );
            historyId1 = historyService.addApplicationHistory(h1);
            check("ApplicationHistory CREATE #1 (with NULL previousStatus)", historyId1 > 0 && h1.getHistoryId() == historyId1);

            ApplicationHistory h2 = new ApplicationHistory(
                    0L, applicationId, "E2E test application scored", "SUBMITTED", "UNDER_REVIEW", LocalDateTime.now().plusSeconds(1)
            );
            historyId2 = historyService.addApplicationHistory(h2);
            check("ApplicationHistory CREATE #2", historyId2 > 0 && h2.getHistoryId() == historyId2);

            ApplicationHistory fetchedH1 = historyService.getApplicationHistoryById(historyId1);
            check("ApplicationHistory READ BY ID & NULL previousStatus verified", fetchedH1 != null
                    && fetchedH1.getPreviousStatus() == null
                    && "SUBMITTED".equals(fetchedH1.getNewStatus()));

            List<ApplicationHistory> appHistory = historyService.getHistoryByApplicationId(applicationId);
            final long fH1 = historyId1;
            final long fH2 = historyId2;
            check("ApplicationHistory READ BY APPLICATION ID (both entries)", appHistory.size() >= 2
                    && appHistory.stream().anyMatch(h -> h.getHistoryId() == fH1)
                    && appHistory.stream().anyMatch(h -> h.getHistoryId() == fH2));

            check("ApplicationHistory READ ALL", historyService.getAllApplicationHistory().stream()
                    .anyMatch(h -> h.getHistoryId() == fH1));

            // ApplicationHistory validation & FK tests
            expectThrows("ApplicationHistory NULL rejected", IllegalArgumentException.class,
                    () -> historyService.addApplicationHistory(null));
            expectThrows("ApplicationHistory blank newStatus rejected", IllegalArgumentException.class,
                    () -> historyService.addApplicationHistory(new ApplicationHistory(0L, fLoanAppId, "Test", null, " ", LocalDateTime.now())));
            expectThrows("ApplicationHistory nonexistent applicationId FK rejected", IllegalArgumentException.class,
                    () -> historyService.addApplicationHistory(new ApplicationHistory(0L, 999999999L, "Test", null, "SUBMITTED", LocalDateTime.now())));

            // ================================================================
            // 9. Explicit DELETE tests in reverse FK order
            // ================================================================
            check("EmiCalculation DELETE", emiService.deleteEmiCalculation(calculationId));
            check("EmiCalculation removed", emiService.getEmiCalculationById(calculationId) == null);
            calculationId = 0L;

            check("Underwriting DELETE", underwritingService.deleteUnderwritingResult(resultId));
            check("Underwriting removed", underwritingService.getUnderwritingResultById(resultId) == null);
            resultId = 0L;

            check("BureauCashflow DELETE", bureauService.deleteBureauCashflowDetails(bureauId));
            check("BureauCashflow removed", bureauService.getBureauCashflowById(bureauId) == null);
            bureauId = 0L;

            check("Financial DELETE", financialService.deleteFinancialDetails(financialId));
            check("Financial removed", financialService.getFinancialDetailsById(financialId) == null);
            financialId = 0L;

            check("Employment DELETE", employmentService.deleteEmploymentDetails(employmentId));
            check("Employment removed", employmentService.getEmploymentDetailsById(employmentId) == null);
            employmentId = 0L;

            check("LoanApplication DELETE (cascades temp history)", loanAppService.deleteLoanApplication(applicationId));
            check("LoanApplication removed", loanAppService.getLoanApplicationById(applicationId) == null);
            check("Temp ApplicationHistory #1 cascaded on application delete", historyService.getApplicationHistoryById(historyId1) == null);
            check("Temp ApplicationHistory #2 cascaded on application delete", historyService.getApplicationHistoryById(historyId2) == null);
            applicationId = 0L;
            historyId1 = 0L;
            historyId2 = 0L;

            check("Applicant DELETE", applicantService.deleteApplicant(applicantId));
            check("Applicant removed", applicantService.getApplicantById(applicantId) == null);
            applicantId = 0L;
        } catch (Exception ex) {
            failed++;
            System.err.println("[FAIL] Unexpected exception: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
        } finally {
            // Guaranteed reverse-FK cleanup of any leftover temporary test records
            safeDelete("EmiCalculation", calculationId, emiService::deleteEmiCalculation);
            safeDelete("UnderwritingResult", resultId, underwritingService::deleteUnderwritingResult);
            safeDelete("BureauCashflow", bureauId, bureauService::deleteBureauCashflowDetails);
            safeDelete("FinancialDetails", financialId, financialService::deleteFinancialDetails);
            safeDelete("EmploymentDetails", employmentId, employmentService::deleteEmploymentDetails);
            safeDelete("LoanApplication", applicationId, loanAppService::deleteLoanApplication);
            safeDelete("Applicant", applicantId, applicantService::deleteApplicant);
        }

        System.out.println("========================================");
        System.out.println("E2E Summary: PASSED=" + passed + ", FAILED=" + failed);
        System.out.println("========================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }

    @FunctionalInterface
    private interface DeleteById {
        boolean delete(long id) throws SQLException;
    }

    private static void expectThrows(String name, Class<? extends Throwable> expected, ThrowingAction action) {
        try {
            action.run();
            failed++;
            System.err.println("[FAIL] " + name + " (expected " + expected.getSimpleName() + " but succeeded)");
        } catch (Throwable t) {
            if (expected.isInstance(t)) {
                passed++;
                System.out.println("[PASS] " + name + " (" + t.getClass().getSimpleName() + ")");
            } else {
                failed++;
                System.err.println("[FAIL] " + name + " (expected " + expected.getSimpleName()
                        + " but got " + t.getClass().getSimpleName() + ": " + t.getMessage() + ")");
            }
        }
    }

    private static void safeDelete(String label, long id, DeleteById deleter) {
        if (id > 0) {
            try {
                boolean removed = deleter.delete(id);
                System.out.println("[CLEANUP] " + label + " id=" + id + " deleted=" + removed);
            } catch (SQLException ex) {
                System.err.println("[CLEANUP ERROR] " + label + " id=" + id
                        + " SQLState=" + ex.getSQLState());
            }
        }
    }
}
