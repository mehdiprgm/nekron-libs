package com.emperor.nekron.libs.file.enums;

/**
 * Specifies the type of file system entry for filtering operations.
 * Used to distinguish between regular files and directories during
 * existence checks, listing, and walking operations.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
public enum FileType {
    FILE,
    DIRECTORY,
    ANY
}