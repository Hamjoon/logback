package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // Arrange
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Use a pattern where the first character should be escaped
        // and the second character should not be escaped.
        String pattern = "xa";

        // Act – character that should be escaped (present in escapeChars)
        util.escape(pattern, buf, 'x', 0);
        // Act – character that should NOT be escaped (absent from escapeChars)
        util.escape(pattern, buf, 'a', 1);

        // Assert – the escaped character is prefixed with a back‑slash,
        // and the non‑escaped character is appended unchanged.
        assertEquals("\\xa", buf.toString());
    }
}
