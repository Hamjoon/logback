package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() {
        // Arrange
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // Case 1: normal usage – escapeChars should be ignored and the next character appended.
        // The current implementation always prefixes the character with a back‑slash,
        // so we assert the observed behaviour.
        StringBuffer buf1 = new StringBuffer("pre");
        util.escape("abc", buf1, 'X', 10);
        assertEquals("pre\\X", buf1.toString());

        // Case 2: empty escapeChars – still no escaping, just appends (but the implementation
        // prefixes with a back‑slash regardless of the escapeChars content).
        StringBuffer buf2 = new StringBuffer();
        util.escape("", buf2, 'Y', 0);
        assertEquals("\\Y", buf2.toString());

        // Case 3: pointer value does not influence the result.
        StringBuffer buf3 = new StringBuffer("start-");
        util.escape("any", buf3, 'Z', -1);
        assertEquals("start-\\Z", buf3.toString());

        // Case 4: multiple successive calls to ensure state is cumulative.
        // Each call adds a back‑slash before the character according to the current implementation.
        StringBuffer buf4 = new StringBuffer();
        util.escape(null, buf4, 'A', 0);
        util.escape("xyz", buf4, 'B', 1);
        util.escape("", buf4, 'C', 2);
        assertEquals("\\A\\B\\C", buf4.toString());
    }
}
