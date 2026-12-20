package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FormatInfo_equals_10_STest {

    @Test
    public void testEquals() {
        // Reflexive
        FormatInfo fiA = new FormatInfo(1, 5, true);
        assertTrue("Object must be equal to itself", fiA.equals(fiA));

        // Symmetric & consistent with equal values
        FormatInfo fiB = new FormatInfo(1, 5, true);
        assertTrue("Objects with same state must be equal", fiA.equals(fiB));
        assertTrue("Symmetry: B should equal A", fiB.equals(fiA));

        // Different leftPad flag
        FormatInfo fiDiffLeftPad = new FormatInfo(1, 5, false);
        assertFalse("Objects differing in leftPad must not be equal", fiA.equals(fiDiffLeftPad));

        // Different min value
        FormatInfo fiDiffMin = new FormatInfo(2, 5, true);
        assertFalse("Objects differing in min must not be equal", fiA.equals(fiDiffMin));

        // Different max value
        FormatInfo fiDiffMax = new FormatInfo(1, 6, true);
        assertFalse("Objects differing in max must not be equal", fiA.equals(fiDiffMax));

        // Comparison with null
        assertFalse("Object must not be equal to null", fiA.equals(null));

        // Comparison with different type
        assertFalse("Object must not be equal to an instance of another class", fiA.equals("some string"));
    }
}
