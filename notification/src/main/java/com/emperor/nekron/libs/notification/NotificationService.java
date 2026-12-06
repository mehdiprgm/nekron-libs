package com.emperor.nekron.libs.notification;

import org.freedesktop.dbus.annotations.DBusInterfaceName;
import org.freedesktop.dbus.interfaces.DBusInterface;
import org.freedesktop.dbus.types.UInt32;
import org.freedesktop.dbus.types.Variant;

import java.util.List;
import java.util.Map;

/**
 * D-Bus interface for interacting with the desktop notification service.
 * <p>
 * This interface maps to the freedesktop.org notification specification and
 * exposes the operations required to dispatch desktop notifications over the
 * session bus. It is intended to be used as a remote interface via a D-Bus
 * connection and is bound to the well-known service name
 * {@code org.freedesktop.Notifications}.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
@DBusInterfaceName("org.freedesktop.Notifications")
public interface NotificationService extends DBusInterface {
    /**
     * Sends a notification request to the desktop notification service.
     * The returned identifier can be used to reference the notification
     * in subsequent operations, for example to replace or update it.
     *
     * @param appName       the name of the application sending the notification
     * @param replacesId    the identifier of a previous notification to replace,
     *                      or zero to create a new notification
     * @param appIcon       the icon name or path to display for the application
     * @param summary       the short summary text of the notification
     * @param body          the main body text of the notification
     * @param actions       the list of action identifiers available on the notification
     * @param hints         additional hints controlling the behavior and appearance of the notification
     * @param expireTimeout the time in milliseconds before the notification expires
     * @return the unique identifier assigned to the notification by the service
     */
    UInt32 Notify(String appName, UInt32 replacesId, String appIcon,
                  String summary, String body, List<String> actions,
                  Map<String, Variant<?>> hints, int expireTimeout
    );
}