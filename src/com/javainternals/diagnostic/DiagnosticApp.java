package com.javainternals.diagnostic;

import javax.swing.*;

/**
 * Entry point for the Java Internals Diagnostic Tool application.
 *
 * <p>This class bootstraps the application by:
 * <ol>
 *   <li>Setting the platform-native Swing {@link javax.swing.LookAndFeel} before any
 *       Swing classes are initialised (via a static initialiser block).</li>
 *   <li>Attempting to load the optional JNI native library ({@code NativeMemory})
 *       for native memory statistics.</li>
 *   <li>Launching {@link com.javainternals.diagnostic.gui.DiagnosticGUI} on the
 *       Swing Event Dispatch Thread (EDT).</li>
 * </ol>
 *
 * <p>If the native library cannot be found the application still starts normally;
 * only the JNI-backed memory features will be unavailable.
 *
 * @see com.javainternals.diagnostic.gui.DiagnosticGUI
 * @see com.javainternals.diagnostic.core.ReflectionEngine
 */
public class DiagnosticApp {

    /**
     * Static initialiser that applies the system (platform-native) Swing
     * {@link javax.swing.LookAndFeel} before any Swing component is created.
     *
     * <p>This <em>must</em> be done before the first Swing class is loaded, which is
     * why it lives in a {@code static} block rather than inside {@link #main}.
     */
    static {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system LookAndFeel: " + e.getMessage());
        }
    }

    /**
     * Application entry point.
     *
     * <p>Resolves the correct native-library filename for the current operating system,
     * attempts to load it via {@link System#loadLibrary(String)}, and then schedules the
     * creation of the main GUI window on the Swing EDT using
     * {@link SwingUtilities#invokeLater(Runnable)}.
     *
     * <p>Supported native-library filenames:
     * <ul>
     *   <li>Windows: {@code NativeMemory.dll}</li>
     *   <li>macOS:   {@code libNativeMemory.dylib}</li>
     *   <li>Linux:   {@code libNativeMemory.so}</li>
     * </ul>
     *
     * @param args command-line arguments (currently unused)
     */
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
