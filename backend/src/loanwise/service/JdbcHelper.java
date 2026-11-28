package loanwise.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Package-private JDBC helper utilities shared by LoanWise service classes.
 */
final class JdbcHelper {
    private static final String CHECK_APPLICATION_SQL =
            "SELECT 1 FROM loan_applications WHERE application_id = ?";

    private JdbcHelper() {
    }

    static void ensureApplicationExists(Connection conn, long applicationId) throws SQLException {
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

    static BigDecimal nonNullDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }

    static SQLException sanitizeSqlException(String action, SQLException ex) {
        return new SQLException(
                "Database error while " + action + " (SQLState: " + ex.getSQLState()
                        + ", ErrorCode: " + ex.getErrorCode() + ").",
                ex.getSQLState(),
                ex.getErrorCode(),
                ex
        );
    }
}
