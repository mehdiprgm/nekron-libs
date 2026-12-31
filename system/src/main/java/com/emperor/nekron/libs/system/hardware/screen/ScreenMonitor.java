package com.emperor.nekron.libs.system.hardware.screen;

import com.emperor.nekron.libs.system.hardware.screen.records.ScreenResolution;
import com.emperor.nekron.libs.system.hardware.screen.exceptions.NoMonitorFoundException;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

/**
 * Provides access to the screen devices available on the current system.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 2.0
 * @since 21
 */
public class ScreenMonitor {

    /**
     * Returns a list of all screen devices currently available on the system.
     *
     * @return a list containing every graphics device (monitor) detected by the system
     */
    public static List<GraphicsDevice> getDevices() {
        return Arrays.stream(GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()).toList();
    }

    /**
     * Returns the resolution of the primary screen.
     *
     * @return the screen resolution
     * @throws NoMonitorFoundException if no monitor display is found in the system
     */
    public static ScreenResolution getResolution() {
        GraphicsDevice[] monitors = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        if (monitors.length == 0) {
            throw new NoMonitorFoundException("No monitor display found in your system.");
        }

        DisplayMode displayMode = monitors[0].getDisplayMode();
        return new ScreenResolution(displayMode.getWidth(), displayMode.getHeight());
    }
}