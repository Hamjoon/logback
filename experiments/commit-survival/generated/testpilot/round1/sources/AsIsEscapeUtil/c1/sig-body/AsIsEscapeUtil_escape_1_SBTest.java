package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AsIsEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // 1. Non‑empty buffer: verify that the original content is preserved
        //    and that a backslash plus the next character are appended.
        StringBuffer sb1 = new StringBuffer("pre");
        util.escape("abc", sb1, 'X', 10);
        assertEquals("pre\\X", sb1.toString());

        // 2. Empty buffer: the method should simply produce a backslash and the next char.
        StringBuffer sb2 = new StringBuffer();
        util.escape("", sb2, 'y', -1);
        assertEquals("\\y", sb2.toString());

        // 3. Next character is a backslash itself: the result should be two backslashes.
        StringBuffer sb3 = new StringBuffer("test");
        util.escape(null, sb3, '\\', 0);
        assertEquals("test\\\\", sb3.toString());

        // 4. Multiple successive calls accumulate correctly.
        StringBuffer sb4 = new StringBuffer();
        util.escape("any", sb4, 'a', 0);
        util.escape("any", sb4, 'b', 1);
        assertEquals("\\a\\b", sb4.toString());
    }
}
