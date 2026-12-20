package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isNullOrEmpty_Test {

    @Test
    void whenStringIsNull_thenTrueReturned() {
        // Cast null to String to avoid ambiguity with the overload that accepts Object[]
        assertTrue(OptionHelper.isNullOrEmpty((String) null), "isNullOrEmpty should return true for a null reference");
    }

    @Test
    void whenStringIsEmpty_thenTrueReturned() {
        assertTrue(OptionHelper.isNullOrEmpty(""), "isNullOrEmpty should return true for an empty string");
    }

    @Test
    void whenStringContainsOnlyWhitespace_thenTrueReturned() {
        assertTrue(OptionHelper.isNullOrEmpty("   "), "isNullOrEmpty should return true for a string that contains only whitespace");
        assertTrue(OptionHelper.isNullOrEmpty("\t\n\r"), "isNullOrEmpty should return true for a string that contains only whitespace characters");
    }

    @Test
    void whenStringHasNonWhitespaceCharacters_thenFalseReturned() {
        assertFalse(OptionHelper.isNullOrEmpty("a"), "isNullOrEmpty should return false for a non‑empty string");
        assertFalse(OptionHelper.isNullOrEmpty("  a  "), "isNullOrEmpty should return false for a string that contains non‑whitespace characters");
        assertFalse(OptionHelper.isNullOrEmpty("null"), "isNullOrEmpty should return false for the literal string \"null\"");
    }

    @Test
    void whenStringIsLongAndMixedContent_thenFalseReturned() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append(i % 2 == 0 ? "x" : " ");
        }
        assertFalse(OptionHelper.isNullOrEmpty(sb.toString()), "isNullOrEmpty should return false for a long string that contains at least one non‑whitespace character");
    }

    @Test
    void consistencyWithIsEmptyMethod() {
        // OptionHelper.isEmpty delegates to isNullOrEmpty, so the behaviour must be identical
        String[] testValues = { null, "", "   ", "\t", "foo", "  bar  " };
        for (String s : testValues) {
            assertEquals(OptionHelper.isEmpty(s), OptionHelper.isNullOrEmpty(s), "isEmpty and isNullOrEmpty should produce the same result for input: " + String.valueOf(s));
        }
    }
}
