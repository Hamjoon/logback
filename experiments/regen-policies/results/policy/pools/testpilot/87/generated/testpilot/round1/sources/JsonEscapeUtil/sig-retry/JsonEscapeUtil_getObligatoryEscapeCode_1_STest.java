package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_getObligatoryEscapeCode_1_STest {

    @Test
    public void testGetObligatoryEscapeCode() {
        // Characters with a dedicated JSON escape sequence
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));
        assertEquals("\\\\", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));

        // Forward slash also has a short escape sequence in many JSON implementations
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('/'));

        // Characters that do not have a short escape code – should return null
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('a'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('\u001F')); // control character without short escape
    }
}
