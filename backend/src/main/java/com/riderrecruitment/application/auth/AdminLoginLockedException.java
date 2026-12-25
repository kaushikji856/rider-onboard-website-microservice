package com.riderrecruitment.application.auth;

public class AdminLoginLockedException extends RuntimeException {

    public AdminLoginLockedException(String message) {
        super(message);
    }
}
