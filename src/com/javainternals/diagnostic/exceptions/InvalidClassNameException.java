package com.javainternals.diagnostic.exceptions;

/**
 * Thrown by {@link com.javainternals.diagnostic.core.ReflectionEngine#analyzeClass(String)}
 * when the supplied class name cannot be resolved to a class on the application classpath.
 *
 * <p>This exception wraps the underlying {@link ClassNotFoundException} thrown by
 * {@link Class#forName(String)} and enriches it with a user-friendly message that
 * includes the name that was attempted.
 *
 * <p>Callers should treat this exception as an indication that the user has entered
 * a class name that is either misspelled or not available in the running JVM's class
 * path, rather than as an unrecoverable application error.
 *
 * @see com.javainternals.diagnostic.core.ReflectionEngine#analyzeClass(String)
 * @see DiagnosticToolException
 */
public class InvalidClassNameException extends DiagnosticToolException {

    /**
     * Constructs a new {@code InvalidClassNameException} with the specified detail message.
     *
     * @param msg a human-readable description of the failure, typically including the
     *            class name that could not be resolved; may be {@code null}
     */
    public InvalidClassNameException(String msg) { super(msg); }

    /**
     * Constructs a new {@code InvalidClassNameException} with the specified detail message
     * and the root cause.
     *
     * @param msg   a human-readable description of the failure; may be {@code null}
     * @param cause the {@link ClassNotFoundException} (or other throwable) that triggered
     *              this exception; may be {@code null}
     */
    public InvalidClassNameException(String msg, Throwable cause) { super(msg, cause); }
}
