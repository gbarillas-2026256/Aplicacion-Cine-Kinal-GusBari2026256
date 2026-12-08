package org.cinekinal.system.utils;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Generic form validations, reusable across registration and editing forms.
 */
public class Validations {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public Validations() {
    }

    public Boolean validateTextEmpty(String text) {
        return text == null || text.isBlank();
    }

    public Boolean validateTextLength(String text, int maxLength) {
        return text != null && text.length() <= maxLength;
    }

    public Boolean equalsText(String originalText, String textToCompare) {
        if (originalText == null) {
            return textToCompare == null;
        }
        return originalText.equals(textToCompare);
    }

    public Boolean validateEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Valida que el texto sea un numero entero positivo (mayor que cero).
     */
    public Boolean validatePositiveInteger(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Valida que el texto sea un numero decimal positivo (mayor que cero).
     */
    public Boolean validatePositiveDecimal(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            return new BigDecimal(value.trim()).compareTo(BigDecimal.ZERO) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Valida que el texto tenga una longitud dentro del rango indicado.
     */
    public Boolean validateTextLengthBetween(String text, int minLength, int maxLength) {
        if (text == null) {
            return false;
        }
        int length = text.trim().length();
        return length >= minLength && length <= maxLength;
    }
}
