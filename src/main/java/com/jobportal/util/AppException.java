package com.jobportal.util;

public class AppException extends RuntimeException {

    private int errorCode;

    // General error with just a message
    public AppException(String message) {
        super(message);
        this.errorCode = 500;
    }

    // Error with a specific HTTP error code
    // e.g. 404 = not found, 403 = forbidden, 500 = server error
    public AppException(String message, int errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    // Error caused by another exception — wraps it
    // Why? So we don't lose the original cause when re-throwing
    public AppException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 500;
    }

    public int getErrorCode() {
        return errorCode;
    }
}