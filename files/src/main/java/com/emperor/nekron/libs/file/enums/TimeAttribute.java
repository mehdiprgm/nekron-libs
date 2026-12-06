package com.emperor.nekron.libs.file.enums;

/**
 * Specifies which timestamp attribute to retrieve from a filesystem entry.
 * Used internally for selecting the appropriate time attribute.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
public enum TimeAttribute {
    MODIFY, CREATE, ACCESS
}