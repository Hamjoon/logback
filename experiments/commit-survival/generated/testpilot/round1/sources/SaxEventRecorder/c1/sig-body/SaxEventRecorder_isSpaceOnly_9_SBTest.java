package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_isSpaceOnly_9_SBTest {

    @Test
    public void testIsSpaceOnly() {
        // Arrange: create a recorder with a dummy context
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Act & Assert: strings that contain only whitespace should return true
        assertTrue("Empty string should be considered space‑only", recorder.isSpaceOnly(""));
        assertTrue("String with spaces only should be considered space‑only", recorder.isSpaceOnly("   "));
        assertTrue("String with tabs and newlines only should be considered space‑only", recorder.isSpaceOnly("\t\n  "));

        // Act & Assert: strings that contain any non‑whitespace character should return false
        assertFalse("String with a non‑whitespace character should not be space‑only", recorder.isSpaceOnly(" a "));
        assertFalse("String with only letters should not be space‑only", recorder.isSpaceOnly("text"));

        // Act & Assert: passing null should throw NullPointerException (as per String.trim contract)
        try {
            recorder.isSpaceOnly(null);
            fail("Expected NullPointerException when bodyStr is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
