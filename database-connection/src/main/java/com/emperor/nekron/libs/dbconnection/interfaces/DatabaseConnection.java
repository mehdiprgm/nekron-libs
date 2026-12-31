package com.emperor.nekron.libs.dbconnection.interfaces;

import com.emperor.nekron.libs.dbconnection.records.ConnectionResult;

public interface DatabaseConnection {

    /**
     * Generates the JDBC connection string for the configured database file.
     *
     * @return the JDBC connection string
     */
    String generateConnectionString();

    /**
     * Attempts to connect to the SQLite database.
     * <p>
     * On success, the result contains the active connection and a success message.
     * On failure, the result contains a {@code null} connection and the error message.
     *
     * @return the result of the connection attempt
     */
    ConnectionResult connect();
}
