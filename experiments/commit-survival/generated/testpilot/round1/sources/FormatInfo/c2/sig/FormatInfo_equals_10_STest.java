package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_equals_10_STest {

    @Test
    public void testEquals() {
        // Reflexive
        FormatInfo fi = new FormatInfo(1, 2, true);
        assertTrue("Object should be equal to itself", fi.equals(fi));

        // Symmetric and consistent with same field values
        FormatInfo same = new FormatInfo(1, 2, true);
        assertTrue("Objects with same state should be equal", fi.equals(same));
        assertTrue("Symmetry: same object should consider original equal", same.equals(fi));

        // Null comparison
        assertFalse("Object should not be equal to null", fi.equals(null));

        // Different class comparison
        assertFalse("Object should not be equal to an instance of another class", fi.equals("some string"));

        // Different min value
        FormatInfo diffMin = new FormatInfo(3, 2, true);
        assertFalse("Objects with different min should not be equal", fi.equals(diffMin));

        // Different max value
        FormatInfo diffMax = new FormatInfo(1, 5, true);
        assertFalse("Objects with different max should not be equal", fi.equals(diffMax));

        // Different leftPad flag
        FormatInfo diffPad = new FormatInfo(1, 2, false);
        assertFalse("Objects with different leftPad should not be equal", fi.equals(diffPad));
    }
}
