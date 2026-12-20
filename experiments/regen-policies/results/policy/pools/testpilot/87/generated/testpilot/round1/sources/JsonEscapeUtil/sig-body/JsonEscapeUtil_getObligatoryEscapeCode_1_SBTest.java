package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_getObligatoryEscapeCode_1_SBTest {

    @Test
    public void testGetObligatoryEscapeCode() {
        // Control characters (c < 32) – verify a few typical escape codes
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));

        // Double‑quote character (0x22)
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));

        // Backslash character (0x5C) – per implementation returns escaped forward slash
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\'));

        // Characters that do not require obligatory escaping should return null
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('z'));
    }
}
