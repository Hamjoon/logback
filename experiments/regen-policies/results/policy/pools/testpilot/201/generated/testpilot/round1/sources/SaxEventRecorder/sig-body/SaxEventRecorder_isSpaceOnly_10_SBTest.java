package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_isSpaceOnly_10_SBTest {

    @Test
    public void testIsSpaceOnly() {
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Empty string – should be considered space‑only
        assertTrue("Empty string should be space only", recorder.isSpaceOnly(""));

        // Strings that contain only various whitespace characters
        assertTrue("Spaces only", recorder.isSpaceOnly("   "));
        assertTrue("Tabs and newlines only", recorder.isSpaceOnly("\t\n\r"));
        assertTrue("Mixed whitespace", recorder.isSpaceOnly(" \t \n  "));

        // Strings that contain at least one non‑whitespace character
        assertFalse("Single non‑whitespace character", recorder.isSpaceOnly("a"));
        assertFalse("Non‑whitespace surrounded by spaces", recorder.isSpaceOnly(" a "));
        assertFalse("Non‑ASCII whitespace (NBSP) is not trimmed", recorder.isSpaceOnly("\u00A0"));

        // String with whitespace and a non‑whitespace character in the middle
        assertFalse("Whitespace with embedded character", recorder.isSpaceOnly("  x  "));
    }
}
