package com.javainternals.diagnostic.exceptions;

public class DiagnosticToolException extends Exception {
    public DiagnosticToolException(String msg) { super(msg); }
    public DiagnosticToolException(String msg, Throwable cause) { super(msg, cause); }
}
