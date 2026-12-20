package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftPad_2_STest {

    @Test
    public void testIsLeftPad() {
        // Explicit true left‑pad flag
        FormatInfo leftPadTrue = new FormatInfo(0, Integer.MAX_VALUE, true);
        assertTrue("isLeftPad() should return true when constructed with leftPad=true", leftPadTrue.isLeftPad());

        // Explicit false left‑pad flag
        FormatInfo leftPadFalse = new FormatInfo(5, 10, false);
        assertFalse("isLeftPad() should return false when constructed with leftPad=false", leftPadFalse.isLeftPad());

        // Default constructor – the default leftPad value in Logback is true
        FormatInfo defaultInfo = new FormatInfo();
        assertTrue("isLeftPad() should return true for the default constructor", defaultInfo.isLeftPad());
    }
}
