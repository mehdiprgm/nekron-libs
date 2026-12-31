package com.emperor.nekron.libs.dbconnection;

import com.emperor.nekron.libs.dbconnection.interfaces.DatabaseConnection;
import com.emperor.nekron.libs.dbconnection.records.ConnectionResult;
import lombok.Builder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Builder
public class MariaDbConnection implements DatabaseConnection {
    @Builder.Default
    private String server = "localhost";

    private String databaseName;

    private String username;
    private String password;

    @Builder.Default
    private int portNumber = 3306;

    @Override
    public String generateConnectionString() {
        return "jdbc:mariadb://%s:%d/%s".formatted(server, portNumber, databaseName);
    }

    @Override
    public ConnectionResult connect() {
        try {
            Connection connection = DriverManager.getConnection(
                    generateConnectionString(),
                    username,
                    password
            );

            return new ConnectionResult(true, connection, "Database connected successfully.");
        } catch (SQLException ex) {
            return new ConnectionResult(false, null, ex.getMessage());
        }
    }
}
