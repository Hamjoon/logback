package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Arrange: create a mapper and a pattern containing wildcards
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Act: convert the pattern to a regular expression
        String regex = mapper.toRegex("a*b?c.d");

        // Assert: verify that the conversion follows the expected rules:
        //   * '*'  -> ".*"
        //   * '?'  -> "."
        //   * '.'  -> "\."
        //   * other characters are left unchanged
        assertEquals("a.*b.c\\.d", regex);
    }
}
