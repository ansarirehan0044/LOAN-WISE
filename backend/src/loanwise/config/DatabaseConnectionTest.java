package loanwise.config;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Standalone test for verifying MySQL JDBC connectivity via DatabaseConnection.
 */
public class DatabaseConnectionTest {
    public static void main(String[] args) {
        Connection openedConnection = null;
        try (Connection connection = DatabaseConnection.getConnection()) {
            openedConnection = connection;
            if (connection != null && connection.isValid(5)) {
                System.out.println("MySQL JDBC Connection Successful!");
                System.out.println("Database Name: " + connection.getCatalog());
            } else {
                System.out.println("MySQL JDBC Connection check failed: connection is not valid.");
            }
        } catch (SQLException ex) {
            System.err.println("MySQL JDBC Connection Failed: " + ex.getMessage());
            System.err.println("SQLState: " + ex.getSQLState());
            System.err.println("ErrorCode: " + ex.getErrorCode());
        }

        if (openedConnection != null) {
            try {
                System.out.println("Connection Closed: " + openedConnection.isClosed());
            } catch (SQLException ex) {
                System.err.println("Unable to verify connection close state. SQLState: " + ex.getSQLState());
            }
        }
    }
}
