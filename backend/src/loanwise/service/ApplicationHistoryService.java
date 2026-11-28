package loanwise.service;

import loanwise.config.DatabaseConnection;
import loanwise.model.ApplicationHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides append-only JDBC operations for the `application_history` audit table.
 */
public class ApplicationHistoryService {
    private static final String SELECT_COLUMNS =
            "history_id, application_id, action_description, previous_status, new_status, action_timestamp";

    private static final String INSERT_SQL =
            "INSERT INTO application_history (application_id, action_description, "
            + "previous_status, new_status, action_timestamp) VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM application_history WHERE history_id = ?";

    private static final String SELECT_BY_APPLICATION_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM application_history WHERE application_id = ? "
            + "ORDER BY action_timestamp ASC, history_id ASC";

    private static final String SELECT_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM application_history ORDER BY history_id ASC";

    /**
     * Appends a new application history record and populates its generated historyId.
     */
    public long addApplicationHistory(ApplicationHistory history) throws SQLException {
        validateOrThrow(history);
        try (Connection conn = DatabaseConnection.getConnection()) {
            JdbcHelper.ensureApplicationExists(conn, history.getApplicationId());
            try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setLong(1, history.getApplicationId());
                stmt.setString(2, history.getActionDescription().trim());

                String prev = history.getPreviousStatus();
                if (prev == null || prev.trim().isEmpty()) {
                    stmt.setNull(3, Types.VARCHAR);
                } else {
                    stmt.setString(3, prev.trim());
                }

                stmt.setString(4, history.getNewStatus().trim());

                LocalDateTime actionTs = history.getActionTimestamp() != null
                        ? history.getActionTimestamp()
                        : LocalDateTime.now();
                history.setActionTimestamp(actionTs);
                stmt.setTimestamp(5, Timestamp.valueOf(actionTs));

                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Inserting application history failed; no rows affected.");
                }
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        long generatedId = keys.getLong(1);
                        history.setHistoryId(generatedId);
                        return generatedId;
                    }
                    throw new SQLException("Inserting application history failed; no generated ID returned.");
                }
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("adding application history", ex);
        }
    }

    /**
     * Retrieves a single history entry by primary key.
     */
    public ApplicationHistory getApplicationHistoryById(long historyId) throws SQLException {
        if (historyId <= 0) {
            return null;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setLong(1, historyId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("fetching application history by ID", ex);
        }
    }

    /**
     * Retrieves all history entries for a specific loan application chronologically.
     */
    public List<ApplicationHistory> getHistoryByApplicationId(long applicationId) throws SQLException {
        List<ApplicationHistory> entries = new ArrayList<>();
        if (applicationId <= 0) {
            return entries;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_APPLICATION_ID_SQL)) {
            stmt.setLong(1, applicationId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(mapRow(rs));
                }
            }
            return entries;
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("fetching application history by application ID", ex);
        }
    }

    /**
     * Retrieves all application history entries ordered by history_id ascending.
     */
    public List<ApplicationHistory> getAllApplicationHistory() throws SQLException {
        List<ApplicationHistory> entries = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                entries.add(mapRow(rs));
            }
            return entries;
        } catch (SQLException ex) {
            throw JdbcHelper.sanitizeSqlException("listing application history", ex);
        }
    }

    private void validateOrThrow(ApplicationHistory history) {
        List<String> errors = new ArrayList<>();
        if (history == null) {
            throw new IllegalArgumentException("ApplicationHistory cannot be null.");
        }
        if (history.getApplicationId() <= 0) {
            errors.add("applicationId must be greater than 0.");
        }
        ValidationHelper.requireNonBlank(history.getActionDescription(), "actionDescription", errors);
        ValidationHelper.requireNonBlank(history.getNewStatus(), "newStatus", errors);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid application history: " + String.join(" ", errors));
        }
    }

    private ApplicationHistory mapRow(ResultSet rs) throws SQLException {
        ApplicationHistory h = new ApplicationHistory();
        h.setHistoryId(rs.getLong("history_id"));
        h.setApplicationId(rs.getLong("application_id"));
        h.setActionDescription(rs.getString("action_description"));
        h.setPreviousStatus(rs.getString("previous_status"));
        h.setNewStatus(rs.getString("new_status"));
        h.setActionTimestamp(JdbcHelper.toLocalDateTime(rs.getTimestamp("action_timestamp")));
        return h;
    }
}
