package com.emperor.nekron.libs.dbconnection;

import com.emperor.nekron.libs.dbconnection.interfaces.DatabaseConnection;
import com.emperor.nekron.libs.dbconnection.records.ConnectionResult;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages a SQLite database connection for a given file path.
 * <p>
 * Provides connection string generation, connecting to the database,
 * and checking the current connection state.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 2.0
 * @since 21
 */
@Data
@AllArgsConstructor
public class SqliteConnection implements DatabaseConnection {
    private String filePath;

    @Override
    public String generateConnectionString() {
        return "jdbc:sqlite:%s".formatted(Paths.get(filePath).toAbsolutePath());
    }

    @Override
    public ConnectionResult connect() {
        try {
            Class.forName("org.sqlite.JDBC");

            Connection connection = DriverManager.getConnection(generateConnectionString());
            return new ConnectionResult(true, connection, "Database connected successfully.");
        } catch (SQLException | ClassNotFoundException ex) {
            return new ConnectionResult(false, null, ex.getMessage());
        }
    }
}