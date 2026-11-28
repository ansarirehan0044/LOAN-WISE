package loanwise.service;

import loanwise.config.DatabaseConnection;
import loanwise.model.BureauCashflowDetails;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides JDBC CRUD operations for the `bureau_cashflow_details` table using PreparedStatement.
 */
public class BureauCashflowService {
    private static final String SELECT_COLUMNS =
            "bureau_id, application_id, credit_score, credit_inquiries_6m, max_dpd_12m, "
            + "max_dpd_24m, credit_card_limit, credit_card_outstanding, average_bank_balance, "
            + "emi_bounces_6m, savings_balance, mutual_funds, fixed_deposits, created_at, updated_at";

    private static final String INSERT_SQL =
            "INSERT INTO bureau_cashflow_details (application_id, credit_score, credit_inquiries_6m, "
            + "max_dpd_12m, max_dpd_24m, credit_card_limit, credit_card_outstanding, "
            + "average_bank_balance, emi_bounces_6m, savings_balance, mutual_funds, fixed_deposits) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM bureau_cashflow_details WHERE bureau_id = ?";

    private static final String SELECT_BY_APPLICATION_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM bureau_cashflow_details WHERE application_id = ? "
            + "ORDER BY bureau_id DESC LIMIT 1";

    private static final String SELECT_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM bureau_cashflow_details ORDER BY bureau_id ASC";

    private static final String UPDATE_SQL =
            "UPDATE bureau_cashflow_details SET application_id = ?, credit_score = ?, "
            + "credit_inquiries_6m = ?, max_dpd_12m = ?, max_dpd_24m = ?, "
            + "credit_card_limit = ?, credit_card_outstanding = ?, average_bank_balance = ?, "
            + "emi_bounces_6m = ?, savings_balance = ?, mutual_funds = ?, fixed_deposits = ? "
            + "WHERE bureau_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM bureau_cashflow_details WHERE bureau_id = ?";

    private final BureauCashflowValidationService validationService = new BureauCashflowValidationService();

    /**
     * Inserts a new bureau and cash-flow record and populates its generated bureauId.
     */
    public long addBureauCashflowDetails(BureauCashflowDetails details) throws SQLException {
        validateOrThrow(details);
        try (Connection conn = DatabaseConnection.getConnection()) {
            JdbcHelper.ensureApplicationExists(conn, details.getApplicationId());
            try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindFields(stmt, details);
                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Inserting bureau/cash-flow details failed; no rows affected.");
                }
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        long generatedId = keys.getLong(1);
                        details.setBureauId(generatedId);
                        return generatedId;
                    }
                    throw new SQLException("Inserting bureau/cash-flow details failed; no generated ID returned.");
                }
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("adding bureau/cash-flow details", ex);
        }
    }

    /**
     * Retrieves bureau and cash-flow details by primary key.
     */
    public BureauCashflowDetails getBureauCashflowById(long bureauId) throws SQLException {
        if (bureauId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setLong(1, bureauId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("fetching bureau/cash-flow details by ID", ex);
        }
    }

    /**
     * Retrieves the latest bureau and cash-flow details for a loan application.
     */
    public BureauCashflowDetails getBureauCashflowByApplicationId(long applicationId) throws SQLException {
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
            throw JdbcHelper.sanitizeSqlException("fetching bureau/cash-flow details by application ID", ex);
        }
    }

    /**
     * Retrieves all bureau and cash-flow records ordered by bureau_id ascending.
     */
    public List<BureauCashflowDetails> getAllBureauCashflowDetails() throws SQLException {
        List<BureauCashflowDetails> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("listing bureau/cash-flow details", ex);
        }
    }

    /**
     * Updates an existing bureau and cash-flow record matched by bureauId.
     */
    public boolean updateBureauCashflowDetails(BureauCashflowDetails details) throws SQLException {
        validateOrThrow(details);
        if (details.getBureauId() <= 0) {
            throw new IllegalArgumentException("bureauId must be greater than 0 for update.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            JdbcHelper.ensureApplicationExists(conn, details.getApplicationId());
            try (PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
                bindFields(stmt, details);
                stmt.setLong(13, details.getBureauId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("updating bureau/cash-flow details", ex);
        }
    }

    /**
     * Deletes a bureau and cash-flow record by primary key.
     */
    public boolean deleteBureauCashflowDetails(long bureauId) throws SQLException {
        if (bureauId <= 0) {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            stmt.setLong(1, bureauId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("deleting bureau/cash-flow details", ex);
        }
    }

    private void validateOrThrow(BureauCashflowDetails details) {
        List<String> errors = validationService.validate(details);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid bureau/cash-flow details: " + String.join(" ", errors));
        }
        if (details.getApplicationId() <= 0) {
            throw new IllegalArgumentException("applicationId must be greater than 0.");
        }
    }

    private void bindFields(PreparedStatement stmt, BureauCashflowDetails d) throws SQLException {
        stmt.setLong(1, d.getApplicationId());
        stmt.setInt(2, d.getCreditScore());
        stmt.setInt(3, d.getCreditInquiries6m());
        stmt.setInt(4, d.getMaxDpd12m());
        stmt.setInt(5, d.getMaxDpd24m());
        stmt.setBigDecimal(6, JdbcHelper.nonNullDecimal(d.getCreditCardLimit()));
        stmt.setBigDecimal(7, JdbcHelper.nonNullDecimal(d.getCreditCardOutstanding()));
        stmt.setBigDecimal(8, JdbcHelper.nonNullDecimal(d.getAverageBankBalance()));
        stmt.setInt(9, d.getEmiBounces6m());
        stmt.setBigDecimal(10, JdbcHelper.nonNullDecimal(d.getSavingsBalance()));
        stmt.setBigDecimal(11, JdbcHelper.nonNullDecimal(d.getMutualFunds()));
        stmt.setBigDecimal(12, JdbcHelper.nonNullDecimal(d.getFixedDeposits()));
    }

    private BureauCashflowDetails mapRow(ResultSet rs) throws SQLException {
        BureauCashflowDetails d = new BureauCashflowDetails();
        d.setBureauId(rs.getLong("bureau_id"));
        d.setApplicationId(rs.getLong("application_id"));
        d.setCreditScore(rs.getInt("credit_score"));
        d.setCreditInquiries6m(rs.getInt("credit_inquiries_6m"));
        d.setMaxDpd12m(rs.getInt("max_dpd_12m"));
        d.setMaxDpd24m(rs.getInt("max_dpd_24m"));
        d.setCreditCardLimit(rs.getBigDecimal("credit_card_limit"));
        d.setCreditCardOutstanding(rs.getBigDecimal("credit_card_outstanding"));
        d.setAverageBankBalance(rs.getBigDecimal("average_bank_balance"));
        d.setEmiBounces6m(rs.getInt("emi_bounces_6m"));
        d.setSavingsBalance(rs.getBigDecimal("savings_balance"));
        d.setMutualFunds(rs.getBigDecimal("mutual_funds"));
        d.setFixedDeposits(rs.getBigDecimal("fixed_deposits"));
        d.setCreatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")));
        d.setUpdatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("updated_at")));
        return d;
    }
}
