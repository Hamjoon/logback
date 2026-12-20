package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_isSpaceOnly_9_STest {

    @Test
    public void testIsSpaceOnly() {
        // SaxEventRecorder needs a Context; ContextBase is a simple concrete implementation.
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // 1. Null input should be considered *not* space‑only.
        assertFalse("null should return false", recorder.isSpaceOnly(null));

        // 2. Empty string – no characters, therefore trivially space‑only.
        assertTrue("empty string should return true", recorder.isSpaceOnly(""));

        // 3. String containing only whitespace characters (space, tab, newline, carriage‑return).
        String whitespace = " \t\n\r  ";
        assertTrue("whitespace-only string should return true", recorder.isSpaceOnly(whitespace));

        // 4. String that contains a non‑whitespace character among whitespace.
        String mixed = "  a  ";
        assertFalse("string with non‑whitespace should return false", recorder.isSpaceOnly(mixed));

        // 5. String with Unicode whitespace (e.g., non‑breaking space, em‑space).
        String unicodeWhitespace = "\u00A0\u2003"; // NBSP and EM SPACE – both are whitespace per Character.isWhitespace
        assertTrue("unicode whitespace should return true", recorder.isSpaceOnly(unicodeWhitespace));
    }
}
