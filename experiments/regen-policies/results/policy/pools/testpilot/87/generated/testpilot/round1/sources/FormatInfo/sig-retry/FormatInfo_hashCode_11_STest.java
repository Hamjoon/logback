package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Two objects with identical state must produce the same hash code
        // The fourth argument (truncate) is set to false for all objects in this test
        FormatInfo fi1 = new FormatInfo(5, 10, true, false);
        FormatInfo fi2 = new FormatInfo(5, 10, true, false);
        assertEquals("Hash codes should be equal for equal objects", fi1.hashCode(), fi2.hashCode());

        // Changing any field should (very likely) change the hash code
        FormatInfo fiDifferentMin = new FormatInfo(6, 10, true, false);
        assertNotEquals("Hash code should differ when min value changes", fi1.hashCode(), fiDifferentMin.hashCode());

        FormatInfo fiDifferentMax = new FormatInfo(5, 11, true, false);
        assertNotEquals("Hash code should differ when max value changes", fi1.hashCode(), fiDifferentMax.hashCode());

        FormatInfo fiDifferentPad = new FormatInfo(5, 10, false, false);
        assertNotEquals("Hash code should differ when leftPad flag changes", fi1.hashCode(), fiDifferentPad.hashCode());

        // Additionally, changing the truncate flag should affect the hash code
        FormatInfo fiDifferentTruncate = new FormatInfo(5, 10, true, true);
        assertNotEquals("Hash code should differ when truncate flag changes", fi1.hashCode(), fiDifferentTruncate.hashCode());
    }
}
