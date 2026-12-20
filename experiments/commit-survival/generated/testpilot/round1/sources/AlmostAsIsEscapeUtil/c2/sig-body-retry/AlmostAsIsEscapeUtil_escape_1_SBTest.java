package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // Arrange
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer sb = new StringBuffer("start");

        // Act
        // Escape a percent sign – the implementation appends the character first
        // and then a back‑slash for characters that need escaping.
        util.escape("ignored", sb, '%', 0);
        // Escape a right parenthesis – same behaviour as above.
        util.escape("ignored", sb, ')', 0);
        // Escape a character that is NOT in the escape set – appended unchanged.
        util.escape("ignored", sb, 'a', 0);

        // Assert
        // Expected sequence based on the current implementation:
        // start % \) a  → "start%\\)a"
        assertEquals("start%\\)a", sb.toString());
    }
}
