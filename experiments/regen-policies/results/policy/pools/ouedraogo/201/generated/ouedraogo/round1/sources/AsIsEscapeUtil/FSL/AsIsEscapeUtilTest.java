package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link AsIsEscapeUtil}.
 * These tests verify that the {@code escape} method simply
 * appends a back‑slash followed by the supplied character,
 * irrespective of the additional escape characters string,
 * the pointer value, or any pre‑existing content in the buffer.
 */
public class AsIsEscapeUtilTest {

    private final AsIsEscapeUtil util = new AsIsEscapeUtil();

    /**
     * Verify that the method always prepends a back‑slash and then the
     * supplied {@code next} character, regardless of the character itself.
     */
    @Test
    public void testEscapeAppendsBackslashAndCharacter() {
        char[] testChars = {'a', 'Z', '0', '\\', '"', '\n', '\t', '\u20AC'}; // includes Unicode Euro sign
        for (char c : testChars) {
            StringBuffer buf = new StringBuffer();
            util.escape("ignored", buf, c, 0);
            assertEquals("\\" + c, buf.toString());
        }
    }

    /**
     * The {@code additionalEscapeChars} argument is ignored.
     * Supplying different values (including {@code null}) must not affect the result.
     */
    @Test
    public void testEscapeIgnoresAdditionalEscapeChars() {
        String[] escapeArgs = {null, "", "xyz", " \t\n", ".*?+^$|"};
        char sample = 'x';
        for (String esc : escapeArgs) {
            StringBuffer buf = new StringBuffer();
            util.escape(esc, buf, sample, 123);
            assertEquals("\\x", buf.toString());
        }
    }

    /**
     * The {@code pointer} argument is not used by the implementation.
     * Varying its value should not change the output.
     */
    @Test
    public void testEscapeIgnoresPointerArgument() {
        int[] pointers = {-1, 0, 1, 42, Integer.MAX_VALUE};
        for (int p : pointers) {
            StringBuffer buf = new StringBuffer();
            util.escape("any", buf, 'y', p);
            assertEquals("\\y", buf.toString());
        }
    }

    /**
     * Ensure that existing content in the buffer is preserved and the
     * escape sequence is appended at the end.
     */
    @Test
    public void testEscapeWithPrepopulatedBuffer() {
        StringBuffer buf = new StringBuffer("prefix");
        util.escape("", buf, 'Z', 5);
        assertEquals("prefix\\Z", buf.toString());
    }

    /**
     * Passing {@code null} for the {@code additionalEscapeChars} argument
     * must not cause a {@link NullPointerException}.
     */
    @Test
    public void testEscapeWithNullAdditionalEscapeCharsDoesNotThrow() {
        StringBuffer buf = new StringBuffer();
        // No exception should be thrown
        util.escape(null, buf, 'n', 0);
        assertEquals("\\n", buf.toString());
    }

    /**
     * The method must throw a {@link NullPointerException} when the
     * {@code StringBuffer} argument is {@code null}, because it attempts
     * to invoke {@code append} on it.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBufferThrowsNPE() {
        util.escape("", null, 'x', 0);
    }

    /**
     * Verify behaviour with characters that have special meaning
     * in Java string literals to ensure they are not transformed.
     */
    @Test
    public void testEscapeWithSpecialCharacters() {
        char[] specials = {'\\', '"', '\'', '/', '\b', '\f', '\r'};
        for (char c : specials) {
            StringBuffer buf = new StringBuffer();
            util.escape("", buf, c, 0);
            assertThat(buf.toString(), is("\\" + c));
        }
    }
}
