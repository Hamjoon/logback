package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        StringBuffer buf = new StringBuffer();

        // 1. Escape a character that is listed in the escape set.
        AlmostAsIsEscapeUtil.escape("%", buf, '%', 0);
        assertEquals("\\%", buf.toString());

        // 2. Append a character that is NOT in the escape set – it should be added unchanged.
        AlmostAsIsEscapeUtil.escape("%", buf, 'A', 1);
        assertEquals("\\%A", buf.toString());

        // 3. Escape a character when the escape set contains several characters.
        AlmostAsIsEscapeUtil.escape("[]", buf, '[', 2);
        assertEquals("\\%A\\[", buf.toString());

        // 4. Verify that a normal character after a multi‑character escape set is appended unchanged.
        AlmostAsIsEscapeUtil.escape("[]", buf, 'b', 3);
        assertEquals("\\%A\\[b", buf.toString());
    }
}
