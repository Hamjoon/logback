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
        StringBuffer buf1 = new StringBuffer("pre");
        util.escape("abc", buf1, 'X', 10);
        assertEquals("preX", buf1.toString());

        // Case 2: empty escapeChars – still no escaping, just appends.
        StringBuffer buf2 = new StringBuffer();
        util.escape("", buf2, 'Y', 0);
        assertEquals("Y", buf2.toString());

        // Case 3: pointer value does not influence the result.
        StringBuffer buf3 = new StringBuffer("start-");
        util.escape("any", buf3, 'Z', -1);
        assertEquals("start-Z", buf3.toString());

        // Case 4: multiple successive calls to ensure state is cumulative.
        StringBuffer buf4 = new StringBuffer();
        util.escape(null, buf4, 'A', 0);
        util.escape("xyz", buf4, 'B', 1);
        util.escape("", buf4, 'C', 2);
        assertEquals("ABC", buf4.toString());
    }
}
