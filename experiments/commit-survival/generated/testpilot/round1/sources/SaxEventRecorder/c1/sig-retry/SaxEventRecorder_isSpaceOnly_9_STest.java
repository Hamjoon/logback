package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_isSpaceOnly_9_STest {

    @Test
    public void testIsSpaceOnly() {
        // SaxEventRecorder requires a Context instance; use ContextBase (a concrete implementation)
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // null input – should be reported as not space‑only
        assertFalse(recorder.isSpaceOnly(null));

        // empty string – contains no non‑whitespace characters, therefore true
        assertTrue(recorder.isSpaceOnly(""));

        // string consisting solely of whitespace characters (space, tab, newline, carriage‑return)
        assertTrue(recorder.isSpaceOnly(" \t\n\r"));

        // string that contains at least one non‑whitespace character
        assertFalse(recorder.isSpaceOnly(" abc "));
    }
}
