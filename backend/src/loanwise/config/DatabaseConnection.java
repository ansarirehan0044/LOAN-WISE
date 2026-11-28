package loanwise.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

/**
 * Provides JDBC connections to the LoanWise MySQL 8 database using environment variables.
 * Reads LOANWISE_DB_URL, LOANWISE_DB_USER, and LOANWISE_DB_PASSWORD (with optional local .env fallback).
 */
public final class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/loanwise";
    private static final String DEFAULT_USER = "root";

    private DatabaseConnection() {
    }

    /**
     * Opens and returns a new JDBC Connection to the loanwise database.
     *
     * @return active JDBC Connection
     * @throws SQLException if credentials are missing or the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        String url = resolveConfig("LOANWISE_DB_URL", DEFAULT_URL);
        String user = resolveConfig("LOANWISE_DB_USER", DEFAULT_USER);
        String password = resolveConfig("LOANWISE_DB_PASSWORD", null);

        if (password == null) {
            throw new SQLException(
                    "Database password is not configured. Set the LOANWISE_DB_PASSWORD environment variable.",
                    "28000"
            );
        }

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException ex) {
            throw new SQLException(
                    "Unable to establish JDBC connection to database 'loanwise'.",
                    ex.getSQLState(),
                    ex.getErrorCode(),
                    ex
            );
        }
    }

    private static String resolveConfig(String key, String defaultValue) {
        String envVal = System.getenv(key);
        if (envVal != null && !envVal.isEmpty()) {
            return envVal;
        }
        String fileVal = readFromDotEnv(key);
        if (fileVal != null) {
            return fileVal;
        }
        return defaultValue;
    }

    private static String readFromDotEnv(String key) {
        Path[] candidates = {
                Paths.get(".env"),
                Paths.get("backend", ".env")
        };
        for (Path path : candidates) {
            if (!Files.isRegularFile(path)) {
                continue;
            }
            try {
                List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
                for (String raw : lines) {
                    String line = raw.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    int eq = line.indexOf('=');
                    if (eq <= 0) {
                        continue;
                    }
                    String k = line.substring(0, eq).trim();
                    if (k.equals(key)) {
                        String v = line.substring(eq + 1).trim();
                        if ((v.startsWith("\"") && v.endsWith("\""))
                                || (v.startsWith("'") && v.endsWith("'"))) {
                            v = v.substring(1, v.length() - 1);
                        }
                        return v;
                    }
                }
            } catch (IOException ignored) {
                // Ignore unreadable local .env file and continue fallback
            }
        }
        return null;
    }
}
