package com.javainternals.diagnostic.exceptions;

/**
 * Thrown by {@link com.javainternals.diagnostic.core.SerializationManager} when a
 * {@link com.javainternals.diagnostic.core.ClassReport} cannot be serialized to disk
 * or deserialized from disk.
 *
 * <p>Common causes include:
 * <ul>
 *   <li>The target directory does not exist or is not writable (save).</li>
 *   <li>The file does not exist or cannot be read (load).</li>
 *   <li>The file was not created by this application, or was created by an incompatible
 *       version whose {@code serialVersionUID} no longer matches (load).</li>
 *   <li>Any other {@link java.io.IOException} encountered during the stream
 *       operation.</li>
 * </ul>
 *
 * @see com.javainternals.diagnostic.core.SerializationManager
 * @see DiagnosticToolException
 */
public class SerializationFailedException extends DiagnosticToolException {

    /**
     * Constructs a new {@code SerializationFailedException} with the specified detail
     * message.
     *
     * @param msg a human-readable description of the failure; may be {@code null}
     */
    public SerializationFailedException(String msg) { super(msg); }

    /**
     * Constructs a new {@code SerializationFailedException} with the specified detail
     * message and the root cause.
     *
     * @param msg   a human-readable description of the failure; may be {@code null}
     * @param cause the {@link java.io.IOException} or {@link ClassNotFoundException}
     *              that triggered this exception; may be {@code null}
     */
    public SerializationFailedException(String msg, Throwable cause) { super(msg, cause); }
}
