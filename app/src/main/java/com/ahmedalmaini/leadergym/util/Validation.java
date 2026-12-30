package com.ahmedalmaini.leadergym.util;

import android.text.TextUtils;
import android.util.Patterns;

import java.util.Locale;


public final class Validation {

    private Validation() {
    }

    public static boolean isEmptyField(String value) {
        return TextUtils.isEmpty(value == null ? "" : value.trim());
    }

    public static boolean isValidEmail(String value) {
        return !isEmptyField(value) && Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches();
    }

    public static boolean isValidPhone(String value) {
        if (isEmptyField(value)) {
            return false;
        }
        String digits = value.trim().replace(" ", "").replace("-", "");
        return digits.matches("^((\\+968|968)?[0-9]{8})$");
    }

    public static boolean isValidPassword(String value) {
        return value != null && value.length() >= 6;
    }


    public static double parseAmount(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return -1;
        }
    }

    public static String formatMoney(double value) {
        return "OMR " + String.format(Locale.US, "%.2f", value);
    }
}
