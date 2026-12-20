package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper method to invoke the escape logic and return the resulting
     * {@link StringBuffer} contents as a {@link String}.
     */
    private String escapeChar(char nextChar, String initialContent, String ignoredEscapeChars) {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer buf = new StringBuffer(initialContent);
        // The pointer argument is not used by the implementation, we can pass any int.
        util.escape(ignoredEscapeChars, buf, nextChar, 0);
        return buf.toString();
    }

    /**
     * Verify that the percent character ('%') is escaped by prefixing it with the
     * standard escape character defined in {@link CoreConstants#ESCAPE_CHAR}.
     */
    @Test
    public void testEscapePercentCharacter() {
        // Arrange
        char next = CoreConstants.PERCENT_CHAR; // '%'
        String ignoredEscapeChars = "xyz"; // should be ignored by AlmostAsIsEscapeUtil

        // Act
        String result = escapeChar(next, "", ignoredEscapeChars);

        // Assert
        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Percent character should be escaped with the escape char", expected, result);
    }

    /**
     * Verify that the right parenthesis character (')') is escaped in the same
     * way as the percent character.
     */
    @Test
    public void testEscapeRightParenthesisCharacter() {
        // Arrange
        char next = CoreConstants.RIGHT_PARENTHESIS_CHAR; // ')'
        String ignoredEscapeChars = ""; // any value, will be ignored

        // Act
        String result = escapeChar(next, "", ignoredEscapeChars);

        // Assert
        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;
        assertEquals("Right parenthesis should be escaped with the escape char", expected, result);
    }

    /**
     * Verify that characters not listed as escape characters are appended
     * unchanged.
     */
    @Test
    public void testNoEscapeForOtherCharacters() {
        // Arrange
        char[] nonEscaped = {'a', 'Z', '1', '-', '_'};
        String ignoredEscapeChars = "doesNotMatter";

        for (char ch : nonEscaped) {
            // Act
            String result = escapeChar(ch, "", ignoredEscapeChars);

            // Assert
            String expected = String.valueOf(ch);
            assertEquals("Character '" + ch + "' should not be escaped", expected, result);
        }
    }

    /**
     * Ensure that the method correctly appends to an existing buffer rather than
     * overwriting its current contents.
     */
    @Test
    public void testEscapeAppendsToExistingBuffer() {
        // Arrange
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer buf = new StringBuffer("prefix-");
        char next = CoreConstants.PERCENT_CHAR; // '%'

        // Act
        util.escape("", buf, next, 0);

        // Assert
        String expected = "prefix-" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Escaped character should be appended after existing content", expected, buf.toString());
    }

    /**
     * Verify that passing {@code null} as the {@code escapeChars} argument does not
     * cause a {@link NullPointerException}. The implementation deliberately ignores
     * this argument, so it should be safe.
     */
    @Test
    public void testNullEscapeCharsArgumentIsIgnored() {
        // Arrange
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();
        char next = CoreConstants.PERCENT_CHAR; // '%'

        // Act & Assert – no exception should be thrown
        try {
            util.escape(null, buf, next, 0);
        } catch (Exception e) {
            fail("Calling escape with null escapeChars should not throw, but got: " + e);
        }

        // Verify that the escaping still happened
        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Escaping should still occur even when escapeChars is null", expected, buf.toString());
    }
}
