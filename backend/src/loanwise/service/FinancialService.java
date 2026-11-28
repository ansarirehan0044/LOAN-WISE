package loanwise.service;

import loanwise.config.DatabaseConnection;
import loanwise.model.FinancialDetails;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides JDBC CRUD operations for the `financial_details` table using PreparedStatement.
 */
public class FinancialService {
    private static final String SELECT_COLUMNS =
            "financial_id, application_id, monthly_rent, dependents, existing_emi, "
            + "credit_card_emi, other_fixed_obligations, active_loans_count, default_history, "
            + "has_co_applicant, co_applicant_monthly_income, co_applicant_credit_score, "
            + "co_applicant_default_history, created_at, updated_at";

    private static final String INSERT_SQL =
            "INSERT INTO financial_details (application_id, monthly_rent, dependents, existing_emi, "
            + "credit_card_emi, other_fixed_obligations, active_loans_count, default_history, "
            + "has_co_applicant, co_applicant_monthly_income, co_applicant_credit_score, "
            + "co_applicant_default_history) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM financial_details WHERE financial_id = ?";

    private static final String SELECT_BY_APPLICATION_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM financial_details WHERE application_id = ?";

    private static final String SELECT_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM financial_details ORDER BY financial_id ASC";

    private static final String UPDATE_SQL =
            "UPDATE financial_details SET application_id = ?, monthly_rent = ?, dependents = ?, "
            + "existing_emi = ?, credit_card_emi = ?, other_fixed_obligations = ?, "
            + "active_loans_count = ?, default_history = ?, has_co_applicant = ?, "
            + "co_applicant_monthly_income = ?, co_applicant_credit_score = ?, "
            + "co_applicant_default_history = ? WHERE financial_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM financial_details WHERE financial_id = ?";

    private static final String CHECK_APPLICATION_SQL =
            "SELECT 1 FROM loan_applications WHERE application_id = ?";

    private static final String CHECK_UNIQUE_APP_SQL =
            "SELECT financial_id FROM financial_details WHERE application_id = ?";

    private final FinancialValidationService validationService = new FinancialValidationService();

    /**
     * Inserts a new financial details record and populates its generated financialId.
     *
     * @param financial validated financial details entity
     * @return generated financial_id
     * @throws SQLException if a database error occurs
     */
    public long addFinancialDetails(FinancialDetails financial) throws SQLException {
        validateOrThrow(financial);
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureApplicationExists(conn, financial.getApplicationId());
            ensureUniqueApplication(conn, financial.getApplicationId(), 0L);
            try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindFields(stmt, financial);
                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Inserting financial details failed; no rows affected.");
                }
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        long generatedId = keys.getLong(1);
                        financial.setFinancialId(generatedId);
                        return generatedId;
                    }
                    throw new SQLException("Inserting financial details failed; no generated ID returned.");
                }
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("adding financial details", ex);
        }
    }

    /**
     * Retrieves a financial details record by primary key.
     *
     * @param financialId financial primary key
     * @return matching FinancialDetails, or null if not found
     * @throws SQLException if a database error occurs
     */
    public FinancialDetails getFinancialDetailsById(long financialId) throws SQLException {
        if (financialId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setLong(1, financialId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("fetching financial details by ID", ex);
        }
    }

    /**
     * Retrieves the financial details record for a specific loan application.
     *
     * @param applicationId loan application primary key
     * @return matching FinancialDetails, or null if not found
     * @throws SQLException if a database error occurs
     */
    public FinancialDetails getFinancialDetailsByApplicationId(long applicationId) throws SQLException {
        if (applicationId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_APPLICATION_ID_SQL)) {
            stmt.setLong(1, applicationId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("fetching financial details by application ID", ex);
        }
    }

    /**
     * Retrieves all financial details records ordered by financial_id ascending.
     *
     * @return list of FinancialDetails records
     * @throws SQLException if a database error occurs
     */
    public List<FinancialDetails> getAllFinancialDetails() throws SQLException {
        List<FinancialDetails> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw sanitizeSqlException("listing financial details", ex);
        }
    }

    /**
     * Updates an existing financial details record matched by financialId.
     *
     * @param financial financial details with valid financialId and fields
     * @return true if a row was updated
     * @throws SQLException if a database error occurs
     */
    public boolean updateFinancialDetails(FinancialDetails financial) throws SQLException {
        validateOrThrow(financial);
        if (financial.getFinancialId() <= 0) {
            throw new IllegalArgumentException("financialId must be greater than 0 for update.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureApplicationExists(conn, financial.getApplicationId());
            ensureUniqueApplication(conn, financial.getApplicationId(), financial.getFinancialId());
            try (PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
                bindFields(stmt, financial);
                stmt.setLong(13, financial.getFinancialId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("updating financial details", ex);
        }
    }

    /**
     * Deletes a financial details record by primary key.
     *
     * @param financialId financial primary key
     * @return true if a row was deleted
     * @throws SQLException if a database error occurs
     */
    public boolean deleteFinancialDetails(long financialId) throws SQLException {
        if (financialId <= 0) {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            stmt.setLong(1, financialId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw sanitizeSqlException("deleting financial details", ex);
        }
    }

    private void validateOrThrow(FinancialDetails financial) {
        List<String> errors = validationService.validate(financial);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid financial details: " + String.join(" ", errors));
        }
        if (financial.getApplicationId() <= 0) {
            throw new IllegalArgumentException("applicationId must be greater than 0.");
        }
    }

    private void ensureApplicationExists(Connection conn, long applicationId) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(CHECK_APPLICATION_SQL)) {
            stmt.setLong(1, applicationId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Referenced application_id " + applicationId + " does not exist."
                    );
                }
            }
        }
    }

    private void ensureUniqueApplication(Connection conn, long applicationId, long currentFinancialId)
            throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(CHECK_UNIQUE_APP_SQL)) {
            stmt.setLong(1, applicationId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long existingId = rs.getLong("financial_id");
                    if (existingId != currentFinancialId) {
                        throw new IllegalArgumentException(
                                "Financial details already exist for application_id " + applicationId + "."
                        );
                    }
                }
            }
        }
    }

    private void bindFields(PreparedStatement stmt, FinancialDetails f) throws SQLException {
        stmt.setLong(1, f.getApplicationId());
        stmt.setBigDecimal(2, nonNullDecimal(f.getMonthlyRent()));
        stmt.setInt(3, f.getDependents());
        stmt.setBigDecimal(4, nonNullDecimal(f.getExistingEmi()));
        stmt.setBigDecimal(5, nonNullDecimal(f.getCreditCardEmi()));
        stmt.setBigDecimal(6, nonNullDecimal(f.getOtherFixedObligations()));
        stmt.setInt(7, f.getActiveLoansCount());
        stmt.setString(8, f.getDefaultHistory());
        stmt.setBoolean(9, f.isHasCoApplicant());
        stmt.setBigDecimal(10, nonNullDecimal(f.getCoApplicantMonthlyIncome()));

        if (f.getCoApplicantCreditScore() == null) {
            stmt.setNull(11, Types.SMALLINT);
        } else {
            stmt.setInt(11, f.getCoApplicantCreditScore());
        }

        String coDefault = f.getCoApplicantDefaultHistory();
        stmt.setString(12, (coDefault == null || coDefault.trim().isEmpty()) ? "none" : coDefault.trim());
    }

    private BigDecimal nonNullDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private FinancialDetails mapRow(ResultSet rs) throws SQLException {
        FinancialDetails f = new FinancialDetails();
        f.setFinancialId(rs.getLong("financial_id"));
        f.setApplicationId(rs.getLong("application_id"));
        f.setMonthlyRent(rs.getBigDecimal("monthly_rent"));
        f.setDependents(rs.getInt("dependents"));
        f.setExistingEmi(rs.getBigDecimal("existing_emi"));
        f.setCreditCardEmi(rs.getBigDecimal("credit_card_emi"));
        f.setOtherFixedObligations(rs.getBigDecimal("other_fixed_obligations"));
        f.setActiveLoansCount(rs.getInt("active_loans_count"));
        f.setDefaultHistory(rs.getString("default_history"));
        f.setHasCoApplicant(rs.getBoolean("has_co_applicant"));
        f.setCoApplicantMonthlyIncome(rs.getBigDecimal("co_applicant_monthly_income"));

        Object coScoreObj = rs.getObject("co_applicant_credit_score");
        f.setCoApplicantCreditScore(coScoreObj != null ? ((Number) coScoreObj).intValue() : null);

        f.setCoApplicantDefaultHistory(rs.getString("co_applicant_default_history"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) {
            f.setCreatedAt(createdTs.toLocalDateTime());
        }
        Timestamp updatedTs = rs.getTimestamp("updated_at");
        if (updatedTs != null) {
            f.setUpdatedAt(updatedTs.toLocalDateTime());
        }
        return f;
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
