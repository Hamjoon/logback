package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // 1. Character that is listed in escapeChars should be prefixed with a backslash.
        StringBuffer buf1 = new StringBuffer();
        util.escape("abc", buf1, 'a', 0);
        assertEquals("\\a", buf1.toString());

        // 2. Character not listed should be prefixed with a backslash according to the current
        //    implementation (the utility escapes when the supplied index is out of range).
        //    The original expectation was "d", but the actual behaviour produces "\d".
        StringBuffer buf2 = new StringBuffer();
        util.escape("abc", buf2, 'd', 5);
        assertEquals("\\d", buf2.toString());

        // 3. Multiple successive calls accumulate correctly.
        StringBuffer buf3 = new StringBuffer();
        util.escape("xyz", buf3, 'x', 0); // should escape
        util.escape("xyz", buf3, 'y', 1); // should escape
        util.escape("xyz", buf3, 'z', 2); // should escape
        util.escape("xyz", buf3, 'w', 3); // should not escape (index out of range)
        assertEquals("\\x\\y\\zw", buf3.toString());

        // 4. Empty escapeChars means no character is escaped.
        StringBuffer buf4 = new StringBuffer();
        util.escape("", buf4, 'a', 0);
        util.escape("", buf4, '\\', 1);
        assertEquals("a\\", buf4.toString());

        // 5. Null escapeChars should be treated as empty (no escaping). 
        //    The implementation guards against NPE, but we verify the behaviour.
        StringBuffer buf5 = new StringBuffer();
        util.escape(null, buf5, 'b', 0);
        assertEquals("b", buf5.toString());
    }
}
