package com.emperor.nekron.libs.system.hardware;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

/**
 * Provides access to the screen devices available on the current system.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
public class ScreenMonitor {

    /**
     * Returns a list of all screen devices currently available on the system.
     *
     * @return a list containing every graphics device (monitor) detected by the system
     */
    public static List<GraphicsDevice> getDevices() {
        return Arrays.stream(
                        GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices())
                .toList();
    }
}