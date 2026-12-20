package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_STest {

    @Test
    public void testBasicEscape() {
        // null input should throw NullPointerException (the current implementation does not accept null)
        assertThrows(NullPointerException.class,
                () -> RegularEscapeUtil.basicEscape(null));

        // empty string should stay empty
        assertEquals("", RegularEscapeUtil.basicEscape(""));

        // string without regex‑meta characters should be unchanged
        String plain = "plainText123";
        assertEquals(plain, RegularEscapeUtil.basicEscape(plain));

        // dot and backslash must be escaped
        String withDotAndBackslash = "a.b\\c";
        // expected: a\.b\\c  (dot escaped, backslash doubled)
        assertEquals("a\\.b\\\\c", RegularEscapeUtil.basicEscape(withDotAndBackslash));

        // a mixture of several meta‑characters
        String complex = "*+?{}[]()|^$.";
        // each meta‑character should be prefixed with a backslash
        String expected = "\\*\\+\\?\\{\\}\\[\\]\\(\\)\\|\\^\\$\\.";
        assertEquals(expected, RegularEscapeUtil.basicEscape(complex));

        // ensure that already escaped sequences are not double‑escaped
        String alreadyEscaped = "\\*already\\escaped\\.";
        // the method should only escape the backslashes that are not part of an escape sequence,
        // resulting in double backslashes for each original backslash
        assertEquals("\\\\*already\\\\escaped\\\\\\.", RegularEscapeUtil.basicEscape(alreadyEscaped));
    }
}
