package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // Case 1: character is in the escape set → a backslash should be prefixed
        StringBuffer sb1 = new StringBuffer();
        RegularEscapeUtil.escape("abc", sb1, 'a', 0);
        assertEquals("\\a", sb1.toString());

        // Case 2: character is NOT in the escape set → no backslash added
        StringBuffer sb2 = new StringBuffer();
        RegularEscapeUtil.escape("abc", sb2, 'd', 0);
        assertEquals("d", sb2.toString());

        // Case 3: multiple successive calls accumulate correctly
        StringBuffer sb3 = new StringBuffer();
        RegularEscapeUtil.escape("xyz", sb3, 'x', 0);
        RegularEscapeUtil.escape("xyz", sb3, 'y', 1);
        RegularEscapeUtil.escape("xyz", sb3, 'z', 2);
        assertEquals("\\x\\y\\z", sb3.toString());

        // Case 4: empty escape set never adds a backslash
        StringBuffer sb4 = new StringBuffer();
        RegularEscapeUtil.escape("", sb4, 'k', 0);
        assertEquals("k", sb4.toString());

        // Case 5: pointer argument does not affect escaping (verify with different values)
        StringBuffer sb5 = new StringBuffer();
        RegularEscapeUtil.escape("m", sb5, 'm', 5);
        assertEquals("\\m", sb5.toString());
        sb5.append('|');
        RegularEscapeUtil.escape("m", sb5, 'n', 10);
        assertEquals("\\m|n", sb5.toString());
    }
}
