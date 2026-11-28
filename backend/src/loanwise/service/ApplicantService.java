package loanwise.service;

import loanwise.config.DatabaseConnection;
import loanwise.model.Applicant;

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
 * Provides JDBC CRUD operations for the `applicants` table using PreparedStatement.
 */
public class ApplicantService {
    private static final String SELECT_COLUMNS =
            "applicant_id, name, age, city, city_tier, customer_type, "
            + "etb_vintage_years, etb_products, created_at, updated_at";

    private static final String INSERT_SQL =
            "INSERT INTO applicants (name, age, city, city_tier, customer_type, etb_vintage_years, etb_products) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM applicants WHERE applicant_id = ?";

    private static final String SELECT_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM applicants ORDER BY applicant_id ASC";

    private static final String UPDATE_SQL =
            "UPDATE applicants SET name = ?, age = ?, city = ?, city_tier = ?, "
            + "customer_type = ?, etb_vintage_years = ?, etb_products = ? "
            + "WHERE applicant_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM applicants WHERE applicant_id = ?";

    private final ApplicantValidationService validationService = new ApplicantValidationService();

    /**
     * Inserts a new applicant record and populates its generated applicantId.
     *
     * @param applicant validated applicant entity
     * @return generated applicant_id
     * @throws SQLException if a database error occurs
     */
    public long addApplicant(Applicant applicant) throws SQLException {
        validateOrThrow(applicant);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            bindApplicantFields(stmt, applicant);
            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Inserting applicant failed; no rows affected.");
            }
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    long generatedId = keys.getLong(1);
                    applicant.setApplicantId(generatedId);
                    return generatedId;
                }
                throw new SQLException("Inserting applicant failed; no generated ID returned.");
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("adding applicant", ex);
        }
    }

    /**
     * Retrieves a single applicant by primary key.
     *
     * @param applicantId applicant primary key
     * @return matching Applicant, or null if not found
     * @throws SQLException if a database error occurs
     */
    public Applicant getApplicantById(long applicantId) throws SQLException {
        if (applicantId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setLong(1, applicantId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw sanitizeSqlException("fetching applicant by ID", ex);
        }
    }

    /**
     * Retrieves all applicants ordered by applicant_id ascending.
     *
     * @return list of Applicant records (empty list if none)
     * @throws SQLException if a database error occurs
     */
    public List<Applicant> getAllApplicants() throws SQLException {
        List<Applicant> applicants = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                applicants.add(mapRow(rs));
            }
            return applicants;
        } catch (SQLException ex) {
            throw sanitizeSqlException("listing applicants", ex);
        }
    }

    /**
     * Updates an existing applicant record matched by applicantId.
     *
     * @param applicant applicant with valid applicantId and fields
     * @return true if a row was updated
     * @throws SQLException if a database error occurs
     */
    public boolean updateApplicant(Applicant applicant) throws SQLException {
        validateOrThrow(applicant);
        if (applicant.getApplicantId() <= 0) {
            throw new IllegalArgumentException("applicantId must be greater than 0 for update.");
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
            bindApplicantFields(stmt, applicant);
            stmt.setLong(8, applicant.getApplicantId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw sanitizeSqlException("updating applicant", ex);
        }
    }

    /**
     * Deletes an applicant record by primary key.
     *
     * @param applicantId applicant primary key
     * @return true if a row was deleted
     * @throws SQLException if a database error occurs
     */
    public boolean deleteApplicant(long applicantId) throws SQLException {
        if (applicantId <= 0) {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            stmt.setLong(1, applicantId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw sanitizeSqlException("deleting applicant", ex);
        }
    }

    private void validateOrThrow(Applicant applicant) {
        List<String> errors = validationService.validate(applicant);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid applicant data: " + String.join(" ", errors));
        }
    }

    private void bindApplicantFields(PreparedStatement stmt, Applicant applicant) throws SQLException {
        stmt.setString(1, applicant.getName().trim());
        stmt.setInt(2, applicant.getAge());
        stmt.setString(3, applicant.getCity() != null ? applicant.getCity().trim() : "");
        stmt.setString(4, applicant.getCityTier());
        stmt.setString(5, applicant.getCustomerType());
        BigDecimal vintage = applicant.getEtbVintageYears() != null
                ? applicant.getEtbVintageYears()
                : BigDecimal.ZERO;
        stmt.setBigDecimal(6, vintage);

        String etbProducts = applicant.getEtbProducts();
        if (etbProducts == null || etbProducts.trim().isEmpty()) {
            stmt.setNull(7, Types.VARCHAR);
        } else {
            stmt.setString(7, etbProducts.trim());
        }
    }

    private Applicant mapRow(ResultSet rs) throws SQLException {
        Applicant applicant = new Applicant();
        applicant.setApplicantId(rs.getLong("applicant_id"));
        applicant.setName(rs.getString("name"));
        applicant.setAge(rs.getInt("age"));
        applicant.setCity(rs.getString("city"));
        applicant.setCityTier(rs.getString("city_tier"));
        applicant.setCustomerType(rs.getString("customer_type"));
        applicant.setEtbVintageYears(rs.getBigDecimal("etb_vintage_years"));
        applicant.setEtbProducts(rs.getString("etb_products"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) {
            applicant.setCreatedAt(createdTs.toLocalDateTime());
        }
        Timestamp updatedTs = rs.getTimestamp("updated_at");
        if (updatedTs != null) {
            applicant.setUpdatedAt(updatedTs.toLocalDateTime());
        }
        return applicant;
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
