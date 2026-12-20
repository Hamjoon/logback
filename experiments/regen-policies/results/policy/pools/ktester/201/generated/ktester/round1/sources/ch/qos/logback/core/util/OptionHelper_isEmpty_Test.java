package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isEmpty_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for static utility methods
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialization required
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    @DisplayName("isEmpty should return true for null")
    void testIsEmptyWithNull() {
        assertTrue(OptionHelper.isEmpty(null), "null should be considered empty");
    }

    @Test
    @DisplayName("isEmpty should return true for empty string")
    void testIsEmptyWithEmptyString() {
        assertTrue(OptionHelper.isEmpty(""), "empty string should be considered empty");
    }

    @Test
    @DisplayName("isEmpty should return true for string containing only spaces")
    void testIsEmptyWithOnlySpaces() {
        assertTrue(OptionHelper.isEmpty("   "), "string with only spaces should be considered empty");
    }

    @Test
    @DisplayName("isEmpty should return true for string containing only whitespace characters")
    void testIsEmptyWithWhitespaceOnly() {
        assertTrue(OptionHelper.isEmpty("\n\t  "), "string with only whitespace should be considered empty");
    }

    @Test
    @DisplayName("isEmpty should return false for non‑empty string")
    void testIsEmptyWithNonEmptyString() {
        assertFalse(OptionHelper.isEmpty("a"), "single non‑space character should not be considered empty");
        assertFalse(OptionHelper.isEmpty(" abc "), "string containing non‑space characters should not be considered empty");
    }
}