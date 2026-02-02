package com.hostel.util;

public class NoVacancyException extends Exception {

    public NoVacancyException(String msg) {
        super(msg);
    }

    @Override
    public String toString() {
        return "NoVacancyException: " + getMessage();
    }
}
