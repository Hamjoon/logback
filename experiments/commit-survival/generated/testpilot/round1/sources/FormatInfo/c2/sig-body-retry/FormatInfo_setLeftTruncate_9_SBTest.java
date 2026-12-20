package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftTruncate_9_SBTest {

    @Test
    public void testSetLeftTruncate() {
        // Arrange: create a fresh FormatInfo instance
        FormatInfo formatInfo = new FormatInfo();

        // Capture the initial state (we don't make any assumptions about it)
        boolean initialState = formatInfo.isLeftTruncate();

        // Act: enable left truncation
        formatInfo.setLeftTruncate(true);

        // Assert: the flag is now true
        assertTrue("leftTruncate should be true after setLeftTruncate(true)", formatInfo.isLeftTruncate());

        // Act: disable left truncation again
        formatInfo.setLeftTruncate(false);

        // Assert: the flag is back to false
        assertFalse("leftTruncate should be false after setLeftTruncate(false)", formatInfo.isLeftTruncate());

        // Optional: verify that we can restore the original state
        formatInfo.setLeftTruncate(initialState);
        assertEquals("leftTruncate should be restored to its original value", initialState, formatInfo.isLeftTruncate());
    }
}
