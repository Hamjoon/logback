package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // create an instance of the utility class (the method is non‑static)
        RegularEscapeUtil util = new RegularEscapeUtil();

        // Case 1: character to be escaped is in the escape set and pointer is at the end
        StringBuffer sb1 = new StringBuffer("abc");
        util.escape("[]", sb1, '[', sb1.length());
        assertEquals("abc\\[", sb1.toString());

        // Case 2: character is NOT in the escape set – buffer must stay unchanged
        StringBuffer sb2 = new StringBuffer("xyz");
        util.escape("[]", sb2, 'a', sb2.length());
        assertEquals("xyz", sb2.toString());

        // Case 3: escape character in the middle of the buffer
        StringBuffer sb3 = new StringBuffer("ab");
        // pointer = 1 means insert before the character at index 1 ('b')
        util.escape("[]", sb3, 'b', 1);
        assertEquals("a\\b", sb3.toString());
    }
}
