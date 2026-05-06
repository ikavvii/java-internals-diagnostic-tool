package com.javainternals.diagnostic.exceptions;

/**
 * Base checked exception for all failures that originate within the Java Internals
 * Diagnostic Tool.
 *
 * <p>All tool-specific exceptions extend this class, allowing callers to catch either
 * a concrete subclass for fine-grained handling or this base class to handle any
 * diagnostic-tool failure with a single {@code catch} block.
 *
 * <p>Subclasses include:
 * <ul>
 *   <li>{@link InvalidClassNameException} – thrown when a class cannot be located on
 *       the classpath.</li>
 *   <li>{@link SerializationFailedException} – thrown when a {@link
 *       com.javainternals.diagnostic.core.ClassReport} cannot be saved or loaded.</li>
 * </ul>
 */
public class DiagnosticToolException extends Exception {

    /**
     * Constructs a new {@code DiagnosticToolException} with the specified detail message.
     *
     * @param msg a human-readable description of the failure; may be {@code null}
     */
    public DiagnosticToolException(String msg) { super(msg); }

    /**
     * Constructs a new {@code DiagnosticToolException} with the specified detail message
     * and a cause that triggered this exception.
     *
     * @param msg   a human-readable description of the failure; may be {@code null}
     * @param cause the underlying exception that caused this failure; may be {@code null}
     */
    public DiagnosticToolException(String msg, Throwable cause) { super(msg, cause); }
}
