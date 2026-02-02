package com.hostel.util;

public class ValidationException extends Exception {

    public ValidationException(String msg) {
        super(msg);
    }

    @Override
    public String toString() {
        return "ValidationException: " + getMessage();
    }
}
