package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link AsIsEscapeUtil#escape(String, StringBuffer, char, int)}.
 */
public class AsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // Characters that should be escaped
        String escapeChars = "[]{}";

        // Create an instance of AsIsEscapeUtil (the method is non‑static)
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // 1. When the character to be escaped is present in escapeChars,
        //    the method should prepend a backslash.
        StringBuffer buf1 = new StringBuffer();
        util.escape(escapeChars, buf1, '[', 0);
        assertThat(buf1.toString(), equalTo("\\["));

        // 2. When the character is NOT in escapeChars, it should be appended unchanged.
        StringBuffer buf2 = new StringBuffer();
        util.escape(escapeChars, buf2, 'a', 0);
        assertThat(buf2.toString(), equalTo("a"));

        // 3. Verify that multiple successive calls accumulate correctly.
        StringBuffer buf3 = new StringBuffer();
        util.escape(escapeChars, buf3, '{', 0); // should be escaped
        util.escape(escapeChars, buf3, 'b', 0); // normal char
        util.escape(escapeChars, buf3, ']', 0); // should be escaped
        assertThat(buf3.toString(), equalTo("\\{b\\]"));
    }
}
