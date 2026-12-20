package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtil_escape_1_STest {

    @Test
    public void testEscapeEscapesSpecifiedCharacter() {
        RestrictedEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer sb = new StringBuffer();
        util.escape("abc", sb, 'b', 0);
        // 'b' should be escaped, other characters are copied unchanged
        assertEquals("a\\bc", sb.toString());
    }

    @Test
    public void testEscapeLeavesStringUnchangedWhenCharacterNotPresent() {
        RestrictedEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer sb = new StringBuffer();
        util.escape("xyz", sb, 'b', 0);
        // no 'b' in the source string, so the result should be identical to the input
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testEscapeMultipleOccurrencesOfCharacter() {
        RestrictedEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer sb = new StringBuffer();
        util.escape("aba", sb, 'a', 0);
        // both 'a' characters should be escaped
        assertEquals("\\ab\\a", sb.toString());
    }
}
