package com.javainternals.diagnostic.core;

import com.javainternals.diagnostic.exceptions.InvalidClassNameException;
import com.javainternals.diagnostic.util.MemoryUtil;
import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * Core engine that exposes JVM introspection capabilities through the Java
 * Reflection API and, optionally, a JNI native library.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Loading the platform-specific JNI native library ({@code NativeMemory})
 *       once, via a {@code static} initialiser.</li>
 *   <li>Delegating to the native layer for low-level memory statistics via
 *       {@link #getNativeMemoryStats()}.</li>
 *   <li>Using {@link Class#forName(String)} together with the Reflection API to
 *       produce a {@link ClassReport} for any class visible on the classpath.</li>
 *   <li>Capturing a JVM heap snapshot via {@link #getJVMMemoryStats()}.</li>
 * </ul>
 *
 * <p>If the native library is unavailable, the JNI methods degrade gracefully and
 * all pure-Java features remain fully functional.
 *
 * @see ClassReport
 * @see JVMMemoryStats
 * @see com.javainternals.diagnostic.exceptions.InvalidClassNameException
 */
public class ReflectionEngine {

    /*
     * Attempt to load the JNI native library as early as possible so that
     * any UnsatisfiedLinkError is surfaced at class-load time rather than
     * at the first method invocation.
     */
    static {
        loadNativeLibrary();
    }

    /**
     * Resolves the correct native-library name for the current operating system
     * and loads it via {@link System#loadLibrary(String)}.
     *
     * <p>If the library cannot be found (e.g. when running on a platform without
     * the pre-built binary) the error is logged to {@code stderr} and execution
     * continues; only JNI-backed features will be unavailable.
     */
    private static void loadNativeLibrary() {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            String libName;
            if (os.contains("win")) {
                libName = "NativeMemory.dll";
            } else if (os.contains("mac")) {
                libName = "libNativeMemory.dylib";
            } else {
                libName = "libNativeMemory.so";
            }
            // Try loading from java.library.path (where run.bat puts the DLL)
            System.loadLibrary(libName.replaceAll("\\.(dll|so|dylib)$", ""));
        } catch (UnsatisfiedLinkError e) {
            System.err.println("JNI native library not loaded: " + e.getMessage());
        }
    }

    /**
     * Returns native-layer memory statistics obtained via JNI.
     *
     * <p>If the native library was not loaded successfully, a human-readable
     * fallback message is returned instead of throwing an exception.
     *
     * @return a non-{@code null} string describing native memory usage, or a
     *         message indicating that JNI is unavailable on this platform
     */
    public String getNativeMemoryStats() {
        try {
            return getNativeMemoryStats0();
        } catch (UnsatisfiedLinkError e) {
            return "JNI not available on this platform.";
        }
    }

    /**
     * Native (JNI) implementation that queries OS-level memory statistics.
     *
     * <p>Implemented in {@code native/NativeMemory.c} and compiled into the
     * platform-specific shared library ({@code libNativeMemory.so},
     * {@code NativeMemory.dll}, or {@code libNativeMemory.dylib}).
     *
     * @return a string containing native memory information
     */
    private native String getNativeMemoryStats0();

    /**
     * Uses the Java Reflection API to inspect the named class and build a
     * {@link ClassReport} containing its declared constructors, fields, and methods.
     *
     * <p>The class is located using {@link Class#forName(String)} with the context
     * class loader, so it must be present on the application classpath (or be a
     * standard JDK class).
     *
     * @param className the fully-qualified binary name of the class to analyse,
     *                  e.g. {@code "java.util.ArrayList"} or
     *                  {@code "com.example.MyClass"}
     * @return a populated {@link ClassReport} for the given class
     * @throws InvalidClassNameException if the class cannot be found on the
     *                                   classpath or if {@code className} is
     *                                   {@code null} / malformed
     */
    public ClassReport analyzeClass(String className) throws InvalidClassNameException {
        ClassReport report = new ClassReport();
        try {
            Class<?> clazz = Class.forName(className);
            report.setClassName(clazz.getName());

            Constructor<?>[] ctors = clazz.getDeclaredConstructors();
            ArrayList<String> ctorList = report.getConstructors();
            for (Constructor<?> c : ctors) {
                ctorList.add(c.toString());
            }

            Field[] fields = clazz.getDeclaredFields();
            ArrayList<String> fieldList = report.getFields();
            for (Field f : fields) {
                fieldList.add(f.toString());
            }

            Method[] methods = clazz.getDeclaredMethods();
            ArrayList<String> methodList = report.getMethods();
            for (Method m : methods) {
                methodList.add(m.toString());
            }

        } catch (ClassNotFoundException e) {
            throw new InvalidClassNameException("Class not found: " + className, e);
        }
        return report;
    }

    /**
     * Captures and returns a fresh snapshot of the current JVM heap memory usage.
     *
     * <p>Each call creates a new {@link JVMMemoryStats} instance and immediately
     * invokes {@link JVMMemoryStats#capture()} on it, so the returned object always
     * reflects the state of the heap at the time this method is called.
     *
     * @return a {@link JVMMemoryStats} instance populated with the current heap stats
     */
    public JVMMemoryStats getJVMMemoryStats() {
        JVMMemoryStats stats = new JVMMemoryStats();
        stats.capture();
        return stats;
    }
}
