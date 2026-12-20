package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_isSpaceOnly_9_SBTest {

    @Test
    public void testIsSpaceOnly() {
        // SaxEventRecorder does not have a no‑arg constructor; it requires a Context.
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Empty string should be considered space‑only
        assertTrue("Empty string should be space only", recorder.isSpaceOnly(""));

        // Strings containing only various whitespace characters should be space‑only
        assertTrue("Spaces only", recorder.isSpaceOnly("   "));
        assertTrue("Tabs and newlines only", recorder.isSpaceOnly("\t\n\r"));
        assertTrue("Mixed whitespace only", recorder.isSpaceOnly(" \t \n  "));

        // Strings containing any non‑whitespace character should NOT be space‑only
        assertFalse("String with a letter", recorder.isSpaceOnly("a"));
        assertFalse("String with a letter surrounded by spaces", recorder.isSpaceOnly("  a  "));
        assertFalse("String with numbers", recorder.isSpaceOnly("123"));
        assertFalse("String with punctuation", recorder.isSpaceOnly("!@#"));
        assertFalse("String with whitespace and a character", recorder.isSpaceOnly(" \n x"));

        // Verify that a null argument throws NullPointerException (as per implementation)
        try {
            recorder.isSpaceOnly(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
