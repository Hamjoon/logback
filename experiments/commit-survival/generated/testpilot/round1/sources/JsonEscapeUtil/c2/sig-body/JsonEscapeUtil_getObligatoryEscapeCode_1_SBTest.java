package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_getObligatoryEscapeCode_1_SBTest {

    @Test
    public void testGetObligatoryEscapeCode() {
        // Control character (newline, code point 10) – should be escaped as "\n"
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));

        // Double‑quote character – should be escaped as "\""
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));

        // Backslash character – should be escaped as "\/"
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\'));

        // A regular printable character that does not require escaping – should return null
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));

        // Another control character (tab, code point 9) – should be escaped as "\t"
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
    }
}
