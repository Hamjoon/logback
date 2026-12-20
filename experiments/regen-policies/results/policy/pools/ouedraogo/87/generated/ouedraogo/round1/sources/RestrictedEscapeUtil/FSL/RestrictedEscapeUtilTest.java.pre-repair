package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * Verify that when the character to be escaped is present in the
     * {@code escapeChars} string the method appends only that character.
     */
    @Test
    public void escape_AppendsCharWhenInEscapeChars() {
        StringBuffer sb = new StringBuffer();
        util.escape("ab", sb, 'a', 0);
        assertEquals("a", sb.toString());

        sb.setLength(0);
        util.escape("xyz", sb, 'y', 42);
        assertEquals("y", sb.toString());
    }

    /**
     * Verify that when the character is **not** present in {@code escapeChars}
     * the method prepends a back‑slash before the character.
     */
    @Test
    public void escape_PrependsBackslashWhenCharNotInEscapeChars() {
        StringBuffer sb = new StringBuffer();
        util.escape("ab", sb, 'c', 0);
        assertEquals("\\c", sb.toString());

        sb.setLength(0);
        util.escape("123", sb, '0', 10);
        assertEquals("\\0", sb.toString());
    }

    /**
     * An empty {@code escapeChars} string means *no* character is considered
     * escaped, therefore every input character must be back‑slashed.
     */
    @Test
    public void escape_WithEmptyEscapeCharsAlwaysPrependsBackslash() {
        StringBuffer sb = new StringBuffer();
        util.escape("", sb, 'x', 5);
        assertEquals("\\x", sb.toString());

        sb.setLength(0);
        util.escape("", sb, '\\', 7);
        assertEquals("\\\\", sb.toString()); // back‑slash itself is escaped
    }

    /**
     * The back‑slash character can be part of {@code escapeChars}. In that case
     * it must be emitted **once**, not doubled.
     */
    @Test
    public void escape_BackslashInEscapeCharsIsNotEscapedTwice() {
        StringBuffer sb = new StringBuffer();
        util.escape("\\", sb, '\\', 0);
        assertEquals("\\", sb.toString());

        sb.setLength(0);
        util.escape("\\a", sb, '\\', 0);
        assertEquals("\\", sb.toString());

        sb.setLength(0);
        util.escape("\\a", sb, 'a', 0);
        assertEquals("a", sb.toString());
    }

    /**
     * The {@code pointer} argument is not used by the implementation.
     * Supplying different values must not affect the output.
     */
    @Test
    public void escape_PointerParameterIsIgnored() {
        StringBuffer sb1 = new StringBuffer();
        StringBuffer sb2 = new StringBuffer();

        util.escape("ab", sb1, 'c', 0);
        util.escape("ab", sb2, 'c', 999);
        assertEquals(sb1.toString(), sb2.toString());
    }

    /**
     * The method must **append** to the existing content of the buffer,
     * never replace it.
     */
    @Test
    public void escape_AppendsToExistingBufferContent() {
        StringBuffer sb = new StringBuffer("pre-");
        util.escape("xyz", sb, 'y', 0);   // y is in escapeChars → just 'y'
        assertEquals("pre-y", sb.toString());

        sb.append("|");
        util.escape("xyz", sb, 'q', 0);   // q not in escapeChars → "\q"
        assertEquals("pre-y|\\q", sb.toString());
    }

    /**
     * Passing {@code null} for {@code escapeChars} should result in a
     * {@link NullPointerException} because the implementation calls
     * {@code escapeChars.indexOf(...)} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void escape_NullEscapeCharsThrowsNPE() {
        StringBuffer sb = new StringBuffer();
        util.escape(null, sb, 'a', 0);
    }

    /**
     * Verify that Unicode characters are handled correctly.
     */
    @Test
    public void escape_UnicodeCharacters() {
        StringBuffer sb = new StringBuffer();
        util.escape("λµ", sb, 'λ', 0);
        assertEquals("λ", sb.toString());

        sb.setLength(0);
        util.escape("λµ", sb, 'π', 0);
        assertEquals("\\π", sb.toString());
    }

    /**
     * Ensure that the method does not modify the {@code escapeChars} string.
     */
    @Test
    public void escape_DoesNotModifyEscapeCharsArgument() {
        String escapeChars = "ab";
        StringBuffer sb = new StringBuffer();
        util.escape(escapeChars, sb, 'c', 0);
        // The original string must stay unchanged.
        assertEquals("ab", escapeChars);
    }
}
