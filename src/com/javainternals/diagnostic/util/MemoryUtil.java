package com.javainternals.diagnostic.util;

public class MemoryUtil {
    private static final String[] UNITS = {"B", "KB", "MB", "GB", "TB"};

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
