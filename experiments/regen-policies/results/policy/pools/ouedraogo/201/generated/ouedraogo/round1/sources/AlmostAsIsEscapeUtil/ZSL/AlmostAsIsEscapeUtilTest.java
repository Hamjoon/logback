package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtilTest {

    private final AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

    /**
     * Verify that a percent sign is escaped with the standard escape character.
     */
    @Test
    public void testEscapesPercentCharacter() {
        StringBuffer sb = new StringBuffer();
        sb.append('%');                                   // buffer: "%"
        util.escape("ignored", sb, '%', sb.length() - 1); // pointer points to the '%'
        assertEquals("" + CoreConstants.ESCAPE_CHAR + '%', sb.toString());
    }

    /**
     * Verify that a right parenthesis is escaped.
     */
    @Test
    public void testEscapesRightParenthesisCharacter() {
        StringBuffer sb = new StringBuffer();
        sb.append(')');                                   // buffer: ")"
        util.escape("", sb, ')', sb.length() - 1);
        assertEquals("" + CoreConstants.ESCAPE_CHAR + ')', sb.toString());
    }

    /**
     * Characters other than '%' and ')' must remain untouched.
     */
    @Test
    public void testDoesNotEscapeOtherCharacters() {
        char[] others = {'a', 'b', '1', '(', '[', '{', '}' , 'x'};
        for (char c : others) {
            StringBuffer sb = new StringBuffer();
            sb.append(c);
            util.escape("any", sb, c, sb.length() - 1);
            assertEquals("Character '" + c + "' should not be escaped", String.valueOf(c), sb.toString());
        }
    }

    /**
     * Escape must be performed at the correct position when the character
     * appears in the middle of an existing string.
     */
    @Test
    public void testEscapesInMiddleOfString() {
        StringBuffer sb = new StringBuffer("x%y"); // buffer: "x%y"
        // percent is at index 1
        util.escape("", sb, '%', 1);
        assertEquals("x" + CoreConstants.ESCAPE_CHAR + "%y", sb.toString());
    }

    /**
     * Multiple invocations must each escape only the characters that need it.
     */
    @Test
    public void testMultipleEscapes() {
        StringBuffer sb = new StringBuffer();
        // Build the string step‑by‑step, escaping after each append.
        for (char ch : new char[]{'%', ')', '%', 'a', '%'}) {
            sb.append(ch);
            util.escape("", sb, ch, sb.length() - 1);
        }
        // Expected: \% \) \% a \%
        String expected = "" + CoreConstants.ESCAPE_CHAR + '%' +
                          CoreConstants.ESCAPE_CHAR + ')' +
                          CoreConstants.ESCAPE_CHAR + '%' +
                          'a' +
                          CoreConstants.ESCAPE_CHAR + '%';
        assertEquals(expected, sb.toString());
    }

    /**
     * The first argument (additionalEscapeChars) is deliberately ignored by
     * {@link AlmostAsIsEscapeUtil}; the behaviour must be the same irrespective
     * of its value.
     */
    @Test
    public void testEscapeCharsParameterIsIgnored() {
        // Pass a string that does NOT contain '%' or ')'
        StringBuffer sb1 = new StringBuffer();
        sb1.append('%');
        util.escape("XYZ", sb1, '%', sb1.length() - 1);
        assertEquals("" + CoreConstants.ESCAPE_CHAR + '%', sb1.toString());

        // Pass a different string; still only ')' gets escaped
        StringBuffer sb2 = new StringBuffer();
        sb2.append(')');
        util.escape("ABC", sb2, ')', sb2.length() - 1);
        assertEquals("" + CoreConstants.ESCAPE_CHAR + ')', sb2.toString());
    }

    /**
     * Ensure the class implements the expected interface.
     */
    @Test
    public void testImplementsInterface() {
        assertTrue("AlmostAsIsEscapeUtil should implement IEscapeUtil",
                util instanceof IEscapeUtil);
    }
}
