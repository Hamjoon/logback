package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * When the character to be escaped is present in the escapeChars string,
     * the method should simply append that character to the buffer.
     */
    @Test
    public void escape_CharInEscapeChars_AppendsOnlyChar() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = 'b';
        int pointer = 0; // pointer is irrelevant for this implementation

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("b", buf.toString());
    }

    /**
     * When the character is NOT present in escapeChars, a back‑slash must be
     * added before the character.
     */
    @Test
    public void escape_CharNotInEscapeChars_AppendsBackslashAndChar() {
        String escapeChars = "xyz";
        StringBuffer buf = new StringBuffer();
        char next = 'a';
        int pointer = 42; // arbitrary value, not used

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\a", buf.toString());
    }

    /**
     * An empty escapeChars string means no character is allowed to pass through,
     * therefore every character must be escaped with a leading back‑slash.
     */
    @Test
    public void escape_EmptyEscapeChars_EscapesEveryChar() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'c';
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\\c", buf.toString());

        // call again with a different character to ensure consistent behaviour
        util.escape(escapeChars, buf, '1', 0);
        assertEquals("\\c\\1", buf.toString());
    }

    /**
     * Passing a null escapeChars should result in a NullPointerException,
     * because the implementation dereferences the argument directly.
     */
    @Test(expected = NullPointerException.class)
    public void escape_NullEscapeChars_ThrowsNPE() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'x', 0);
    }

    /**
     * The pointer argument is not used by the current implementation.
     * This test verifies that varying the pointer does not affect the output.
     */
    @Test
    public void escape_VaryingPointer_DoesNotAffectResult() {
        String escapeChars = "pqr";
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape(escapeChars, buf1, 'p', 0);
        util.escape(escapeChars, buf2, 'p', 9999); // huge pointer value

        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("p", buf1.toString());
    }

    /**
     * When the character to be escaped is a back‑slash itself, the behaviour
     * depends on whether the escapeChars string contains '\\'.
     */
    @Test
    public void escape_BackslashCharacter_EscapesAccordingToEscapeChars() {
        // case 1: backslash is allowed (present in escapeChars)
        String escapeCharsAllowed = "\\";
        StringBuffer bufAllowed = new StringBuffer();
        util.escape(escapeCharsAllowed, bufAllowed, '\\', 0);
        assertEquals("\\", bufAllowed.toString());

        // case 2: backslash not allowed
        String escapeCharsNotAllowed = "";
        StringBuffer bufNotAllowed = new StringBuffer();
        util.escape(escapeCharsNotAllowed, bufNotAllowed, '\\', 0);
        assertEquals("\\\\", bufNotAllowed.toString()); // two backslashes: one added by method, one is the character itself
    }

    /**
     * Multiple sequential calls should accumulate results correctly.
     */
    @Test
    public void escape_MultipleSequentialCalls_BufferAccumulates() {
        String escapeChars = "ab";
        StringBuffer buf = new StringBuffer();

        // first char allowed
        util.escape(escapeChars, buf, 'a', 0);
        // second char not allowed
        util.escape(escapeChars, buf, 'c', 0);
        // third char allowed
        util.escape(escapeChars, buf, 'b', 0);
        // fourth char not allowed
        util.escape(escapeChars, buf, 'z', 0);

        assertEquals("a\\cb\\z", buf.toString());
    }

    /**
     * Verify that the method does not modify the escapeChars argument.
     */
    @Test
    public void escape_DoesNotMutateEscapeCharsString() {
        String original = "mn";
        String escapeChars = new String(original); // ensure a distinct instance
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, 'x', 0);
        assertEquals("\\x", buf.toString());
        // original string must stay unchanged
        assertEquals("mn", escapeChars);
        assertNotSame(original, escapeChars); // they are different objects but equal content
        assertThat(escapeChars, equalTo(original));
    }

    /**
     * Test with a Unicode character that is present in escapeChars.
     */
    @Test
    public void escape_UnicodeCharacterInEscapeChars_AppendsChar() {
        String escapeChars = "\u2603\u20AC"; // snowman and Euro sign
        StringBuffer buf = new StringBuffer();
        char next = '\u2603'; // snowman
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\u2603", buf.toString());
    }

    /**
     * Test with a Unicode character that is NOT in escapeChars.
     */
    @Test
    public void escape_UnicodeCharacterNotInEscapeChars_EscapesWithBackslash() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = '\u20AC'; // Euro sign
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\\\u20AC", buf.toString());
    }
}
