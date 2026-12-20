package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    @Test
    public void escape_AppendsCharWhenCharIsInEscapeChars() {
        String escapeChars = "ab";
        StringBuffer buf = new StringBuffer("prefix-");
        char next = 'a';
        int pointer = 0; // pointer is not used by the implementation

        util.escape(escapeChars, buf, next, pointer);

        // The character 'a' is in the escape list, so only the character itself is appended.
        assertThat(buf.toString(), is("prefix-a"));
    }

    @Test
    public void escape_PrependsBackslashWhenCharIsNotInEscapeChars() {
        String escapeChars = "ab";
        StringBuffer buf = new StringBuffer();
        char next = 'c';
        int pointer = 42; // arbitrary value, should have no effect

        util.escape(escapeChars, buf, next, pointer);

        // 'c' is not in the escape list, so a backslash is added before it.
        assertThat(buf.toString(), is("\\c"));
    }

    @Test
    public void escape_WithEmptyEscapeCharsAlwaysPrependsBackslash() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = -1;

        util.escape(escapeChars, buf, next, pointer);

        assertThat(buf.toString(), is("\\x"));
    }

    @Test
    public void escape_BackslashWhenEscapeCharsDoesNotContainBackslash() {
        String escapeChars = "n"; // does NOT contain backslash
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);

        // Since backslash is not in the escape list we expect two backslashes in the output.
        assertThat(buf.toString(), is("\\\\"));
    }

    @Test
    public void escape_BackslashWhenEscapeCharsContainsBackslash() {
        String escapeChars = "\\";
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);

        // Backslash is listed as an escape character, so only a single backslash is appended.
        assertThat(buf.toString(), is("\\"));
    }

    @Test
    public void escape_MultipleSequentialCallsAccumulateCorrectly() {
        String escapeChars = "ab\\";
        StringBuffer buf = new StringBuffer();

        // first call: character in list
        util.escape(escapeChars, buf, 'a', 0);
        // second call: character not in list
        util.escape(escapeChars, buf, 'c', 1);
        // third call: backslash is in list
        util.escape(escapeChars, buf, '\\', 2);
        // fourth call: character not in list
        util.escape(escapeChars, buf, 'Z', 3);

        // Expected: "a\\c\\Z"
        // Explanation:
        // 1) 'a' -> "a"
        // 2) 'c' -> "\c" => "a\c"
        // 3) '\\' -> "\\" (single backslash) => "a\c\"
        // 4) 'Z' -> "\Z" => "a\c\Z"
        assertThat(buf.toString(), is("a\\c\\Z"));
    }

    @Test
    public void escape_NullEscapeCharsThrowsNullPointerException() {
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = 0;

        try {
            util.escape(null, buf, next, pointer);
            fail("Expected NullPointerException when escapeChars is null");
        } catch (NullPointerException e) {
            // expected exception
        }
    }

    @Test
    public void escape_PointerParameterIsIgnored() {
        String escapeChars = "a";
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape(escapeChars, buf1, 'a', 0);
        util.escape(escapeChars, buf2, 'a', 9999); // different pointer

        // Both buffers should contain the same result because pointer is not used.
        assertEquals(buf1.toString(), buf2.toString());
        assertThat(buf1.toString(), is("a"));
    }
}
