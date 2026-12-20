package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonEscapeUtil_getObligatoryEscapeCode_1_STest {

    @Test
    public void testGetObligatoryEscapeCode() {
        // Standard JSON escape characters
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));
        assertEquals("\\\\", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));

        // Control character not covered by the explicit cases – should be a Unicode escape
        String unicodeEscape = JsonEscapeUtil.getObligatoryEscapeCode('\u0001');
        assertNotNull(unicodeEscape);
        assertThat(unicodeEscape, Matchers.matchesPattern("\\\\u0001"));

        // Character that does not require escaping – the method may return null or an empty string
        String noEscape = JsonEscapeUtil.getObligatoryEscapeCode('A');
        assertTrue(noEscape == null || noEscape.isEmpty());
    }
}
