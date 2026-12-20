package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_setLeftTruncate_9_SBTest {

    @Test
    public void testSetLeftTruncate() {
        // Arrange: create a fresh FormatInfo instance; by default leftTruncate should be false
        FormatInfo fi = new FormatInfo();

        // Act & Assert: set to true and verify
        fi.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting to true", fi.isLeftTruncate());

        // Act & Assert: set back to false and verify
        fi.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting to false", fi.isLeftTruncate());

        // Additional sanity check: ensure other properties remain at their defaults
        assertEquals("Default min should be 0", 0, fi.getMin());
        assertEquals("Default max should be Integer.MAX_VALUE", Integer.MAX_VALUE, fi.getMax());
        assertFalse("Default leftPad should be false", fi.isLeftPad());
    }
}
