package com.techmanage.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionSanitizationTest {
    @Test void internalExceptionDoesNotLeakItsMessage() {
        var response = new GlobalExceptionHandler().handleGeneralErrors(
                new IllegalStateException("SYNTHETIC_PRIVATE_INTERNAL_MARKER"));
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Erro inesperado.", response.getBody().get("erro"));
        assertFalse(response.getBody().toString().contains("SYNTHETIC_PRIVATE_INTERNAL_MARKER"));
    }
}
