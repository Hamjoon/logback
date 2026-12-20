package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() throws Exception {
        // The utility class is designed to escape only '%' and ')' characters.
        // For any other character it should simply append the character unchanged.

        // Create an instance (the method is not static in the original source)
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // Helper to invoke the method and return the buffer content
        java.util.function.BiFunction<Character, Integer, String> invoke = (ch, ptr) -> {
            StringBuffer sb = new StringBuffer();
            // The first argument (escapeChars) is not used by the implementation,
            // but we pass an empty string to satisfy the signature.
            util.escape("", sb, ch, ptr);
            return sb.toString();
        };

        // 1. Percent sign should be escaped as "%%"
        assertEquals("%%", invoke.apply('%', 0));

        // 2. Closing parenthesis should be escaped as "\)"
        assertEquals("\\)", invoke.apply(')', 0));

        // 3. Any other character (e.g., 'a') should be left unchanged
        assertEquals("a", invoke.apply('a', 0));

        // 4. Verify that the pointer argument does not affect the result
        // (using a non‑zero pointer value)
        assertEquals("%%", invoke.apply('%', 42));
        assertEquals("\\)", invoke.apply(')', 99));
        assertEquals("b", invoke.apply('b', 123));
    }
}
