package com.smartkitchen.dao;

/** Unchecked wrapper for database errors so screens can show a friendly message. */
public class DataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
