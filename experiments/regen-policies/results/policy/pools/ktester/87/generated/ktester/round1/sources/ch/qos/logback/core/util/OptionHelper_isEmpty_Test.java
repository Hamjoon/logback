package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class) // Mockito not actually needed but kept from template
class OptionHelper_isEmpty_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for OptionHelper.isEmpty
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
        assertTrue(OptionHelper.isEmpty(null),
                "OptionHelper.isEmpty(null) should be true");
    }

    @Test
    @DisplayName("isEmpty should return true for empty string")
    void testIsEmptyWithEmptyString() {
        assertTrue(OptionHelper.isEmpty(""),
                "OptionHelper.isEmpty(\"\") should be true");
    }

    @Test
    @DisplayName("isEmpty should return true for string containing only spaces")
    void testIsEmptyWithSpacesOnly() {
        assertTrue(OptionHelper.isEmpty("   "),
                "OptionHelper.isEmpty(\"   \") should be true");
        assertTrue(OptionHelper.isEmpty("\t\n\r"),
                "OptionHelper.isEmpty(\"\\t\\n\\r\") should be true");
    }

    @Test
    @DisplayName("isEmpty should return false for non‑empty string")
    void testIsEmptyWithNonEmptyString() {
        assertFalse(OptionHelper.isEmpty("a"),
                "OptionHelper.isEmpty(\"a\") should be false");
        assertFalse(OptionHelper.isEmpty(" a "),
                "OptionHelper.isEmpty(\" a \") should be false");
        assertFalse(OptionHelper.isEmpty("0"),
                "OptionHelper.isEmpty(\"0\") should be false");
        assertFalse(OptionHelper.isEmpty("null"),
                "OptionHelper.isEmpty(\"null\") should be false");
    }

    @Test
    @DisplayName("isEmpty should treat strings with mixed whitespace and characters as non‑empty")
    void testIsEmptyWithMixedContent() {
        assertFalse(OptionHelper.isEmpty("  x  "),
                "OptionHelper.isEmpty(\"  x  \") should be false");
        assertFalse(OptionHelper.isEmpty("\u2003"), // em‑space, not ordinary space
                "OptionHelper.isEmpty(\"\\u2003\") should be false");
    }
}