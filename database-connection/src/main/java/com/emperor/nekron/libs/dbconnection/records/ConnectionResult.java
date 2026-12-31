package com.emperor.nekron.libs.dbconnection.records;

import java.sql.Connection;

/**
 * Represents the result of a database connection attempt.
 *
 * @param connection the established connection, or {@code null} if the attempt failed
 * @param message    a message describing the result
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
public record ConnectionResult(boolean isConnected, Connection connection, String message) {}