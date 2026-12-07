package com.emperor.nekron.libs.terminal.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Represents predefined message types with their associated terminal colors.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
@AllArgsConstructor
@Getter
public enum MessageType {
    ERROR("\u001b[0;91m"),
    WARNING("\u001b[0;93m"),
    SUCCESS("\u001b[0;92m"),
    INFORMATION("\u001b[0;96m");

    private final String color;
}