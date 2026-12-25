package com.riderrecruitment.security;

public final class AdminPasswordPolicy {

    private AdminPasswordPolicy() {
    }

    public static boolean isAcceptable(String password) {
        if (password == null || password.length() < 12 || password.length() > 72) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int index = 0; index < password.length(); index++) {
            char character = password.charAt(index);
            if (Character.isLetter(character)) {
                hasLetter = true;
            }
            if (Character.isDigit(character)) {
                hasDigit = true;
            }
        }
        return hasLetter && hasDigit;
    }
}
