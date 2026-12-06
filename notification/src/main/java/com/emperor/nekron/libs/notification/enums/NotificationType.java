package com.emperor.nekron.libs.notification.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * Represents the standard notification categories defined by
 * the Freedesktop Desktop Notifications Specification.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
@Getter
@AllArgsConstructor
@ToString
public enum NotificationType {

    CALL("call"),
    CALL_ENDED("call.ended"),
    CALL_INCOMING("call.incoming"),
    CALL_UNANSWERED("call.unanswered"),

    DEVICE("device"),
    DEVICE_ADDED("device.added"),
    DEVICE_ERROR("device.error"),
    DEVICE_REMOVED("device.removed"),

    EMAIL("email"),
    EMAIL_ARRIVED("email.arrived"),
    EMAIL_BOUNCED("email.bounced"),

    IM("im"),
    IM_ERROR("im.error"),
    IM_RECEIVED("im.received"),

    NETWORK("network"),
    NETWORK_CONNECTED("network.connected"),
    NETWORK_DISCONNECTED("network.disconnected"),
    NETWORK_ERROR("network.error"),

    PRESENCE("presence"),
    PRESENCE_OFFLINE("presence.offline"),
    PRESENCE_ONLINE("presence.online"),

    TRANSFER("transfer"),
    TRANSFER_COMPLETE("transfer.complete"),
    TRANSFER_ERROR("transfer.error");

    private final String value;
}