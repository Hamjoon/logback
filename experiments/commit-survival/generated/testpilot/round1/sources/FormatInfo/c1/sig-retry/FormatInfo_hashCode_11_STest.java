package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Two objects with identical state must have equal hash codes
        // FormatInfo has a 4‑argument constructor (min, max, leftPad, rightPad)
        FormatInfo fi1 = new FormatInfo(2, 10, true, false);
        FormatInfo fi2 = new FormatInfo(2, 10, true, false);
        assertEquals("Objects with same state should be equal", fi1, fi2);
        assertEquals("Equal objects must have same hashCode", fi1.hashCode(), fi2.hashCode());

        // Objects with different state should not be equal and preferably have different hash codes
        FormatInfo fi3 = new FormatInfo(3, 10, true, false);
        assertNotEquals("Objects with different state should not be equal", fi1, fi3);
        // While hash collisions are possible, for this simple class they are highly unlikely
        assertNotEquals("Different objects should ideally have different hashCodes", fi1.hashCode(), fi3.hashCode());

        // Hash code must be consistent across multiple invocations
        int firstHash = fi1.hashCode();
        int secondHash = fi1.hashCode();
        assertEquals("hashCode must be consistent across calls", firstHash, secondHash);
    }
}
