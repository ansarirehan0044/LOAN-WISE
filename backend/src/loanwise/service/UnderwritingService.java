package loanwise.service;

import loanwise.config.DatabaseConnection;
import loanwise.model.UnderwritingResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Provides JDBC CRUD operations for the `underwriting_results` table using PreparedStatement.
 */
public class UnderwritingService {
    private static final Set<String> CATEGORIES = Set.of(
            "Excellent", "Good", "Fair", "Poor", "Rejected"
    );
    private static final Set<String> CO_APPLICANT_STATUSES = Set.of(
            "none", "blended", "rejected"
    );

    private static final String SELECT_COLUMNS =
            "result_id, application_id, underwriting_version, score, category, chance_text, "
            + "co_applicant_status, metrics_json, factors_json, penalties_json, "
            + "hard_stops_json, policy_notes_json, result_date";

    private static final String INSERT_SQL =
            "INSERT INTO underwriting_results (application_id, underwriting_version, score, "
            + "category, chance_text, co_applicant_status, metrics_json, factors_json, "
            + "penalties_json, hard_stops_json, policy_notes_json, result_date) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM underwriting_results WHERE result_id = ?";

    private static final String SELECT_BY_APPLICATION_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM underwriting_results WHERE application_id = ? "
            + "ORDER BY result_id DESC LIMIT 1";

    private static final String SELECT_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM underwriting_results ORDER BY result_id ASC";

    private static final String UPDATE_SQL =
            "UPDATE underwriting_results SET application_id = ?, underwriting_version = ?, "
            + "score = ?, category = ?, chance_text = ?, co_applicant_status = ?, "
            + "metrics_json = ?, factors_json = ?, penalties_json = ?, "
            + "hard_stops_json = ?, policy_notes_json = ?, result_date = ? "
            + "WHERE result_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM underwriting_results WHERE result_id = ?";

    /**
     * Saves a new underwriting result and populates its generated resultId.
     */
    public long saveUnderwritingResult(UnderwritingResult result) throws SQLException {
        validateOrThrow(result);
        try (Connection conn = DatabaseConnection.getConnection()) {
            JdbcHelper.ensureApplicationExists(conn, result.getApplicationId());
            try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindFields(stmt, result);
                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Saving underwriting result failed; no rows affected.");
                }
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        long generatedId = keys.getLong(1);
                        result.setResultId(generatedId);
                        return generatedId;
                    }
                    throw new SQLException("Saving underwriting result failed; no generated ID returned.");
                }
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("saving underwriting result", ex);
        }
    }

    /**
     * Retrieves an underwriting result by primary key.
     */
    public UnderwritingResult getUnderwritingResultById(long resultId) throws SQLException {
        if (resultId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setLong(1, resultId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("fetching underwriting result by ID", ex);
        }
    }

    /**
     * Retrieves the latest underwriting result for a loan application.
     */
    public UnderwritingResult getUnderwritingResultByApplicationId(long applicationId) throws SQLException {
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
            throw JdbcHelper.sanitizeSqlException("fetching underwriting result by application ID", ex);
        }
    }

    /**
     * Retrieves all underwriting results ordered by result_id ascending.
     */
    public List<UnderwritingResult> getAllUnderwritingResults() throws SQLException {
        List<UnderwritingResult> results = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
            return results;
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("listing underwriting results", ex);
        }
    }

    /**
     * Updates an existing underwriting result matched by resultId.
     */
    public boolean updateUnderwritingResult(UnderwritingResult result) throws SQLException {
        validateOrThrow(result);
        if (result.getResultId() <= 0) {
            throw new IllegalArgumentException("resultId must be greater than 0 for update.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            JdbcHelper.ensureApplicationExists(conn, result.getApplicationId());
            try (PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
                bindFields(stmt, result);
                stmt.setLong(13, result.getResultId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("updating underwriting result", ex);
        }
    }

    /**
     * Deletes an underwriting result by primary key.
     */
    public boolean deleteUnderwritingResult(long resultId) throws SQLException {
        if (resultId <= 0) {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            stmt.setLong(1, resultId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("deleting underwriting result", ex);
        }
    }

    private void validateOrThrow(UnderwritingResult result) {
        List<String> errors = new ArrayList<>();
        if (result == null) {
            throw new IllegalArgumentException("UnderwritingResult cannot be null.");
        }
        if (result.getApplicationId() <= 0) {
            errors.add("applicationId must be greater than 0.");
        }
        ValidationHelper.requireRange(result.getScore(), 0, 100, "score", errors);
        ValidationHelper.requireInSet(result.getCategory(), CATEGORIES, "category", errors);
        ValidationHelper.requireNonBlank(result.getChanceText(), "chanceText", errors);

        String coAppStatus = result.getCoApplicantStatus() != null ? result.getCoApplicantStatus() : "none";
        result.setCoApplicantStatus(coAppStatus);
        ValidationHelper.requireInSet(coAppStatus, CO_APPLICANT_STATUSES, "coApplicantStatus", errors);

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid underwriting result: " + String.join(" ", errors));
        }
    }

    private void bindFields(PreparedStatement stmt, UnderwritingResult r) throws SQLException {
        stmt.setLong(1, r.getApplicationId());

        String version = r.getUnderwritingVersion();
        String normalizedVersion = (version == null || version.trim().isEmpty()) ? "v3" : version.trim();
        r.setUnderwritingVersion(normalizedVersion);
        stmt.setString(2, normalizedVersion);

        stmt.setInt(3, r.getScore());
        stmt.setString(4, r.getCategory());
        stmt.setString(5, r.getChanceText().trim());
        stmt.setString(6, r.getCoApplicantStatus());
        stmt.setString(7, defaultJson(r.getMetricsJson(), "{}"));
        stmt.setString(8, defaultJson(r.getFactorsJson(), "[]"));
        stmt.setString(9, defaultJson(r.getPenaltiesJson(), "[]"));
        stmt.setString(10, defaultJson(r.getHardStopsJson(), "[]"));
        stmt.setString(11, defaultJson(r.getPolicyNotesJson(), "[]"));

        LocalDateTime resultDate = r.getResultDate() != null ? r.getResultDate() : LocalDateTime.now();
        r.setResultDate(resultDate);
        stmt.setTimestamp(12, Timestamp.valueOf(resultDate));
    }

    private String defaultJson(String json, String fallback) {
        return (json == null || json.trim().isEmpty()) ? fallback : json.trim();
    }

    private UnderwritingResult mapRow(ResultSet rs) throws SQLException {
        UnderwritingResult r = new UnderwritingResult();
        r.setResultId(rs.getLong("result_id"));
        r.setApplicationId(rs.getLong("application_id"));
        r.setUnderwritingVersion(rs.getString("underwriting_version"));
        r.setScore(rs.getInt("score"));
        r.setCategory(rs.getString("category"));
        r.setChanceText(rs.getString("chance_text"));
        r.setCoApplicantStatus(rs.getString("co_applicant_status"));
        r.setMetricsJson(rs.getString("metrics_json"));
        r.setFactorsJson(rs.getString("factors_json"));
        r.setPenaltiesJson(rs.getString("penalties_json"));
        r.setHardStopsJson(rs.getString("hard_stops_json"));
        r.setPolicyNotesJson(rs.getString("policy_notes_json"));
        r.setResultDate(JdbcHelper.toLocalDateTime(rs.getTimestamp("result_date")));
        return r;
    }
}
