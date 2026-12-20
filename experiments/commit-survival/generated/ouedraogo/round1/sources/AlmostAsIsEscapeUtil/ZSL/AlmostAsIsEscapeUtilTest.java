package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AlmostAsIsEscapeUtil}.
 *
 * <p>The class under test only overrides {@link #escape(String, StringBuffer, char, int)}
 * and forwards a hard‑coded set of characters (the percent sign and the right parenthesis)
 * to {@link RestrictedEscapeUtil#escape(String, StringBuffer, char, int)}.
 *
 * <p>Since {@link RestrictedEscapeUtil} is part of the production code and its
 * implementation is not visible here, the tests focus on the observable contract:
 *
 * <ul>
 *   <li>Only ‘%’ and ‘)’ are escaped (by prefixing the escape character defined in
 *       {@link CoreConstants#ESCAPE_CHAR}).</li>
 *   <li>All other characters are left untouched.</li>
 *   <li>The method ignores the {@code escapeChars} argument supplied by the caller.</li>
 *   <li>The {@code pointer} argument does not influence the result.</li>
 *   <li>A {@code null} {@link StringBuffer} results in a {@link NullPointerException}
 *       (the same behaviour as the superclass).</li>
 * </ul>
 *
 * <p>The tests are written against JUnit 4 and rely only on public APIs that are
 * declared in the provided signatures.
 */
public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that creates a fresh instance of the class under test.
     */
    private AlmostAsIsEscapeUtil newInstance() {
        return new AlmostAsIsEscapeUtil();
    }

    /**
     * Verifies that a percent sign is escaped by prefixing it with the escape character.
     */
    @Test
    public void escape_percentIsEscaped() {
        AlmostAsIsEscapeUtil util = newInstance();
        StringBuffer sb = new StringBuffer("prefix");
        char next = CoreConstants.PERCENT_CHAR; // '%'
        util.escape("ignored", sb, next, 0);
        String expected = "prefix" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Percent sign should be escaped", expected, sb.toString());
    }

    /**
     * Verifies that a right parenthesis is escaped.
     */
    @Test
    public void escape_rightParenthesisIsEscaped() {
        AlmostAsIsEscapeUtil util = newInstance();
        StringBuffer sb = new StringBuffer();
        char next = CoreConstants.RIGHT_PARENTHESIS_CHAR; // ')'
        util.escape("", sb, next, 10);
        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;
        assertEquals("Right parenthesis should be escaped", expected, sb.toString());
    }

    /**
     * Characters that are *not* in the hard‑coded escape set must be left unchanged.
     */
    @Test
    public void escape_nonEscapedCharacterIsUnchanged() {
        AlmostAsIsEscapeUtil util = newInstance();
        StringBuffer sb = new StringBuffer("abc");
        char next = 'X';
        util.escape("any", sb, next, 5);
        assertEquals("Buffer should stay unchanged for non‑escaped chars", "abc", sb.toString());
    }

    /**
     * Multiple successive calls must correctly escape only the relevant characters.
     */
    @Test
    public void escape_multipleCallsProduceCorrectResult() {
        AlmostAsIsEscapeUtil util = newInstance();
        StringBuffer sb = new StringBuffer();

        // 1. escape '%'
        util.escape(null, sb, CoreConstants.PERCENT_CHAR, 0);
        // 2. ordinary character 'a' – should not be escaped
        util.escape(null, sb, 'a', 1);
        // 3. escape ')'
        util.escape(null, sb, CoreConstants.RIGHT_PARENTHESIS_CHAR, 2);
        // 4. another ordinary character '-'
        util.escape(null, sb, '-', 3);

        String expected = ""
                + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR   // escaped '%'
                + "a"
                + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR // escaped ')'
                + "-";

        assertEquals("Combined escape sequence is incorrect", expected, sb.toString());
    }

    /**
     * The {@code escapeChars} argument supplied by the caller must be ignored.
     * We pass a string containing characters that would normally be escaped by a
     * generic escape util (e.g. '\\', '{', '}') and verify that they are *not*
     * escaped by {@code AlmostAsIsEscapeUtil}.
     */
    @Test
    public void escape_ignoresCallerProvidedEscapeChars() {
        AlmostAsIsEscapeUtil util = newInstance();
        StringBuffer sb = new StringBuffer();

        // Provide an escapeChars string that contains characters other than % and )
        String callerEscapeChars = "{}\\";
        // Try to escape '{' – should remain unchanged
        util.escape(callerEscapeChars, sb, '{', 0);
        // Try to escape '\\' – should remain unchanged
        util.escape(callerEscapeChars, sb, CoreConstants.ESCAPE_CHAR, 1);
        // Finally escape a character that *is* in the hard‑coded set
        util.escape(callerEscapeChars, sb, CoreConstants.PERCENT_CHAR, 2);

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Only '%' and ')' should be escaped, caller's escapeChars must be ignored",
                expected, sb.toString());
    }

    /**
     * The {@code pointer} argument does not affect the escaping result.
     * We invoke the method with two different pointer values for the same character
     * and assert that the output is identical.
     */
    @Test
    public void escape_pointerDoesNotAffectResult() {
        AlmostAsIsEscapeUtil util = newInstance();

        StringBuffer sb1 = new StringBuffer();
        util.escape(null, sb1, CoreConstants.PERCENT_CHAR, 0);

        StringBuffer sb2 = new StringBuffer();
        util.escape(null, sb2, CoreConstants.PERCENT_CHAR, 999);

        assertEquals("Escaping must be independent of pointer value",
                sb1.toString(), sb2.toString());
    }

    /**
     * Passing a {@code null} {@link StringBuffer} should result in a {@link NullPointerException},
     * mirroring the behaviour of the superclass implementation.
     */
    @Test(expected = NullPointerException.class)
    public void escape_nullBufferThrowsNPE() {
        AlmostAsIsEscapeUtil util = newInstance();
        util.escape(null, null, CoreConstants.PERCENT_CHAR, 0);
    }
}
