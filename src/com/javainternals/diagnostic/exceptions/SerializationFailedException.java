package com.javainternals.diagnostic.exceptions;

public class SerializationFailedException extends DiagnosticToolException {
    public SerializationFailedException(String msg) { super(msg); }
    public SerializationFailedException(String msg, Throwable cause) { super(msg, cause); }
}
