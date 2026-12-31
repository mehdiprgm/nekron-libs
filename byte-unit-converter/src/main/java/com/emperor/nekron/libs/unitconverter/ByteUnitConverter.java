package com.emperor.nekron.libs.unitconverter;

import com.emperor.nekron.libs.unitconverter.enums.Unit;

/**
 * Provides utility methods for converting byte-based data sizes and formatting
 * byte values into human-readable strings.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
public class ByteUnitConverter {

    /**
     * Converts a value from one data size unit to another.
     *
     * @param value the value to convert
     * @param from  the unit of the given value
     * @param to    the unit to convert to
     * @return the converted value in the target unit
     */
    public static double convert(double value, Unit from, Unit to) {
        long bytes = (long) (value * from.getBytes());
        return to.fromBytes(bytes);
    }

    /**
     * Formats a byte value into a human-readable string using binary units
     * (B, KB, MB, GB, TB).
     *
     * @param input the byte value to format
     * @return the formatted human-readable string
     * @throws RuntimeException if the input is less than zero
     */
    public static String makeReadable(double input) {
        if (input < 0) {
            throw new RuntimeException("input can't be less than zero");
        }

        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;

        while (input >= 1024 && unitIndex < units.length - 1) {
            input /= 1024;
            unitIndex++;
        }

        return String.format("%.2f %s", input, units[unitIndex]);
    }
}