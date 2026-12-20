package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Two objects with identical state should have identical hash codes
        FormatInfo fi1 = new FormatInfo(1, 5, true, false);
        FormatInfo fi2 = new FormatInfo(1, 5, true, false);
        assertEquals("Hash codes must be equal for equal objects", fi1.hashCode(), fi2.hashCode());

        // Objects with different state should (very likely) have different hash codes
        FormatInfo fi3 = new FormatInfo(2, 5, true, false);   // different min
        FormatInfo fi4 = new FormatInfo(1, 6, true, false);   // different max
        FormatInfo fi5 = new FormatInfo(1, 5, false, false);  // different leftPad
        FormatInfo fi6 = new FormatInfo(1, 5, true, true);    // different truncate

        assertNotEquals("Hash codes should differ when min differs", fi1.hashCode(), fi3.hashCode());
        assertNotEquals("Hash codes should differ when max differs", fi1.hashCode(), fi4.hashCode());
        assertNotEquals("Hash codes should differ when leftPad differs", fi1.hashCode(), fi5.hashCode());
        assertNotEquals("Hash codes should differ when truncate differs", fi1.hashCode(), fi6.hashCode());

        // Consistency: repeated calls must return the same value
        int firstHash = fi1.hashCode();
        int secondHash = fi1.hashCode();
        assertEquals("Hash code must be consistent across invocations", firstHash, secondHash);
    }
}
