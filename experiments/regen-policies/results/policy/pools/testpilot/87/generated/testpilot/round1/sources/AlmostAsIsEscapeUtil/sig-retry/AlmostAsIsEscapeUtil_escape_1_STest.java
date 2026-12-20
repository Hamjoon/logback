package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // Create an instance of the utility class because `escape` is non‑static.
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // Case 1: character to be escaped is present in the escapeChars list
        StringBuffer sb1 = new StringBuffer("Hello%World");
        // The '%' character is at index 5
        util.escape("%", sb1, '%', 5);
        assertEquals("Hello\\%World", sb1.toString());

        // Case 2: character is NOT in the escapeChars list – buffer should stay unchanged
        StringBuffer sb2 = new StringBuffer("HelloWorld");
        // The 'W' character is at index 5, but 'W' is not an escape character
        util.escape("%", sb2, 'W', 5);
        assertEquals("HelloWorld", sb2.toString());

        // Case 3: escapeChars argument is null – method should be a no‑op
        StringBuffer sb3 = new StringBuffer("TestString");
        util.escape(null, sb3, 'T', 0);
        assertEquals("TestString", sb3.toString());
    }
}
