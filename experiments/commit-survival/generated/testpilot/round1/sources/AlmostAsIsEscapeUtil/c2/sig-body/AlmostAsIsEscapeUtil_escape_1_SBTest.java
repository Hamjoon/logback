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

        // Act: escape a percent sign – should be prefixed with a back‑slash
        util.escape("ignored", sb, '%', 0);
        // Act: escape a right parenthesis – should also be prefixed with a back‑slash
        util.escape("ignored", sb, ')', 0);
        // Act: escape a character that is NOT in the escape set – should be appended unchanged
        util.escape("ignored", sb, 'a', 0);

        // Assert
        // Expected sequence: start \% \) a  (backslashes are literal characters)
        assertEquals("start\\%\\)a", sb.toString());
    }
}
