package loanwise.service;

import loanwise.config.DatabaseConnection;
import loanwise.model.EmploymentDetails;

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
 * Provides JDBC CRUD operations for the `employment_details` table using PreparedStatement.
 */
public class EmploymentService {
    private static final String SELECT_COLUMNS =
            "employment_id, application_id, employment_type, employer_category, "
            + "current_job_years, total_work_tenure_years, monthly_income, other_income, "
            + "business_vintage_years, annual_turnover, net_profit_margin, itr_growth_yoy, "
            + "created_at, updated_at";

    private static final String INSERT_SQL =
            "INSERT INTO employment_details (application_id, employment_type, employer_category, "
            + "current_job_years, total_work_tenure_years, monthly_income, other_income, "
            + "business_vintage_years, annual_turnover, net_profit_margin, itr_growth_yoy) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM employment_details WHERE employment_id = ?";

    private static final String SELECT_BY_APPLICATION_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM employment_details WHERE application_id = ?";

    private static final String SELECT_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM employment_details ORDER BY employment_id ASC";

    private static final String UPDATE_SQL =
            "UPDATE employment_details SET application_id = ?, employment_type = ?, "
            + "employer_category = ?, current_job_years = ?, total_work_tenure_years = ?, "
            + "monthly_income = ?, other_income = ?, business_vintage_years = ?, "
            + "annual_turnover = ?, net_profit_margin = ?, itr_growth_yoy = ? "
            + "WHERE employment_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM employment_details WHERE employment_id = ?";

    private static final String CHECK_APPLICATION_SQL =
            "SELECT 1 FROM loan_applications WHERE application_id = ?";

    private static final String CHECK_UNIQUE_APP_SQL =
            "SELECT employment_id FROM employment_details WHERE application_id = ?";

    private final EmploymentValidationService validationService = new EmploymentValidationService();

    /**
     * Inserts a new employment details record and populates its generated employmentId.
     *
     * @param employment validated employment details entity
     * @return generated employment_id
     * @throws SQLException if a database error occurs
     */
    public long addEmploymentDetails(EmploymentDetails employment) throws SQLException {
        validateOrThrow(employment);
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureApplicationExists(conn, employment.getApplicationId());
            ensureUniqueApplication(conn, employment.getApplicationId(), 0L);
            try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindFields(stmt, employment);
                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Inserting employment details failed; no rows affected.");
                }
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        long generatedId = keys.getLong(1);
                        employment.setEmploymentId(generatedId);
                        return generatedId;
                    }
                    throw new SQLException("Inserting employment details failed; no generated ID returned.");
                }
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("adding employment details", ex);
        }
    }

    /**
     * Retrieves an employment details record by primary key.
     *
     * @param employmentId employment primary key
     * @return matching EmploymentDetails, or null if not found
     * @throws SQLException if a database error occurs
     */
    public EmploymentDetails getEmploymentDetailsById(long employmentId) throws SQLException {
        if (employmentId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setLong(1, employmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("fetching employment details by ID", ex);
        }
    }

    /**
     * Retrieves the employment details record for a specific loan application.
     *
     * @param applicationId loan application primary key
     * @return matching EmploymentDetails, or null if not found
     * @throws SQLException if a database error occurs
     */
    public EmploymentDetails getEmploymentDetailsByApplicationId(long applicationId) throws SQLException {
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
            throw sanitizeSqlException("fetching employment details by application ID", ex);
        }
    }

    /**
     * Retrieves all employment details records ordered by employment_id ascending.
     *
     * @return list of EmploymentDetails records
     * @throws SQLException if a database error occurs
     */
    public List<EmploymentDetails> getAllEmploymentDetails() throws SQLException {
        List<EmploymentDetails> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw sanitizeSqlException("listing employment details", ex);
        }
    }

    /**
     * Updates an existing employment details record matched by employmentId.
     *
     * @param employment employment details with valid employmentId and fields
     * @return true if a row was updated
     * @throws SQLException if a database error occurs
     */
    public boolean updateEmploymentDetails(EmploymentDetails employment) throws SQLException {
        validateOrThrow(employment);
        if (employment.getEmploymentId() <= 0) {
            throw new IllegalArgumentException("employmentId must be greater than 0 for update.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureApplicationExists(conn, employment.getApplicationId());
            ensureUniqueApplication(conn, employment.getApplicationId(), employment.getEmploymentId());
            try (PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
                bindFields(stmt, employment);
                stmt.setLong(12, employment.getEmploymentId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("updating employment details", ex);
        }
    }

    /**
     * Deletes an employment details record by primary key.
     *
     * @param employmentId employment primary key
     * @return true if a row was deleted
     * @throws SQLException if a database error occurs
     */
    public boolean deleteEmploymentDetails(long employmentId) throws SQLException {
        if (employmentId <= 0) {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            stmt.setLong(1, employmentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw sanitizeSqlException("deleting employment details", ex);
        }
    }

    private void validateOrThrow(EmploymentDetails employment) {
        List<String> errors = validationService.validate(employment);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid employment details: " + String.join(" ", errors));
        }
        if (employment.getApplicationId() <= 0) {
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

    private void ensureUniqueApplication(Connection conn, long applicationId, long currentEmploymentId)
            throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(CHECK_UNIQUE_APP_SQL)) {
            stmt.setLong(1, applicationId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long existingId = rs.getLong("employment_id");
                    if (existingId != currentEmploymentId) {
                        throw new IllegalArgumentException(
                                "Employment details already exist for application_id " + applicationId + "."
                        );
                    }
                }
            }
        }
    }

    private void bindFields(PreparedStatement stmt, EmploymentDetails e) throws SQLException {
        stmt.setLong(1, e.getApplicationId());
        stmt.setString(2, e.getEmploymentType());

        String employerCategory = e.getEmployerCategory();
        if (employerCategory == null || employerCategory.trim().isEmpty()) {
            stmt.setNull(3, Types.VARCHAR);
        } else {
            stmt.setString(3, employerCategory.trim());
        }

        stmt.setBigDecimal(4, nonNullDecimal(e.getCurrentJobYears()));
        stmt.setBigDecimal(5, nonNullDecimal(e.getTotalWorkTenureYears()));
        stmt.setBigDecimal(6, nonNullDecimal(e.getMonthlyIncome()));
        stmt.setBigDecimal(7, nonNullDecimal(e.getOtherIncome()));
        stmt.setBigDecimal(8, nonNullDecimal(e.getBusinessVintageYears()));
        stmt.setBigDecimal(9, nonNullDecimal(e.getAnnualTurnover()));
        stmt.setBigDecimal(10, nonNullDecimal(e.getNetProfitMargin()));
        stmt.setBigDecimal(11, nonNullDecimal(e.getItrGrowthYoy()));
    }

    private BigDecimal nonNullDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private EmploymentDetails mapRow(ResultSet rs) throws SQLException {
        EmploymentDetails e = new EmploymentDetails();
        e.setEmploymentId(rs.getLong("employment_id"));
        e.setApplicationId(rs.getLong("application_id"));
        e.setEmploymentType(rs.getString("employment_type"));
        e.setEmployerCategory(rs.getString("employer_category"));
        e.setCurrentJobYears(rs.getBigDecimal("current_job_years"));
        e.setTotalWorkTenureYears(rs.getBigDecimal("total_work_tenure_years"));
        e.setMonthlyIncome(rs.getBigDecimal("monthly_income"));
        e.setOtherIncome(rs.getBigDecimal("other_income"));
        e.setBusinessVintageYears(rs.getBigDecimal("business_vintage_years"));
        e.setAnnualTurnover(rs.getBigDecimal("annual_turnover"));
        e.setNetProfitMargin(rs.getBigDecimal("net_profit_margin"));
        e.setItrGrowthYoy(rs.getBigDecimal("itr_growth_yoy"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) {
            e.setCreatedAt(createdTs.toLocalDateTime());
        }
        Timestamp updatedTs = rs.getTimestamp("updated_at");
        if (updatedTs != null) {
            e.setUpdatedAt(updatedTs.toLocalDateTime());
        }
        return e;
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
