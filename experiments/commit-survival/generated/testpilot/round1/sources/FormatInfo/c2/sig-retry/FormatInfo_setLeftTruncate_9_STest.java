package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftTruncate_9_STest {

    @Test
    public void testSetLeftTruncate() {
        // Use FormattingInfo which provides the format method
        FormattingInfo fi = new FormattingInfo(0, 5, false, false);

        // Verify the default state
        assertFalse("Initially leftTruncate should be false", fi.isLeftTruncate());

        // Set leftTruncate to true and verify the flag changes
        fi.setLeftTruncate(true);
        assertTrue("After setting to true, leftTruncate should be true", fi.isLeftTruncate());

        // Verify that the formatting now truncates from the left side
        StringBuilder sbLeft = new StringBuilder();
        fi.format(sbLeft, "ABCDEFGHI"); // length 9, max 5 -> keep last 5 characters
        assertEquals("When leftTruncate is true, the right‑most 5 chars should be kept",
                "EFGHI", sbLeft.toString());

        // Reset leftTruncate to false and verify the flag changes back
        fi.setLeftTruncate(false);
        assertFalse("After resetting to false, leftTruncate should be false", fi.isLeftTruncate());

        // Verify that the formatting now truncates from the right side (default behavior)
        StringBuilder sbRight = new StringBuilder();
        fi.format(sbRight, "ABCDEFGHI"); // length 9, max 5 -> keep first 5 characters
        assertEquals("When leftTruncate is false, the left‑most 5 chars should be kept",
                "ABCDE", sbRight.toString());
    }
}
