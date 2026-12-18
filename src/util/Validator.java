package util;

import java.util.regex.Pattern;

public class Validator {
    // Local‐part: letters, digits, ._%+-
    // Domain: one of gmail.com, yahoo.com, outlook.com, hotmail.com, aol.com
    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@" +
                    "(?:gmail\\.com|yahoo\\.com|outlook\\.com|hotmail\\.com|aol\\.com|ogr\\.deu\\.edu\\.tr)$",
            Pattern.CASE_INSENSITIVE
    );
    // At least one letter and one digit anywhere
    private static final Pattern PASSWORD =
            Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).+$");

    /** Returns true if `email` matches one of the five allowed domains */
    public static boolean isValidEmail(String email) {
        return EMAIL.matcher(email).matches();
    }

    /** Returns true if `pwd` has at least one letter and one digit */
    public static boolean isValidPassword(String pwd) {
        return PASSWORD.matcher(pwd).matches();
    }
}
