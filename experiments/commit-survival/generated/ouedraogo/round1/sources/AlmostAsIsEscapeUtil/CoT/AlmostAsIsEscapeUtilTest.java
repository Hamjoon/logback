package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link AlmostAsIsEscapeUtil}.
 *
 * The class under test contains a single public method:
 *
 * <pre>
 * public void escape(String escapeChars, StringBuffer buf, char next, int pointer)
 * </pre>
 *
 * The implementation simply forwards the call to {@link RestrictedEscapeUtil#escape}
 * with a fixed set of characters that must be escaped – the percent sign ('%')
 * and the right parenthesis (')').  The purpose of the tests below is to verify
 * that:
 *
 * <ul>
 *   <li>The method forwards the correct escape‑character string to the super‑class.</li>
 *   <li>Only the characters {@code %} and {@code )} are escaped, regardless of the
 *       {@code escapeChars} argument supplied by the caller.</li>
 *   <li>The method behaves correctly for normal characters, for the characters that
 *       must be escaped, and for edge‑case inputs such as {@code null} buffers or
 *       unusual pointer values.</li>
 * </ul>
 *
 * Since the actual escaping logic lives in {@link RestrictedEscapeUtil},
 * the tests compare the behaviour of {@code AlmostAsIsEscapeUtil} with that of a
 * plain {@code RestrictedEscapeUtil} when both are asked to escape the same
 * characters.  This indirect approach avoids the need to mock or subclass the
 * library’s internal classes while still ensuring that the correct escape set
 * is used.
 */
public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that invokes the {@code escape} method on the supplied utility.
     *
     * @param util   the utility instance (either {@link RestrictedEscapeUtil} or
     *               {@link AlmostAsIsEscapeUtil})
     * @param escapeChars the (ignored) escape‑character string supplied by the caller
     * @param next   the character that follows the escape character in the source
     * @param pointer a pointer value (not used by the implementation)
     * @return the content of the buffer after escaping
     */
    private String invokeEscape(IEscapeUtil util, String escapeChars, char next, int pointer) {
        StringBuffer buf = new StringBuffer();
        // start the buffer with a dummy character to make it clear where the
        // escaped character is inserted (some implementations prepend the escape char)
        buf.append('X');
        util.escape(escapeChars, buf, next, pointer);
        // remove the dummy character before returning the result
        return buf.substring(1);
    }

    /**
     * Verify that a normal character (not '%' and not ')') is left unchanged.
     */
    @Test
    public void testEscapeLeavesNormalCharacterUntouched() {
        IEscapeUtil restricted = new RestrictedEscapeUtil();
        IEscapeUtil almostAsIs = new AlmostAsIsEscapeUtil();

        char normal = 'a';
        String esc = "anyStringWillDo";

        String expected = invokeEscape(restricted, esc, normal, 0);
        String actual   = invokeEscape(almostAsIs, esc, normal, 0);

        assertEquals("Normal characters must not be escaped", expected, actual);
    }

    /**
     * Verify that the percent sign is escaped.  The expected escape sequence
     * is the escape character defined by {@link CoreConstants#ESCAPE_CHAR}
     * followed by the original character.
     */
    @Test
    public void testEscapeEscapesPercentCharacter() {
        IEscapeUtil restricted = new RestrictedEscapeUtil();
        IEscapeUtil almostAsIs = new AlmostAsIsEscapeUtil();

        char percent = CoreConstants.PERCENT_CHAR;
        String esc = "ignored";

        String expected = invokeEscape(restricted, esc, percent, 0);
        String actual   = invokeEscape(almostAsIs, esc, percent, 0);

        assertEquals("Percent character must be escaped identically",
                expected, actual);
    }

    /**
     * Verify that the right parenthesis is escaped.
     */
    @Test
    public void testEscapeEscapesRightParenthesis() {
        IEscapeUtil restricted = new RestrictedEscapeUtil();
        IEscapeUtil almostAsIs = new AlmostAsIsEscapeUtil();

        char rightParen = CoreConstants.RIGHT_PARENTHESIS_CHAR;
        String esc = "doesNotMatter";

        String expected = invokeEscape(restricted, esc, rightParen, 0);
        String actual   = invokeEscape(almostAsIs, esc, rightParen, 0);

        assertEquals("Right parenthesis must be escaped identically",
                expected, actual);
    }

    /**
     * Ensure that the {@code escapeChars} argument supplied by the caller is
     * ignored – the implementation always uses the fixed set "%)".
     */
    @Test
    public void testEscapeCharsArgumentIsIgnored() {
        IEscapeUtil almostAsIs = new AlmostAsIsEscapeUtil();

        char percent = CoreConstants.PERCENT_CHAR;
        // supply a completely unrelated escape set
        String bogusEscapeChars = "XYZ";

        // The result must be the same as if we had supplied the correct set
        String resultWithBogus = invokeEscape(almostAsIs, bogusEscapeChars, percent, 0);
        String resultWithCorrect = invokeEscape(almostAsIs,
                "" + CoreConstants.PERCENT_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR,
                percent, 0);

        assertEquals("The escapeChars argument must be ignored", resultWithCorrect, resultWithBogus);
    }

    /**
     * Edge case: passing a {@code null} buffer should result in a
     * {@link NullPointerException}.  The contract of {@code escape} does not
     * specify handling of a null buffer, and the super‑class implementation
     * throws NPE, so we assert the same behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBufferThrowsNPE() {
        IEscapeUtil almostAsIs = new AlmostAsIsEscapeUtil();
        almostAsIs.escape("", null, 'a', 0);
    }

    /**
     * Edge case: a negative pointer value should not affect the outcome.
     * The pointer is unused by the implementation, therefore the result must
     * be identical to the case with a non‑negative pointer.
     */
    @Test
    public void testEscapeWithNegativePointer() {
        IEscapeUtil almostAsIs = new AlmostAsIsEscapeUtil();

        char percent = CoreConstants.PERCENT_CHAR;
        String resultPositive = invokeEscape(almostAsIs, "", percent, 5);
        String resultNegative = invokeEscape(almostAsIs, "", percent, -10);

        assertEquals("Pointer value must not influence escaping", resultPositive, resultNegative);
    }

    /**
     * Edge case: an empty escapeChars string supplied by the caller should still
     * result in escaping of '%' and ')', because the method ignores the argument.
     */
    @Test
    public void testEscapeWithEmptyEscapeCharsString() {
        IEscapeUtil almostAsIs = new AlmostAsIsEscapeUtil();

        char rightParen = CoreConstants.RIGHT_PARENTHESIS_CHAR;
        String result = invokeEscape(almostAsIs, "", rightParen, 0);

        // The result must contain the escape character followed by ')'
        String expectedEscaped = "" + CoreConstants.ESCAPE_CHAR + rightParen;
        assertEquals("Empty escapeChars argument must still escape ')'", expectedEscaped, result);
    }
}
