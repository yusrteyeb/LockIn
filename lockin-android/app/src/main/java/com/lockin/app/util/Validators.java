package com.lockin.app.util;

import android.util.Patterns;
import android.widget.EditText;

import java.util.regex.Pattern;

/** Form validation helpers. */
public final class Validators {

    public static final int MIN_PASSWORD = 6;
    /** Letters (any alphabet), spaces, apostrophes and hyphens. */
    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} '\\-]*$");

    private Validators() {
    }

    public static String text(EditText field) {
        return field.getText().toString().trim();
    }

    public static boolean isEmail(String value) {
        return Patterns.EMAIL_ADDRESS.matcher(value).matches();
    }

    public static boolean isName(String value) {
        return NAME.matcher(value).matches();
    }

    /** Parses a whole number, or returns -1 when the field is empty or invalid. */
    public static int intOrInvalid(EditText field) {
        try {
            return Integer.parseInt(text(field));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
