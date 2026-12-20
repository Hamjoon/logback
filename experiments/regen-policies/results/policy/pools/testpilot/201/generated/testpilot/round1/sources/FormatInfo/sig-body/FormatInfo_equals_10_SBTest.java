package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_equals_10_SBTest {

    @Test
    public void testEquals() {
        // equal objects (same field values)
        FormatInfo fi1 = new FormatInfo(2, 10, true, false);
        FormatInfo fi2 = new FormatInfo(2, 10, true, false);

        // reflexive
        assertTrue("Object should be equal to itself", fi1.equals(fi1));

        // symmetric
        assertTrue("Objects with identical state should be equal", fi1.equals(fi2));
        assertTrue("Symmetry: second object should be equal to first", fi2.equals(fi1));

        // null comparison
        assertFalse("Object should not be equal to null", fi1.equals(null));

        // different type comparison
        assertFalse("Object should not be equal to an instance of another class", fi1.equals("some string"));

        // objects differing by each field
        FormatInfo diffMin = new FormatInfo(3, 10, true, false);
        FormatInfo diffMax = new FormatInfo(2, 11, true, false);
        FormatInfo diffLeftPad = new FormatInfo(2, 10, false, false);
        FormatInfo diffLeftTruncate = new FormatInfo(2, 10, true, true);

        assertFalse("Objects with different min should not be equal", fi1.equals(diffMin));
        assertFalse("Objects with different max should not be equal", fi1.equals(diffMax));
        assertFalse("Objects with different leftPad should not be equal", fi1.equals(diffLeftPad));
        assertFalse("Objects with different leftTruncate should not be equal", fi1.equals(diffLeftTruncate));
    }
}
