package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        // Arrange
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuilder sb = new StringBuilder();

        // Act – feed a sequence of characters, some of which must be escaped
        util.escape(sb, null, 'a', 0);   // normal character – no escape
        util.escape(sb, null, '%', 1);   // percent – must be escaped
        util.escape(sb, null, ')', 2);   // right parenthesis – must be escaped
        util.escape(sb, null, 'Z', 3);   // another normal character

        // Assert
        // Expected result: "a\%\)Z"
        // In a Java string literal the backslashes have to be escaped:
        assertEquals("a\\%\\)Z", sb.toString());
    }
}
