package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // Case 1: character is in the escape set → a back‑slash should be inserted before it
        StringBuffer buf1 = new StringBuffer();
        RestrictedEscapeUtil.escape("abc", buf1, 'b', 0);
        assertEquals("\\b", buf1.toString());

        // Case 2: character is NOT in the escape set → the character should be appended unchanged
        StringBuffer buf2 = new StringBuffer();
        RestrictedEscapeUtil.escape("xyz", buf2, 'b', 0);
        assertEquals("b", buf2.toString());

        // Case 3: mixing escaped and non‑escaped characters in the same buffer
        StringBuffer mixed = new StringBuffer();
        RestrictedEscapeUtil.escape("abc", mixed, 'a', 0); // escaped → "\a"
        RestrictedEscapeUtil.escape("abc", mixed, 'd', 0); // not escaped → "d"
        RestrictedEscapeUtil.escape("abc", mixed, 'c', 0); // escaped → "\c"
        assertEquals("\\ad\\c", mixed.toString());
    }
}
