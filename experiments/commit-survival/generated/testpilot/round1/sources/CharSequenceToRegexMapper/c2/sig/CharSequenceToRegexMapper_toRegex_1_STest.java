package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Arrange: create a mapper and a CharSequenceState containing a pattern with wildcards
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        // The pattern includes '*' (any sequence), '?' (any single character) and a literal dot that must be escaped
        CharSequenceToRegexMapper.CharSequenceState state = new CharSequenceToRegexMapper.CharSequenceState("a*b?c.d");

        // Act: convert the pattern to a regular expression
        String regex = mapper.toRegex(state);

        // Assert: verify that the conversion follows the expected rules:
        //   * '*'  -> ".*"
        //   * '?'  -> "."
        //   * '.'  -> "\."
        //   * other characters are left unchanged
        assertEquals("a.*b.c\\.d", regex);
    }
}
