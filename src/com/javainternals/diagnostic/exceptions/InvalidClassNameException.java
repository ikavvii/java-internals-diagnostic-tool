package com.javainternals.diagnostic.exceptions;

public class InvalidClassNameException extends DiagnosticToolException {
    public InvalidClassNameException(String msg) { super(msg); }
    public InvalidClassNameException(String msg, Throwable cause) { super(msg, cause); }
}
