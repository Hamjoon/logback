package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // 1. Character that must be escaped – a backslash should be inserted before it.
        StringBuffer sbEscaped = new StringBuffer();
        RegularEscapeUtil.escape("xyz", sbEscaped, 'x', 10);
        assertEquals("\\x", sbEscaped.toString());

        // 2. Character that is not in the escape list – should be appended unchanged.
        StringBuffer sbPlain = new StringBuffer();
        RegularEscapeUtil.escape("xyz", sbPlain, 'a', 0);
        assertEquals("a", sbPlain.toString());

        // 3. Multiple successive calls – the buffer should contain the correct mixture
        //    of escaped and non‑escaped characters.
        StringBuffer sbMixed = new StringBuffer();
        RegularEscapeUtil.escape("ab", sbMixed, 'a', 0); // escaped
        RegularEscapeUtil.escape("ab", sbMixed, 'b', 1); // escaped
        RegularEscapeUtil.escape("ab", sbMixed, 'c', 2); // not escaped
        assertEquals("\\a\\bc", sbMixed.toString());

        // 4. Empty escapeChars string – nothing should be escaped.
        StringBuffer sbEmptyEscape = new StringBuffer();
        RegularEscapeUtil.escape("", sbEmptyEscape, 'z', 5);
        assertEquals("z", sbEmptyEscape.toString());
    }
}
