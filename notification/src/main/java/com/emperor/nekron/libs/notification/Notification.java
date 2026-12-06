package com.emperor.nekron.libs.notification;

import com.emperor.nekron.libs.notification.enums.NotificationIcon;
import com.emperor.nekron.libs.notification.enums.NotificationType;
import lombok.Builder;
import lombok.Getter;
import org.freedesktop.dbus.connections.impl.DBusConnection;
import org.freedesktop.dbus.connections.impl.DBusConnectionBuilder;
import org.freedesktop.dbus.exceptions.DBusException;
import org.freedesktop.dbus.types.UInt32;
import org.freedesktop.dbus.types.Variant;

import java.awt.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides system tray notification capabilities for desktop applications.
 * <p>
 * This class allows displaying popup notifications through the system tray
 * with customizable title, message, icon, and duration. Notifications are
 * displayed using the native system tray functionality and automatically
 * removed after the specified hold duration.
 * If you want to remove notification log use below command.
 * -Dorg.slf4j.simpleLogger.defaultLogLevel=warn
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 3.0
 * @since 21
 */
@Builder(builderMethodName = "internalBuilder")
@Getter
public class Notification {
    private int notificationId;
    private int expireTimeout;

    private String title;
    private String summary;

    private String message;

    private NotificationIcon notificationIcon;
    private NotificationType notificationType;

    /**
     * Builder class for constructing instances of {@code Notification}.
     * Provides a fluent API to configure the notification properties such as
     * title, summary, message, icon, type, and timing settings before creating
     * the notification object.
     */
    public static class NotificationBuilder {
    }

    /**
     * Creates a new builder for a notification with the required fields pre-filled.
     * This is a convenience entry point that requires the mandatory notification
     * properties (title, summary, message, and icon) to be provided up front.
     * The remaining optional properties can be set through the returned builder.
     *
     * @param title            the title of the notification
     * @param summary          the short summary text of the notification
     * @param message          the main body message of the notification
     * @param notificationIcon the icon to display with the notification
     * @return a builder pre-configured with the given values
     */
    public static NotificationBuilder builder(String title, String summary, String message, NotificationIcon notificationIcon) {
        return internalBuilder().title(title).summary(summary).message(message).notificationIcon(notificationIcon);
    }

    /**
     * Displays the notification using the desktop notification service and
     * returns the identifier assigned to it by the system.
     * The notification is delivered over the session D-Bus connection using
     * the freedesktop notification specification, and the connection is closed
     * once the notification has been dispatched.
     *
     * @return the unique identifier of the displayed notification
     * @throws DBusException if a D-Bus communication error occurs
     * @throws IOException   if an I/O error occurs while dispatching the notification
     */
    public int show() throws DBusException, IOException {
        DBusConnection connection = DBusConnectionBuilder.forSessionBus().build();
        NotificationService notification = connection.getRemoteObject(
                "org.freedesktop.Notifications",
                "/org/freedesktop/Notifications",
                NotificationService.class
        );

        Map<String, Variant<?>> hints;
        if (notificationType != null) {
            hints = Map.of("category", new Variant<>(notificationType.getValue()));
        } else {
            hints = new HashMap<>();
        }

        UInt32 notificationId = notification.Notify(title, new UInt32(this.notificationId), notificationIcon.getValue(),
                message, summary, List.of(),
                hints, expireTimeout
        );

        connection.close();
        return notificationId.intValue();
    }
}