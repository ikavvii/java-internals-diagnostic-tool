package com.javainternals.diagnostic.core;

import java.io.Serializable;

/**
 * A snapshot of JVM heap memory statistics captured at a single point in time.
 *
 * <p>Values are obtained from {@link Runtime#getRuntime()} and represent the
 * state of the JVM heap at the moment {@link #capture()} is called.  All sizes
 * are expressed in bytes.
 *
 * <p>This class implements {@link Serializable} so that memory snapshots can be
 * embedded inside a {@link ClassReport} and persisted to disk via
 * {@link com.javainternals.diagnostic.core.SerializationManager}.
 *
 * <p>Typical usage:
 * <pre>{@code
 * JVMMemoryStats stats = new JVMMemoryStats();
 * stats.capture();
 * System.out.println("Used: " + stats.getUsedMemory() + " bytes");
 * }</pre>
 *
 * @see com.javainternals.diagnostic.core.ReflectionEngine#getJVMMemoryStats()
 * @see com.javainternals.diagnostic.util.MemoryUtil#formatBytes(long)
 */
public class JVMMemoryStats implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Total amount of memory currently allocated by the JVM (in bytes). */
    private long totalMemory;

    /** Amount of free memory within the currently allocated JVM heap (in bytes). */
    private long freeMemory;

    /**
     * Maximum amount of memory the JVM will attempt to use (in bytes).
     * Corresponds to the {@code -Xmx} JVM flag.
     */
    private long maxMemory;

    /**
     * Amount of memory currently in use by the application (in bytes).
     * Calculated as {@code totalMemory - freeMemory}.
     */
    private long usedMemory;

    /**
     * Captures the current JVM heap statistics from {@link Runtime#getRuntime()}.
     *
     * <p>This method overwrites any previously captured values.  Call it each
     * time a fresh snapshot is required.
     */
    public void capture() {
        Runtime rt = Runtime.getRuntime();
        totalMemory = rt.totalMemory();
        freeMemory = rt.freeMemory();
        maxMemory = rt.maxMemory();
        usedMemory = totalMemory - freeMemory;
    }

    /**
     * Returns the total amount of memory currently allocated to the JVM heap.
     *
     * @return total heap memory in bytes
     */
    public long getTotalMemory() { return totalMemory; }

    /**
     * Returns the amount of free (unused) memory within the currently allocated heap.
     *
     * @return free heap memory in bytes
     */
    public long getFreeMemory() { return freeMemory; }

    /**
     * Returns the maximum amount of memory the JVM will attempt to use.
     *
     * @return maximum heap memory in bytes, or {@link Long#MAX_VALUE} if unlimited
     */
    public long getMaxMemory() { return maxMemory; }

    /**
     * Returns the amount of heap memory currently consumed by live objects.
     *
     * <p>This is a derived value equal to {@code totalMemory - freeMemory}.
     *
     * @return used heap memory in bytes
     */
    public long getUsedMemory() { return usedMemory; }
}
