package loanwise.service;

import loanwise.model.Applicant;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Integration test for ApplicantService CRUD operations against local MySQL.
 * Creates and cleans up only its own temporary test applicant record.
 */
public class ApplicantServiceTest {
    public static void main(String[] args) {
        ApplicantService service = new ApplicantService();
        long tempApplicantId = 0L;
        boolean deletedInTest = false;
        boolean allPassed = true;

        try {
            // 1. INSERT
            Applicant temp = new Applicant(
                    0L,
                    "LoanWise Test Applicant",
                    30,
                    "Pune",
                    "tier2",
                    "etb",
                    new BigDecimal("2.50"),
                    "[\"savings\",\"fd\"]"
            );
            tempApplicantId = service.addApplicant(temp);
            boolean insertOk = tempApplicantId > 0 && temp.getApplicantId() == tempApplicantId;
            System.out.println("[1. INSERT] " + (insertOk ? "PASS" : "FAIL")
                    + " | Generated applicant_id=" + tempApplicantId);
            if (!insertOk) {
                throw new IllegalStateException("INSERT failed to return valid generated ID.");
            }

            // 2. SELECT BY ID
            Applicant fetched = service.getApplicantById(tempApplicantId);
            boolean selectByIdOk = fetched != null
                    && "LoanWise Test Applicant".equals(fetched.getName())
                    && "Pune".equals(fetched.getCity())
                    && fetched.getAge() == 30
                    && "tier2".equals(fetched.getCityTier())
                    && "etb".equals(fetched.getCustomerType());
            System.out.println("[2. SELECT BY ID] " + (selectByIdOk ? "PASS" : "FAIL")
                    + " | Fetched=" + fetched);
            if (!selectByIdOk) {
                allPassed = false;
            }

            // 3. SELECT ALL
            List<Applicant> allApplicants = service.getAllApplicants();
            final long targetId = tempApplicantId;
            boolean selectAllOk = allApplicants.stream()
                    .anyMatch(a -> a.getApplicantId() == targetId);
            System.out.println("[3. SELECT ALL] " + (selectAllOk ? "PASS" : "FAIL")
                    + " | Total rows=" + allApplicants.size()
                    + ", contains temp ID=" + selectAllOk);
            if (!selectAllOk) {
                allPassed = false;
            }

            // 4. UPDATE
            Applicant toUpdate = fetched != null ? fetched : temp;
            toUpdate.setName("LoanWise Updated Applicant");
            toUpdate.setCity("Bengaluru");
            boolean updatedFlag = service.updateApplicant(toUpdate);
            Applicant afterUpdate = service.getApplicantById(tempApplicantId);
            boolean updateOk = updatedFlag
                    && afterUpdate != null
                    && "LoanWise Updated Applicant".equals(afterUpdate.getName())
                    && "Bengaluru".equals(afterUpdate.getCity());
            System.out.println("[4. UPDATE] " + (updateOk ? "PASS" : "FAIL")
                    + " | Updated row=" + afterUpdate);
            if (!updateOk) {
                allPassed = false;
            }

            // 5. DELETE
            boolean deleteFlag = service.deleteApplicant(tempApplicantId);
            deletedInTest = deleteFlag;
            System.out.println("[5. DELETE] " + (deleteFlag ? "PASS" : "FAIL")
                    + " | Deleted temporary applicant_id=" + tempApplicantId);
            if (!deleteFlag) {
                allPassed = false;
            }

            // 6. FINAL VERIFICATION AFTER DELETE
            Applicant afterDelete = service.getApplicantById(tempApplicantId);
            boolean verifyGoneOk = (afterDelete == null);
            System.out.println("[6. VERIFY DELETED] " + (verifyGoneOk ? "PASS" : "FAIL")
                    + " | getApplicantById(" + tempApplicantId + ")=" + afterDelete);
            if (!verifyGoneOk) {
                allPassed = false;
            }
        } catch (SQLException ex) {
            allPassed = false;
            System.err.println("SQL Error during ApplicantServiceTest: " + ex.getMessage()
                    + " (SQLState=" + ex.getSQLState() + ", ErrorCode=" + ex.getErrorCode() + ")");
        } catch (RuntimeException ex) {
            allPassed = false;
            System.err.println("Error during ApplicantServiceTest: " + ex.getMessage());
        } finally {
            if (tempApplicantId > 0 && !deletedInTest) {
                try {
                    boolean cleaned = service.deleteApplicant(tempApplicantId);
                    System.out.println("[CLEANUP] Deleted temporary applicant_id="
                            + tempApplicantId + " -> " + cleaned);
                } catch (SQLException ex) {
                    System.err.println("[CLEANUP FAILED] Could not delete temporary applicant_id="
                            + tempApplicantId + " (SQLState=" + ex.getSQLState() + ")");
                }
            }
        }

        if (!allPassed) {
            System.exit(1);
        }
    }
}
