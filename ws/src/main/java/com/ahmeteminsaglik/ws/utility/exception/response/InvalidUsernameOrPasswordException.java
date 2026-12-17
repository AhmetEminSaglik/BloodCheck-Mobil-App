package com.ahmeteminsaglik.ws.utility.exception.response;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * UsernameNotFoundException'dan turedigi icin Spring Security bunu "BadCredentials" olarak gizler;
 * boylece disariya kullanicinin var olup olmadigi sizmaz.
 */
public class InvalidUsernameOrPasswordException extends UsernameNotFoundException {
    public InvalidUsernameOrPasswordException() {
        super("Username or password is invalid.");
    }
}
