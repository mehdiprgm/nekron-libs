package com.emperor.nekron.libs.file.enums;

/**
 * Specifies which component of a file timestamp should be retrieved.
 * Used to extract date or time portions from modification, access, or creation times.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
public enum FileTimeOption {
    MODIFY_DATE, MODIFY_TIME, ACCESS_DATE, ACCESS_TIME, CREATE_DATE, CREATE_TIME
}