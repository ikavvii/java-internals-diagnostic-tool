package com.javainternals.diagnostic.core;

import com.javainternals.diagnostic.exceptions.InvalidClassNameException;
import com.javainternals.diagnostic.util.MemoryUtil;
import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class ReflectionEngine {
    static {
        loadNativeLibrary();
    }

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

    public String getNativeMemoryStats() {
        try {
            return getNativeMemoryStats0();
        } catch (UnsatisfiedLinkError e) {
            return "JNI not available on this platform.";
        }
    }

    private native String getNativeMemoryStats0();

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

    public JVMMemoryStats getJVMMemoryStats() {
        JVMMemoryStats stats = new JVMMemoryStats();
        stats.capture();
        return stats;
    }
}
