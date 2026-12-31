package com.emperor.nekron.libs.unitconverter.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Represents data size units and provides conversion between each unit and bytes.
 * <p>
 * Supports both decimal units (KB, MB, GB, TB) and binary units (KiB, MiB, GiB, TiB).
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
@Getter
@AllArgsConstructor
public enum Unit {
    BYTE(1),

    KB(1000),
    MB(1000L * 1000),
    GB(1000L * 1000 * 1000),
    TB(1000L * 1000 * 1000 * 1000),

    KIB(1024),
    MIB(1024L * 1024),
    GIB(1024L * 1024 * 1024),
    TIB(1024L * 1024 * 1024 * 1024);

    private final long bytes;

    /**
     * Converts the given value from this unit to bytes.
     *
     * @param value the value in this unit
     * @return the equivalent value in bytes
     */
    public long toBytes(long value) {
        return value * bytes;
    }

    /**
     * Converts the given byte value to this unit.
     *
     * @param bytes the value in bytes
     * @return the equivalent value in this unit
     */
    public double fromBytes(long bytes) {
        return (double) bytes / this.bytes;
    }
}