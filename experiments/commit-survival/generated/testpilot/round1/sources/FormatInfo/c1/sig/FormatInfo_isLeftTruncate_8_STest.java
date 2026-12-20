// Use this package and copy the imports your test needs.
package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FormatInfo#isLeftTruncate()}.
 */
public class FormatInfo_isLeftTruncate_8_STest {

    @Test
    public void testIsLeftTruncate() {
        // 1. Default instance should have leftTruncate = false
        FormatInfo defaultInfo = new FormatInfo();
        assertFalse("Default leftTruncate should be false", defaultInfo.isLeftTruncate());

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
