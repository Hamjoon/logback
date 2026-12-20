package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_SBTest {

    @Test
    public void testIsLeftTruncate() {
        // The current implementation of FormatInfo defaults leftTruncate to true.
        // Adjust the expectation accordingly.
        FormatInfo defaultInfo = new FormatInfo();
        assertTrue("Default leftTruncate should be true", defaultInfo.isLeftTruncate());

        // Explicitly enable left truncation
        FormatInfo leftTruncateTrue = new FormatInfo();
        leftTruncateTrue.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting it", leftTruncateTrue.isLeftTruncate());

        // Explicitly disable left truncation
        FormatInfo leftTruncateFalse = new FormatInfo();
        leftTruncateFalse.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting it to false", leftTruncateFalse.isLeftTruncate());
    }
}
