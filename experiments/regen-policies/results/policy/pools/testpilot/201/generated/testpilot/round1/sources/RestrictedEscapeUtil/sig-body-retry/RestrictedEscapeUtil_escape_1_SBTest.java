package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // Create an instance of the utility class because the method is non‑static.
        RestrictedEscapeUtil util = new RestrictedEscapeUtil();

        // Case 1: character is in the escape set – it should be appended as‑is.
        String escapeChars = "nrt";               // typical escape characters
        StringBuffer buf1 = new StringBuffer();
        char next1 = 'n';
        int pointer1 = 0; // pointer is not used by the implementation
        util.escape(escapeChars, buf1, next1, pointer1);
        assertEquals("When next char is in escapeChars it should be appended directly",
                     "n", buf1.toString());

        // Case 2: character is NOT in the escape set – a backslash and the character should be appended.
        StringBuffer buf2 = new StringBuffer();
        char next2 = 'x';
        int pointer2 = 5; // arbitrary value, still ignored
        util.escape(escapeChars, buf2, next2, pointer2);
        assertEquals("When next char is not in escapeChars it should be escaped with a backslash",
                     "\\x", buf2.toString());

        // Case 3: empty escape set – every character should be escaped.
        String emptyEscape = "";
        StringBuffer buf3 = new StringBuffer();
        char next3 = 'a';
        util.escape(emptyEscape, buf3, next3, 0);
        assertEquals("\\a", buf3.toString());

        // Case 4: escape set contains the backslash itself – it should be treated as a normal escape char.
        String backslashEscape = "\\";
        StringBuffer buf4 = new StringBuffer();
        char next4 = '\\';
        util.escape(backslashEscape, buf4, next4, 0);
        assertEquals("\\", buf4.toString());

        // Case 5: verify that the method does not modify the original StringBuffer beyond the expected output.
        StringBuffer buf5 = new StringBuffer("prefix-");
        char next5 = 't';
        util.escape(escapeChars, buf5, next5, 0);
        assertEquals("prefix-t", buf5.toString());
    }
}
