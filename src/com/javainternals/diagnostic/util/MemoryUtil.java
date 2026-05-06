package com.javainternals.diagnostic.util;

/**
 * Utility class providing helper methods for formatting byte counts into
 * human-readable strings.
 *
 * <p>This is a stateless utility class and cannot be instantiated; all methods
 * are {@code static}.
 *
 * <p>Example:
 * <pre>{@code
 * MemoryUtil.formatBytes(0)          // "0 B"
 * MemoryUtil.formatBytes(1024)       // "1.00 KB"
 * MemoryUtil.formatBytes(1_048_576)  // "1.00 MB"
 * }</pre>
 */
public class MemoryUtil {

    /**
     * Ordered array of SI-style binary unit suffixes used by {@link #formatBytes(long)}.
     * Each step represents a factor of 1 024.
     */
    private static final String[] UNITS = {"B", "KB", "MB", "GB", "TB"};

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private MemoryUtil() {
        throw new UnsupportedOperationException("MemoryUtil is a utility class");
    }

    /**
     * Converts a raw byte count into a human-readable string with an appropriate
     * binary unit suffix (B, KB, MB, GB, or TB), rounded to two decimal places.
     *
     * <p>The conversion uses 1 024 as the divisor at each step (i.e. 1 KB = 1 024 B,
     * 1 MB = 1 024 KB, etc.).
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code formatBytes(0)}         → {@code "0 B"}</li>
     *   <li>{@code formatBytes(512)}        → {@code "512.00 B"}</li>
     *   <li>{@code formatBytes(2048)}       → {@code "2.00 KB"}</li>
     *   <li>{@code formatBytes(1073741824)} → {@code "1.00 GB"}</li>
     * </ul>
     *
     * @param bytes the number of bytes to format; values ≤ 0 are treated as zero
     * @return a non-{@code null} formatted string such as {@code "3.14 MB"}
     */
    public static String formatBytes(long bytes) {
        if (bytes <= 0) return "0 B";
        int unitIndex = 0;
        double size = bytes;
        while (size >= 1024 && unitIndex < UNITS.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        return String.format("%.2f %s", size, UNITS[unitIndex]);
    }
}
