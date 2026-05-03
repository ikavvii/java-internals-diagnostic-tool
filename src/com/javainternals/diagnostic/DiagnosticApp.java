package com.javainternals.diagnostic;

import javax.swing.*;

public class DiagnosticApp {
    // CRITICAL: Set LookAndFeel BEFORE any Swing class loads
    static {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system LookAndFeel: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Load native library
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
            System.loadLibrary(libName.replaceAll("\\.(dll|so|dylib)$", ""));
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Warning: Native library not loaded. JNI features will be unavailable.");
        }

        // Create and show GUI on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                new com.javainternals.diagnostic.gui.DiagnosticGUI();
            } catch (Exception e) {
                System.err.println("Failed to launch GUI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
