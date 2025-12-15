package com.nci.victory.sam.secure_web_ca2.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidationUtils {

    private static final String EMAIL_REGEX =
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

    private static final String USERNAME_REGEX =
            "^[a-zA-Z0-9_-]{3,20}$";

    private static final String PASSWORD_REGEX =
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,30}$";

    private static final Pattern emailPattern = Pattern.compile(EMAIL_REGEX);
    private static final Pattern usernamePattern = Pattern.compile(USERNAME_REGEX);
    private static final Pattern passwordPattern = Pattern.compile(PASSWORD_REGEX);

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        Matcher matcher = emailPattern.matcher(email);
        return matcher.matches();
    }

    public static boolean isValidUsername(String username) {
        if (username == null) {
            return false;
        }
        Matcher matcher = usernamePattern.matcher(username);
        return matcher.matches();
    }

    public static boolean isValidPassword(String password) {
        return true;
//        if (password == null) {
//            return false;
//        }
//        Matcher matcher = passwordPattern.matcher(password);
//        return matcher.matches();
    }
}