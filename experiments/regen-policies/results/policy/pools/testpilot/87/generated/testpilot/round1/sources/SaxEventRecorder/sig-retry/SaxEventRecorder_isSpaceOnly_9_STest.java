package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_isSpaceOnly_9_STest {

    @Test
    public void testIsSpaceOnly() {
        // SaxEventRecorder needs a Context; ContextBase is a simple concrete implementation.
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // 1. Empty string – no characters, therefore trivially space‑only.
        assertTrue("empty string should return true", recorder.isSpaceOnly(""));

        // 2. String containing only whitespace characters (space, tab, newline, carriage‑return).
        String whitespace = " \t\n\r  ";
        assertTrue("whitespace‑only string should return true", recorder.isSpaceOnly(whitespace));

        // 3. String that contains a non‑whitespace character among whitespace.
        String mixed = "  a  ";
        assertFalse("string with non‑whitespace should return false", recorder.isSpaceOnly(mixed));

        // 4. String with Unicode whitespace (e.g., non‑breaking space, em‑space).
        // SaxEventRecorder.isSpaceOnly uses String.trim(), which only trims characters
        // <= '\u0020'. Therefore Unicode whitespace is *not* trimmed and the method
        // should return false for such input.
        String unicodeWhitespace = "\u00A0\u2003"; // NBSP and EM SPACE
        assertFalse("unicode whitespace should return false (trim does not remove it)", recorder.isSpaceOnly(unicodeWhitespace));
    }
}
