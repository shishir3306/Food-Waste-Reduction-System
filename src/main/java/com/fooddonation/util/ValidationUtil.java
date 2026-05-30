package com.fooddonation.util;

import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-\\s()]{7,20}$");

    private ValidationUtil() {
    }

    public static String clean(String value) {
        return value == null ? "" : value.trim().replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "");
    }

    public static String required(String value, String fieldName) throws AppException {
        String cleaned = clean(value);
        if (cleaned.isBlank()) {
            throw new AppException(fieldName + " is required.");
        }
        return cleaned;
    }

    public static void validateEmail(String email) throws AppException {
        if (!EMAIL_PATTERN.matcher(required(email, "Email")).matches()) {
            throw new AppException("Enter a valid email address.");
        }
    }

    public static void validatePhone(String phone) throws AppException {
        String cleaned = required(phone, "Phone");
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            throw new AppException("Enter a valid phone number.");
        }
    }

    public static void validatePassword(String password, String confirmPassword) throws AppException {
        if (password == null || password.length() < 8) {
            throw new AppException("Password must be at least 8 characters.");
        }
        if (!password.equals(confirmPassword)) {
            throw new AppException("Password and confirmation do not match.");
        }
    }

    public static void validateQuantity(String quantity) throws AppException {
        String cleaned = required(quantity, "Quantity");
        if (!cleaned.matches("^[0-9]+(\\.[0-9]+)?\\s?(kg|kgs|plates|packets|meals|liters|l|boxes)?$")) {
            throw new AppException("Quantity must look like 25 kg, 100 plates, or 40 meals.");
        }
    }

    public static double quantityAsKgEstimate(String quantity) {
        if (quantity == null || quantity.isBlank()) {
            return 0;
        }
        String normalized = quantity.trim().toLowerCase();
        double number = 0;
        try {
            number = Double.parseDouble(normalized.split("\\s+")[0]);
        } catch (RuntimeException ignored) {
            return 0;
        }
        if (normalized.contains("plate") || normalized.contains("meal") || normalized.contains("packet")) {
            return number * 0.35;
        }
        if (normalized.contains("box")) {
            return number * 3.0;
        }
        if (normalized.contains("liter") || normalized.endsWith(" l")) {
            return number;
        }
        return number;
    }
}
