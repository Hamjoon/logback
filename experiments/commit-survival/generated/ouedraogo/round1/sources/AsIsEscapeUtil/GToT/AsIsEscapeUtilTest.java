package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    private final IEscapeUtil util = new AsIsEscapeUtil();

    /**
     * Basic functionality: the method must prepend a back‑slash and then the
     * supplied {@code next} character to the supplied buffer.
     */
    @Test
    public void testEscapeAppendsBackslashAndNextChar_basic() {
        StringBuffer buf = new StringBuffer("prefix");
        util.escape("any", buf, 'X', 0);
        assertEquals("prefix\\X", buf.toString());
    }

    /**
     * The {@code escapeChars} argument is ignored by the implementation.
     * Supplying different strings must not affect the result.
     */
    @Test
    public void testEscapeIgnoresEscapeChars_parameter() {
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape("abc", buf1, 'A', 5);
        util.escape("1234567890", buf2, 'A', 5);

        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("\\A", buf1.toString());
    }

    /**
     * When the buffer is empty the method should simply contain the two
     * characters it adds.
     */
    @Test
    public void testEscapeWithEmptyStringBuffer() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'Z', 10);
        assertEquals("\\Z", buf.toString());
    }

    /**
     * The method must preserve existing content in the buffer.
     */
    @Test
    public void testEscapeWithPrepopulatedBuffer() {
        StringBuffer buf = new StringBuffer("already");
        util.escape("", buf, 'Y', 2);
        assertEquals("already\\Y", buf.toString());
    }

    /**
     * Verify handling of a variety of {@code next} characters, including
     * whitespace, back‑slash itself, and the highest Unicode BMP character.
     */
    @Test
    public void testEscapeWithVariousNextCharacters() {
        char[] testChars = new char[] {
                ' ',      // space
                '\t',     // tab
                '\n',     // newline
                '\\',     // back‑slash
                '\'',     // single quote
                '\"',     // double quote
                '\u00A9', // copyright sign
                '\uFFFF'  // highest BMP char
        };

        for (char c : testChars) {
            StringBuffer buf = new StringBuffer();
            util.escape("ignored", buf, c, 0);
            assertEquals("\\" + c, buf.toString(),
                    "Failed for character: " + Integer.toHexString(c));
        }
    }

    /**
     * Passing {@code null} for {@code escapeChars} must not cause a failure,
     * because the implementation does not use the argument.
     */
    @Test
    public void testEscapeWithNullEscapeChars() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'N', 0);
        assertEquals("\\N", buf.toString());
    }

    /**
     * Supplying a {@code null} buffer should result in a {@link NullPointerException},
     * as the method dereferences the buffer without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBuffer_throwsNPE() {
        util.escape("any", null, 'X', 0);
    }

    /**
     * The {@code pointer} argument is not used; negative values must be tolerated.
     */
    @Test
    public void testEscapeWithNegativePointer() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'M', -1);
        assertEquals("\\M", buf.toString());
    }

    /**
     * Very large pointer values must also be tolerated (again, the argument is ignored).
     */
    @Test
    public void testEscapeWithLargePointer() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'L', Integer.MAX_VALUE);
        assertEquals("\\L", buf.toString());
    }
}
