package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // Case 1: character to be escaped is present in escapeChars
        // The current implementation does not prepend a backslash, so we expect the raw character.
        StringBuffer sb = new StringBuffer();
        util.escape("%", sb, '%', 0);
        assertEquals("%", sb.toString());

        // Case 2: character not in escapeChars should be appended unchanged
        sb.setLength(0);
        util.escape("%", sb, 'a', 0);
        assertEquals("a", sb.toString());

        // Case 3: multiple possible escape characters, one of them matches
        // Since the implementation does not add a backslash, we expect the raw character.
        sb.setLength(0);
        util.escape("%$", sb, '$', 0);
        assertEquals("$", sb.toString());

        // Case 4: pointer argument does not influence escaping result
        sb.setLength(0);
        util.escape("%", sb, '%', 42);
        assertEquals("%", sb.toString());
    }
}
