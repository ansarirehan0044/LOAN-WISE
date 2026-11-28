package loanwise.service;

import loanwise.config.DatabaseConnection;
import loanwise.model.EmiCalculation;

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
 * Provides JDBC CRUD operations for the `emi_calculations` table using PreparedStatement.
 */
public class EmiCalculationService {
    private static final String SELECT_COLUMNS =
            "calculation_id, application_id, loan_amount, interest_rate, tenure_years, "
            + "emi, total_interest, total_payment, calculation_date";

    private static final String INSERT_SQL =
            "INSERT INTO emi_calculations (application_id, loan_amount, interest_rate, "
            + "tenure_years, emi, total_interest, total_payment, calculation_date) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM emi_calculations WHERE calculation_id = ?";

    private static final String SELECT_BY_APPLICATION_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM emi_calculations WHERE application_id = ? "
            + "ORDER BY calculation_id DESC LIMIT 1";

    private static final String SELECT_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM emi_calculations ORDER BY calculation_id ASC";

    private static final String UPDATE_SQL =
            "UPDATE emi_calculations SET application_id = ?, loan_amount = ?, interest_rate = ?, "
            + "tenure_years = ?, emi = ?, total_interest = ?, total_payment = ?, "
            + "calculation_date = ? WHERE calculation_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM emi_calculations WHERE calculation_id = ?";

    private final EmiCalculationValidationService validationService = new EmiCalculationValidationService();

    /**
     * Saves a new EMI calculation record and populates its generated calculationId.
     */
    public long saveEmiCalculation(EmiCalculation calculation) throws SQLException {
        validateOrThrow(calculation);
        try (Connection conn = DatabaseConnection.getConnection()) {
            JdbcHelper.ensureApplicationExists(conn, calculation.getApplicationId());
            try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindFields(stmt, calculation);
                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Saving EMI calculation failed; no rows affected.");
                }
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        long generatedId = keys.getLong(1);
                        calculation.setCalculationId(generatedId);
                        return generatedId;
                    }
                    throw new SQLException("Saving EMI calculation failed; no generated ID returned.");
                }
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("saving EMI calculation", ex);
        }
    }

    /**
     * Retrieves an EMI calculation by primary key.
     */
    public EmiCalculation getEmiCalculationById(long calculationId) throws SQLException {
        if (calculationId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setLong(1, calculationId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("fetching EMI calculation by ID", ex);
        }
    }

    /**
     * Retrieves the latest EMI calculation for a loan application.
     */
    public EmiCalculation getEmiCalculationByApplicationId(long applicationId) throws SQLException {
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
            throw JdbcHelper.sanitizeSqlException("fetching EMI calculation by application ID", ex);
        }
    }

    /**
     * Retrieves all EMI calculation records ordered by calculation_id ascending.
     */
    public List<EmiCalculation> getAllEmiCalculations() throws SQLException {
        List<EmiCalculation> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("listing EMI calculations", ex);
        }
    }

    /**
     * Updates an existing EMI calculation matched by calculationId.
     */
    public boolean updateEmiCalculation(EmiCalculation calculation) throws SQLException {
        validateOrThrow(calculation);
        if (calculation.getCalculationId() <= 0) {
            throw new IllegalArgumentException("calculationId must be greater than 0 for update.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            JdbcHelper.ensureApplicationExists(conn, calculation.getApplicationId());
            try (PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
                bindFields(stmt, calculation);
                stmt.setLong(9, calculation.getCalculationId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("updating EMI calculation", ex);
        }
    }

    /**
     * Deletes an EMI calculation by primary key.
     */
    public boolean deleteEmiCalculation(long calculationId) throws SQLException {
        if (calculationId <= 0) {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            stmt.setLong(1, calculationId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("deleting EMI calculation", ex);
        }
    }

    private void validateOrThrow(EmiCalculation calculation) {
        List<String> errors = validationService.validate(calculation);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid EMI calculation: " + String.join(" ", errors));
        }
        if (calculation.getApplicationId() <= 0) {
            throw new IllegalArgumentException("applicationId must be greater than 0.");
        }
    }

    private void bindFields(PreparedStatement stmt, EmiCalculation c) throws SQLException {
        stmt.setLong(1, c.getApplicationId());
        stmt.setBigDecimal(2, c.getLoanAmount());
        stmt.setBigDecimal(3, c.getInterestRate());
        stmt.setBigDecimal(4, c.getTenureYears());
        stmt.setBigDecimal(5, c.getEmi());
        stmt.setBigDecimal(6, c.getTotalInterest());
        stmt.setBigDecimal(7, c.getTotalPayment());

        LocalDateTime calcDate = c.getCalculationDate() != null ? c.getCalculationDate() : LocalDateTime.now();
        c.setCalculationDate(calcDate);
        stmt.setTimestamp(8, Timestamp.valueOf(calcDate));
    }

    private EmiCalculation mapRow(ResultSet rs) throws SQLException {
        EmiCalculation c = new EmiCalculation();
        c.setCalculationId(rs.getLong("calculation_id"));
        c.setApplicationId(rs.getLong("application_id"));
        c.setLoanAmount(rs.getBigDecimal("loan_amount"));
        c.setInterestRate(rs.getBigDecimal("interest_rate"));
        c.setTenureYears(rs.getBigDecimal("tenure_years"));
        c.setEmi(rs.getBigDecimal("emi"));
        c.setTotalInterest(rs.getBigDecimal("total_interest"));
        c.setTotalPayment(rs.getBigDecimal("total_payment"));
        c.setCalculationDate(JdbcHelper.toLocalDateTime(rs.getTimestamp("calculation_date")));
        return c;
    }
}
