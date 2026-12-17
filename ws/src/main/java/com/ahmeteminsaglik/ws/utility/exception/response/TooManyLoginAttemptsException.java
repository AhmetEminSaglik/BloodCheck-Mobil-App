package com.ahmeteminsaglik.ws.utility.exception.response;

public class TooManyLoginAttemptsException extends RuntimeException {
    public TooManyLoginAttemptsException() {
        super("Too many failed login attempts. Please try again later.");
    }
}
