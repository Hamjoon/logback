package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /** 
     * Public method signature extracted from RestrictedEscapeUtil:
     * void escape(String escapeChars, StringBuffer buf, char next, int pointer)
     */

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testEscapeCharPresent_AppendsOnlyChar() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = 'b';
        int pointer = 0; // pointer is ignored

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("b", buf.toString());
    }

    @Test
    public void testEscapeCharAbsent_AppendsBackslashAndChar() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = 'd';
        int pointer = 5; // arbitrary

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\d", buf.toString());
    }

    @Test
    public void testEscapeCharAbsent_WithExistingBufferContent() {
        String escapeChars = "xyz";
        StringBuffer buf = new StringBuffer("pre");
        char next = 'q';
        int pointer = -1; // arbitrary negative value

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("pre\\q", buf.toString());
    }

    // -----------------------------------------------------------------
    // Edge‑case tests
    // -----------------------------------------------------------------

    @Test
    public void testBackslashInEscapeChars_AppendsSingleBackslash() {
        String escapeChars = "\\";
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);

        // Because backslash is listed in escapeChars, only one backslash is added.
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testBackslashNotInEscapeChars_AppendsDoubleBackslash() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);

        // The method first adds a literal backslash, then the character itself (which is also a backslash)
        assertEquals("\\\\", buf.toString());
    }

    @Test
    public void testEmptyEscapeChars_AppendsBackslashAndChar() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = 42;

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\x", buf.toString());
    }

    @Test
    public void testPointerParameterHasNoEffect() {
        String escapeChars = "ab";
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape(escapeChars, buf1, 'a', 0);
        util.escape(escapeChars, buf2, 'a', 9999); // large pointer

        assertEquals(buf1.toString(), buf2.toString());
    }

    // -----------------------------------------------------------------
    // Exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testNullEscapeChars_ThrowsNPE() {
        String escapeChars = null;
        StringBuffer buf = new StringBuffer();
        char next = 'a';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);
    }

    @Test(expected = NullPointerException.class)
    public void testNullBuffer_ThrowsNPE() {
        String escapeChars = "abc";
        StringBuffer buf = null;
        char next = 'a';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);
    }

    // -----------------------------------------------------------------
    // Additional sanity checks
    // -----------------------------------------------------------------

    @Test
    public void testMultipleEscapes_SequentialCalls() {
        String escapeChars = "01";
        StringBuffer buf = new StringBuffer();

        util.escape(escapeChars, buf, '0', 0); // present
        util.escape(escapeChars, buf, '2', 1); // absent
        util.escape(escapeChars, buf, '1', 2); // present
        util.escape(escapeChars, buf, '3', 3); // absent

        // Expected: "0\\2" + "1\\3"
        assertEquals("0\\21\\3", buf.toString());
    }
}
