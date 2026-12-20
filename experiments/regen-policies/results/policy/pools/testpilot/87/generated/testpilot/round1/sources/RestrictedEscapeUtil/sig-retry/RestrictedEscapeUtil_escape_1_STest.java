package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        RestrictedEscapeUtil util = new RestrictedEscapeUtil();

        // Scenario 1: characters that need escaping are prefixed with a backslash
        StringBuffer sb1 = new StringBuffer();
        util.escape("ab", sb1, 'a', 0);
        util.escape("ab", sb1, 'b', 1);
        util.escape("ab", sb1, 'c', 2);
        assertEquals("\\a\\bc", sb1.toString());

        // Scenario 2: empty escapeChars means no character is escaped
        StringBuffer sb2 = new StringBuffer();
        util.escape("", sb2, 'x', 0);
        assertEquals("x", sb2.toString());

        // Scenario 3: null escapeChars should result in a NullPointerException
        StringBuffer sb3 = new StringBuffer();
        try {
            util.escape(null, sb3, 'y', 0);
            fail("Expected NullPointerException when escapeChars is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
