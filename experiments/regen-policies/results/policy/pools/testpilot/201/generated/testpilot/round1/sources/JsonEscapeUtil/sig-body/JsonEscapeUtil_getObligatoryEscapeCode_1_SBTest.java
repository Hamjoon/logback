package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_getObligatoryEscapeCode_1_SBTest {

    @Test
    public void testGetObligatoryEscapeCode() {
        // Control characters that have a specific escape sequence
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));

        // Control characters without a dedicated shortcut should be escaped as Unicode
        // Example: character 0x01 should be escaped as "\u0001"
        assertEquals("\\u0001", JsonEscapeUtil.getObligatoryEscapeCode('\u0001'));

        // Characters that have explicit JSON escape codes
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('/'));
        assertEquals("\\\\", JsonEscapeUtil.getObligatoryEscapeCode('\\'));

        // Characters that do not require escaping should return null
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('z'));
    }
}
