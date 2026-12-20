package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() {
        // Create an instance of the utility class (the method is non‑static)
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // Prepare a buffer with some initial content
        StringBuffer buf = new StringBuffer("init");

        // Case 1: character that should be escaped ('%')
        util.escape(null, buf, '%', 0);
        // Expected: a backslash is inserted before the percent sign
        assertEquals("init\\%", buf.toString());

        // Reset buffer for next case
        buf.setLength(0);
        buf.append("init");

        // Case 2: character that should be escaped (')')
        util.escape(null, buf, ')', 0);
        // Expected: a backslash is inserted before the right parenthesis
        assertEquals("init\\)", buf.toString());

        // Reset buffer for next case
        buf.setLength(0);
        buf.append("init");

        // Case 3: character that should NOT be escaped (e.g., 'a')
        util.escape(null, buf, 'a', 0);
        // Expected: the character is appended unchanged
        assertEquals("inita", buf.toString());

        // Case 4: another non‑escaped character (e.g., '{')
        buf.setLength(0);
        buf.append("init");
        util.escape(null, buf, '{', 0);
        assertEquals("init{", buf.toString());

        // Verify that the pointer argument does not affect the result
        buf.setLength(0);
        buf.append("init");
        util.escape(null, buf, '%', 12345);
        assertEquals("init\\%", buf.toString());
    }
}
