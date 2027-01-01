package com.emperor.nekron.libs.preferences.exception;

import java.io.IOException;

/**
 * A runtime exception thrown when loading preferences fails due to an underlying
 * I/O error.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 25
 */
public final class PreferencesLoadException extends RuntimeException {
    /**
     * Creates a new exception wrapping the given I/O cause.
     *
     * @param cause the underlying I/O error that caused the failure
     */
    public PreferencesLoadException(IOException cause) {
        super(cause);
    }

    /**
     * Returns the underlying I/O error that caused this exception.
     *
     * @return the I/O cause of this exception
     */
    @Override
    public synchronized IOException getCause() {
        return (IOException) super.getCause();
    }
}