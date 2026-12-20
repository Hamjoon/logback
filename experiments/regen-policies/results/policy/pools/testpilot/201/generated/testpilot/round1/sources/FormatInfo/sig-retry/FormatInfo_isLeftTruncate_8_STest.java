package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_STest {

    @Test
    public void testIsLeftTruncate() {
        // Default constructor should have leftTruncate = true (as per current Logback implementation)
        FormatInfo defaultInfo = new FormatInfo();
        assertTrue("Default FormatInfo should be left‑truncate", defaultInfo.isLeftTruncate());

        // Explicitly set leftTruncate to true
        FormatInfo leftTruncateInfo = new FormatInfo(0, Integer.MAX_VALUE, false, true);
        assertTrue("FormatInfo constructed with leftTruncate=true should return true", leftTruncateInfo.isLeftTruncate());

        // Explicitly set leftTruncate to false (other flags true/false)
        FormatInfo notTruncateInfo = new FormatInfo(5, 10, true, false);
        assertFalse("FormatInfo constructed with leftTruncate=false should return false", notTruncateInfo.isLeftTruncate());
    }
}
