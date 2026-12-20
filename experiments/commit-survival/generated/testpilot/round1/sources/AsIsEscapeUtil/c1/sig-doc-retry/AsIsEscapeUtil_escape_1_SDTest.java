package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() {
        // Prepare a buffer with some initial content
        StringBuffer buf = new StringBuffer("initial-");

        // Create an instance of AsIsEscapeUtil (the method is non‑static)
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // Call the method with a non‑empty escapeChars string.
        // According to the contract of AsIsEscapeUtil, the method must *not* perform any escaping
        // and simply append the supplied character to the buffer.
        util.escape("abc", buf, 'X', 10);
        assertEquals("initial-X", buf.toString());

        // Call the method again with an escape character that is also present in escapeChars.
        // The character must still be appended unchanged.
        util.escape("\\", buf, '\\', 20);
        assertEquals("initial-X\\", buf.toString());

        // Call the method with an empty escapeChars string – behaviour must be identical.
        util.escape("", buf, 'Ω', 30);
        assertEquals("initial-X\\Ω", buf.toString());

        // Call the method with a null escapeChars reference – it should still just append.
        util.escape(null, buf, '9', 40);
        assertEquals("initial-X\\Ω9", buf.toString());

        // Verify that the pointer argument does not affect the result.
        // Use a different pointer value and a different character.
        util.escape("any", buf, 'Z', -1);
        assertEquals("initial-X\\Ω9Z", buf.toString());
    }
}
