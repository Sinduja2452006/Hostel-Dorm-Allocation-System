package com.hostel.util;

public class ActiveAllocationException extends Exception {

    public ActiveAllocationException(String msg) {
        super(msg);
    }

    @Override
    public String toString() {
        return "ActiveAllocationException: " + getMessage();
    }
}
