package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * Basic behaviour – when the character to be escaped is present in the
     * escapeChars string the method should simply append that character.
     */
    @Test
    public void testEscapeWhenCharIsInEscapeChars() {
        String escapeChars = "ab*%";
        StringBuffer buf = new StringBuffer("prefix-");
        char next = '*';
        int pointer = 5; // value is irrelevant for the current implementation

        util.escape(escapeChars, buf, next, pointer);

        assertThat(buf.toString(), is("prefix-*" ));
    }

    /**
     * When the character is *not* present in escapeChars the method must prepend
     * a back‑slash before the character.
     */
    @Test
    public void testEscapeWhenCharIsNotInEscapeChars() {
        String escapeChars = "ab%";
        StringBuffer buf = new StringBuffer();
        char next = '*';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);

        assertThat(buf.toString(), is("\\*"));
    }

    /**
     * Empty escapeChars string means no character can be “allowed”, therefore
     * every character should be escaped with a leading back‑slash.
     */
    @Test
    public void testEscapeWithEmptyEscapeChars() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = 10;

        util.escape(escapeChars, buf, next, pointer);

        assertThat(buf.toString(), is("\\x"));
    }

    /**
     * The implementation does not treat the back‑slash specially. If the back‑slash
     * itself is not listed in escapeChars it will be escaped, producing a double
     * back‑slash in the output.
     */
    @Test
    public void testEscapeBackslashWhenNotInEscapeChars() {
        String escapeChars = "ab%";
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 3;

        util.escape(escapeChars, buf, next, pointer);

        assertThat(buf.toString(), is("\\\\"));
    }

    /**
     * If the back‑slash *is* part of escapeChars it should be appended as a single
     * character.
     */
    @Test
    public void testEscapeBackslashWhenInEscapeChars() {
        String escapeChars = "\\ab%";
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 7;

        util.escape(escapeChars, buf, next, pointer);

        assertThat(buf.toString(), is("\\"));
    }

    /**
     * The method should simply append to the existing content of the buffer.
     */
    @Test
    public void testEscapeAppendsToExistingBuffer() {
        String escapeChars = "c";
        StringBuffer buf = new StringBuffer("already-");
        char next = 'c';
        int pointer = 2;

        util.escape(escapeChars, buf, next, pointer);

        assertThat(buf.toString(), is("already-c"));
    }

    /**
     * The pointer argument is currently unused; verify that changing it does not
     * affect the output.
     */
    @Test
    public void testEscapeIgnoresPointer() {
        String escapeChars = "z";
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();
        char next = 'z';
        util.escape(escapeChars, buf1, next, -1);
        util.escape(escapeChars, buf2, next, 9999);
        assertThat(buf1.toString(), is(buf2.toString()));
        assertThat(buf1.toString(), is("z"));
    }

    /**
     * Passing a null escapeChars should result in a NullPointerException because
     * the implementation calls {@code escapeChars.indexOf(...)}.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeNullEscapeCharsThrowsNPE() {
        String escapeChars = null;
        StringBuffer buf = new StringBuffer();
        char next = 'a';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);
    }

    /**
     * Passing a null buffer should also trigger a NullPointerException when the
     * method attempts to call {@code buf.append(...)}.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeNullBufferThrowsNPE() {
        String escapeChars = "a";
        StringBuffer buf = null;
        char next = 'a';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);
    }

}
