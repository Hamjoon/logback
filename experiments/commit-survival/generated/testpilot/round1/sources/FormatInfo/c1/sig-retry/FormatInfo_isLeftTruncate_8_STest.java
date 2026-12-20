// Use this package and copy the imports your test needs.
package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link FormatInfo#isLeftTruncate()}.
 */
public class FormatInfo_isLeftTruncate_8_STest {

    @Test
    public void testIsLeftTruncate() {
        // 1. Default instance should have leftTruncate = true (as per current implementation)
        FormatInfo defaultInfo = new FormatInfo();
        assertTrue("Default leftTruncate should be true", defaultInfo.isLeftTruncate());

        // 2. Constructor that sets leftTruncate to true should reflect that value
        FormatInfo ctorTrueInfo = new FormatInfo(5, 10, false, true);
        assertTrue("Constructor leftTruncate true should be true", ctorTrueInfo.isLeftTruncate());

        // 3. Setter should correctly change the flag
        FormatInfo mutableInfo = new FormatInfo();
        mutableInfo.setLeftTruncate(true);
        assertTrue("Setter to true should make isLeftTruncate() return true", mutableInfo.isLeftTruncate());

        mutableInfo.setLeftTruncate(false);
        assertFalse("Setter to false should make isLeftTruncate() return false", mutableInfo.isLeftTruncate());
    }
}
