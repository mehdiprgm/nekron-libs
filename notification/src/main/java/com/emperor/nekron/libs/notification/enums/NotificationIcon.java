package com.emperor.nekron.libs.notification.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * Enumeration of standard notification icons used in notification dialogs.
 * Each constant represents a predefined icon type, identified by its
 * corresponding theme name.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
@Getter
@AllArgsConstructor
@ToString
public enum NotificationIcon {
    INFORMATION("dialog-information"),
    WARNING("dialog-warning"),
    ERROR("dialog-error"),
    QUESTION("dialog-question"),
    PASSWORD("dialog-password"),
    POSITIVE("dialog-positive");

    private final String value;
}