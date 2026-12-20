package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftPad_2_SBTest {

    @Test
    public void testIsLeftPad() {
        // When leftPad is true (truncate set to false)
        FormatInfo leftPadded = new FormatInfo(0, Integer.MAX_VALUE, true, false);
        assertTrue("isLeftPad() should return true when leftPad is set to true", leftPadded.isLeftPad());

        // When leftPad is false (truncate set to false)
        FormatInfo rightPadded = new FormatInfo(0, Integer.MAX_VALUE, false, false);
        assertFalse("isLeftPad() should return false when leftPad is set to false", rightPadded.isLeftPad());

        // Default constructor (should default to false)
        FormatInfo defaultInfo = new FormatInfo();
        assertFalse("Default FormatInfo should have leftPad false", defaultInfo.isLeftPad());
    }
}
