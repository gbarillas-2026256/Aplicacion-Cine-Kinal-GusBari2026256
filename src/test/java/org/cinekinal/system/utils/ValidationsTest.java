package org.cinekinal.system.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidationsTest {

    private final Validations validations = new Validations();

    @Test
    @DisplayName("Texto vacio, nulo o solo espacios se detecta como vacio")
    void detectsEmptyText() {
        assertTrue(validations.validateTextEmpty(null));
        assertTrue(validations.validateTextEmpty(""));
        assertTrue(validations.validateTextEmpty("   "));
        assertFalse(validations.validateTextEmpty("contenido"));
    }

    @Test
    @DisplayName("Valida longitud maxima de texto")
    void validatesMaxLength() {
        assertTrue(validations.validateTextLength("abc", 5));
        assertTrue(validations.validateTextLength("abcde", 5));
        assertFalse(validations.validateTextLength("abcdef", 5));
        assertFalse(validations.validateTextLength(null, 5));
    }

    @Test
    @DisplayName("Compara dos textos incluyendo nulos")
    void comparesTexts() {
        assertTrue(validations.equalsText(null, null));
        assertFalse(validations.equalsText(null, "x"));
        assertFalse(validations.equalsText("x", null));
        assertTrue(validations.equalsText("abc", "abc"));
        assertFalse(validations.equalsText("abc", "ABC"));
    }

    @Test
    @DisplayName("Valida correos electronicos con formato correcto")
    void validatesEmails() {
        assertTrue(validations.validateEmail("usuario@cinekinal.org"));
        assertTrue(validations.validateEmail("nombre.apellido+tag@dominio.com"));
        assertFalse(validations.validateEmail("sin-arroba.com"));
        assertFalse(validations.validateEmail("usuario@dominio"));
        assertFalse(validations.validateEmail(null));
        assertFalse(validations.validateEmail("  "));
    }

    @Test
    @DisplayName("Valida enteros positivos")
    void validatesPositiveIntegers() {
        assertTrue(validations.validatePositiveInteger("5"));
        assertTrue(validations.validatePositiveInteger(" 12 "));
        assertFalse(validations.validatePositiveInteger("0"));
        assertFalse(validations.validatePositiveInteger("-3"));
        assertFalse(validations.validatePositiveInteger("abc"));
        assertFalse(validations.validatePositiveInteger(null));
    }

    @Test
    @DisplayName("Valida decimales positivos")
    void validatesPositiveDecimals() {
        assertTrue(validations.validatePositiveDecimal("9.99"));
        assertTrue(validations.validatePositiveDecimal("0.01"));
        assertFalse(validations.validatePositiveDecimal("0"));
        assertFalse(validations.validatePositiveDecimal("-1.50"));
        assertFalse(validations.validatePositiveDecimal("precio"));
        assertFalse(validations.validatePositiveDecimal(null));
    }

    @Test
    @DisplayName("Valida longitud dentro de un rango")
    void validatesLengthBetween() {
        assertTrue(validations.validateTextLengthBetween("abc", 1, 5));
        assertFalse(validations.validateTextLengthBetween("", 1, 5));
        assertFalse(validations.validateTextLengthBetween("abcdef", 1, 5));
        assertFalse(validations.validateTextLengthBetween(null, 1, 5));
    }
}
