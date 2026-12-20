package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // Case 1: character that must be escaped
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = 'b';
        int pointer = 0; // pointer is not used by the current implementation but we pass a value anyway
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\\b", buf.toString());

        // Case 2: character that does NOT need escaping
        buf.setLength(0); // reset buffer
        next = 'd';
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("d", buf.toString());

        // Case 3: null escapeChars should behave as no escaping
        buf.setLength(0);
        util.escape(null, buf, 'x', pointer);
        assertEquals("x", buf.toString());

        // Case 4: empty escapeChars string should also behave as no escaping
        buf.setLength(0);
        util.escape("", buf, 'y', pointer);
        assertEquals("y", buf.toString());
    }
}
