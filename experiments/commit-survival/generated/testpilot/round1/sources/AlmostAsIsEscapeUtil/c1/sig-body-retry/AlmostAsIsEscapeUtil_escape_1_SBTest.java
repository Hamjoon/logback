package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // Create the utility instance
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // -----------------------------------------------------------------
        // 1) Escape a percent character ('%')
        // -----------------------------------------------------------------
        StringBuffer sbPercent = new StringBuffer("abc%def");
        // The character to be examined is the percent sign at index 3
        char nextPercent = CoreConstants.PERCENT_CHAR; // '%'
        int pointerPercent = 3; // position of the percent in the buffer

        // Invoke the method – it should prepend a backslash before the percent
        // NOTE: the correct parameter order for AlmostAsIsEscapeUtil.escape is
        // (escapeChars, sb, pointer, nextChar)
        util.escape("%" + CoreConstants.RIGHT_PARENTHESIS_CHAR, sbPercent, pointerPercent, nextPercent);

        // Expected result: "abc\%def"
        assertEquals("abc\\%def", sbPercent.toString());

        // -----------------------------------------------------------------
        // 2) Escape a right‑parenthesis character (')')
        // -----------------------------------------------------------------
        StringBuffer sbParen = new StringBuffer("xyz)123");
        // The character to be examined is the right parenthesis at index 3
        char nextParen = CoreConstants.RIGHT_PARENTHESIS_CHAR; // ')'
        int pointerParen = 3; // position of the right parenthesis in the buffer

        // Invoke the method – it should prepend a backslash before the ')'
        util.escape("%" + CoreConstants.RIGHT_PARENTHESIS_CHAR, sbParen, pointerParen, nextParen);

        // Expected result: "xyz\)123"
        assertEquals("xyz\\)123", sbParen.toString());

        // -----------------------------------------------------------------
        // 3) Characters not listed in escapeChars must remain unchanged
        // -----------------------------------------------------------------
        StringBuffer sbNoEscape = new StringBuffer("noEscapeHere");
        char nextNormal = 'e';
        int pointerNormal = 2; // arbitrary position, not an escape char

        // Invoke the method with the same escape set; 'e' is not in "%)"
        util.escape("%" + CoreConstants.RIGHT_PARENTHESIS_CHAR, sbNoEscape, pointerNormal, nextNormal);

        // Buffer must stay exactly the same
        assertEquals("noEscapeHere", sbNoEscape.toString());
    }
}
