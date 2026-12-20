package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // Create the utility under test
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 1. Escape a percent character – should be prefixed with a backslash
        //    when the escapeChars argument contains '%'
        StringBuffer sb1 = new StringBuffer("prefix");
        char nextPercent = CoreConstants.PERCENT_CHAR; // '%'
        int pointer1 = sb1.length(); // position after existing content
        util.escape("%", sb1, nextPercent, pointer1);
        assertEquals("prefix\\%", sb1.toString());

        // 2. Escape a right parenthesis – should also be prefixed with a backslash
        //    when the escapeChars argument contains ')'
        StringBuffer sb2 = new StringBuffer("data");
        char nextRParen = CoreConstants.RIGHT_PARENTHESIS_CHAR; // ')'
        int pointer2 = sb2.length();
        util.escape(")", sb2, nextRParen, pointer2);
        assertEquals("data\\)", sb2.toString());

        // 3. A character that is NOT in the escape set should be appended unchanged
        StringBuffer sb3 = new StringBuffer("start");
        char nextA = 'A';
        int pointer3 = sb3.length();
        util.escape(null, sb3, nextA, pointer3);
        assertEquals("startA", sb3.toString());

        // 4. Verify that the method respects the supplied escapeChars argument
        //    – when the set does NOT contain the character, no escape is performed
        StringBuffer sb4 = new StringBuffer();
        char nextPercent2 = CoreConstants.PERCENT_CHAR;
        util.escape("", sb4, nextPercent2, 0);
        assertEquals("%", sb4.toString());

        //    – when the set DOES contain the character, it is escaped
        StringBuffer sb5 = new StringBuffer();
        util.escape("%", sb5, nextPercent2, 0);
        assertEquals("\\%", sb5.toString());
    }
}
