package loanwise.service;

import loanwise.config.DatabaseConnection;
import loanwise.model.LoanApplication;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides JDBC CRUD operations for the `loan_applications` table using PreparedStatement.
 */
public class LoanApplicationService {
    private static final String SELECT_COLUMNS =
            "application_id, applicant_id, loan_type, loan_amount, tenure_years, "
            + "interest_rate, collateral_type, collateral_value, application_date, application_status";

    private static final String INSERT_SQL =
            "INSERT INTO loan_applications (applicant_id, loan_type, loan_amount, tenure_years, "
            + "interest_rate, collateral_type, collateral_value, application_date, application_status) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM loan_applications WHERE application_id = ?";

    private static final String SELECT_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM loan_applications ORDER BY application_id ASC";

    private static final String SELECT_BY_APPLICANT_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM loan_applications WHERE applicant_id = ? "
            + "ORDER BY application_id ASC";

    private static final String UPDATE_SQL =
            "UPDATE loan_applications SET applicant_id = ?, loan_type = ?, loan_amount = ?, "
            + "tenure_years = ?, interest_rate = ?, collateral_type = ?, collateral_value = ?, "
            + "application_date = ?, application_status = ? WHERE application_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM loan_applications WHERE application_id = ?";

    private static final String CHECK_APPLICANT_SQL =
            "SELECT 1 FROM applicants WHERE applicant_id = ?";

    private final LoanApplicationValidationService validationService = new LoanApplicationValidationService();

    /**
     * Inserts a new loan application and populates its generated applicationId.
     *
     * @param application validated loan application entity
     * @return generated application_id
     * @throws SQLException if a database error occurs
     */
    public long addLoanApplication(LoanApplication application) throws SQLException {
        validateOrThrow(application);
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureApplicantExists(conn, application.getApplicantId());
            try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindFields(stmt, application);
                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Inserting loan application failed; no rows affected.");
                }
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        long generatedId = keys.getLong(1);
                        application.setApplicationId(generatedId);
                        return generatedId;
                    }
                    throw new SQLException("Inserting loan application failed; no generated ID returned.");
                }
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("adding loan application", ex);
        }
    }

    /**
     * Retrieves a single loan application by primary key.
     *
     * @param applicationId loan application primary key
     * @return matching LoanApplication, or null if not found
     * @throws SQLException if a database error occurs
     */
    public LoanApplication getLoanApplicationById(long applicationId) throws SQLException {
        if (applicationId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setLong(1, applicationId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("fetching loan application by ID", ex);
        }
    }

    /**
     * Retrieves all loan applications ordered by application_id ascending.
     *
     * @return list of LoanApplication records
     * @throws SQLException if a database error occurs
     */
    public List<LoanApplication> getAllLoanApplications() throws SQLException {
        List<LoanApplication> applications = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                applications.add(mapRow(rs));
            }
            return applications;
        } catch (SQLException ex) {
            throw sanitizeSqlException("listing loan applications", ex);
        }
    }

    /**
     * Retrieves all loan applications belonging to a specific applicant.
     *
     * @param applicantId applicant primary key
     * @return list of LoanApplication records for that applicant
     * @throws SQLException if a database error occurs
     */
    public List<LoanApplication> getLoanApplicationsByApplicantId(long applicantId) throws SQLException {
        List<LoanApplication> applications = new ArrayList<>();
        if (applicantId <= 0) {
            return applications;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_APPLICANT_ID_SQL)) {
            stmt.setLong(1, applicantId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapRow(rs));
                }
            }
            return applications;
        } catch (SQLException ex) {
            throw sanitizeSqlException("fetching loan applications by applicant ID", ex);
        }
    }

    /**
     * Updates an existing loan application matched by applicationId.
     *
     * @param application loan application with valid applicationId and fields
     * @return true if a row was updated
     * @throws SQLException if a database error occurs
     */
    public boolean updateLoanApplication(LoanApplication application) throws SQLException {
        validateOrThrow(application);
        if (application.getApplicationId() <= 0) {
            throw new IllegalArgumentException("applicationId must be greater than 0 for update.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureApplicantExists(conn, application.getApplicantId());
            try (PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
                bindFields(stmt, application);
                stmt.setLong(10, application.getApplicationId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("updating loan application", ex);
        }
    }

    /**
     * Deletes a loan application by primary key.
     *
     * @param applicationId loan application primary key
     * @return true if a row was deleted
     * @throws SQLException if a database error occurs
     */
    public boolean deleteLoanApplication(long applicationId) throws SQLException {
        if (applicationId <= 0) {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            stmt.setLong(1, applicationId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw sanitizeSqlException("deleting loan application", ex);
        }
    }

    private void validateOrThrow(LoanApplication application) {
        List<String> errors = validationService.validate(application);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid loan application data: " + String.join(" ", errors));
        }
        if (application.getApplicantId() <= 0) {
            throw new IllegalArgumentException("applicantId must be greater than 0.");
        }
    }

    private void ensureApplicantExists(Connection conn, long applicantId) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(CHECK_APPLICANT_SQL)) {
            stmt.setLong(1, applicantId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Referenced applicant_id " + applicantId + " does not exist."
                    );
                }
            }
        }
    }

    private void bindFields(PreparedStatement stmt, LoanApplication application) throws SQLException {
        stmt.setLong(1, application.getApplicantId());
        stmt.setString(2, application.getLoanType());
        stmt.setBigDecimal(3, application.getLoanAmount());
        stmt.setBigDecimal(4, application.getTenureYears());
        stmt.setBigDecimal(5, application.getInterestRate());
        stmt.setString(6, application.getCollateralType());

        BigDecimal collateralValue = application.getCollateralValue() != null
                ? application.getCollateralValue()
                : BigDecimal.ZERO;
        stmt.setBigDecimal(7, collateralValue);

        LocalDateTime appDate = application.getApplicationDate() != null
                ? application.getApplicationDate()
                : LocalDateTime.now();
        application.setApplicationDate(appDate);
        stmt.setTimestamp(8, Timestamp.valueOf(appDate));

        String status = application.getApplicationStatus();
        String normalizedStatus = (status == null || status.trim().isEmpty()) ? "SUBMITTED" : status.trim();
        application.setApplicationStatus(normalizedStatus);
        stmt.setString(9, normalizedStatus);
    }

    private LoanApplication mapRow(ResultSet rs) throws SQLException {
        LoanApplication application = new LoanApplication();
        application.setApplicationId(rs.getLong("application_id"));
        application.setApplicantId(rs.getLong("applicant_id"));
        application.setLoanType(rs.getString("loan_type"));
        application.setLoanAmount(rs.getBigDecimal("loan_amount"));
        application.setTenureYears(rs.getBigDecimal("tenure_years"));
        application.setInterestRate(rs.getBigDecimal("interest_rate"));
        application.setCollateralType(rs.getString("collateral_type"));
        application.setCollateralValue(rs.getBigDecimal("collateral_value"));

        Timestamp appTs = rs.getTimestamp("application_date");
        if (appTs != null) {
            application.setApplicationDate(appTs.toLocalDateTime());
        }
        application.setApplicationStatus(rs.getString("application_status"));
        return application;
    }

    private SQLException sanitizeSqlException(String action, SQLException ex) {
        return new SQLException(
                "Database error while " + action + " (SQLState: " + ex.getSQLState()
                        + ", ErrorCode: " + ex.getErrorCode() + ").",
                ex.getSQLState(),
                ex.getErrorCode(),
                ex
        );
    }
}
