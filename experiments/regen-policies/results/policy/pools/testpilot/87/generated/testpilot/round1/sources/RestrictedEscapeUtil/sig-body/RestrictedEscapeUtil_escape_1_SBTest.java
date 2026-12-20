package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class RestrictedEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // Scenario 1: character is in the escape set -> only the character is appended
        String escapeChars = "nrt";
        StringBuffer buf1 = new StringBuffer();
        char next1 = 'n';
        int pointer1 = 0; // pointer is not used by the implementation but must be supplied
        RestrictedEscapeUtil.escape(escapeChars, buf1, next1, pointer1);
        assertEquals("n", buf1.toString());

        // Scenario 2: character is NOT in the escape set -> a backslash and the character are appended
        StringBuffer buf2 = new StringBuffer();
        char next2 = 'x';
        RestrictedEscapeUtil.escape(escapeChars, buf2, next2, pointer1);
        assertEquals("\\x", buf2.toString());

        // Scenario 3: multiple successive calls accumulate correctly
        StringBuffer buf3 = new StringBuffer();
        // first call with escaped char
        RestrictedEscapeUtil.escape(escapeChars, buf3, 'r', pointer1);
        // second call with non‑escaped char
        RestrictedEscapeUtil.escape(escapeChars, buf3, 'y', pointer1);
        // third call with another escaped char
        RestrictedEscapeUtil.escape(escapeChars, buf3, 't', pointer1);
        // Expected: "r\\y t"
        assertEquals("r\\yt", buf3.toString());

        // Scenario 4: empty escapeChars string -> every character should be escaped with a backslash
        String emptyEscape = "";
        StringBuffer buf4 = new StringBuffer();
        RestrictedEscapeUtil.escape(emptyEscape, buf4, 'a', pointer1);
        assertEquals("\\a", buf4.toString());

        // Scenario 5: escapeChars contains the backslash itself
        String backslashEscape = "\\";
        StringBuffer buf5 = new StringBuffer();
        RestrictedEscapeUtil.escape(backslashEscape, buf5, '\\', pointer1);
        // Since backslash is listed as an escape char, it should be appended directly, not doubled
        assertEquals("\\", buf5.toString());
    }
}
