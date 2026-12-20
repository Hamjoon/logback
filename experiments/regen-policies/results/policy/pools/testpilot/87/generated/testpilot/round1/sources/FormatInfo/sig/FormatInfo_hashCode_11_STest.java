package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Two objects with identical state must produce the same hash code
        FormatInfo fi1 = new FormatInfo(5, 10, true);
        FormatInfo fi2 = new FormatInfo(5, 10, true);
        assertEquals("Hash codes should be equal for equal objects", fi1.hashCode(), fi2.hashCode());

        // Changing any field should (very likely) change the hash code
        FormatInfo fiDifferentMin = new FormatInfo(6, 10, true);
        assertNotEquals("Hash code should differ when min value changes", fi1.hashCode(), fiDifferentMin.hashCode());

        FormatInfo fiDifferentMax = new FormatInfo(5, 11, true);
        assertNotEquals("Hash code should differ when max value changes", fi1.hashCode(), fiDifferentMax.hashCode());

        FormatInfo fiDifferentPad = new FormatInfo(5, 10, false);
        assertNotEquals("Hash code should differ when leftPad flag changes", fi1.hashCode(), fiDifferentPad.hashCode());
    }
}
