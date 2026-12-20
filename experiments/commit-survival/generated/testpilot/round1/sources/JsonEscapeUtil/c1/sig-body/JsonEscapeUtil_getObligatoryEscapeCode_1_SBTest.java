package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_getObligatoryEscapeCode_1_SBTest {

    @Test
    public void testGetObligatoryEscapeCode() {
        // Control character: newline (0x0A) should be escaped as "\n"
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));

        // Double quote (0x22) should be escaped as "\""
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));

        // Backslash (0x5C) should be escaped as "\/"
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\'));

        // A regular printable character should return null (no obligatory escape)
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));
    }
}
