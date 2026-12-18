package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the SQLite HRIS database.
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:database/hris.db";

    /**
     * Opens and returns a connection to the SQLite database.
     *
     * @return a JDBC Connection to database/hris.db
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
