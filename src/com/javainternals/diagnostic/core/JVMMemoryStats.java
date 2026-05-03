package com.javainternals.diagnostic.core;

import java.io.Serializable;

public class JVMMemoryStats implements Serializable {
    private static final long serialVersionUID = 1L;
    private long totalMemory;
    private long freeMemory;
    private long maxMemory;
    private long usedMemory;

    public void capture() {
        Runtime rt = Runtime.getRuntime();
        totalMemory = rt.totalMemory();
        freeMemory = rt.freeMemory();
        maxMemory = rt.maxMemory();
        usedMemory = totalMemory - freeMemory;
    }

    public long getTotalMemory() { return totalMemory; }
    public long getFreeMemory() { return freeMemory; }
    public long getMaxMemory() { return maxMemory; }
    public long getUsedMemory() { return usedMemory; }
}
